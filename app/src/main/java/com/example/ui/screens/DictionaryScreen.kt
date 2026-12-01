package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Word
import com.example.ui.components.WordCard
import com.example.ui.theme.AccentGold
import com.example.ui.theme.PrimaryIndigo
import com.example.viewmodel.LearningLanguage
import com.example.viewmodel.MainViewModel

@Composable
fun DictionaryScreen(
    viewModel: MainViewModel,
    onAskGemini: (Word) -> Unit,
    modifier: Modifier = Modifier
) {
    val allWords by viewModel.allWords.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedLanguageFilter by remember { mutableStateOf<String?>(null) }
    var selectedLevelFilter by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var onlyBookmarks by remember { mutableStateOf(false) }

    val categories = remember(allWords, selectedLanguageFilter) {
        allWords.filter { selectedLanguageFilter == null || it.language.equals(selectedLanguageFilter, ignoreCase = true) }
            .map { it.category }
            .distinct()
            .sorted()
    }

    val filteredWords = remember(allWords, searchQuery, selectedLanguageFilter, selectedLevelFilter, selectedCategory, onlyBookmarks) {
        allWords.filter { word ->
            val matchesQuery = searchQuery.isBlank() ||
                word.english.contains(searchQuery, ignoreCase = true) ||
                word.ukrainian.contains(searchQuery, ignoreCase = true)
            val matchesLanguage = selectedLanguageFilter == null || word.language.equals(selectedLanguageFilter, ignoreCase = true)
            val matchesLevel = selectedLevelFilter == null || word.level.equals(selectedLevelFilter, ignoreCase = true)
            val matchesCategory = selectedCategory == null || word.category == selectedCategory
            val matchesBookmarks = !onlyBookmarks || word.isBookmarked
            matchesQuery && matchesLanguage && matchesLevel && matchesCategory && matchesBookmarks
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("dictionary_screen")
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().testTag("dictionary_search_input"),
                    placeholder = { Text("Пошук слова (EN / DE / Укр)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Очистити")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryIndigo,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLanguageFilter == null,
                            onClick = { selectedLanguageFilter = null },
                            label = { Text("Всі мови") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryIndigo, selectedLabelColor = Color.White)
                        )
                    }
                    items(LearningLanguage.entries) { lang ->
                        FilterChip(
                            selected = selectedLanguageFilter == lang.code,
                            onClick = {
                                selectedLanguageFilter = if (selectedLanguageFilter == lang.code) null else lang.code
                                selectedCategory = null
                            },
                            label = { Text("${lang.flag} ${lang.code}") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryIndigo, selectedLabelColor = Color.White)
                        )
                    }
                    items(listOf("A1", "A2", "B1")) { lvl ->
                        FilterChip(
                            selected = selectedLevelFilter == lvl,
                            onClick = { selectedLevelFilter = if (selectedLevelFilter == lvl) null else lvl },
                            label = { Text(lvl) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryIndigo, selectedLabelColor = Color.White)
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyBookmarks,
                            onClick = { onlyBookmarks = !onlyBookmarks },
                            leadingIcon = {
                                Icon(Icons.Default.Star, contentDescription = null, tint = if (onlyBookmarks) Color.White else AccentGold, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Обране") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentGold, selectedLabelColor = Color.White)
                        )
                    }
                }

                if (categories.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Всі теми", fontSize = 12.sp) }
                            )
                        }
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                label = { Text(cat, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "Знайдено: ${filteredWords.size} слів",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Натисніть на картку для прикладу",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (filteredWords.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Слів за цим запитом не знайдено", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredWords, key = { it.id }) { word ->
                        WordCard(
                            word = word,
                            onSpeak = { text, langCode ->
                                val lang = if (langCode.equals("DE", ignoreCase = true)) LearningLanguage.DE else LearningLanguage.EN
                                viewModel.speak(text, lang)
                            },
                            onToggleBookmark = { id, bookmarked -> viewModel.toggleBookmark(id, bookmarked) },
                            onAskGemini = onAskGemini
                        )
                    }
                }
            }
        }
    }
}
