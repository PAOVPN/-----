package com.example.data

import com.example.data.model.CategoryId
import com.example.data.model.PhraseCategory
import com.example.data.model.PhraseItem

object PhraseRepository {

    val allPhrases: List<PhraseItem> = phrasesPartOne + phrasesPartTwo + phrasesPartThree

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
        PhraseCategory(
            id = CategoryId.BANKING,
            titleMy = "ဘဏ်လုပ်ငန်းနှင့် ငွေလွှဲခြင်း",
            titleEn = "Banking & Money Transfer",
            subtitleMy = "ဘဏ်အကောင့်၊ ATM ကတ်၊ ငွေလွှဲနှင့် လက်ကျန်",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.BANKING },
        ),
        PhraseCategory(
            id = CategoryId.HOUSING,
            titleMy = "အိမ်ခန်းငှားခြင်းနှင့် နေထိုင်မှု",
            titleEn = "Housing & Rent",
            subtitleMy = "အခန်းခ၊ ရေ/မီတာခ၊ အဲယားကွန်းနှင့် ရေပိုက်",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.HOUSING },
        ),
        PhraseCategory(
            id = CategoryId.PHONE_DELIVERY,
            titleMy = "ဖုန်းဆိုင်နှင့် ပါဆယ်ပို့ဆောင်ရေး",
            titleEn = "Phone, Internet & Delivery",
            subtitleMy = "ဆင်းမ်ကတ်၊ အင်တာနက်၊ ဖုန်းဘေလ်နှင့် ပါဆယ်",
            phraseCount = allPhrases.count { it.categoryId == CategoryId.PHONE_DELIVERY },
        ),
    )

    fun phrasesForCategory(categoryId: CategoryId): List<PhraseItem> =
        allPhrases.filter { it.categoryId == categoryId }

    fun categoryById(categoryId: CategoryId): PhraseCategory =
        categories.first { it.id == categoryId }
}
