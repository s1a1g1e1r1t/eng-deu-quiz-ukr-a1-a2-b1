package com.example.data

import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSection
import com.example.data.model.ExamWritingSpeakingTask

object InitialExams {
    private val allQuestionsCache: List<ExamQuestion> by lazy {
        InitialExamEnB1.getQuestions() + InitialExamDeB1.getQuestions()
    }

    private val allTasksCache: List<ExamWritingSpeakingTask> by lazy {
        InitialExamEnB1.getWritingSpeakingTasks() + InitialExamDeB1.getWritingSpeakingTasks()
    }

    fun getAllQuestions(): List<ExamQuestion> = allQuestionsCache

    fun getAllWritingSpeakingTasks(): List<ExamWritingSpeakingTask> = allTasksCache

    fun getQuestions(languageCode: String, section: ExamSection): List<ExamQuestion> {
        return allQuestionsCache.filter {
            it.language.equals(languageCode, ignoreCase = true) && it.section == section
        }
    }

    fun getMockExamQuestions(languageCode: String): List<ExamQuestion> {
        val reading = getQuestions(languageCode, ExamSection.READING).shuffled().take(4)
        val listening = getQuestions(languageCode, ExamSection.LISTENING).shuffled().take(3)
        val grammar = getQuestions(languageCode, ExamSection.GRAMMAR).shuffled().take(5)
        return reading + listening + grammar
    }

    fun getWritingSpeakingTasks(languageCode: String): List<ExamWritingSpeakingTask> {
        return allTasksCache.filter { it.language.equals(languageCode, ignoreCase = true) }
    }

    fun getTipsUa(languageCode: String): List<String> {
        return if (languageCode.equals("DE", ignoreCase = true)) {
            listOf(
                "Goethe / telc B1 вимагає щонайменше 60% у кожній частині (Lesen, Hören, Schreiben, Sprechen).",
                "У «Sprachbausteine» завжди перевіряйте порядок слів після weil, dass, obwohl, wenn — дієслово стоїть у кінці.",
                "Для «Schreiben» обов'язково розкрийте всі пункти завдання та використовуйте відповідне звертання (Sie або du).",
                "У «Sprechen» користуйтеся кліше (Meiner Meinung nach..., Einerseits..., Ich schlage vor, dass...)."
            )
        } else {
            listOf(
                "Cambridge B1 Preliminary (PET) зараховує результат приблизно від 60–70% залежно від шкали.",
                "У «Reading» спочатку читайте запитання й шукайте синоніми в тексті, а не однакові слова.",
                "У «Writing» дотримуйтеся обсягу (~100 слів), додайте привітання, абзаци й усі 4 пункти завдання.",
                "У «Speaking» не відповідайте одним словом — завжди додавайте приклад або причину (because, for example)."
            )
        }
    }
}
