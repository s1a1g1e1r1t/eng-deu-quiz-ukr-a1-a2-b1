package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamSection
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentRose
import com.example.ui.theme.PrimaryIndigo
import com.example.viewmodel.ExamSessionState
import com.example.viewmodel.ExamViewModel

@Composable
fun ExamSessionScreen(
    examViewModel: ExamViewModel,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by examViewModel.sessionState.collectAsState()
    val current = state ?: return

    if (current.isFinished) {
        ExamSummaryView(
            session = current,
            onRetry = {
                if (current.isMockExam) examViewModel.startMockExam(current.language)
                else current.section?.let { examViewModel.startSection(current.language, it) }
            },
            onBackToHub = onBackToHub,
            modifier = modifier
        )
        return
    }

    val question = current.questions.getOrNull(current.currentIndex) ?: return
    val selectedOption = current.selectedOptions[question.id]
    val progress = (current.currentIndex + 1).toFloat() / current.questions.size.toFloat().coerceAtLeast(1f)
    val isListening = question.section == ExamSection.LISTENING
    val formattedTime = formatExamTimer(current.remainingSeconds)
    val showFeedback = !current.isMockExam && selectedOption != null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("exam_session_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Progress & Timer
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryIndigo.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${question.section.titleUa} • ${current.currentIndex + 1}/${current.questions.size}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryIndigo,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (current.isMockExam) {
                            val lowTime = current.remainingSeconds < 60
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (lowTime) AccentRose.copy(alpha = 0.16f) else AccentGold.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = "Таймер",
                                        tint = if (lowTime) AccentRose else AccentGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formattedTime,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (lowTime) AccentRose else AccentGold
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PrimaryIndigo,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Reading Passage or Listening Player Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = question.contextTitleUa,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (isListening) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        examViewModel.speak(
                                            question.passage,
                                            current.language.code,
                                            slow = current.slowAudio
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("exam_listening_play_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                                ) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Слухати запис", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (current.slowAudio) AccentGold else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("exam_slow_audio_toggle")
                                        .clickable {
                                            examViewModel.toggleSlowAudio()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SlowMotionVideo,
                                            contentDescription = "Повільно 0.6x",
                                            tint = if (current.slowAudio) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "0.6x",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (current.slowAudio) Color.Black else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            if (!current.isMockExam) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("exam_toggle_transcript")
                                        .clickable { examViewModel.toggleTranscript() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (current.showTranscript) Icons.Default.Headphones else Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = PrimaryIndigo,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (current.showTranscript) "Сховати текст запису" else "Показати текст запису",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PrimaryIndigo
                                        )
                                    }
                                }
                                AnimatedVisibility(visible = current.showTranscript || showFeedback) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = AccentCyan.copy(alpha = 0.08f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Text(
                                            text = question.passage,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = question.passage,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = question.prompt,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Options
            itemsIndexed(question.options) { idx, option ->
                val isSelected = selectedOption == idx
                val isCorrectOption = idx == question.correctIndex
                val bgColor = when {
                    showFeedback && isCorrectOption -> AccentEmerald.copy(alpha = 0.14f)
                    showFeedback && isSelected && !isCorrectOption -> AccentRose.copy(alpha = 0.12f)
                    !showFeedback && isSelected -> PrimaryIndigo.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    showFeedback && isCorrectOption -> AccentEmerald
                    showFeedback && isSelected && !isCorrectOption -> AccentRose
                    !showFeedback && isSelected -> PrimaryIndigo
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_option_$idx")
                        .clickable { examViewModel.selectOption(idx) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(borderColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + idx).toString(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (borderColor == MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                                    MaterialTheme.colorScheme.onSurfaceVariant else borderColor
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (showFeedback && (isCorrectOption || isSelected)) {
                            Icon(
                                imageVector = if (isCorrectOption) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = if (isCorrectOption) "Правильно" else "Неправильно",
                                tint = if (isCorrectOption) AccentEmerald else AccentRose,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Explanation (practice mode)
            if (showFeedback) {
                item {
                    AnimatedVisibility(visible = true, enter = expandVertically() + fadeIn()) {
                        val answeredCorrectly = selectedOption == question.correctIndex
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (answeredCorrectly) AccentEmerald.copy(alpha = 0.12f)
                                else AccentRose.copy(alpha = 0.1f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (answeredCorrectly) "Правильно!" else "Розбір помилки:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (answeredCorrectly) AccentEmerald else AccentRose
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = question.explanationUa,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Next / Finish Button
            item {
                val isLast = current.currentIndex >= current.questions.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (current.isMockExam && !isLast) {
                        OutlinedButton(
                            onClick = { examViewModel.finishSessionNow() },
                            modifier = Modifier
                                .weight(0.75f)
                                .height(52.dp)
                                .testTag("exam_finish_early_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Text("Завершити", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { examViewModel.nextQuestion() },
                        enabled = selectedOption != null,
                        modifier = Modifier
                            .weight(1.25f)
                            .height(52.dp)
                            .testTag("exam_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                    ) {
                        Text(
                            text = if (isLast) "Переглянути результат" else "Наступне питання",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamSummaryView(
    session: ExamSessionState,
    onRetry: () -> Unit,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = session.questions.size.coerceAtLeast(1)
    val correctCount = session.questions.count { q -> session.selectedOptions[q.id] == q.correctIndex }
    val percent = ((correctCount * 100f) / total).toInt().coerceIn(0, 100)
    val passed = percent >= ExamViewModel.PASS_THRESHOLD_PERCENT
    val accentColor = if (passed) AccentEmerald else AccentGold

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("exam_summary_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(104.dp)) {
                            CircularProgressIndicator(
                                progress = { percent / 100f },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 10.dp,
                                color = accentColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "$percent%",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (passed) "Іспит B1 складено!" else "Потрібна ще практика",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Правильних відповідей: $correctCount з $total • прохідний поріг 60%",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryIndigo.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+${session.xpEarned} XP нараховано",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryIndigo
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onRetry,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("exam_retry_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ще раз", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onBackToHub,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("exam_back_hub_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                            ) {
                                Text("До розділів", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Розбір відповідей",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            itemsIndexed(session.questions) { idx, q ->
                val userChoice = session.selectedOptions[q.id]
                val ok = userChoice == q.correctIndex
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, (if (ok) AccentEmerald else AccentRose).copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (ok) AccentEmerald else AccentRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${idx + 1}. ${q.section.titleUa} • ${q.contextTitleUa}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ok) AccentEmerald else AccentRose
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = q.prompt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Правильно: ${q.options[q.correctIndex]}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentEmerald
                        )
                        if (!ok && userChoice != null) {
                            Text(
                                text = "Ваш вибір: ${q.options[userChoice]}",
                                fontSize = 12.sp,
                                color = AccentRose
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = q.explanationUa,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun formatExamTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
