package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.InitialDialogues
import com.example.data.database.AppDatabase
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.model.MiniDialogue
import com.example.data.model.Word
import com.example.data.repository.DialogueProgressStore
import com.example.data.repository.ExamProgressStore
import com.example.data.repository.WordRepository
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AppTopBar
import com.example.ui.screens.ConversationTranslatorScreen
import com.example.ui.screens.DialogueDetailScreen
import com.example.ui.screens.DialoguesScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.ExamPrepScreen
import com.example.ui.screens.ExamSessionScreen
import com.example.ui.screens.ExamWritingSpeakingScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.GeminiChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ModeSelectionScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.SentenceBuilderScreen
import com.example.ui.screens.SpeedMatchScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WordBuilderScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryIndigo
import com.example.util.TtsHelper
import com.example.util.configureAppCheck
import com.example.viewmodel.CefrLevel
import com.example.viewmodel.ConversationTranslatorViewModel
import com.example.viewmodel.ExamViewModel
import com.example.viewmodel.GeminiChatViewModel
import com.example.viewmodel.LearningLanguage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizMode
import com.example.viewmodel.Screen
import com.example.viewmodel.TranslatorSourceLang

class MainActivity : ComponentActivity() {
    private lateinit var ttsHelper: TtsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val repository = WordRepository(
            database.wordDao(),
            database.userProgressDao(),
            database.sentenceDao()
        )
        val dialogueProgressStore = DialogueProgressStore(this)
        val examProgressStore = ExamProgressStore(this)
        ttsHelper = TtsHelper(this)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                        MainViewModel(repository, ttsHelper, dialogueProgressStore) as T
                    }
                    modelClass.isAssignableFrom(ExamViewModel::class.java) -> {
                        ExamViewModel(repository, ttsHelper, examProgressStore) as T
                    }
                    modelClass.isAssignableFrom(ConversationTranslatorViewModel::class.java) -> {
                        ConversationTranslatorViewModel(ttsHelper) as T
                    }
                    modelClass.isAssignableFrom(GeminiChatViewModel::class.java) -> {
                        GeminiChatViewModel(ttsHelper) as T
                    }
                    else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }

        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel(factory = factory)
                val examViewModel: ExamViewModel = viewModel(factory = factory)
                val translatorViewModel: ConversationTranslatorViewModel = viewModel(factory = factory)
                val geminiChatViewModel: GeminiChatViewModel = viewModel(factory = factory)
                VocabAppContent(
                    viewModel = viewModel,
                    examViewModel = examViewModel,
                    translatorViewModel = translatorViewModel,
                    geminiChatViewModel = geminiChatViewModel
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}

