package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.TtsHelper
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.UUID

private const val TAG = "TranslatorViewModel"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

object TranslationResponseParser {
    /**
     * Parses a JSON (or markdown-wrapped JSON) translation result into [ParsedTranslation]
     * using pure Kotlin so it behaves identically on Android and JVM unit tests.
     * Falls back cleanly to plain Ukrainian text if JSON formatting is unexpectedly absent.
     */
    fun parse(rawText: String, fallbackLangCode: String): ParsedTranslation {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val startIdx = cleaned.indexOf('{')
        val endIdx = cleaned.lastIndexOf('}')
        if (startIdx >= 0 && endIdx > startIdx) {
            val jsonSlice = cleaned.substring(startIdx, endIdx + 1)
            val detected = extractJsonString(jsonSlice, "detectedLanguage")
                ?.trim()
                ?.uppercase()
                ?.takeIf { it == "EN" || it == "DE" }
                ?: fallbackLangCode.uppercase()
            val translation = extractJsonString(jsonSlice, "translationUa")?.trim().orEmpty()
            val note = extractJsonString(jsonSlice, "noteUa")?.trim()?.takeIf { it.isNotEmpty() && it != "null" }
            val replyForeign = extractJsonString(jsonSlice, "replyForeign")?.trim()?.takeIf { it.isNotEmpty() && it != "null" }
            val replyUa = extractJsonString(jsonSlice, "replyUa")?.trim()?.takeIf { it.isNotEmpty() && it != "null" }

            if (translation.isNotEmpty()) {
                return ParsedTranslation(
                    detectedLanguage = detected,
                    translationUa = translation,
                    noteUa = note,
                    replySuggestionForeign = replyForeign,
                    replySuggestionUa = replyUa
                )
            }
        }

        return ParsedTranslation(
            detectedLanguage = fallbackLangCode.uppercase(),
            translationUa = cleaned.ifBlank { rawText.trim() }
        )
    }

    private fun extractJsonString(json: String, key: String): String? {
        val pattern = Regex(""""${Regex.escape(key)}"\s*:\s*"""")
        val match = pattern.find(json) ?: return null
        val sb = StringBuilder()
        var i = match.range.last + 1
        while (i < json.length) {
            val ch = json[i]
            if (ch == '\\' && i + 1 < json.length) {
                val next = json[i + 1]
                when (next) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    '/' -> sb.append('/')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> {
                        if (i + 5 < json.length) {
                            val hex = json.substring(i + 2, i + 6)
                            val code = hex.toIntOrNull(16)
                            if (code != null) {
                                sb.append(code.toChar())
                                i += 6
                                continue
                            }
                        }
                        sb.append(next)
                    }
                    else -> sb.append(next)
                }
                i += 2
            } else if (ch == '"') {
                return sb.toString()
            } else {
                sb.append(ch)
                i++
            }
        }
        return null
    }
}

