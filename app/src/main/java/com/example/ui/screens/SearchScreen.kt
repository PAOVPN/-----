package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SpeechLanguage
import com.example.data.PhraseRepository
import com.example.data.model.CategoryId
import com.example.data.model.PhraseCategory
import com.example.data.model.PhraseItem
import com.example.ui.components.PhraseCard
import com.example.ui.components.SearchBarField
import com.example.ui.theme.MyanmarFontFamily

@Composable
fun SearchScreen(
    query: String,
    selectedCategory: CategoryId?,
    categories: List<PhraseCategory>,
    results: List<PhraseItem>,
    favoriteIds: Set<String>,
    activeSpeakingKey: String?,
    onQueryChange: (String) -> Unit,
    onCategoryFilterChange: (CategoryId?) -> Unit,
    onSpeak: (PhraseItem, SpeechLanguage) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopy: (PhraseItem) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            SearchBarField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = stringResource(R.string.search_hint),
                testTagName = "global_search_input",
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "filter_all") {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategoryFilterChange(null) },
                    label = {
                        Text(
                            text = stringResource(R.string.all_phrases_label),
                            fontFamily = MyanmarFontFamily,
                            fontSize = 12.sp,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("filter_chip_all"),
                )
            }
            items(items = categories, key = { it.id.storageKey }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat.id,
                    onClick = {
                        onCategoryFilterChange(if (selectedCategory == cat.id) null else cat.id)
                    },
                    label = {
                        Text(
                            text = cat.titleEn,
                            fontSize = 12.sp,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("filter_chip_${cat.id.storageKey}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "result_count") {
                Text(
                    text = stringResource(R.string.phrase_count_format, results.size),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                )
            }

            if (results.isEmpty()) {
                item(key = "search_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(56.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.search_empty_title),
                            fontFamily = MyanmarFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.search_empty_body),
                            fontFamily = MyanmarFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                items(items = results, key = { it.id }) { phrase ->
                    val cat = PhraseRepository.categoryById(phrase.categoryId)
                    PhraseCard(
                        phrase = phrase,
                        isFavorite = phrase.id in favoriteIds,
                        isSpeakingThai = activeSpeakingKey == "${phrase.id}_${SpeechLanguage.THAI.code}",
                        isSpeakingEnglish = activeSpeakingKey == "${phrase.id}_${SpeechLanguage.ENGLISH.code}",
                        onSpeakThai = { onSpeak(phrase, SpeechLanguage.THAI) },
                        onSpeakEnglish = { onSpeak(phrase, SpeechLanguage.ENGLISH) },
                        onToggleFavorite = { onToggleFavorite(phrase.id) },
                        onCopy = { onCopy(phrase) },
                        categoryBadge = cat.titleMy,
                        modifier = Modifier.widthIn(max = 840.dp),
                    )
                }
            }
        }
    }
}
