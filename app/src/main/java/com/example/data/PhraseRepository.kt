package com.example.data

import com.example.data.model.CategoryId
import com.example.data.model.PhraseCategory
import com.example.data.model.PhraseItem

object PhraseRepository {

    val allPhrases: List<PhraseItem> = phrasesPartOne + phrasesPartTwo

    val categories: List<PhraseCategory> = listOf(
        PhraseCategory(
            id = CategoryId.GREETINGS,
            titleMy = "နှုတ်ဆက်ခြင်းနှင့် အခြေခံစကားများ",
            titleEn = "Greetings & Basics",
            subtitleMy = "နေ့စဉ်သုံး နှုတ်ခွန်းဆက်စကားများ",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.GREETINGS },
        ),
        PhraseCategory(
            id = CategoryId.WORKPLACE,
            titleMy = "အလုပ်ခွင်သုံး စကားများ",
            titleEn = "Workplace & Factory",
            subtitleMy = "စက်ရုံ၊ အလုပ်ရုံ၊ အိုတီနှင့် ခွင့်တောင်းခြင်း",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.WORKPLACE },
        ),
        PhraseCategory(
            id = CategoryId.HOSPITAL,
            titleMy = "ဆေးရုံနှင့် ကျန်းမာရေး",
            titleEn = "Hospital & Health",
            subtitleMy = "ဆရာဝန်ပြခြင်း၊ ဆေးသောက်နည်းနှင့် ကတ်",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.HOSPITAL },
        ),
        PhraseCategory(
            id = CategoryId.SHOPPING,
            titleMy = "ဈေးဝယ်ခြင်းနှင့် စားသောက်ဆိုင်",
            titleEn = "Shopping & Food",
            subtitleMy = "ဈေးမေးခြင်း၊ အစားအသောက်နှင့် ငွေရှင်းခြင်း",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.SHOPPING },
        ),
        PhraseCategory(
            id = CategoryId.TRANSPORT,
            titleMy = "ခရီးသွားလာခြင်းနှင့် လမ်းညွှန်",
            titleEn = "Transport & Directions",
            subtitleMy = "ကားငှားခြင်း၊ BTS/MRT နှင့် လမ်းမေးခြင်း",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.TRANSPORT },
        ),
        PhraseCategory(
            id = CategoryId.EMERGENCY,
            titleMy = "အရေးပေါ်နှင့် ရဲစခန်း/လဝက",
            titleEn = "Emergency & Visa/Police",
            subtitleMy = "၁၉၁/၁၆၆၉၊ ပတ်စ်ပို့စ်၊ ဗီဇာနှင့် ၉၀ ရက်",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.EMERGENCY },
        ),
    )

    fun phrasesForCategory(categoryId: CategoryId): List<PhraseItem> =
        allPhrases.filter { it.categoryId == categoryId }

    fun categoryById(categoryId: CategoryId): PhraseCategory =
        categories.first { it.id == categoryId }
}
