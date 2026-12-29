package com.example.viewmodel

enum class TranslatorSourceLang(
    val code: String,
    val speechLocaleTag: String,
    val titleUa: String,
    val flag: String,
    val samplePrompt: String
) {
    EN(
        code = "EN",
        speechLocaleTag = "en-US",
        titleUa = "Англійська",
        flag = "🇬🇧",
        samplePrompt = "Could we reschedule our meeting to tomorrow morning?"
    ),
    DE(
        code = "DE",
        speechLocaleTag = "de-DE",
        titleUa = "Німецька",
        flag = "🇩🇪",
        samplePrompt = "Entschuldigung, wie komme ich am schnellsten zum Hauptbahnhof?"
    )
}

data class TranslatedTurn(
    val id: String,
    val sourceLang: String,
    val originalText: String,
    val translationUa: String,
    val noteUa: String? = null,
    val replySuggestionForeign: String? = null,
    val replySuggestionUa: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ParsedTranslation(
    val detectedLanguage: String,
    val translationUa: String,
    val noteUa: String? = null,
    val replySuggestionForeign: String? = null,
    val replySuggestionUa: String? = null
)

sealed interface TranslatorRequestState {
    data object Idle : TranslatorRequestState
    data object Translating : TranslatorRequestState
    data class Error(val message: String) : TranslatorRequestState
}

data class ConversationTranslatorUiState(
    val sourceLang: TranslatorSourceLang = TranslatorSourceLang.EN,
    val turns: List<TranslatedTurn> = emptyList(),
    val requestState: TranslatorRequestState = TranslatorRequestState.Idle,
    val isListening: Boolean = false,
    val partialSpeechText: String = "",
    val autoSpeakTranslation: Boolean = false,
    val lastFailedText: String? = null,
    val speechErrorMessage: String? = null,
    val isMicPermissionDenied: Boolean = false
)
