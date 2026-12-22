package com.example.data.model

enum class ExamSection(
    val titleUa: String,
    val subtitleEn: String,
    val subtitleDe: String,
    val descriptionUa: String
) {
    READING(
        titleUa = "Читання",
        subtitleEn = "Reading • PET",
        subtitleDe = "Lesen • Goethe B1",
        descriptionUa = "Оголошення, листи та короткі тексти з питаннями"
    ),
    LISTENING(
        titleUa = "Аудіювання",
        subtitleEn = "Listening • Audio",
        subtitleDe = "Hören • Audio",
        descriptionUa = "Оголошення, повідомлення та діалоги на слух (TTS)"
    ),
    GRAMMAR(
        titleUa = "Граматика і лексика",
        subtitleEn = "Use of English",
        subtitleDe = "Sprachbausteine",
        descriptionUa = "Часи, прийменники, порядок слів та сталі конструкції"
    ),
    WRITING_SPEAKING(
        titleUa = "Письмо та говоріння",
        subtitleEn = "Writing & Speaking",
        subtitleDe = "Schreiben & Sprechen",
        descriptionUa = "Теми листів, чек-лист пунктів, зразки та AI-перевірка"
    )
}

data class ExamQuestion(
    val id: String,
    val language: String,
    val section: ExamSection,
    val contextTitleUa: String,
    val passage: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationUa: String
)

data class ExamWritingSpeakingTask(
    val id: String,
    val language: String,
    val isSpeaking: Boolean,
    val titleUa: String,
    val examLabel: String,
    val scenarioUa: String,
    val checklistUa: List<String>,
    val usefulPhrases: List<KeyPhrase>,
    val modelAnswer: String,
    val modelTranslationUa: String
)

data class ExamLanguageProgress(
    val bestMockPercent: Int = 0,
    val mockAttempts: Int = 0,
    val mockPassed: Int = 0,
    val completedQuestionIds: Set<String> = emptySet(),
    val completedTaskIds: Set<String> = emptySet()
)
