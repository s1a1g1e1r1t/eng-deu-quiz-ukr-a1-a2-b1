package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InitialExams
import com.example.data.model.ExamLanguageProgress
import com.example.data.model.ExamSection
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.repository.ExamProgressStore
import com.example.data.repository.WordRepository
import com.example.util.TtsHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExamViewModel(
    private val repository: WordRepository,
    private val ttsHelper: TtsHelper,
    private val progressStore: ExamProgressStore? = null
) : ViewModel() {

    private val _enProgress = MutableStateFlow(
        progressStore?.loadProgress("EN") ?: ExamLanguageProgress()
    )
    val enProgress: StateFlow<ExamLanguageProgress> = _enProgress.asStateFlow()

    private val _deProgress = MutableStateFlow(
        progressStore?.loadProgress("DE") ?: ExamLanguageProgress()
    )
    val deProgress: StateFlow<ExamLanguageProgress> = _deProgress.asStateFlow()

    private val _sessionState = MutableStateFlow<ExamSessionState?>(null)
    val sessionState: StateFlow<ExamSessionState?> = _sessionState.asStateFlow()

    private var timerJob: Job? = null

    fun progressFor(language: LearningLanguage): ExamLanguageProgress {
        return if (language == LearningLanguage.DE) _deProgress.value else _enProgress.value
    }

    fun startSection(language: LearningLanguage, section: ExamSection) {
        stopTimerAndAudio()
        val questions = InitialExams.getQuestions(language.code, section)
        if (questions.isEmpty()) return
        _sessionState.value = ExamSessionState(
            language = language,
            section = section,
            isMockExam = false,
            questions = questions,
            currentIndex = 0,
            selectedOptions = emptyMap(),
            isCurrentAnswered = false,
            showTranscript = false,
            slowAudio = false,
            remainingSeconds = 0,
            isFinished = false,
            xpEarned = 0
        )
        if (section == ExamSection.LISTENING) {
            questions.firstOrNull()?.let { ttsHelper.speak(it.passage, language.code, slow = false) }
        }
    }

    fun startMockExam(language: LearningLanguage) {
        stopTimerAndAudio()
        val questions = InitialExams.getMockExamQuestions(language.code)
        if (questions.isEmpty()) return
        _sessionState.value = ExamSessionState(
            language = language,
            section = null,
            isMockExam = true,
            questions = questions,
            currentIndex = 0,
            selectedOptions = emptyMap(),
            isCurrentAnswered = false,
            showTranscript = false,
            slowAudio = false,
            remainingSeconds = MOCK_EXAM_SECONDS,
            isFinished = false,
            xpEarned = 0
        )
        startMockTimer()
        val first = questions.firstOrNull()
        if (first?.section == ExamSection.LISTENING) {
            ttsHelper.speak(first.passage, language.code, slow = false)
        }
    }

    private fun startMockTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _sessionState.value ?: break
                if (!current.isMockExam || current.isFinished) break
                val nextSeconds = current.remainingSeconds - 1
                if (nextSeconds <= 0) {
                    finishSession(current.copy(remainingSeconds = 0))
                    break
                } else {
                    _sessionState.value = current.copy(remainingSeconds = nextSeconds)
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val current = _sessionState.value ?: return
        if (current.isFinished) return
        val question = current.questions.getOrNull(current.currentIndex) ?: return

        // In practice mode, lock after first answer so user reads the explanation.
        if (!current.isMockExam && current.isCurrentAnswered) return

        val updatedMap = current.selectedOptions + (question.id to optionIndex)
        val isCorrect = optionIndex == question.correctIndex

        if (!current.isMockExam && isCorrect) {
            updateProgress(current.language) { store ->
                store?.recordQuestionCorrect(current.language.code, question.id)
                    ?: progressFor(current.language).let { p ->
                        p.copy(completedQuestionIds = p.completedQuestionIds + question.id)
                    }
            }
        }

        _sessionState.value = current.copy(
            selectedOptions = updatedMap,
            isCurrentAnswered = true
        )
    }

    fun nextQuestion() {
        val current = _sessionState.value ?: return
        if (current.isFinished) return
        ttsHelper.stop()
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            finishSession(current)
        } else {
            val nextQuestion = current.questions[nextIndex]
            val alreadyAnswered = current.selectedOptions.containsKey(nextQuestion.id)
            _sessionState.value = current.copy(
                currentIndex = nextIndex,
                isCurrentAnswered = alreadyAnswered,
                showTranscript = false
            )
            if (nextQuestion.section == ExamSection.LISTENING) {
                ttsHelper.speak(nextQuestion.passage, current.language.code, slow = current.slowAudio)
            }
        }
    }

    fun finishSessionNow() {
        val current = _sessionState.value ?: return
        if (current.isFinished) return
        finishSession(current)
    }

    private fun finishSession(state: ExamSessionState) {
        stopTimerAndAudio()
        val total = state.questions.size.coerceAtLeast(1)
        val correctCount = state.questions.count { q ->
            state.selectedOptions[q.id] == q.correctIndex
        }
        val percent = ((correctCount * 100f) / total).toInt().coerceIn(0, 100)
        val passed = percent >= PASS_THRESHOLD_PERCENT

        val xp = if (state.isMockExam) {
            if (passed) 50 else 20
        } else {
            (correctCount * 6).coerceAtLeast(5)
        }

        // Persist correct answers & mock result
        state.questions.forEach { q ->
            if (state.selectedOptions[q.id] == q.correctIndex) {
                updateProgress(state.language) { store ->
                    store?.recordQuestionCorrect(state.language.code, q.id)
                        ?: progressFor(state.language).let { p ->
                            p.copy(completedQuestionIds = p.completedQuestionIds + q.id)
                        }
                }
            }
        }
        if (state.isMockExam) {
            updateProgress(state.language) { store ->
                store?.recordMockExamResult(state.language.code, percent, passed)
                    ?: progressFor(state.language).let { p ->
                        p.copy(
                            bestMockPercent = maxOf(p.bestMockPercent, percent),
                            mockAttempts = p.mockAttempts + 1,
                            mockPassed = if (passed) p.mockPassed + 1 else p.mockPassed
                        )
                    }
            }
        }

        viewModelScope.launch {
            repository.awardExamXp(xp)
        }

        _sessionState.value = state.copy(
            isFinished = true,
            xpEarned = xp
        )
    }

    fun markTaskCompleted(task: ExamWritingSpeakingTask) {
        val lang = if (task.language.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
        val alreadyDone = task.id in progressFor(lang).completedTaskIds
        if (!alreadyDone) {
            updateProgress(lang) { store ->
                store?.recordTaskCompleted(lang.code, task.id)
                    ?: progressFor(lang).let { p ->
                        p.copy(completedTaskIds = p.completedTaskIds + task.id)
                    }
            }
            viewModelScope.launch {
                repository.awardExamXp(20)
            }
        }
    }

    fun toggleTranscript() {
        val current = _sessionState.value ?: return
        _sessionState.value = current.copy(showTranscript = !current.showTranscript)
    }

    fun toggleSlowAudio() {
        val current = _sessionState.value ?: return
        _sessionState.value = current.copy(slowAudio = !current.slowAudio)
    }

    fun speak(text: String, languageCode: String, slow: Boolean = false) {
        ttsHelper.speak(text, languageCode, slow = slow)
    }

    fun stopTimerAndAudio() {
        timerJob?.cancel()
        timerJob = null
        ttsHelper.stop()
    }

    fun resetAllProgress() {
        progressStore?.clearAll()
        _enProgress.value = ExamLanguageProgress()
        _deProgress.value = ExamLanguageProgress()
    }

    private fun updateProgress(
        language: LearningLanguage,
        updater: (ExamProgressStore?) -> ExamLanguageProgress
    ) {
        val updated = updater(progressStore)
        if (language == LearningLanguage.DE) {
            _deProgress.value = updated
        } else {
            _enProgress.value = updated
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimerAndAudio()
    }

    companion object {
        const val MOCK_EXAM_SECONDS = 600 // 10 minutes
        const val PASS_THRESHOLD_PERCENT = 60
    }
}
