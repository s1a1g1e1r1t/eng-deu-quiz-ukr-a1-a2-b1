package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InitialDialogues
import com.example.data.InitialSentences
import com.example.data.InitialWords
import com.example.data.model.MiniDialogue
import com.example.data.model.Sentence
import com.example.data.model.UserProgress
import com.example.data.model.Word
import com.example.data.repository.DialogueProgressStore
import com.example.data.repository.WordRepository
import com.example.util.TtsHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(
    private val repository: WordRepository,
    private val ttsHelper: TtsHelper,
    private val dialogueProgressStore: DialogueProgressStore? = null
) : ViewModel() {

    private val screenStack = mutableListOf<Screen>(Screen.Home)
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(LearningLanguage.EN)
    val selectedLanguage: StateFlow<LearningLanguage> = _selectedLanguage.asStateFlow()

    private val _selectedLevel = MutableStateFlow(CefrLevel.A1)
    val selectedLevel: StateFlow<CefrLevel> = _selectedLevel.asStateFlow()

    val allWords: StateFlow<List<Word>> = repository.allWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedWords: StateFlow<List<Word>> = repository.bookmarkedWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakeWords: StateFlow<List<Word>> = repository.mistakeWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProgress: StateFlow<UserProgress?> = repository.userProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allSentences: StateFlow<List<Sentence>> = repository.allSentences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quizState = MutableStateFlow<QuizSessionState?>(null)
    val quizState: StateFlow<QuizSessionState?> = _quizState.asStateFlow()

    private val _flashcardState = MutableStateFlow<FlashcardSessionState?>(null)
    val flashcardState: StateFlow<FlashcardSessionState?> = _flashcardState.asStateFlow()

    private val _wordBuilderState = MutableStateFlow<WordBuilderState?>(null)
    val wordBuilderState: StateFlow<WordBuilderState?> = _wordBuilderState.asStateFlow()

    private val _speedMatchState = MutableStateFlow<SpeedMatchState?>(null)
    val speedMatchState: StateFlow<SpeedMatchState?> = _speedMatchState.asStateFlow()

    private val _sentenceBuilderState = MutableStateFlow<SentenceBuilderSessionState?>(null)
    val sentenceBuilderState: StateFlow<SentenceBuilderSessionState?> = _sentenceBuilderState.asStateFlow()

    private val _completedDialogueIds = MutableStateFlow<Set<String>>(
        dialogueProgressStore?.getCompletedIds() ?: emptySet()
    )
    val completedDialogueIds: StateFlow<Set<String>> = _completedDialogueIds.asStateFlow()

    private val _dialogueSessionState = MutableStateFlow<DialogueSessionState?>(null)
    val dialogueSessionState: StateFlow<DialogueSessionState?> = _dialogueSessionState.asStateFlow()

    private var timerJob: Job? = null
    private var quizAutoAdvanceJob: Job? = null
    private var sentenceAutoAdvanceJob: Job? = null
    private var wordBuilderAutoAdvanceJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectLanguage(language: LearningLanguage) {
        _selectedLanguage.value = language
    }

    fun selectLevel(level: CefrLevel) {
        _selectedLevel.value = level
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch {
            repository.setDailyGoal(goal)
        }
    }

    fun navigateTo(screen: Screen) {
        if (screen is Screen.SentenceBuilder) {
            startSentenceBuilder(0, _selectedLevel.value, _selectedLanguage.value)
            return
        }
        if (screenStack.lastOrNull() != screen) {
            screenStack.add(screen)
        }
        _currentScreen.value = screen
    }

    fun navigateBack(): Boolean {
        quizAutoAdvanceJob?.cancel()
        sentenceAutoAdvanceJob?.cancel()
        wordBuilderAutoAdvanceJob?.cancel()
        ttsHelper.stop()
        if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.size - 1)
            val previous = screenStack.last()
            _currentScreen.value = previous
            if (previous == Screen.Home) {
                timerJob?.cancel()
            }
            return true
        }
        return false
    }

    fun speak(
        text: String,
        language: LearningLanguage = _selectedLanguage.value,
        slow: Boolean = false
    ) {
        ttsHelper.speak(text, language.code, slow)
    }

    fun toggleBookmark(wordId: Int, isBookmarked: Boolean) {
        val nextValue = !isBookmarked
        viewModelScope.launch {
            repository.toggleBookmark(wordId, nextValue)
        }
        _flashcardState.value?.let { fc ->
            _flashcardState.value = fc.copy(
                words = fc.words.map { if (it.id == wordId) it.copy(isBookmarked = nextValue) else it }
            )
        }
        _quizState.value?.let { q ->
            _quizState.value = q.copy(
                questions = q.questions.map {
                    if (it.targetWord.id == wordId) it.copy(targetWord = it.targetWord.copy(isBookmarked = nextValue))
                    else it
                }
            )
        }
    }

    fun resetProgress() {
        dialogueProgressStore?.clearAll()
        _completedDialogueIds.value = emptySet()
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    /** Builds a prioritized daily vocabulary list: due SRS reviews -> mistakes -> new words -> rest. */
    private fun buildDailyWordPool(lang: LearningLanguage, level: CefrLevel, count: Int): List<Word> {
        val allWordList = allWords.value.ifEmpty { InitialWords.getInitialWords() }
        val langPool = allWordList.filter { it.language.equals(lang.code, ignoreCase = true) }.ifEmpty { allWordList }
        val levelPool = langPool.filter { it.level.equals(level.code, ignoreCase = true) }.ifEmpty { langPool }

        val now = System.currentTimeMillis()
        val dueReviews = levelPool.filter { it.nextReviewTimestamp in 1..now }.shuffled()
        val mistakes = levelPool.filter { it.wrongAttempts > 0 && it !in dueReviews }.shuffled()
        val unseen = levelPool.filter { it.masteryLevel == 0 && it.lastReviewedTimestamp == 0L && it !in dueReviews && it !in mistakes }.shuffled()
        val rest = levelPool.filter { it !in dueReviews && it !in mistakes && it !in unseen }.shuffled()

        return (dueReviews + mistakes + unseen + rest).take(count.coerceAtLeast(10))
    }

    fun startDailyPractice(mode: QuizMode) {
        val lang = _selectedLanguage.value
        val level = _selectedLevel.value
        val goalCount = (userProgress.value?.dailyWordsGoal ?: 15).coerceIn(10, 30)
        val dailyPool = buildDailyWordPool(lang, level, goalCount)
        val allWordList = allWords.value.ifEmpty { InitialWords.getInitialWords() }
        val levelPool = allWordList.filter {
            it.language.equals(lang.code, ignoreCase = true) && it.level.equals(level.code, ignoreCase = true)
        }.ifEmpty { allWordList }

        when (mode) {
            QuizMode.FLASHCARDS -> {
                _flashcardState.value = FlashcardSessionState(
                    language = lang,
                    level = level,
                    words = dailyPool,
                    currentIndex = 0,
                    isFlipped = false,
                    knownCount = 0,
                    reviewCount = 0,
                    isFinished = false,
                    isDailyPractice = true,
                    slowAudio = false
                )
                navigateTo(Screen.Quiz(QuizMode.FLASHCARDS, "Практика дня"))
                dailyPool.firstOrNull()?.let { speak(it.english, lang) }
            }
            QuizMode.MULTIPLE_CHOICE, QuizMode.LISTENING -> {
                val questions = generateQuestions(dailyPool, levelPool, mode, maxQuestions = goalCount)
                _quizState.value = QuizSessionState(
                    mode = mode,
                    language = lang,
                    level = level,
                    questions = questions,
                    currentIndex = 0,
                    correctCount = 0,
                    isFinished = false,
                    isDailyPractice = true
                )
                navigateTo(Screen.Quiz(mode, "Практика дня"))
                if (mode == QuizMode.LISTENING && questions.isNotEmpty()) {
                    speak(questions.first().targetWord.english, lang)
                }
            }
            else -> startQuizSession(mode = mode, level = level, language = lang)
        }
    }

    fun startQuizSession(
        mode: QuizMode,
        category: String? = null,
        onlyMistakes: Boolean = false,
        onlyBookmarks: Boolean = false,
        level: CefrLevel? = null,
        language: LearningLanguage? = null
    ) {
        val targetLang = language ?: _selectedLanguage.value
        val targetLevel = level ?: _selectedLevel.value
        val allWordList = if (allWords.value.isNotEmpty()) allWords.value else InitialWords.getInitialWords()
        val langPool = allWordList.filter { it.language.equals(targetLang.code, ignoreCase = true) }.ifEmpty { allWordList }
        val levelPool = langPool.filter { it.level.equals(targetLevel.code, ignoreCase = true) }.ifEmpty { langPool }

        val wordPool = when {
            onlyMistakes -> mistakeWords.value
                .filter { it.language.equals(targetLang.code, ignoreCase = true) && it.level.equals(targetLevel.code, ignoreCase = true) }
                .ifEmpty { mistakeWords.value.filter { it.language.equals(targetLang.code, ignoreCase = true) } }
                .ifEmpty { levelPool }
            onlyBookmarks -> bookmarkedWords.value
                .filter { it.language.equals(targetLang.code, ignoreCase = true) && it.level.equals(targetLevel.code, ignoreCase = true) }
                .ifEmpty { bookmarkedWords.value.filter { it.language.equals(targetLang.code, ignoreCase = true) } }
                .ifEmpty { levelPool }
            category != null -> levelPool.filter { it.category == category }.ifEmpty { levelPool }
            else -> levelPool
        }.shuffled()

        when (mode) {
            QuizMode.MULTIPLE_CHOICE, QuizMode.LISTENING -> {
                val questions = generateQuestions(wordPool, levelPool, mode)
                _quizState.value = QuizSessionState(
                    mode = mode,
                    language = targetLang,
                    level = targetLevel,
                    questions = questions,
                    currentIndex = 0,
                    correctCount = 0,
                    isFinished = false
                )
                navigateTo(Screen.Quiz(mode, category))
                if (mode == QuizMode.LISTENING && questions.isNotEmpty()) {
                    speak(questions.first().targetWord.english, targetLang)
                }
            }
            QuizMode.FLASHCARDS -> {
                val now = System.currentTimeMillis()
                val sortedForSrs = wordPool.sortedBy {
                    when {
                        it.nextReviewTimestamp in 1..now -> 0
                        it.wrongAttempts > 0 -> 1
                        it.masteryLevel == 0 -> 2
                        else -> 3
                    }
                }
                _flashcardState.value = FlashcardSessionState(
                    language = targetLang,
                    level = targetLevel,
                    words = sortedForSrs.take(30),
                    currentIndex = 0,
                    isFlipped = false,
                    knownCount = 0,
                    reviewCount = 0,
                    isFinished = false
                )
                navigateTo(Screen.Quiz(mode, category))
                sortedForSrs.firstOrNull()?.let { speak(it.english, targetLang) }
            }
            QuizMode.WORD_BUILDER -> {
                val targetList = wordPool.take(20)
                val firstWord = targetList.first()
                _wordBuilderState.value = createWordBuilderState(
                    language = targetLang,
                    level = targetLevel,
                    target = firstWord,
                    remaining = targetList.drop(1),
                    currentIndex = 0,
                    total = targetList.size,
                    currentScore = 0
                )
                navigateTo(Screen.Quiz(mode, category))
                speak(firstWord.english, targetLang)
            }
            QuizMode.SPEED_MATCH -> {
                _speedMatchState.value = createSpeedMatchInitial(wordPool, targetLang, targetLevel)
                navigateTo(Screen.Quiz(mode, category))
                startSpeedTimer()
            }
        }
    }

    private fun generateQuestions(
        pool: List<Word>,
        distractorPool: List<Word>,
        mode: QuizMode,
        maxQuestions: Int = 100
    ): List<QuizQuestion> {
        val allAvailable = if (distractorPool.size >= 5) distractorPool else allWords.value
        val questionsCount = minOf(maxQuestions, pool.size)
        val selectedWords = pool.take(questionsCount)

        return selectedWords.map { target ->
            val promptType = when (mode) {
                QuizMode.LISTENING -> PromptType.AUDIO
                else -> if (Random.nextBoolean()) PromptType.EN_TO_UA else PromptType.UA_TO_EN
            }
            val correctAnswer = when (promptType) {
                PromptType.EN_TO_UA, PromptType.AUDIO -> target.ukrainian
                PromptType.UA_TO_EN -> target.english
            }
            val distractors = allAvailable
                .filter { it.id != target.id }
                .shuffled()
                .take(4)
                .map { distractor ->
                    when (promptType) {
                        PromptType.EN_TO_UA, PromptType.AUDIO -> distractor.ukrainian
                        PromptType.UA_TO_EN -> distractor.english
                    }
                }
            val options = (distractors + correctAnswer).shuffled()
            QuizQuestion(
                targetWord = target,
                options = options,
                correctAnswer = correctAnswer,
                promptType = promptType
            )
        }
    }

    fun submitQuizAnswer(answer: String) {
        val current = _quizState.value ?: return
        if (current.isAnswered || current.isFinished) return
        val question = current.questions.getOrNull(current.currentIndex) ?: return

        val isCorrect = answer.trim().equals(question.correctAnswer.trim(), ignoreCase = true)
        viewModelScope.launch {
            repository.recordAttempt(question.targetWord.id, isCorrect)
        }
        speak(question.targetWord.english, current.language)

        _quizState.value = current.copy(
            selectedAnswer = answer,
            isAnswered = true,
            isCorrect = isCorrect,
            correctCount = if (isCorrect) current.correctCount + 1 else current.correctCount,
            sessionXpEarned = current.sessionXpEarned + (if (isCorrect) 10 else 2)
        )

        quizAutoAdvanceJob?.cancel()
        quizAutoAdvanceJob = viewModelScope.launch {
            delay(2800L)
            nextQuizQuestion()
        }
    }

    fun nextQuizQuestion() {
        quizAutoAdvanceJob?.cancel()
        val current = _quizState.value ?: return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            _quizState.value = current.copy(isFinished = true)
            viewModelScope.launch { repository.incrementQuizzesCompleted() }
        } else {
            _quizState.value = current.copy(
                currentIndex = nextIndex,
                selectedAnswer = null,
                isAnswered = false,
                isCorrect = false
            )
            val nextQ = current.questions.getOrNull(nextIndex)
            if (current.mode == QuizMode.LISTENING && nextQ != null) {
                speak(nextQ.targetWord.english, current.language)
            }
        }
    }

    // --- Flashcards Logic ---
    fun flipFlashcard() {
        val current = _flashcardState.value ?: return
        _flashcardState.value = current.copy(isFlipped = !current.isFlipped)
    }

    fun toggleFlashcardSlowAudio() {
        val current = _flashcardState.value ?: return
        val nextSlow = !current.slowAudio
        _flashcardState.value = current.copy(slowAudio = nextSlow)
        current.words.getOrNull(current.currentIndex)?.let {
            speak(it.english, current.language, slow = nextSlow)
        }
    }

    fun answerFlashcard(known: Boolean) {
        val current = _flashcardState.value ?: return
        val word = current.words.getOrNull(current.currentIndex)
        if (word != null) {
            viewModelScope.launch {
                repository.recordAttempt(word.id, known)
            }
        }
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.words.size) {
            _flashcardState.value = current.copy(
                isFinished = true,
                knownCount = if (known) current.knownCount + 1 else current.knownCount,
                reviewCount = if (!known) current.reviewCount + 1 else current.reviewCount
            )
            viewModelScope.launch { repository.incrementQuizzesCompleted() }
        } else {
            _flashcardState.value = current.copy(
                currentIndex = nextIndex,
                isFlipped = false,
                knownCount = if (known) current.knownCount + 1 else current.knownCount,
                reviewCount = if (!known) current.reviewCount + 1 else current.reviewCount
            )
            current.words.getOrNull(nextIndex)?.let {
                speak(it.english, current.language, slow = current.slowAudio)
            }
        }
    }

    // --- Word Builder Logic (handles German ß and multi-word phrases cleanly) ---
    private fun normalizeBuilderChars(raw: String): String {
        val sb = StringBuilder()
        for (ch in raw.trim()) {
            when {
                ch.isWhitespace() -> Unit // Skip spaces so user builds clean letters
                ch == 'ß' -> sb.append('ß') // Preserve sharp S instead of Kotlin's uppercasing to SS
                else -> sb.append(ch.uppercaseChar())
            }
        }
        return sb.toString()
    }

    private fun createWordBuilderState(
        language: LearningLanguage,
        level: CefrLevel,
        target: Word,
        remaining: List<Word>,
        currentIndex: Int,
        total: Int,
        currentScore: Int
    ): WordBuilderState {
        val normalized = normalizeBuilderChars(target.english)
        val letters = normalized.mapIndexed { index, c ->
            LetterChip(id = index, char = c, isUsed = false)
        }.shuffled()
        return WordBuilderState(
            language = language,
            level = level,
            targetWord = target,
            remainingWords = remaining,
            availableLetters = letters,
            enteredLetters = emptyList(),
            isChecked = false,
            isCorrect = false,
            score = currentScore,
            totalWordsCount = total,
            currentWordIndex = currentIndex,
            isFinished = false
        )
    }

    fun onLetterChipClicked(chip: LetterChip) {
        val current = _wordBuilderState.value ?: return
        if (current.isChecked || chip.isUsed) return
        val updatedAvailable = current.availableLetters.map {
            if (it.id == chip.id) it.copy(isUsed = true) else it
        }
        val updatedEntered = current.enteredLetters + chip
        _wordBuilderState.value = current.copy(
            availableLetters = updatedAvailable,
            enteredLetters = updatedEntered
        )
    }

    fun removeEnteredLetter(chip: LetterChip) {
        val current = _wordBuilderState.value ?: return
        if (current.isChecked) return
        val updatedEntered = current.enteredLetters.filterNot { it.id == chip.id }
        val updatedAvailable = current.availableLetters.map {
            if (it.id == chip.id) it.copy(isUsed = false) else it
        }
        _wordBuilderState.value = current.copy(
            availableLetters = updatedAvailable,
            enteredLetters = updatedEntered
        )
    }

    fun checkWordBuilder() {
        val current = _wordBuilderState.value ?: return
        val target = current.targetWord ?: return
        val assembled = current.enteredLetters.map { it.char }.joinToString("")
        val expected = normalizeBuilderChars(target.english)
        val isCorrect = assembled == expected
        viewModelScope.launch {
            repository.recordAttempt(target.id, isCorrect)
        }
        speak(target.english, current.language)
        _wordBuilderState.value = current.copy(
            isChecked = true,
            isCorrect = isCorrect,
            score = if (isCorrect) current.score + 10 else current.score
        )
        wordBuilderAutoAdvanceJob?.cancel()
        wordBuilderAutoAdvanceJob = viewModelScope.launch {
            delay(2800L)
            nextWordBuilder()
        }
    }

    fun nextWordBuilder() {
        wordBuilderAutoAdvanceJob?.cancel()
        val current = _wordBuilderState.value ?: return
        if (current.remainingWords.isEmpty()) {
            _wordBuilderState.value = current.copy(isFinished = true)
            viewModelScope.launch { repository.incrementQuizzesCompleted() }
        } else {
            val nextWord = current.remainingWords.first()
            _wordBuilderState.value = createWordBuilderState(
                language = current.language,
                level = current.level,
                target = nextWord,
                remaining = current.remainingWords.drop(1),
                currentIndex = current.currentWordIndex + 1,
                total = current.totalWordsCount,
                currentScore = current.score
            )
            speak(nextWord.english, current.language)
        }
    }

    // --- Speed Match (True/False Sprint) ---
    private fun createSpeedMatchInitial(
        pool: List<Word>,
        language: LearningLanguage,
        level: CefrLevel
    ): SpeedMatchState {
        val target = pool.random()
        val isTrueMatch = Random.nextBoolean()
        val displayedTranslation = if (isTrueMatch) {
            target.ukrainian
        } else {
            pool.filter { it.id != target.id }.randomOrNull()?.ukrainian ?: target.ukrainian
        }
        return SpeedMatchState(
            language = language,
            level = level,
            targetWord = target,
            displayedTranslation = displayedTranslation,
            isMatchTrue = (displayedTranslation == target.ukrainian),
            remainingSeconds = 30,
            score = 0,
            correctCount = 0,
            wrongCount = 0,
            combo = 0,
            isFinished = false,
            isRunning = true
        )
    }

    private fun startSpeedTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _speedMatchState.value ?: break
                if (!current.isRunning || current.isFinished) break
                val newTime = current.remainingSeconds - 1
                if (newTime <= 0) {
                    _speedMatchState.value = current.copy(
                        remainingSeconds = 0,
                        isRunning = false,
                        isFinished = true
                    )
                    repository.incrementQuizzesCompleted()
                    break
                } else {
                    _speedMatchState.value = current.copy(remainingSeconds = newTime)
                }
            }
        }
    }

    fun answerSpeedMatch(userSaysTrue: Boolean) {
        val current = _speedMatchState.value ?: return
        if (current.isFinished || !current.isRunning) return
        val isCorrect = (userSaysTrue == current.isMatchTrue)
        val target = current.targetWord
        if (target != null) {
            viewModelScope.launch {
                repository.recordAttempt(target.id, isCorrect)
            }
        }
        val allPool = allWords.value.ifEmpty { InitialWords.getInitialWords() }
        val langCode = current.language.code
        val levelCode = current.level.code
        val langPool = allPool.filter { it.language.equals(langCode, ignoreCase = true) }.ifEmpty { allPool }
        val pool = langPool.filter { it.level.equals(levelCode, ignoreCase = true) }.ifEmpty { langPool }

        val nextTarget = pool.random()
        val nextIsTrue = Random.nextBoolean()
        val nextTranslation = if (nextIsTrue) {
            nextTarget.ukrainian
        } else {
            pool.filter { it.id != nextTarget.id }.randomOrNull()?.ukrainian ?: nextTarget.ukrainian
        }

        val newCombo = if (isCorrect) current.combo + 1 else 0
        val points = if (isCorrect) 10 + (newCombo * 2) else 0

        _speedMatchState.value = current.copy(
            targetWord = nextTarget,
            displayedTranslation = nextTranslation,
            isMatchTrue = (nextTranslation == nextTarget.ukrainian),
            score = current.score + points,
            correctCount = if (isCorrect) current.correctCount + 1 else current.correctCount,
            wrongCount = if (!isCorrect) current.wrongCount + 1 else current.wrongCount,
            combo = newCombo
        )
    }

    // --- Sentence Builder ---
    fun startSentenceBuilder(
        startIndex: Int = 0,
        level: CefrLevel? = null,
        language: LearningLanguage? = null
    ) {
        val targetLang = language ?: _selectedLanguage.value
        val targetLevel = level ?: _selectedLevel.value
        val allSentenceList = if (allSentences.value.isNotEmpty()) allSentences.value else InitialSentences.getInitialSentences()
        val langSentences = allSentenceList.filter { it.language.equals(targetLang.code, ignoreCase = true) }
            .ifEmpty { allSentenceList }
        val sentences = langSentences.filter { it.level.equals(targetLevel.code, ignoreCase = true) }
            .ifEmpty { langSentences }

        val safeIndex = startIndex.coerceIn(0, (sentences.size - 1).coerceAtLeast(0))
        val target = sentences.getOrNull(safeIndex) ?: sentences.first()
        val chips = parseSentenceChips(target.english)
        val completed = sentences.count { it.isCompleted }

        _sentenceBuilderState.value = SentenceBuilderSessionState(
            language = targetLang,
            level = targetLevel,
            sentences = sentences,
            currentIndex = safeIndex,
            targetSentence = target,
            availableChips = chips,
            enteredChips = emptyList(),
            isChecked = false,
            isCorrect = false,
            score = 0,
            completedCount = completed,
            isFinished = false
        )
        if (_currentScreen.value != Screen.SentenceBuilder) {
            screenStack.add(Screen.SentenceBuilder)
            _currentScreen.value = Screen.SentenceBuilder
        }
    }

    private fun parseSentenceChips(english: String): List<SentenceChip> {
        val words = english.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return words.mapIndexed { index, word ->
            SentenceChip(id = index, word = word, isUsed = false)
        }.shuffled()
    }

    fun onSentenceChipClicked(chip: SentenceChip) {
        val current = _sentenceBuilderState.value ?: return
        if (current.isChecked || chip.isUsed) return
        val updatedAvailable = current.availableChips.map {
            if (it.id == chip.id) it.copy(isUsed = true) else it
        }
        val updatedEntered = current.enteredChips + chip
        _sentenceBuilderState.value = current.copy(
            availableChips = updatedAvailable,
            enteredChips = updatedEntered
        )
        if (updatedEntered.size == current.availableChips.size) {
            executeSentenceCheck(updatedEntered)
        }
    }

    fun removeSentenceChip(chip: SentenceChip) {
        sentenceAutoAdvanceJob?.cancel()
        val current = _sentenceBuilderState.value ?: return
        if (current.isChecked) return
        val updatedEntered = current.enteredChips.filterNot { it.id == chip.id }
        val updatedAvailable = current.availableChips.map {
            if (it.id == chip.id) it.copy(isUsed = false) else it
        }
        _sentenceBuilderState.value = current.copy(
            availableChips = updatedAvailable,
            enteredChips = updatedEntered
        )
    }

    fun clearEnteredSentence() {
        sentenceAutoAdvanceJob?.cancel()
        val current = _sentenceBuilderState.value ?: return
        if (current.isChecked) return
        val updatedAvailable = current.availableChips.map { it.copy(isUsed = false) }
        _sentenceBuilderState.value = current.copy(
            availableChips = updatedAvailable,
            enteredChips = emptyList()
        )
    }

    fun checkSentence() {
        val current = _sentenceBuilderState.value ?: return
        if (current.enteredChips.isEmpty() || current.isChecked) return
        executeSentenceCheck(current.enteredChips)
    }

    private fun executeSentenceCheck(entered: List<SentenceChip>) {
        sentenceAutoAdvanceJob?.cancel()
        val current = _sentenceBuilderState.value ?: return
        val target = current.targetSentence ?: return

        fun normalize(str: String): String =
            str.replace(Regex("[.,!?;:]"), "").trim().lowercase()

        val assembledText = entered.joinToString(" ") { it.word }
        val isCorrect = normalize(assembledText) == normalize(target.english)

        if (isCorrect) {
            viewModelScope.launch {
                repository.markSentenceCompleted(target.id)
            }
        }
        speak(target.english, current.language)

        val updatedSentences = if (isCorrect) {
            current.sentences.map { if (it.id == target.id) it.copy(isCompleted = true) else it }
        } else {
            current.sentences
        }

        _sentenceBuilderState.value = current.copy(
            sentences = updatedSentences,
            enteredChips = entered,
            isChecked = true,
            isCorrect = isCorrect,
            score = if (isCorrect) current.score + 15 else current.score,
            completedCount = updatedSentences.count { it.isCompleted }
        )

        sentenceAutoAdvanceJob = viewModelScope.launch {
            delay(2800L)
            nextSentence()
        }
    }

    fun nextSentence() {
        sentenceAutoAdvanceJob?.cancel()
        val current = _sentenceBuilderState.value ?: return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.sentences.size) {
            _sentenceBuilderState.value = current.copy(isFinished = true)
            viewModelScope.launch { repository.incrementQuizzesCompleted() }
        } else {
            val nextTarget = current.sentences[nextIndex]
            val chips = parseSentenceChips(nextTarget.english)
            _sentenceBuilderState.value = current.copy(
                currentIndex = nextIndex,
                targetSentence = nextTarget,
                availableChips = chips,
                enteredChips = emptyList(),
                isChecked = false,
                isCorrect = false
            )
        }
    }

    fun jumpToSentence(index: Int) {
        sentenceAutoAdvanceJob?.cancel()
        val current = _sentenceBuilderState.value ?: return
        val sentences = current.sentences
        val safeIndex = index.coerceIn(0, sentences.size - 1)
        val target = sentences[safeIndex]
        val chips = parseSentenceChips(target.english)
        _sentenceBuilderState.value = current.copy(
            currentIndex = safeIndex,
            targetSentence = target,
            availableChips = chips,
            enteredChips = emptyList(),
            isChecked = false,
            isCorrect = false,
            isFinished = false
        )
    }

    // --- Mini-Dialogues & Situations ---
    fun openDialogue(dialogue: MiniDialogue) {
        val alreadyCompleted = dialogue.id in _completedDialogueIds.value
        _dialogueSessionState.value = DialogueSessionState(
            dialogue = dialogue,
            visibleLinesCount = if (alreadyCompleted) dialogue.lines.size else 1,
            showTranslations = true,
            slowAudio = false,
            selectedChoiceIndex = null,
            isChallengeCorrect = false,
            xpJustAwarded = false
        )
        navigateTo(Screen.DialogueDetail(dialogue.id))
        dialogue.lines.firstOrNull()?.let { firstLine ->
            ttsHelper.speak(firstLine.text, dialogue.language, slow = false)
        }
    }

    fun revealNextDialogueLine() {
        val current = _dialogueSessionState.value ?: return
        if (current.visibleLinesCount >= current.dialogue.lines.size) return
        val nextCount = current.visibleLinesCount + 1
        _dialogueSessionState.value = current.copy(visibleLinesCount = nextCount)
        current.dialogue.lines.getOrNull(nextCount - 1)?.let { line ->
            ttsHelper.speak(line.text, current.dialogue.language, slow = current.slowAudio)
        }
    }

    fun showAllDialogueLines() {
        val current = _dialogueSessionState.value ?: return
        _dialogueSessionState.value = current.copy(visibleLinesCount = current.dialogue.lines.size)
    }

    fun toggleDialogueTranslations() {
        val current = _dialogueSessionState.value ?: return
        _dialogueSessionState.value = current.copy(showTranslations = !current.showTranslations)
    }

    fun toggleDialogueSlowAudio() {
        val current = _dialogueSessionState.value ?: return
        _dialogueSessionState.value = current.copy(slowAudio = !current.slowAudio)
    }

    fun speakDialogueLine(text: String, languageCode: String) {
        val slow = _dialogueSessionState.value?.slowAudio ?: false
        ttsHelper.speak(text, languageCode, slow = slow)
    }

    fun speakFullDialogue(dialogue: MiniDialogue) {
        val slow = _dialogueSessionState.value?.slowAudio ?: false
        ttsHelper.speakSequence(dialogue.lines.map { it.text }, dialogue.language, slow = slow)
    }

    fun selectDialogueChoice(choiceIndex: Int) {
        val current = _dialogueSessionState.value ?: return
        val choice = current.dialogue.challenge.choices.getOrNull(choiceIndex) ?: return
        val isBest = choice.isBest
        var awardedNow = current.xpJustAwarded

        if (isBest && current.dialogue.id !in _completedDialogueIds.value) {
            val updated = dialogueProgressStore?.markCompleted(current.dialogue.id)
                ?: (_completedDialogueIds.value + current.dialogue.id)
            _completedDialogueIds.value = updated
            awardedNow = true
            viewModelScope.launch {
                repository.awardDialogueXp(current.dialogue.xpReward)
            }
        }

        _dialogueSessionState.value = current.copy(
            selectedChoiceIndex = choiceIndex,
            isChallengeCorrect = isBest,
            xpJustAwarded = awardedNow
        )

        if (isBest) {
            ttsHelper.speak(choice.text, current.dialogue.language, slow = current.slowAudio)
        }
    }

    fun openNextDialogue(currentDialogue: MiniDialogue) {
        val pool = InitialDialogues.getDialogues(currentDialogue.language, currentDialogue.level)
        if (pool.isEmpty()) return
        val currentIndex = pool.indexOfFirst { it.id == currentDialogue.id }
        val nextDialogue = pool[(currentIndex + 1) % pool.size]
        val alreadyCompleted = nextDialogue.id in _completedDialogueIds.value
        _dialogueSessionState.value = DialogueSessionState(
            dialogue = nextDialogue,
            visibleLinesCount = if (alreadyCompleted) nextDialogue.lines.size else 1,
            showTranslations = _dialogueSessionState.value?.showTranslations ?: true,
            slowAudio = _dialogueSessionState.value?.slowAudio ?: false
        )
        screenStack[screenStack.lastIndex] = Screen.DialogueDetail(nextDialogue.id)
        _currentScreen.value = Screen.DialogueDetail(nextDialogue.id)
        nextDialogue.lines.firstOrNull()?.let { firstLine ->
            ttsHelper.speak(firstLine.text, nextDialogue.language, slow = _dialogueSessionState.value?.slowAudio ?: false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        ttsHelper.shutdown()
    }
}
