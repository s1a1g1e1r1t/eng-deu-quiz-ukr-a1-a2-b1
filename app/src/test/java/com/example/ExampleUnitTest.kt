package com.example

import com.example.data.InitialSentences
import com.example.data.InitialWords
import com.example.data.model.Word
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
}
