package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Word
import com.example.ui.components.GermanArticleBadge
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentRose
import com.example.ui.theme.PrimaryIndigo
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.PromptType
import com.example.viewmodel.QuizMode

@Composable
fun QuizPlayScreen(
    viewModel: MainViewModel,
    onAskGemini: (Word) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.quizState.collectAsState()
    if (state == null) return
    val quiz = state!!

    if (quiz.isFinished) {
        QuizResultView(
            correctCount = quiz.correctCount,
            totalCount = quiz.questions.size,
            xpEarned = quiz.sessionXpEarned,
            onRetry = {
                if (quiz.isDailyPractice) {
                    viewModel.startDailyPractice(quiz.mode)
                } else {
                    viewModel.startQuizSession(
                        mode = quiz.mode,
                        level = quiz.level,
                        language = quiz.language
                    )
                }
            },
            onHome = onFinish
        )
        return
    }

    val currentQuestion = quiz.questions.getOrNull(quiz.currentIndex) ?: return
    val progress = (quiz.currentIndex + 1).toFloat() / quiz.questions.size.toFloat().coerceAtLeast(1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "quiz_progress")
    val article = currentQuestion.targetWord.germanArticle()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("quiz_play_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = PrimaryIndigo, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "${quiz.language.flag} ${quiz.language.code} • ${quiz.level.code}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Питання ${quiz.currentIndex + 1} з ${quiz.questions.size}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "✓ ${quiz.correctCount} • +${quiz.sessionXpEarned} XP",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryIndigo
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PrimaryIndigo,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Question Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = currentQuestion.targetWord.category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.toggleBookmark(
                                        currentQuestion.targetWord.id,
                                        currentQuestion.targetWord.isBookmarked
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quiz_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = if (currentQuestion.targetWord.isBookmarked) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "В обране",
                                    tint = if (currentQuestion.targetWord.isBookmarked) AccentGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        when (currentQuestion.promptType) {
                            PromptType.EN_TO_UA -> {
                                if (article != null) {
                                    GermanArticleBadge(article = article)
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                                Text(
                                    text = currentQuestion.targetWord.english,
                                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentQuestion.targetWord.transcription,
                                    fontSize = 15.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = PrimaryIndigo
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = { viewModel.speak(currentQuestion.targetWord.english, quiz.language, false) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryIndigo.copy(alpha = 0.12f))
                                            .testTag("quiz_speak_button")
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Вимова", tint = PrimaryIndigo)
                                    }
                                    IconButton(
                                        onClick = { viewModel.speak(currentQuestion.targetWord.english, quiz.language, true) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(AccentGold.copy(alpha = 0.14f))
                                            .testTag("quiz_speak_slow_button")
                                    ) {
                                        Icon(Icons.Default.SlowMotionVideo, contentDescription = "Повільно", tint = AccentGold)
                                    }
                                }
                            }
                            PromptType.UA_TO_EN -> {
                                Text(
                                    text = "Оберіть переклад ${quiz.language.adjectiveUa}:",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentQuestion.targetWord.ukrainian,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentQuestion.targetWord.partOfSpeech,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            PromptType.AUDIO -> {
                                Text(
                                    text = "Прослухайте та оберіть значення:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryIndigo)
                                            .testTag("quiz_audio_play_button")
                                            .clickable { viewModel.speak(currentQuestion.targetWord.english, quiz.language, false) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Hearing, contentDescription = "Відтворити слово", tint = Color.White, modifier = Modifier.size(34.dp))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = AccentGold.copy(alpha = 0.15f),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("quiz_audio_slow_button")
                                            .clickable { viewModel.speak(currentQuestion.targetWord.english, quiz.language, true) }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.SlowMotionVideo, contentDescription = "Повільно", tint = AccentGold, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("0.6x", fontWeight = FontWeight.Bold, color = AccentGold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5 Options
            items(currentQuestion.options.size) { idx ->
                val option = currentQuestion.options[idx]
                val isSelected = quiz.selectedAnswer == option
                val isCorrectOption = option.equals(currentQuestion.correctAnswer, ignoreCase = true)

                val bgColor = when {
                    !quiz.isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> AccentEmerald.copy(alpha = 0.15f)
                    isSelected -> AccentRose.copy(alpha = 0.15f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                }
                val borderColor = when {
                    !quiz.isAnswered -> MaterialTheme.colorScheme.surfaceVariant
                    isCorrectOption -> AccentEmerald
                    isSelected -> AccentRose
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val textColor = when {
                    !quiz.isAnswered -> MaterialTheme.colorScheme.onSurface
                    isCorrectOption -> AccentEmerald
                    isSelected -> AccentRose
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(2.dp, borderColor, RoundedCornerShape(16.dp))
                        .testTag("quiz_option_$idx")
                        .clickable(enabled = !quiz.isAnswered) { viewModel.submitQuizAnswer(option) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(borderColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "${idx + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = option, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                        }
                        if (quiz.isAnswered) {
                            if (isCorrectOption) {
                                Icon(Icons.Default.Check, contentDescription = "Вірно", tint = AccentEmerald)
                            } else if (isSelected) {
                                Icon(Icons.Default.Close, contentDescription = "Помилка", tint = AccentRose)
                            }
                        }
                    }
                }
            }

            // Explanation + Instant Next + Ask Gemini
            item {
                AnimatedVisibility(visible = quiz.isAnswered) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (quiz.isCorrect) AccentEmerald.copy(alpha = 0.1f)
                            else AccentRose.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (quiz.isCorrect) "Чудово! (+10 XP)" else "Правильна відповідь: ${currentQuestion.correctAnswer}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (quiz.isCorrect) AccentEmerald else AccentRose
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${currentQuestion.targetWord.english} — ${currentQuestion.targetWord.ukrainian}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "• ${currentQuestion.targetWord.exampleEn}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = "  ${currentQuestion.targetWord.exampleUa}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!quiz.isCorrect) {
                                    OutlinedButton(
                                        onClick = { onAskGemini(currentQuestion.targetWord) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("quiz_ask_gemini_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, PrimaryIndigo)
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Поясни Gemini", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                                    }
                                }
                                Button(
                                    onClick = { viewModel.nextQuizQuestion() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("quiz_next_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                                ) {
                                    Text("Далі", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultView(
    correctCount: Int,
    totalCount: Int,
    xpEarned: Int,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accuracy = if (totalCount > 0) (correctCount * 100) / totalCount else 0
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("quiz_result_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(AccentGold.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Star, contentDescription = null, tint = AccentGold, modifier = Modifier.size(44.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Тренування завершено!", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Вірних відповідей: $correctCount з $totalCount ($accuracy%)", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(14.dp))
        Surface(color = PrimaryIndigo.copy(alpha = 0.12f), shape = RoundedCornerShape(14.dp)) {
            Text(
                text = "+$xpEarned XP зароблено",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryIndigo,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quiz_retry_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
        ) {
            Icon(Icons.Default.Replay, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Спробувати ще раз", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quiz_home_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("На головну", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
