package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InitialExams
import com.example.data.model.ExamSection
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoDark
import com.example.ui.theme.PrimaryIndigoLight
import com.example.viewmodel.CefrLevel
import com.example.viewmodel.ExamViewModel
import com.example.viewmodel.LearningLanguage

@Composable
fun ExamPrepScreen(
    selectedLanguage: LearningLanguage,
    onSelectLanguage: (LearningLanguage) -> Unit,
    examViewModel: ExamViewModel,
    onStartSection: (LearningLanguage, ExamSection) -> Unit,
    onStartMockExam: (LearningLanguage) -> Unit,
    onOpenWritingSpeaking: (LearningLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val enProgress by examViewModel.enProgress.collectAsState()
    val deProgress by examViewModel.deProgress.collectAsState()
    val progress = if (selectedLanguage == LearningLanguage.DE) deProgress else enProgress

    val readingQuestions = remember(selectedLanguage) {
        InitialExams.getQuestions(selectedLanguage.code, ExamSection.READING)
    }
    val listeningQuestions = remember(selectedLanguage) {
        InitialExams.getQuestions(selectedLanguage.code, ExamSection.LISTENING)
    }
    val grammarQuestions = remember(selectedLanguage) {
        InitialExams.getQuestions(selectedLanguage.code, ExamSection.GRAMMAR)
    }
    val writingTasks = remember(selectedLanguage) {
        InitialExams.getWritingSpeakingTasks(selectedLanguage.code)
    }
    val tips = remember(selectedLanguage) { InitialExams.getTipsUa(selectedLanguage.code) }

    val totalItems = readingQuestions.size + listeningQuestions.size + grammarQuestions.size + writingTasks.size
    val completedItems = (
        readingQuestions.count { it.id in progress.completedQuestionIds } +
            listeningQuestions.count { it.id in progress.completedQuestionIds } +
            grammarQuestions.count { it.id in progress.completedQuestionIds } +
            writingTasks.count { it.id in progress.completedTaskIds }
        )
    val readinessFraction = (completedItems.toFloat() / totalItems.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val examTitle = if (selectedLanguage == LearningLanguage.DE) "Goethe / telc Deutsch B1" else "Cambridge B1 Preliminary (PET)"

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("exam_prep_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language Switcher
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearningLanguage.entries.forEach { lang ->
                            val isActive = selectedLanguage == lang
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActive) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("exam_lang_${lang.code.lowercase()}")
                                    .clickable { onSelectLanguage(lang) }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${lang.flag} ${lang.titleUa} B1",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (lang == LearningLanguage.DE) "Goethe • telc" else "Cambridge PET",
                                        fontSize = 10.sp,
                                        color = if (isActive) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Readiness Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(PrimaryIndigoDark, PrimaryIndigo, AccentCyan)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = AccentGold
                                ) {
                                    Text(
                                        text = "ІСПИТ ${CefrLevel.B1.code} • ПРОХІДНИЙ БАЛ 60%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = AccentGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = examTitle,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Повна підготовка за 4 частинами + пробний іспит з таймером",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExamMiniStat(
                                    label = "Готовність",
                                    value = "${(readinessFraction * 100).toInt()}%",
                                    modifier = Modifier.weight(1f)
                                )
                                ExamMiniStat(
                                    label = "Найкр. пробний",
                                    value = if (progress.mockAttempts > 0) "${progress.bestMockPercent}%" else "—",
                                    modifier = Modifier.weight(1f)
                                )
                                ExamMiniStat(
                                    label = "Складено",
                                    value = "${progress.mockPassed}/${progress.mockAttempts}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { readinessFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AccentGold,
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Опрацьовано завдань: $completedItems з $totalItems",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Timed Mock Exam Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_start_mock_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, AccentGold.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AccentGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = AccentGold, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Пробний іспит B1 (10 хв)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "12 змішаних питань • поріг 60% • +50 XP за успішне складання",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onStartMockExam(selectedLanguage) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("exam_start_mock_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Почати пробний іспит ${selectedLanguage.code} B1",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4 Exam Modules Header
            item {
                Text(
                    text = "Модулі іспиту (${selectedLanguage.code} B1)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                ExamSectionCard(
                    title = ExamSection.READING.titleUa,
                    subtitle = if (selectedLanguage == LearningLanguage.DE) ExamSection.READING.subtitleDe else ExamSection.READING.subtitleEn,
                    description = ExamSection.READING.descriptionUa,
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = AccentCyan,
                    completed = readingQuestions.count { it.id in progress.completedQuestionIds },
                    total = readingQuestions.size,
                    tag = "exam_section_reading",
                    onClick = { onStartSection(selectedLanguage, ExamSection.READING) }
                )
            }
            item {
                ExamSectionCard(
                    title = ExamSection.LISTENING.titleUa,
                    subtitle = if (selectedLanguage == LearningLanguage.DE) ExamSection.LISTENING.subtitleDe else ExamSection.LISTENING.subtitleEn,
                    description = ExamSection.LISTENING.descriptionUa,
                    icon = Icons.Default.Headphones,
                    accent = PrimaryIndigoLight,
                    completed = listeningQuestions.count { it.id in progress.completedQuestionIds },
                    total = listeningQuestions.size,
                    tag = "exam_section_listening",
                    onClick = { onStartSection(selectedLanguage, ExamSection.LISTENING) }
                )
            }
            item {
                ExamSectionCard(
                    title = ExamSection.GRAMMAR.titleUa,
                    subtitle = if (selectedLanguage == LearningLanguage.DE) ExamSection.GRAMMAR.subtitleDe else ExamSection.GRAMMAR.subtitleEn,
                    description = ExamSection.GRAMMAR.descriptionUa,
                    icon = Icons.Default.Spellcheck,
                    accent = AccentEmerald,
                    completed = grammarQuestions.count { it.id in progress.completedQuestionIds },
                    total = grammarQuestions.size,
                    tag = "exam_section_grammar",
                    onClick = { onStartSection(selectedLanguage, ExamSection.GRAMMAR) }
                )
            }
            item {
                ExamSectionCard(
                    title = ExamSection.WRITING_SPEAKING.titleUa,
                    subtitle = if (selectedLanguage == LearningLanguage.DE) ExamSection.WRITING_SPEAKING.subtitleDe else ExamSection.WRITING_SPEAKING.subtitleEn,
                    description = ExamSection.WRITING_SPEAKING.descriptionUa,
                    icon = Icons.Default.EditNote,
                    accent = AccentGold,
                    completed = writingTasks.count { it.id in progress.completedTaskIds },
                    total = writingTasks.size,
                    tag = "exam_section_writing",
                    onClick = { onOpenWritingSpeaking(selectedLanguage) }
                )
            }

            // Exam Strategy Tips
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Поради для складання ${selectedLanguage.code} B1",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        tips.forEachIndexed { idx, tip ->
                            if (idx > 0) Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "•",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryIndigo,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                                Text(
                                    text = tip,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun ExamSectionCard(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    completed: Int,
    total: Int,
    tag: String,
    onClick: () -> Unit
) {
    val doneAll = total > 0 && completed >= total
    val progress = (completed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (doneAll) BorderStroke(1.5.dp, AccentEmerald.copy(alpha = 0.45f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (doneAll) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Виконано",
                            tint = AccentEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(text = subtitle, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accent)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (doneAll) AccentEmerald else accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "$completed/$total",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Почати",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
