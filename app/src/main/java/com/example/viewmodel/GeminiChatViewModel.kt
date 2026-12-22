package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.model.MiniDialogue
import com.example.data.model.Word
import com.example.util.TtsHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val TAG = "GeminiChatViewModel"
private const val OVERALL_TIMEOUT_MS = 60_000L
private const val GEMINI_MODEL = "gemini-3.8-flash"
private const val GEMINI_ENDPOINT =
    "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"

private data class ChatTurn(
    val role: String,
    val text: String
)

class GeminiChatViewModel(
    private val ttsHelper: TtsHelper
) : ViewModel() {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(55, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val systemPrompt = """
        Ти — дружній та досвідчений AI-репетитор Gemini у додатку для вивчення англійської (EN) та німецької (DE) мов для рівнів A1, A2, B1.
        Спілкуйся з учнем переважно українською мовою, наводячи слова, приклади речень і діалоги цільовою мовою (англійською або німецькою залежно від поточного контексту учня) з перекладом та поясненнями.
        Для німецької мови завжди вказуй артиклі іменників (der/die/das).
        Якщо учень просить перевірити речення — вкажи на помилки м'яко, поясни правило і дай правильний варіант.
        Відповідай структуровано, лаконічно та зрозуміло для рівня учня.
    """.trimIndent()

    private val conversationHistory = mutableListOf<ChatTurn>()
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

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            _uiState.update {
                it.copy(
                    requestState = GeminiRequestState.Error(
                        "Не налаштовано GEMINI_API_KEY. Додайте ключ у панель Secrets в AI Studio."
                    ),
                    lastFailedPrompt = cleanPrompt
                )
            }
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
                val finalResponse = withTimeout(OVERALL_TIMEOUT_MS) {
                    callGeminiRestApi(
                        apiKey = apiKey,
                        historySnapshot = historySnapshot,
                        contextualPrompt = contextualPrompt
                    )
                }

                if (finalResponse.isBlank()) {
                    throw IllegalStateException("Модель повернула порожню відповідь.")
                }

                conversationHistory.add(ChatTurn(role = "user", text = contextualPrompt))
                conversationHistory.add(ChatTurn(role = "model", text = finalResponse))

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
                Log.e(TAG, "Gemini chat timed out", e)
                removeMessageById(assistantMsgId)
                _uiState.update {
                    it.copy(
                        requestState = GeminiRequestState.Error(
                            "Час очікування відповіді вийшов (60 сек). Перевірте інтернет і спробуйте знову."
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

    private suspend fun callGeminiRestApi(
        apiKey: String,
        historySnapshot: List<ChatTurn>,
        contextualPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val contentsArray = JSONArray().apply {
            historySnapshot.forEach { turn ->
                put(
                    JSONObject().apply {
                        put("role", turn.role)
                        put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
                    }
                )
            }
            put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", contextualPrompt)))
                }
            )
        }

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.7)
                    put("maxOutputTokens", 1024)
                }
            )
        }

        val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(GEMINI_ENDPOINT)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val apiError = try {
                    JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
                } catch (_: Exception) {
                    ""
                }
                val message = apiError.ifBlank { "HTTP ${response.code}" }
                throw IOException("Помилка Gemini API (${response.code}): $message")
            }

            val json = JSONObject(rawBody)
            val candidates = json.optJSONArray("candidates")
                ?: throw IllegalStateException("Відповідь не містить варіантів.")
            val firstCandidate = candidates.optJSONObject(0)
                ?: throw IllegalStateException("Модель повернула порожню відповідь.")
            val parts = firstCandidate.optJSONObject("content")?.optJSONArray("parts")
                ?: throw IllegalStateException("Відповідь не містить тексту.")

            val resultText = StringBuilder()
            for (i in 0 until parts.length()) {
                val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotEmpty()) {
                    resultText.append(partText)
                }
            }
            resultText.toString().trim()
        }
    }

    private fun formatUserErrorMessage(e: Exception): String {
        val raw = e.localizedMessage?.takeIf { it.isNotBlank() }
        return when (e) {
            is SocketTimeoutException ->
                "Сервер Gemini не відповів вчасно. Спробуйте ще раз."
            is UnknownHostException ->
                "Немає стабільного з'єднання з сервером Gemini. Перевірте інтернет."
            is IOException ->
                raw ?: "Не вдалося з'єднатися з Gemini API. Перевірте інтернет або ключ."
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
