package com.example.data.model

import androidx.compose.runtime.Immutable

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class CategoryId(val storageKey: String) {
    GREETINGS("greetings"),
    WORKPLACE("workplace"),
    HOSPITAL("hospital"),
    SHOPPING("shopping"),
    TRANSPORT("transport"),
    EMERGENCY("emergency"),
    BANKING("banking"),
    HOUSING("housing"),
    PHONE_DELIVERY("phone_delivery"),
}

@Immutable
data class PhraseCategory(
    val id: CategoryId,
    val titleMy: String,
    val titleEn: String,
    val subtitleMy: String,
    val phraseCount: Int,
)

@Immutable
data class PhraseItem(
    val id: String,
    val categoryId: CategoryId,
    val burmese: String,
    val thai: String,
    val phoneticMy: String,
    val english: String,
)
