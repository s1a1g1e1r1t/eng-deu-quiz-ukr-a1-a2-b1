package com.example.data.model

data class DialogueLine(
    val speaker: String,
    val speakerRoleUa: String,
    val isUserTurn: Boolean,
    val text: String,
    val translationUa: String,
    val noteUa: String? = null
)

data class DialogueChoice(
    val text: String,
    val translationUa: String,
    val isBest: Boolean,
    val feedbackUa: String
)

data class DialogueChallenge(
    val promptUa: String,
    val choices: List<DialogueChoice>
)

data class KeyPhrase(
    val foreign: String,
    val translationUa: String
)

data class MiniDialogue(
    val id: String,
    val language: String,
    val level: String,
    val titleUa: String,
    val categoryUa: String,
    val emoji: String,
    val situationUa: String,
    val goalUa: String,
    val keyPhrases: List<KeyPhrase>,
    val lines: List<DialogueLine>,
    val challenge: DialogueChallenge,
    val xpReward: Int = 25
)
