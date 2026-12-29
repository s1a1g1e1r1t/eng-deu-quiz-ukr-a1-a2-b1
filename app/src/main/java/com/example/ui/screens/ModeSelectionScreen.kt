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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.InitialDialogues
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.theme.PrimaryIndigoLight
import com.example.viewmodel.CefrLevel
import com.example.viewmodel.LearningLanguage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizMode
import com.example.viewmodel.Screen

@Composable
fun ModeSelectionScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val allWords by viewModel.allWords.collectAsState()
    val selectedLevel by viewModel.selectedLevel.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val categories = remember(allWords, selectedLanguage) {
        allWords.filter { it.language.equals(selectedLanguage.code, ignoreCase = true) }
            .map { it.category }
            .distinct()
            .sorted()
    }
    val allCategoryOptions = listOf("Всі теми") + categories

    val modes = listOf(
        ModeItem(
            mode = QuizMode.MULTIPLE_CHOICE,
            title = "Вікторина 100 питань (${selectedLanguage.code} ${selectedLevel.code})",
            subtitle = "5 варіантів перекладу для глибокої перевірки знань",
            icon = Icons.Default.Quiz,
            badge = "100 питань • 5 кнопок",
            accentColor = PrimaryIndigo
        ),
        ModeItem(
            mode = QuizMode.FLASHCARDS,
            title = "Флеш-картки (SRS)",
            subtitle = "3D-переворот, вимова 0.6x та розумний порядок повторення",
            icon = Icons.Default.Style,
            badge = "Розумне повторення",
            accentColor = AccentGold
        ),
        ModeItem(
            mode = QuizMode.WORD_BUILDER,
            title = "Конструктор слова",
            subtitle = "Складай ${selectedLanguage.adjSingleUa} слово з літер для правопису",
            icon = Icons.Default.Psychology,
            badge = "Правопис",
            accentColor = PrimaryIndigoLight
        ),
        ModeItem(
            mode = QuizMode.LISTENING,
            title = "Аудіо-вікторина 100 питань",
            subtitle = "Слухай вимову на нормальній або повільній швидкості",
            icon = Icons.Default.Hearing,
            badge = "На слух • 5 кнопок",
            accentColor = AccentCyan
        ),
        ModeItem(
            mode = QuizMode.SPEED_MATCH,
            title = "Бліц-спринт (30 сек)",
            subtitle = "Визначай «Вірно / Помилка» на швидкість з комбо-бонусом",
            icon = Icons.Default.Speed,
            badge = "30 секунд",
            accentColor = AccentEmerald
        )
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("mode_selection_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LearningLanguage.entries.forEach { lang ->
                        val isLang = selectedLanguage == lang
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLang) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    viewModel.selectLanguage(lang)
                                    selectedCategory = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${lang.flag} ${lang.titleUa}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLang) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CefrLevel.entries.forEach { lvl ->
                        val active = selectedLevel == lvl
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PrimaryIndigo else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable { viewModel.selectLevel(lvl) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${lvl.code} • ${lvl.badge}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    onClick = { viewModel.startDailyPractice(QuizMode.FLASHCARDS) },
                    modifier = Modifier.fillMaxWidth().testTag("mode_daily_practice_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(AccentEmerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Today, contentDescription = null, tint = AccentEmerald)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Тренування дня (SRS)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Пріоритет слів, які пора повторити сьогодні", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AccentEmerald)
                    }
                }
            }

            item {
                val levelDialoguesCount = remember(selectedLanguage, selectedLevel) {
                    InitialDialogues.getDialogues(selectedLanguage.code, selectedLevel.code).size
                }
                Card(
                    onClick = { viewModel.navigateTo(Screen.Dialogues) },
                    modifier = Modifier.fillMaxWidth().testTag("mode_dialogues_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentCyan.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(AccentCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = "Міні-діалоги", tint = AccentCyan)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Міні-діалоги та ситуації (${selectedLanguage.code} ${selectedLevel.code})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$levelDialoguesCount сценаріїв для рівня ${selectedLevel.code} з аудіо та перевіркою",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AccentCyan)
                    }
                }
            }

            item {
                Card(
                    onClick = {
                        viewModel.selectLevel(CefrLevel.B1)
                        viewModel.navigateTo(Screen.ExamPrep)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("mode_exam_b1_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(AccentGold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = "Іспит B1", tint = AccentGold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Підготовка до іспиту B1 (${selectedLanguage.code})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedLanguage == LearningLanguage.DE) "Goethe / telc B1 • 4 частини + пробний іспит"
                                else "Cambridge PET B1 • 4 частини + пробний іспит",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AccentGold)
                    }
                }
            }

            item {
                Card(
                    onClick = { viewModel.navigateTo(Screen.ConversationTranslator) },
                    modifier = Modifier.fillMaxWidth().testTag("mode_translator_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryIndigoLight.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, PrimaryIndigoLight.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(PrimaryIndigoLight.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = "Переклад розмов", tint = PrimaryIndigo)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Переклад розмов (EN / DE → UA)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Мікрофон або вставка тексту • пояснення та відповіді",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = PrimaryIndigo)
                    }
                }
            }

            item {
                Text("Фільтр за темою:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allCategoryOptions) { cat ->
                        val isSelected = (cat == "Всі теми" && selectedCategory == null) || selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = if (cat == "Всі теми") null else cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            items(modes) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mode_card_${item.mode.name.lowercase()}")
                        .clickable {
                            viewModel.startQuizSession(
                                mode = item.mode,
                                category = selectedCategory,
                                level = selectedLevel,
                                language = selectedLanguage
                            )
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(item.accentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = item.accentColor, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(color = item.accentColor.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = item.badge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = item.accentColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Card(
                    onClick = { viewModel.navigateTo(Screen.GeminiChat) },
                    modifier = Modifier.fillMaxWidth().testTag("mode_gemini_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryIndigo.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, PrimaryIndigo.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(PrimaryIndigo.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryIndigo)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Практика з AI-тьютором Gemini", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Рольові діалоги, перевірка речень та розбір граматики", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = PrimaryIndigo)
                    }
                }
            }
        }
    }
}

private data class ModeItem(
    val mode: QuizMode,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val badge: String,
    val accentColor: Color
)
