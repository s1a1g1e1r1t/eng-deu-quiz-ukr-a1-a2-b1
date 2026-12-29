package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.model.MiniDialogue
import com.example.data.model.Word
import com.example.util.TtsHelper
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "GeminiChatViewModel"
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

class GeminiChatViewModel(
    private val ttsHelper: TtsHelper
) : ViewModel() {

    private val systemPrompt = """
        Ти — дружній та досвідчений AI-репетитор Gemini у додатку для вивчення англійської (EN) та німецької (DE) мов для рівнів A1, A2, B1.
        Спілкуйся з учнем переважно українською мовою, наводячи слова, приклади речень і діалоги цільовою мовою (англійською або німецькою залежно від поточного контексту учня) з перекладом та поясненнями.
        Для німецької мови завжди вказуй артиклі іменників (der/die/das).
        Якщо учень просить перевірити речення — вкажи на помилки м'яко, поясни правило і дай правильний варіант.
        Відповідай структуровано, лаконічно та зрозуміло для рівня учня.
    """.trimIndent()

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 2048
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

    private val conversationHistory = mutableListOf<Content>()
    private var generationJob: Job? = null

    private val _uiState = MutableStateFlow(GeminiChatUiState())
    val uiState: StateFlow<GeminiChatUiState> = _uiState.asStateFlow()

    fun askAboutWord(word: Word, language: LearningLanguage, level: CefrLevel) {
        val articleHint = word.germanArticle()?.let { " (артикль $it)" } ?: ""
        val prompt =
            "Поясни слово \"${word.english}\"$articleHint (${word.ukrainian}), дай коротку асоціацію для запам'ятовування та 2 прості приклади речень рівня ${level.code} з перекладом українською."
        sendMessage(prompt, language, level)
    }

    fun startDialogueRoleplay(dialogue: MiniDialogue, language: LearningLanguage, level: CefrLevel) {
        val prompt =
            "Проведімо коротку рольову гру ${language.adjectiveUa} на рівні ${level.code} за ситуацією «${dialogue.titleUa}». " +
                "Контекст: ${dialogue.situationUa} Почни діалог першим як співрозмовник (одна коротка репліка + переклад українською) і зачекай на мою відповідь."
        sendMessage(prompt, language, level)
    }

    fun reviewExamDraft(
        task: ExamWritingSpeakingTask,
        draft: String,
        language: LearningLanguage
    ) {
        val cleanDraft = draft.trim()
        val prompt = if (cleanDraft.isNotEmpty()) {
            "Перевір мою відповідь для іспиту ${language.code} B1 (${task.examLabel} — «${task.titleUa}»). " +
                "Оціни за критеріями B1 (завдання, граматика, лексика), вкажи помилки та дай покращений варіант:\n\n\"$cleanDraft\""
        } else {
            "Допоможи підготуватися до екзаменаційного завдання ${language.code} B1 (${task.examLabel} — «${task.titleUa}»). " +
                "Сценарій: ${task.scenarioUa}. Дай короткий план відповіді та 4 корисні фрази."
        }
        sendMessage(prompt, language, CefrLevel.B1)
    }

    fun sendMessage(
        rawPrompt: String,
        language: LearningLanguage,
        level: CefrLevel
    ) {
        val cleanPrompt = rawPrompt.trim()
        if (cleanPrompt.isEmpty()) return
        if (_uiState.value.requestState == GeminiRequestState.Loading ||
            _uiState.value.requestState == GeminiRequestState.Streaming
        ) {
            return
        }

        val userMessage = GeminiChatMessage(
            id = UUID.randomUUID().toString(),
            author = ChatAuthor.USER,
            text = cleanPrompt
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderAssistant = GeminiChatMessage(
            id = assistantMsgId,
            author = ChatAuthor.GEMINI,
            text = "",
            isStreaming = true
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage + placeholderAssistant,
                requestState = GeminiRequestState.Loading,
                lastFailedPrompt = null
            )
        }

        val contextualPrompt =
            "[Контекст учня: ${language.titleUa} (${language.code}), рівень ${level.code}]\n$cleanPrompt"
        val historySnapshot = conversationHistory.toList()

        generationJob = viewModelScope.launch {
            try {
                val finalResponse = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    updateAssistantMessage(assistantMsgId, "", isStreaming = true)
                    _uiState.update { it.copy(requestState = GeminiRequestState.Loading) }

                    chat.sendMessageStream(contextualPrompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            updateAssistantMessage(
                                assistantMsgId,
                                accumulated.toString(),
                                isStreaming = true
                            )
                            _uiState.update { it.copy(requestState = GeminiRequestState.Streaming) }
                        }
                    }
                    accumulated.toString().trim()
                }

                if (finalResponse.isBlank()) {
                    throw IllegalStateException("Модель повернула порожню відповідь.")
                }

                conversationHistory.add(content("user") { text(contextualPrompt) })
                conversationHistory.add(content("model") { text(finalResponse) })

                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = finalResponse, isStreaming = false)
                            } else {
                                msg
                            }
                        },
                        requestState = GeminiRequestState.Success,
                        lastFailedPrompt = null
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out after fallback attempt", e)
                removeMessageById(assistantMsgId)
                _uiState.update {
                    it.copy(
                        requestState = GeminiRequestState.Error(
                            "Час очікування відповіді вийшов. Перевірте інтернет і спробуйте знову."
                        ),
                        lastFailedPrompt = cleanPrompt
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed [${e::class.java.simpleName}]", e)
                removeMessageById(assistantMsgId)
                _uiState.update {
                    it.copy(
                        requestState = GeminiRequestState.Error(formatUserErrorMessage(e)),
                        lastFailedPrompt = cleanPrompt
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
            Log.w(TAG, "Primary chat model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary chat model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun updateAssistantMessage(messageId: String, text: String, isStreaming: Boolean) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(text = text, isStreaming = isStreaming)
                    } else {
                        msg
                    }
                }
            )
        }
    }

    private fun formatUserErrorMessage(e: Exception): String {
        val raw = e.localizedMessage?.takeIf { it.isNotBlank() }
        return when (e) {
            is SocketTimeoutException, is RequestTimeoutException ->
                "Сервер Gemini не відповів вчасно. Спробуйте ще раз."
            is UnknownHostException ->
                "Немає стабільного з'єднання з сервером Gemini. Перевірте інтернет."
            is QuotaExceededException ->
                "Перевищено ліміт запитів. Спробуйте за хвилину."
            else ->
                raw ?: "Не вдалося отримати відповідь від Gemini (${e::class.java.simpleName})."
        }
    }

    private fun removeMessageById(messageId: String) {
        _uiState.update { state ->
            state.copy(messages = state.messages.filterNot { it.id == messageId })
        }
    }

    fun retryLastMessage(language: LearningLanguage, level: CefrLevel) {
        val lastPrompt = _uiState.value.lastFailedPrompt ?: return
        _uiState.update { state ->
            val updated = if (state.messages.lastOrNull()?.author == ChatAuthor.USER &&
                state.messages.lastOrNull()?.text == lastPrompt
            ) {
                state.messages.dropLast(1)
            } else {
                state.messages
            }
            state.copy(messages = updated, lastFailedPrompt = null, requestState = GeminiRequestState.Idle)
        }
        sendMessage(lastPrompt, language, level)
    }

    fun clearChat() {
        generationJob?.cancel()
        conversationHistory.clear()
        _uiState.value = GeminiChatUiState()
    }

    fun speak(text: String, language: LearningLanguage) {
        ttsHelper.speak(text, language.code)
    }
}