class ConversationTranslatorViewModel(
    private val ttsHelper: TtsHelper
) : ViewModel() {

    private val systemPrompt = """
        Ти — точний синхронний перекладач розмов з англійської (EN) та німецької (DE) мов на природну українську мову.
        Якщо користувач вставив кілька реплік або діалог, перекладай кожну репліку з нового рядка, зберігаючи ролі/структуру.
        Поверни відповідь українською згідно з JSON-схемою.
    """.trimIndent()

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "detectedLanguage" to Schema.enumeration(
                values = listOf("EN", "DE"),
                description = "Визначена мова оригіналу: EN або DE"
            ),
            "translationUa" to Schema.string(
                description = "Природний і точний переклад українською"
            ),
            "noteUa" to Schema.string(
                description = "Коротке пояснення важливого виразу, ідіоми, артикля der/die/das або ввічливої форми Sie/du",
                nullable = true
            ),
            "replyForeign" to Schema.string(
                description = "Коротка природна відповідь цільовою мовою (EN або DE), яку можна сказати у відповідь",
                nullable = true
            ),
            "replyUa" to Schema.string(
                description = "Переклад запропонованої відповіді українською",
                nullable = true
            )
        ),
        optionalProperties = listOf("noteUa", "replyForeign", "replyUa")
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 4096
                responseMimeType = "application/json"
                responseSchema = translationSchema
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
        createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow(ConversationTranslatorUiState())
    val uiState: StateFlow<ConversationTranslatorUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    fun setSourceLang(lang: TranslatorSourceLang) {
        _uiState.update {
            it.copy(
                sourceLang = lang,
                speechErrorMessage = null
            )
        }
    }

    fun toggleAutoSpeak() {
        _uiState.update { it.copy(autoSpeakTranslation = !it.autoSpeakTranslation) }
    }

    fun onMicPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                isMicPermissionDenied = !granted,
                speechErrorMessage = if (!granted) {
                    "Потрібен доступ до мікрофона, щоб розпізнавати живу розмову. Ви також можете вводити або вставляти текст вручну."
                } else {
                    null
                }
            )
        }
    }

    fun updateListeningState(listening: Boolean, partialText: String = "") {
        _uiState.update {
            it.copy(
                isListening = listening,
                partialSpeechText = if (listening) partialText else "",
                speechErrorMessage = if (listening) null else it.speechErrorMessage
            )
        }
    }

    fun onPartialSpeech(partial: String) {
        _uiState.update { it.copy(partialSpeechText = partial) }
    }

    fun onSpeechResult(spokenText: String) {
        val clean = spokenText.trim()
        _uiState.update { it.copy(isListening = false, partialSpeechText = "", speechErrorMessage = null) }
        if (clean.isNotEmpty()) {
            translateText(clean)
        }
    }

    fun onSpeechError(messageUa: String) {
        _uiState.update {
            it.copy(
                isListening = false,
                partialSpeechText = "",
                speechErrorMessage = messageUa
            )
        }
    }

    fun dismissSpeechError() {
        _uiState.update { it.copy(speechErrorMessage = null) }
    }

    fun translateText(rawInput: String) {
        val cleanInput = rawInput.trim()
        if (cleanInput.isEmpty()) return
        if (_uiState.value.requestState is TranslatorRequestState.Translating) return

        val currentLang = _uiState.value.sourceLang
        val recentContext = _uiState.value.turns.takeLast(4)

        _uiState.update {
            it.copy(
                requestState = TranslatorRequestState.Translating,
                lastFailedText = null,
                speechErrorMessage = null
            )
        }

        activeJob = viewModelScope.launch {
            try {
                val contextBlock = if (recentContext.isNotEmpty()) {
                    val historyLines = recentContext.joinToString("\n") {
                        "[${it.sourceLang}] ${it.originalText} -> [UA] ${it.translationUa}"
                    }
                    "Попередні репліки цієї розмови (для точного контексту):\n$historyLines\n\n"
                } else {
                    ""
                }

                val userPrompt = "${contextBlock}Очікувана мова оригіналу: ${currentLang.titleUa} (${currentLang.code}), " +
                    "але якщо текст очевидно іншою з пари EN/DE — визнач її точно.\n" +
                    "Переклади українською:\n\"\"\"\n$cleanInput\n\"\"\""

                val rawJson = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(userPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString().trim()
                }

                if (rawJson.isBlank()) {
                    throw IllegalStateException("Отримано порожній переклад від Firebase AI.")
                }

                val parsed = TranslationResponseParser.parse(rawJson, currentLang.code)

                val newTurn = TranslatedTurn(
                    id = UUID.randomUUID().toString(),
                    sourceLang = parsed.detectedLanguage,
                    originalText = cleanInput,
                    translationUa = parsed.translationUa,
                    noteUa = parsed.noteUa,
                    replySuggestionForeign = parsed.replySuggestionForeign,
                    replySuggestionUa = parsed.replySuggestionUa
                )

                _uiState.update {
                    it.copy(
                        turns = it.turns + newTurn,
                        requestState = TranslatorRequestState.Idle,
                        lastFailedText = null
                    )
                }

                if (_uiState.value.autoSpeakTranslation) {
                    ttsHelper.speak(parsed.translationUa, "UA", slow = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        requestState = TranslatorRequestState.Error(
                            "Час очікування перекладу вийшов. Перевірте інтернет і спробуйте знову."
                        ),
                        lastFailedText = cleanInput
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed [${e::class.java.simpleName}]", e)
                _uiState.update {
                    it.copy(
                        requestState = TranslatorRequestState.Error(formatError(e)),
                        lastFailedText = cleanInput
                    )
                }
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary translator model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary translator model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun formatError(e: Exception): String {
        val raw = e.localizedMessage?.takeIf { it.isNotBlank() }
        return when (e) {
            is SocketTimeoutException, is RequestTimeoutException ->
                "Сервер перекладу не відповів вчасно. Спробуйте ще раз."
            is UnknownHostException ->
                "Немає з'єднання з інтернетом. Перевірте мережу."
            is QuotaExceededException ->
                "Перевищено ліміт запитів. Спробуйте за хвилину."
            else ->
                raw ?: "Помилка перекладу (${e::class.java.simpleName})."
        }
    }

    fun retryLast() {
        val failed = _uiState.value.lastFailedText ?: return
        translateText(failed)
    }

    fun clearConversation() {
        activeJob?.cancel()
        ttsHelper.stop()
        _uiState.update {
            it.copy(
                turns = emptyList(),
                requestState = TranslatorRequestState.Idle,
                lastFailedText = null,
                speechErrorMessage = null
            )
        }
    }

    fun speakText(text: String, languageCode: String, slow: Boolean = false) {
        ttsHelper.speak(text, languageCode, slow = slow)
    }

    override fun onCleared() {
        super.onCleared()
        activeJob?.cancel()
        ttsHelper.stop()
    }
}
