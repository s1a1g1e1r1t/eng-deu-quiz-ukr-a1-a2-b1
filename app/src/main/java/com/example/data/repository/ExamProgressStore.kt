package com.example.data.repository

import android.content.Context
import com.example.data.model.ExamLanguageProgress

class ExamProgressStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProgress(languageCode: String): ExamLanguageProgress {
        val code = languageCode.uppercase()
        return ExamLanguageProgress(
            bestMockPercent = prefs.getInt("${code}_best_mock", 0),
            mockAttempts = prefs.getInt("${code}_mock_attempts", 0),
            mockPassed = prefs.getInt("${code}_mock_passed", 0),
            completedQuestionIds = prefs.getStringSet("${code}_completed_q", emptySet())?.toSet() ?: emptySet(),
            completedTaskIds = prefs.getStringSet("${code}_completed_t", emptySet())?.toSet() ?: emptySet()
        )
    }

    fun recordQuestionCorrect(languageCode: String, questionId: String): ExamLanguageProgress {
        val code = languageCode.uppercase()
        val current = loadProgress(code)
        val updatedSet = current.completedQuestionIds + questionId
        prefs.edit().putStringSet("${code}_completed_q", updatedSet).apply()
        return current.copy(completedQuestionIds = updatedSet)
    }

    fun recordTaskCompleted(languageCode: String, taskId: String): ExamLanguageProgress {
        val code = languageCode.uppercase()
        val current = loadProgress(code)
        val updatedSet = current.completedTaskIds + taskId
        prefs.edit().putStringSet("${code}_completed_t", updatedSet).apply()
        return current.copy(completedTaskIds = updatedSet)
    }

    fun recordMockExamResult(languageCode: String, percent: Int, passed: Boolean): ExamLanguageProgress {
        val code = languageCode.uppercase()
        val current = loadProgress(code)
        val best = maxOf(current.bestMockPercent, percent)
        val attempts = current.mockAttempts + 1
        val passedCount = if (passed) current.mockPassed + 1 else current.mockPassed
        prefs.edit()
            .putInt("${code}_best_mock", best)
            .putInt("${code}_mock_attempts", attempts)
            .putInt("${code}_mock_passed", passedCount)
            .apply()
        return current.copy(
            bestMockPercent = best,
            mockAttempts = attempts,
            mockPassed = passedCount
        )
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "exam_b1_progress_prefs"
    }
}
