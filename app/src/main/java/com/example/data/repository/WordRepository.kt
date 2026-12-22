package com.example.data.repository

import com.example.data.InitialSentences
import com.example.data.InitialWords
import com.example.data.dao.SentenceDao
import com.example.data.dao.UserProgressDao
import com.example.data.dao.WordDao
import com.example.data.model.Sentence
import com.example.data.model.UserProgress
import com.example.data.model.Word
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WordRepository(
    private val wordDao: WordDao,
    private val userProgressDao: UserProgressDao,
    private val sentenceDao: SentenceDao
) {
    private val initMutex = Mutex()

    val allWords: Flow<List<Word>> = wordDao.getAllWords()
    val bookmarkedWords: Flow<List<Word>> = wordDao.getBookmarkedWords()
    val mistakeWords: Flow<List<Word>> = wordDao.getMistakeWords()
    val allCategories: Flow<List<String>> = wordDao.getAllCategories()
    val userProgress: Flow<UserProgress?> = userProgressDao.getUserProgress()
    val allSentences: Flow<List<Sentence>> = sentenceDao.getAllSentences()

    fun getWordsByLevel(level: String): Flow<List<Word>> = wordDao.getWordsByLevel(level)
    fun getSentencesByLevel(level: String): Flow<List<Sentence>> = sentenceDao.getSentencesByLevel(level)

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        initMutex.withLock {
            try {
                ensureUserProgressExists()
                val initialWords = InitialWords.getInitialWords()
                val count = wordDao.getWordCount()
                if (count < initialWords.size) {
                    wordDao.insertMissing(initialWords)
                }
                val initialSentences = InitialSentences.getInitialSentences()
                val sentenceCount = sentenceDao.getCount()
                if (sentenceCount < initialSentences.size) {
                    sentenceDao.insertMissing(initialSentences)
                }
                syncDailyProgressDate()
                checkStreak()
            } catch (e: Exception) {
                android.util.Log.e("WordRepository", "Error initializing data", e)
            }
        }
    }

    private suspend fun ensureUserProgressExists() {
        if (userProgressDao.getUserProgressOnce() == null) {
            val today = todayString()
            userProgressDao.insertIfMissing(
                UserProgress(
                    id = 1,
                    totalXp = 0,
                    quizzesCompleted = 0,
                    currentStreak = 1,
                    bestStreak = 1,
                    lastActiveDate = today,
                    dailyWordsGoal = 15,
                    dailyWordsToday = 0,
                    dailyGoalDate = today,
                    lastDailyBonusDate = ""
                )
            )
        }
    }

    private suspend fun syncDailyProgressDate() {
        val progress = userProgressDao.getUserProgressOnce() ?: return
        val today = todayString()
        if (progress.dailyGoalDate != today) {
            userProgressDao.updateDailyPractice(
                dailyWordsToday = 0,
                dailyGoalDate = today,
                bonusXp = 0,
                lastDailyBonusDate = progress.lastDailyBonusDate
            )
        }
    }

    suspend fun getWordById(id: Int): Word? = withContext(Dispatchers.IO) {
        wordDao.getWordById(id)
    }

    suspend fun toggleBookmark(wordId: Int, isBookmarked: Boolean) = withContext(Dispatchers.IO) {
        wordDao.toggleBookmark(wordId, isBookmarked)
    }

    suspend fun setDailyGoal(goal: Int) = withContext(Dispatchers.IO) {
        ensureUserProgressExists()
        userProgressDao.updateDailyGoal(goal.coerceIn(5, 50))
    }

    suspend fun recordAttempt(wordId: Int, isCorrect: Boolean) = withContext(Dispatchers.IO) {
        ensureUserProgressExists()
        val timestamp = System.currentTimeMillis()
        if (isCorrect) {
            wordDao.recordAttempt(wordId, correctInc = 1, wrongInc = 0, timestamp = timestamp)
            userProgressDao.addXp(xp = 10)
        } else {
            wordDao.recordAttempt(wordId, correctInc = 0, wrongInc = 1, timestamp = timestamp)
            userProgressDao.addXp(xp = 2)
        }
        incrementDailyWordCount()
        checkStreak()
    }

    private suspend fun incrementDailyWordCount() {
        val progress = userProgressDao.getUserProgressOnce() ?: return
        val today = todayString()
        val currentCount = if (progress.dailyGoalDate == today) progress.dailyWordsToday else 0
        val newCount = currentCount + 1
        val goalReached = newCount >= progress.dailyWordsGoal
        val shouldAwardBonus = goalReached && progress.lastDailyBonusDate != today
        userProgressDao.updateDailyPractice(
            dailyWordsToday = newCount,
            dailyGoalDate = today,
            bonusXp = if (shouldAwardBonus) 50 else 0,
            lastDailyBonusDate = if (shouldAwardBonus) today else progress.lastDailyBonusDate
        )
    }

    suspend fun incrementQuizzesCompleted() = withContext(Dispatchers.IO) {
        ensureUserProgressExists()
        userProgressDao.incrementQuizzesCompleted()
    }

    suspend fun markSentenceCompleted(sentenceId: Int) = withContext(Dispatchers.IO) {
        ensureUserProgressExists()
        sentenceDao.markCompleted(sentenceId)
        userProgressDao.addXp(xp = 15)
        checkStreak()
    }

    suspend fun awardDialogueXp(xp: Int) = withContext(Dispatchers.IO) {
        if (xp <= 0) return@withContext
        ensureUserProgressExists()
        userProgressDao.addXp(xp = xp)
        checkStreak()
    }

    suspend fun awardExamXp(xp: Int) = withContext(Dispatchers.IO) {
        if (xp <= 0) return@withContext
        ensureUserProgressExists()
        userProgressDao.addXp(xp = xp)
        checkStreak()
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        wordDao.resetAllProgress()
        sentenceDao.resetAll()
        val today = todayString()
        userProgressDao.insertOrUpdate(
            UserProgress(
                id = 1,
                totalXp = 0,
                quizzesCompleted = 0,
                currentStreak = 1,
                bestStreak = 1,
                lastActiveDate = today,
                dailyWordsGoal = 15,
                dailyWordsToday = 0,
                dailyGoalDate = today,
                lastDailyBonusDate = ""
            )
        )
    }

    private suspend fun checkStreak() {
        val progress = userProgressDao.getUserProgressOnce() ?: return
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = sdf.format(Date())
        if (progress.lastActiveDate == today) return
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = sdf.format(cal.time)
        val newStreak = when (progress.lastActiveDate) {
            "" -> progress.currentStreak.coerceAtLeast(1)
            yesterday -> progress.currentStreak + 1
            else -> 1
        }
        userProgressDao.updateStreak(newStreak, today)
    }
}
