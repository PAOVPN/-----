package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AdaptiveBannerAd
import com.example.audio.SpeechLanguage
import com.example.data.model.PhraseCategory
import com.example.data.model.PhraseItem
import com.example.ui.components.PhraseCard
import com.example.ui.components.SearchBarField
import com.example.ui.components.categoryVisualFor
import com.example.ui.theme.EnglishFontFamily
import com.example.ui.theme.MyanmarFontFamily

@Composable
fun PhraseListScreen(
    category: PhraseCategory,
    phrases: List<PhraseItem>,
    searchQuery: String,
    favoriteIds: Set<String>,
    activeSpeakingKey: String?,
    darkTheme: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSpeak: (PhraseItem, SpeechLanguage) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopy: (PhraseItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val visual = categoryVisualFor(category.id, darkTheme)

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "category_header") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = visual.container,
                    border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = visual.icon,
                                contentDescription = null,
                                tint = visual.accent,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.titleMy,
                                fontFamily = MyanmarFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${category.titleEn} • ${stringResource(R.string.phrase_count_format, phrases.size)}",
                                fontFamily = EnglishFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = visual.accent,
                            )
                            Text(
                                text = category.subtitleMy,
                                fontFamily = MyanmarFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "category_search") {
                SearchBarField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = stringResource(R.string.search_hint),
                    testTagName = "category_search_input",
                    modifier = Modifier.widthIn(max = 840.dp),
                )
            }

            if (phrases.isEmpty()) {
                item(key = "empty_category_search") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.search_empty_title),
                            fontFamily = MyanmarFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
                items(items = phrases, key = { it.id }) { phrase ->
                    PhraseCard(
                        phrase = phrase,
                        isFavorite = phrase.id in favoriteIds,
                        isSpeakingThai = activeSpeakingKey == "${phrase.id}_${SpeechLanguage.THAI.code}",
                        isSpeakingEnglish = activeSpeakingKey == "${phrase.id}_${SpeechLanguage.ENGLISH.code}",
                        onSpeakThai = { onSpeak(phrase, SpeechLanguage.THAI) },
                        onSpeakEnglish = { onSpeak(phrase, SpeechLanguage.ENGLISH) },
                        onToggleFavorite = { onToggleFavorite(phrase.id) },
                        onCopy = { onCopy(phrase) },
                        modifier = Modifier.widthIn(max = 840.dp),
                    )
                }
            }
        }

        AdaptiveBannerAd(modifier = Modifier.fillMaxWidth())
    }
}