@Composable
fun VocabAppContent(
    viewModel: MainViewModel,
    examViewModel: ExamViewModel,
    translatorViewModel: ConversationTranslatorViewModel,
    geminiChatViewModel: GeminiChatViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val userProgress by viewModel.userProgress.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    val handleNavigateBack: () -> Unit = {
        if (currentScreen is Screen.ExamSession) {
            examViewModel.stopTimerAndAudio()
        }
        viewModel.navigateBack()
    }

    BackHandler(enabled = currentScreen !is Screen.Home) {
        handleNavigateBack()
    }

    val topBarTitle = when (val screen = currentScreen) {
        is Screen.Home -> "Eng-Deu ${selectedLanguage.flag} ${selectedLanguage.code} • ${selectedLevel.code}"
        is Screen.ModeSelection -> "Вікторини ${selectedLanguage.code} • ${selectedLevel.code}"
        is Screen.SentenceBuilder -> "100 речень (${selectedLanguage.code} ${selectedLevel.code})"
        is Screen.Dialogues -> "Діалоги ${selectedLanguage.flag} ${selectedLanguage.code} • ${selectedLevel.code}"
        is Screen.DialogueDetail -> InitialDialogues.findById(screen.dialogueId)?.titleUa ?: "Міні-діалог"
        is Screen.ExamPrep -> "Іспит B1 ${selectedLanguage.flag} ${selectedLanguage.code}"
        is Screen.ExamSession -> {
            if (screen.isMockExam) "Пробний іспит ${screen.languageCode} B1"
            else "${screen.section?.titleUa ?: "Іспит"} (${screen.languageCode} B1)"
        }
        is Screen.ExamWritingSpeaking -> "Письмо та мовлення (${screen.languageCode} B1)"
        is Screen.ConversationTranslator -> "Переклад розмов (EN/DE → UA)"
        is Screen.Dictionary -> "Словник EN / DE"
        is Screen.Stats -> "Мій прогрес"
        is Screen.GeminiChat -> "Gemini AI-репетитор"
        is Screen.Quiz -> screen.category?.let { "$it • ${selectedLanguage.code}" } ?: screen.mode.titleUa
    }

    val hideBottomNav = currentScreen is Screen.Quiz ||
        currentScreen is Screen.GeminiChat ||
        currentScreen is Screen.DialogueDetail ||
        currentScreen is Screen.ExamSession ||
        currentScreen is Screen.ExamWritingSpeaking ||
        currentScreen is Screen.ConversationTranslator
    val showGeminiFab = currentScreen is Screen.Home ||
        currentScreen is Screen.ModeSelection ||
        currentScreen is Screen.Dialogues ||
        currentScreen is Screen.ExamPrep ||
        currentScreen is Screen.Dictionary ||
        currentScreen is Screen.Stats

    val askGeminiAboutWord: (Word) -> Unit = { word ->
        val wordLang = if (word.language.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
        viewModel.selectLanguage(wordLang)
        viewModel.navigateTo(Screen.GeminiChat)
        geminiChatViewModel.askAboutWord(word, wordLang, selectedLevel)
    }

    val practiceDialogueWithGemini: (MiniDialogue) -> Unit = { dialogue ->
        val dialogueLang = if (dialogue.language.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
        val dialogueLevel = CefrLevel.entries.firstOrNull { it.code.equals(dialogue.level, ignoreCase = true) } ?: selectedLevel
        viewModel.selectLanguage(dialogueLang)
        viewModel.selectLevel(dialogueLevel)
        viewModel.navigateTo(Screen.GeminiChat)
        geminiChatViewModel.startDialogueRoleplay(dialogue, dialogueLang, dialogueLevel)
    }

    val reviewExamWithGemini: (ExamWritingSpeakingTask, String) -> Unit = { task, draft ->
        val taskLang = if (task.language.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
        viewModel.selectLanguage(taskLang)
        viewModel.selectLevel(CefrLevel.B1)
        viewModel.navigateTo(Screen.GeminiChat)
        geminiChatViewModel.reviewExamDraft(task, draft, taskLang)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = topBarTitle,
                canNavigateBack = currentScreen !is Screen.Home,
                onNavigateBack = handleNavigateBack,
                streak = userProgress?.currentStreak ?: 1,
                xp = userProgress?.totalXp ?: 0
            )
        },
        bottomBar = {
            if (!hideBottomNav) {
                AppBottomNav(
                    currentScreen = currentScreen,
                    onTabSelected = { targetScreen ->
                        if (targetScreen is Screen.SentenceBuilder) {
                            viewModel.startSentenceBuilder(0, selectedLevel, selectedLanguage)
                        } else {
                            viewModel.navigateTo(targetScreen)
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (showGeminiFab) {
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(Screen.GeminiChat) },
                    containerColor = PrimaryIndigo,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("fab_gemini_chat")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Чат-бот Gemini"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is Screen.Home -> {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToModes = { viewModel.navigateTo(Screen.ModeSelection) },
                        onOpenTranslator = {
                            translatorViewModel.setSourceLang(
                                if (selectedLanguage == LearningLanguage.DE) TranslatorSourceLang.DE
                                else TranslatorSourceLang.EN
                            )
                            viewModel.navigateTo(Screen.ConversationTranslator)
                        }
                    )
                }
                is Screen.ModeSelection -> {
                    ModeSelectionScreen(viewModel = viewModel)
                }
                is Screen.SentenceBuilder -> {
                    SentenceBuilderScreen(
                        viewModel = viewModel,
                        onHome = { viewModel.navigateTo(Screen.Home) }
                    )
                }
                is Screen.Dialogues -> {
                    DialoguesScreen(viewModel = viewModel)
                }
                is Screen.DialogueDetail -> {
                    DialogueDetailScreen(
                        viewModel = viewModel,
                        onPracticeWithGemini = practiceDialogueWithGemini
                    )
                }
                is Screen.ExamPrep -> {
                    ExamPrepScreen(
                        selectedLanguage = selectedLanguage,
                        onSelectLanguage = { viewModel.selectLanguage(it) },
                        examViewModel = examViewModel,
                        onStartSection = { lang, section ->
                            examViewModel.startSection(lang, section)
                            viewModel.navigateTo(Screen.ExamSession(lang.code, section, isMockExam = false))
                        },
                        onStartMockExam = { lang ->
                            examViewModel.startMockExam(lang)
                            viewModel.navigateTo(Screen.ExamSession(lang.code, section = null, isMockExam = true))
                        },
                        onOpenWritingSpeaking = { lang ->
                            viewModel.navigateTo(Screen.ExamWritingSpeaking(lang.code))
                        }
                    )
                }
                is Screen.ExamSession -> {
                    ExamSessionScreen(
                        examViewModel = examViewModel,
                        onBackToHub = {
                            examViewModel.stopTimerAndAudio()
                            viewModel.navigateBack()
                        }
                    )
                }
                is Screen.ExamWritingSpeaking -> {
                    val taskLang = if (screen.languageCode.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
                    ExamWritingSpeakingScreen(
                        language = taskLang,
                        examViewModel = examViewModel,
                        onReviewWithGemini = reviewExamWithGemini
                    )
                }
                is Screen.ConversationTranslator -> {
                    ConversationTranslatorScreen(viewModel = translatorViewModel)
                }
                is Screen.Quiz -> {
                    when (screen.mode) {
                        QuizMode.MULTIPLE_CHOICE, QuizMode.LISTENING -> {
                            QuizPlayScreen(
                                viewModel = viewModel,
                                onAskGemini = askGeminiAboutWord,
                                onFinish = { viewModel.navigateTo(Screen.Home) }
                            )
                        }
                        QuizMode.FLASHCARDS -> {
                            FlashcardsScreen(
                                viewModel = viewModel,
                                onAskGemini = askGeminiAboutWord,
                                onFinish = { viewModel.navigateTo(Screen.Home) }
                            )
                        }
                        QuizMode.WORD_BUILDER -> {
                            WordBuilderScreen(
                                viewModel = viewModel,
                                onFinish = { viewModel.navigateTo(Screen.Home) }
                            )
                        }
                        QuizMode.SPEED_MATCH -> {
                            SpeedMatchScreen(
                                viewModel = viewModel,
                                onFinish = { viewModel.navigateTo(Screen.Home) }
                            )
                        }
                    }
                }
                is Screen.Dictionary -> {
                    DictionaryScreen(
                        viewModel = viewModel,
                        onAskGemini = askGeminiAboutWord
                    )
                }
                is Screen.Stats -> {
                    StatsScreen(viewModel = viewModel)
                }
                is Screen.GeminiChat -> {
                    GeminiChatScreen(
                        chatViewModel = geminiChatViewModel,
                        selectedLanguage = selectedLanguage,
                        selectedLevel = selectedLevel,
                        onSelectLanguage = { viewModel.selectLanguage(it) },
                        onSelectLevel = { viewModel.selectLevel(it) }
                    )
                }
            }
        }
    }
}
