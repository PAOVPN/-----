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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.SpeechLanguage
import com.example.data.PhraseRepository
import com.example.data.model.PhraseItem
import com.example.ui.components.PhraseCard
import com.example.ui.theme.MyanmarFontFamily

@Composable
fun FavoritesScreen(
    favoritePhrases: List<PhraseItem>,
    activeSpeakingKey: String?,
    onSpeak: (PhraseItem, SpeechLanguage) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopy: (PhraseItem) -> Unit,
    onBrowseCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBrowseCategories)

    if (favoritePhrases.isEmpty()) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_empty_favorites)
        } else {
            null
        }
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = R.drawable.img_empty_favorites,
                contentDescription = stringResource(R.string.favorites_empty_title),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(28.dp)),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.favorites_empty_title),
                fontFamily = MyanmarFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.favorites_empty_body),
                fontFamily = MyanmarFontFamily,
                fontSize = 14.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onBrowseCategories,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("favorites_browse_button"),
            ) {
                Text(
                    text = stringResource(R.string.favorites_browse_button),
                    fontFamily = MyanmarFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "fav_header") {
                Column(
                    modifier = Modifier
                        .widthIn(max = 840.dp)
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.favorites_subtitle),
                        fontFamily = MyanmarFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.phrase_count_format, favoritePhrases.size),
                        fontFamily = MyanmarFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(items = favoritePhrases, key = { it.id }) { phrase ->
                val cat = PhraseRepository.categoryById(phrase.categoryId)
                PhraseCard(
                    phrase = phrase,
                    isFavorite = true,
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
