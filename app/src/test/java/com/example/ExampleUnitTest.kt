package com.example

import com.example.data.InitialDialogues
import com.example.data.InitialExams
import com.example.data.InitialSentences
import com.example.data.InitialWords
import com.example.data.model.ExamSection
import com.example.data.model.Word
import com.example.viewmodel.TranslationResponseParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun initialDatasetsContainEnAndDeAcrossAllLevels() {
        val words = InitialWords.getInitialWords()
        assertTrue(words.any { it.language == "EN" && it.level == "A1" })
        assertTrue(words.any { it.language == "EN" && it.level == "A2" })
        assertTrue(words.any { it.language == "EN" && it.level == "B1" })
        assertTrue(words.any { it.language == "DE" && it.level == "A1" })
        assertTrue(words.any { it.language == "DE" && it.level == "A2" })
        assertTrue(words.any { it.language == "DE" && it.level == "B1" })

        val sentences = InitialSentences.getInitialSentences()
        assertTrue(sentences.any { it.language == "EN" })
        assertTrue(sentences.any { it.language == "DE" })
    }

    @Test
    fun germanArticleExtractionWorksCorrectly() {
        val derWord = Word(
            id = 1, english = "Apfel", ukrainian = "Яблуко",
            transcription = "[ˈapfəl]", partOfSpeech = "Іменник (der)",
            category = "Їжа", exampleEn = "Der Apfel ist rot.",
            exampleUa = "Яблуко червоне.", level = "A1", language = "DE"
        )
        val enWord = Word(
            id = 2, english = "Apple", ukrainian = "Яблуко",
            transcription = "[ˈæp.əl]", partOfSpeech = "Іменник",
            category = "Їжа", exampleEn = "The apple is red.",
            exampleUa = "Яблуко червоне.", level = "A1", language = "EN"
        )
        assertEquals("der", derWord.germanArticle())
        assertNull(enWord.germanArticle())
    }

    @Test
    fun miniDialoguesCoverBothLanguagesAndAllLevels() {
        val all = InitialDialogues.getAllDialogues()
        assertEquals(all.size, all.map { it.id }.distinct().size)

        listOf("EN", "DE").forEach { lang ->
            listOf("A1", "A2", "B1").forEach { lvl ->
                val subset = InitialDialogues.getDialogues(lang, lvl)
                assertTrue("Expected dialogues for $lang $lvl", subset.size >= 4)
                subset.forEach { d ->
                    assertTrue("Dialogue ${d.id} must have lines", d.lines.size >= 4)
                    assertTrue("Dialogue ${d.id} must have key phrases", d.keyPhrases.size >= 3)
                    assertEquals(
                        "Dialogue ${d.id} must have exactly one best choice",
                        1,
                        d.challenge.choices.count { it.isBest }
                    )
                }
            }
        }
    }

    @Test
    fun b1ExamPrepCoversBothLanguagesAndAllSections() {
        val allQ = InitialExams.getAllQuestions()
        assertEquals(allQ.size, allQ.map { it.id }.distinct().size)

        val allTasks = InitialExams.getAllWritingSpeakingTasks()
        assertEquals(allTasks.size, allTasks.map { it.id }.distinct().size)

        listOf("EN", "DE").forEach { lang ->
            assertTrue(InitialExams.getQuestions(lang, ExamSection.READING).size >= 4)
            assertTrue(InitialExams.getQuestions(lang, ExamSection.LISTENING).size >= 4)
            assertTrue(InitialExams.getQuestions(lang, ExamSection.GRAMMAR).size >= 6)
            assertTrue(InitialExams.getMockExamQuestions(lang).size >= 10)
            assertTrue(InitialExams.getWritingSpeakingTasks(lang).size >= 4)

            InitialExams.getAllQuestions()
                .filter { it.language == lang }
                .forEach { q ->
                    assertTrue(
                        "Question ${q.id} correctIndex out of range",
                        q.correctIndex in q.options.indices
                    )
                }
        }
    }

    @Test
    fun translationParserHandlesJsonMarkdownAndFallback() {
        val rawJson = """
            ```json
            {
              "detectedLanguage": "DE",
              "translationUa": "Вибачте, як мені найшвидше дістатися до головного вокзалу?",
              "noteUa": "der Hauptbahnhof — головний вокзал (у Dativ: zum Hauptbahnhof).",
              "replyForeign": "Gehen Sie geradeaus und dann links.",
              "replyUa": "Ідіть прямо, а потім ліворуч."
            }
            ```
        """.trimIndent()
        val parsed = TranslationResponseParser.parse(rawJson, "EN")
        assertEquals("DE", parsed.detectedLanguage)
        assertTrue(parsed.translationUa.contains("головного вокзалу"))
        assertEquals("Gehen Sie geradeaus und dann links.", parsed.replySuggestionForeign)

        val fallback = TranslationResponseParser.parse("Побачимося завтра о дев'ятій.", "EN")
        assertEquals("EN", fallback.detectedLanguage)
        assertEquals("Побачимося завтра о дев'ятій.", fallback.translationUa)
    }
}
