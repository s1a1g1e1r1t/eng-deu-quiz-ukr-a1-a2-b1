package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentRose
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.viewmodel.CefrLevel
import com.example.viewmodel.LearningLanguage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val allWords by viewModel.allWords.collectAsState()
    val mistakes by viewModel.mistakeWords.collectAsState()
    val bookmarks by viewModel.bookmarkedWords.collectAsState()
    val userProgress by viewModel.userProgress.collectAsState()

    var showResetDialog by remember { mutableStateOf(false) }
    var selectedLangFilter by remember { mutableStateOf<LearningLanguage?>(null) }

    val filteredWords = remember(allWords, selectedLangFilter) {
        if (selectedLangFilter == null) allWords
        else allWords.filter { it.language.equals(selectedLangFilter!!.code, ignoreCase = true) }
    }
    val filteredMistakes = remember(mistakes, selectedLangFilter) {
        if (selectedLangFilter == null) mistakes
        else mistakes.filter { it.language.equals(selectedLangFilter!!.code, ignoreCase = true) }
    }
    val filteredBookmarks = remember(bookmarks, selectedLangFilter) {
        if (selectedLangFilter == null) bookmarks
        else bookmarks.filter { it.language.equals(selectedLangFilter!!.code, ignoreCase = true) }
    }

    val totalCount = filteredWords.size.coerceAtLeast(1)
    val masteredCount = filteredWords.count { it.masteryLevel >= 3 }
    val familiarCount = filteredWords.count { it.masteryLevel == 2 }
    val learningCount = filteredWords.count { it.masteryLevel == 1 }
    val newCount = filteredWords.count { it.masteryLevel == 0 }
    val dueSrsCount = remember(filteredWords) {
        val now = System.currentTimeMillis()
        filteredWords.count { it.nextReviewTimestamp in 1..now }
    }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val dailyGoal = userProgress?.dailyWordsGoal ?: 15
    val dailyToday = if (userProgress?.dailyGoalDate == todayStr) userProgress?.dailyWordsToday ?: 0 else 0

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Скинути прогрес?") },
            text = { Text("Усі вивчені слова, XP та статистика будуть обнулені.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetProgress()
                    showResetDialog = false
                }) {
                    Text("Скинути", color = AccentRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Скасувати") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("stats_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedLangFilter == null) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f).height(44.dp).clickable { selectedLangFilter = null }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Всі мови", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (selectedLangFilter == null) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    LearningLanguage.entries.forEach { lang ->
                        val active = selectedLangFilter == lang
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.weight(1f).height(44.dp).clickable { selectedLangFilter = lang }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${lang.flag} ${lang.code}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Загальний XP", "${userProgress?.totalXp ?: 0}", Icons.Default.Bolt, PrimaryIndigoLight, Modifier.weight(1f))
                    StatTile("Серія днів", "${userProgress?.currentStreak ?: 1} дн.", Icons.Default.LocalFireDepartment, AccentGold, Modifier.weight(1f))
                    StatTile("Рекорд", "${userProgress?.bestStreak ?: 1} дн.", Icons.Default.EmojiEvents, AccentEmerald, Modifier.weight(1f))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Сьогодні", "$dailyToday / $dailyGoal", Icons.Default.Today, PrimaryIndigo, Modifier.weight(1f))
                    StatTile("До повтору", "$dueSrsCount слів", Icons.Default.CheckCircle, AccentEmerald, Modifier.weight(1f))
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Рівень засвоєння слів", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { (masteredCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = AccentEmerald,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        MasteryRow("Вивчено (рівень 3)", masteredCount, AccentEmerald)
                        MasteryRow("Закріплено (рівень 2)", familiarCount, PrimaryIndigoLight)
                        MasteryRow("Вчиться (рівень 1)", learningCount, AccentGold)
                        MasteryRow("Нові слова", newCount, Color.Gray)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Прогрес за рівнями CEFR", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        CefrLevel.entries.forEach { lvl ->
                            val lvlWords = filteredWords.filter { it.level.equals(lvl.code, ignoreCase = true) }
                            val done = lvlWords.count { it.masteryLevel >= 1 || it.correctAttempts > 0 }
                            val total = lvlWords.size.coerceAtLeast(1)
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${lvl.code} (${lvl.badge})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("$done / $total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = PrimaryIndigo,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                val targetLangForPractice = selectedLangFilter ?: LearningLanguage.EN
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_mistakes_card")
                            .clickable(enabled = filteredMistakes.isNotEmpty()) {
                                viewModel.startQuizSession(QuizMode.MULTIPLE_CHOICE, onlyMistakes = true, language = targetLangForPractice)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (filteredMistakes.isNotEmpty()) AccentRose.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(AccentRose.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AccentRose)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Робота над помилками", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (filteredMistakes.isNotEmpty()) "${filteredMistakes.size} слів потребують повторення" else "Всі слова закріплені!",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_bookmarks_card")
                            .clickable(enabled = filteredBookmarks.isNotEmpty()) {
                                viewModel.startQuizSession(QuizMode.FLASHCARDS, onlyBookmarks = true, language = targetLangForPractice)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (filteredBookmarks.isNotEmpty()) AccentGold.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(AccentGold.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AccentGold)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Збережені картки", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("${filteredBookmarks.size} важливих слів у списку", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_progress_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = AccentRose, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Скинути весь прогрес", color = AccentRose, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun MasteryRow(label: String, count: Int, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 13.sp)
        }
        Text("$count слів", fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
