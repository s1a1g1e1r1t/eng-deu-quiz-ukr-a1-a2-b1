package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.InitialDialogues
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentRose
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.viewmodel.CefrLevel
import com.example.viewmodel.LearningLanguage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizMode
import com.example.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToModes: () -> Unit,
    onOpenTranslator: () -> Unit = { viewModel.navigateTo(Screen.ConversationTranslator) },
    modifier: Modifier = Modifier
) {
    val allWords by viewModel.allWords.collectAsState()
    val allSentences by viewModel.allSentences.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val mistakes by viewModel.mistakeWords.collectAsState()
    val bookmarks by viewModel.bookmarkedWords.collectAsState()
    val userProgress by viewModel.userProgress.collectAsState()
    val completedDialogueIds by viewModel.completedDialogueIds.collectAsState()

    val levelDialogues = remember(selectedLanguage, selectedLevel) {
        InitialDialogues.getDialogues(selectedLanguage.code, selectedLevel.code)
    }
    val completedDialoguesCount = remember(levelDialogues, completedDialogueIds) {
        levelDialogues.count { it.id in completedDialogueIds }
    }

    val levelWords = remember(allWords, selectedLanguage, selectedLevel) {
        allWords.filter {
            it.language.equals(selectedLanguage.code, ignoreCase = true) &&
                it.level.equals(selectedLevel.code, ignoreCase = true)
        }
    }
    val totalWords = levelWords.size.coerceAtLeast(1)
    val practicedWords = levelWords.count { it.masteryLevel >= 1 || it.correctAttempts > 0 }
    val masteredWords = levelWords.count { it.masteryLevel >= 3 }
    val dueWordsCount = remember(levelWords) {
        val now = System.currentTimeMillis()
        levelWords.count { it.nextReviewTimestamp in 1..now }
    }

    val levelSentences = remember(allSentences, selectedLanguage, selectedLevel) {
        allSentences.filter {
            it.language.equals(selectedLanguage.code, ignoreCase = true) &&
                it.level.equals(selectedLevel.code, ignoreCase = true)
        }
    }
    val completedSentences = levelSentences.count { it.isCompleted }
    val langMistakes = mistakes.filter { it.language.equals(selectedLanguage.code, ignoreCase = true) }
    val langBookmarks = bookmarks.filter { it.language.equals(selectedLanguage.code, ignoreCase = true) }
    val progressPercent = (practicedWords.toFloat() / totalWords.toFloat()).coerceIn(0f, 1f)

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val dailyGoal = userProgress?.dailyWordsGoal ?: 15
    val dailyToday = if (userProgress?.dailyGoalDate == todayStr) userProgress?.dailyWordsToday ?: 0 else 0
    val dailyBonusClaimed = userProgress?.lastDailyBonusDate == todayStr
    val dailyProgress = (dailyToday.toFloat() / dailyGoal.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("home_screen"),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Language & CEFR Level Selector
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Мова вивчення:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LearningLanguage.entries.forEach { lang ->
                                val isLangSelected = selectedLanguage == lang
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isLangSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("language_selector_${lang.code.lowercase()}")
                                        .clickable { viewModel.selectLanguage(lang) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${lang.flag} ${lang.titleUa}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLangSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Рівень CEFR:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = selectedLevel.descriptionUa,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryIndigo
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CefrLevel.entries.forEach { lvl ->
                                val isSelected = selectedLevel == lvl
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("level_selector_${lvl.code.lowercase()}")
                                        .clickable { viewModel.selectLevel(lvl) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = lvl.code,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = lvl.badge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hero Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "${selectedLanguage.titleUa} банер",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.1f),
                                            Color.Black.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Surface(color = AccentGold, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "${selectedLanguage.flag} ${selectedLanguage.titleUa.uppercase()} • ${selectedLevel.code}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Щоденна лексика без зубріння",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "${levelWords.size} слів • ${levelSentences.size} речень • розумні флеш-картки",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Daily Vocabulary Practice Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("daily_practice_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (dailyBonusClaimed) AccentEmerald.copy(alpha = 0.45f)
                        else PrimaryIndigo.copy(alpha = 0.25f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (dailyBonusClaimed) AccentEmerald.copy(alpha = 0.16f)
                                            else PrimaryIndigo.copy(alpha = 0.14f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (dailyBonusClaimed) Icons.Default.CheckCircle else Icons.Default.Today,
                                        contentDescription = null,
                                        tint = if (dailyBonusClaimed) AccentEmerald else PrimaryIndigo,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Практика дня",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (dueWordsCount > 0) "Повторити за графіком: $dueWordsCount слів"
                                        else "Пріоритет: нові та складні слова",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (dailyBonusClaimed) AccentEmerald.copy(alpha = 0.16f) else AccentGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (dailyBonusClaimed) "Ціль виконана ✓" else "+50 XP бонус",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dailyBonusClaimed) AccentEmerald else AccentGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Сьогодні опрацьовано: $dailyToday / $dailyGoal слів",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(10, 15, 25).forEach { goalOption ->
                                    val active = dailyGoal == goalOption
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .testTag("daily_goal_chip_$goalOption")
                                            .clickable { viewModel.setDailyGoal(goalOption) }
                                    ) {
                                        Text(
                                            text = "$goalOption",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { dailyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (dailyBonusClaimed) AccentEmerald else PrimaryIndigo,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.startDailyPractice(QuizMode.FLASHCARDS) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("daily_flashcards_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Картки дня", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { viewModel.startDailyPractice(QuizMode.MULTIPLE_CHOICE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("daily_quiz_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, PrimaryIndigo),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Міні-тест", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Progress Overview Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Рівень ${selectedLanguage.code} ${selectedLevel.code}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$practicedWords з $totalWords слів опрацьовано",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = PrimaryIndigoLight, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${userProgress?.totalXp ?: 0} XP", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("$completedSentences/${levelSentences.size.coerceAtLeast(100)} речень", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text("• $masteredWords вивчено", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
                            CircularProgressIndicator(
                                progress = { progressPercent },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 6.dp,
                                color = PrimaryIndigo,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "${(progressPercent * 100).toInt()}%",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryIndigo
                            )
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.startQuizSession(
                                mode = QuizMode.MULTIPLE_CHOICE,
                                level = selectedLevel,
                                language = selectedLanguage
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quick_start_quiz_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Повна вікторина ${selectedLanguage.code} ${selectedLevel.code} (100 питань)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Card(
                        onClick = { viewModel.startSentenceBuilder(0, selectedLevel, selectedLanguage) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sentence_builder_entry_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.14f)),
                        border = BorderStroke(1.5.dp, AccentGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.School, contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Складання 100 речень (${selectedLanguage.code} ${selectedLevel.code}) • $completedSentences/100",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Тренуй порядок слів у реченнях ${selectedLevel.code}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Перейти", tint = AccentGold)
                        }
                    }

                    Card(
                        onClick = { viewModel.navigateTo(Screen.Dialogues) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialogues_entry_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AccentCyan.copy(alpha = 0.12f)),
                        border = BorderStroke(1.5.dp, AccentCyan.copy(alpha = 0.48f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Forum, contentDescription = "Міні-діалоги", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Міні-діалоги (${selectedLanguage.code} ${selectedLevel.code}) • $completedDialoguesCount/${levelDialogues.size}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Життєві ситуації з озвучкою, підказками та міні-тестом",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Відкрити діалоги", tint = AccentCyan)
                        }
                    }

                    Card(
                        onClick = {
                            viewModel.selectLevel(CefrLevel.B1)
                            viewModel.navigateTo(Screen.ExamPrep)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_b1_entry_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.12f)),
                        border = BorderStroke(1.5.dp, AccentEmerald.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = "Іспит B1", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Підготовка до іспиту B1 (${selectedLanguage.code})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (selectedLanguage == LearningLanguage.DE)
                                        "Goethe / telc B1: Lesen, Hören, Schreiben, Sprechen + пробний тест"
                                    else
                                        "Cambridge PET B1: Reading, Listening, Writing, Speaking + пробний тест",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Відкрити іспит B1", tint = AccentEmerald)
                        }
                    }

                    Card(
                        onClick = onOpenTranslator,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("conversation_translator_entry_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryIndigoLight.copy(alpha = 0.14f)),
                        border = BorderStroke(1.5.dp, PrimaryIndigoLight.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(AccentCyan, PrimaryIndigo))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = "Переклад розмов", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Переклад розмов (EN / DE → UA)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Голос у реальному часі або вставка діалогу з підказками",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Відкрити перекладач", tint = PrimaryIndigo)
                        }
                    }

                    Card(
                        onClick = { viewModel.navigateTo(Screen.GeminiChat) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_gemini_chat_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryIndigo.copy(alpha = 0.1f)),
                        border = BorderStroke(1.5.dp, PrimaryIndigo.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(PrimaryIndigo, PrimaryIndigoLight))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Gemini", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI-репетитор Gemini",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Граматика, перевірка фраз та живі діалоги ${selectedLanguage.adjectiveUa}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Відкрити чат", tint = PrimaryIndigo)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_mistakes_card")
                                .clickable(enabled = langMistakes.isNotEmpty()) {
                                    viewModel.startQuizSession(QuizMode.MULTIPLE_CHOICE, onlyMistakes = true, level = selectedLevel, language = selectedLanguage)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (langMistakes.isNotEmpty()) AccentRose.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AccentRose, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Помилки", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${langMistakes.size} слів", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_bookmarks_card")
                                .clickable(enabled = langBookmarks.isNotEmpty()) {
                                    viewModel.startQuizSession(QuizMode.FLASHCARDS, onlyBookmarks = true, level = selectedLevel, language = selectedLanguage)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (langBookmarks.isNotEmpty()) AccentGold.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AccentGold, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Обране", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${langBookmarks.size} слів", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Mode Tiles
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Режими тренувань", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Всі режими →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryIndigo,
                            modifier = Modifier
                                .testTag("see_all_modes_button")
                                .clickable { onNavigateToModes() }
                                .padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickModeTile("Картки", Icons.Default.Style, AccentGold, { viewModel.startQuizSession(QuizMode.FLASHCARDS) }, Modifier.weight(1f))
                        QuickModeTile("Аудіо", Icons.Default.Hearing, AccentCyan, { viewModel.startQuizSession(QuizMode.LISTENING) }, Modifier.weight(1f))
                        QuickModeTile("Складання", Icons.Default.Psychology, PrimaryIndigoLight, { viewModel.startQuizSession(QuizMode.WORD_BUILDER) }, Modifier.weight(1f))
                        QuickModeTile("Бліц 30с", Icons.Default.Speed, AccentEmerald, { viewModel.startQuizSession(QuizMode.SPEED_MATCH) }, Modifier.weight(1f))
                    }
                }
            }

            // Categories Header
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
                    Text("Теми (${selectedLanguage.code} ${selectedLevel.code})", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Обирай тему для тренування слів рівня ${selectedLevel.code}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            val emojiMap = mapOf(
                "Сім'я та люди" to "👨‍👩‍👧", "Їжа та напої" to "🍏", "Їжа" to "🍽️",
                "Дім та побут" to "🏠", "Дім" to "🏠", "Одяг та аксесуари" to "👗",
                "Тварини та природа" to "🐾", "Тварини" to "🐾", "Природа" to "🌿",
                "Кольори та опис" to "🎨", "Опис" to "🎨", "Дії та дієслова" to "🚶",
                "Дії" to "⚡", "Час та числа" to "🕒", "Час" to "🕒", "Числа" to "🔢",
                "Місто та подорожі" to "🏙️", "Місто" to "🏙️", "Подорожі" to "✈️",
                "Базові фрази" to "💬", "Робота та кар'єра" to "💼", "Робота" to "💼",
                "Освіта" to "🎓", "Здоров'я та спорт" to "🏥", "Здоров'я" to "🏥",
                "Емоції та характер" to "😊", "Емоції" to "😊", "Характер" to "🌟",
                "Особистість" to "🧠", "Мислення" to "💡", "Спілкування" to "🗣️",
                "Суспільство" to "🏛️", "Економіка" to "📈", "Техніка" to "💻",
                "Культура" to "🎭", "Покупки" to "🛍️", "Події" to "📅",
                "Люди" to "👥", "Екологія та побут" to "🌍"
            )
            val categories = levelWords
                .groupBy { it.category }
                .entries
                .sortedByDescending { it.value.size }
                .take(12)
                .map { (name, wordsInCat) ->
                    CategoryMeta(name, emojiMap[name] ?: "📘", "${wordsInCat.size} слів")
                }

            items(categories.chunked(2).size) { rowIndex ->
                val rowItems = categories.chunked(2)[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { cat ->
                        CategoryCard(
                            category = cat,
                            onClick = {
                                viewModel.startQuizSession(
                                    mode = QuizMode.MULTIPLE_CHOICE,
                                    category = cat.name,
                                    level = selectedLevel,
                                    language = selectedLanguage
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

data class CategoryMeta(val name: String, val emoji: String, val countLabel: String)

@Composable
fun QuickModeTile(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(86.dp)
            .testTag("mode_tile_${title.lowercase()}")
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
fun CategoryCard(
    category: CategoryMeta,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("category_card_${category.name.lowercase()}")
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = category.emoji, fontSize = 19.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = category.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.countLabel,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
