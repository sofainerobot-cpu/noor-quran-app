package com.example.model

enum class ReadingMode {
    VERSE_BY_VERSE,
    TAJWEED_MUSHAF,
    MUSHAF_FLOW,
    TRANSLATION_ONLY
}

enum class ArabicScriptStyle(val editionId: String, val labelEn: String, val labelAr: String) {
    UTHMANI("quran-uthmani", "Uthmani (Hafs)", "الرسم العثماني"),
    SIMPLE("quran-simple", "Simple Imla'i", "الإملائي المبسط")
}

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية")
}

enum class AccentStyle(val labelAr: String, val labelEn: String) {
    EMERALD("زمردي", "Emerald"),
    GOLD("ذهبي", "Gold"),
    TEAL("تركوازي", "Teal")
}

enum class MushafPageStyle(val labelAr: String, val labelEn: String) {
    MADINAH("مصحف المدينة", "Madinah"),
    INDOPAK("الخط النستعليقي / الهندوباك", "Indo-Pak")
}

enum class TajweedRule(
    val colorHex: Long,
    val nameAr: String,
    val nameEn: String,
    val shortDescAr: String,
    val shortDescEn: String
) {
    GHUNNAH(0xFF10B981, "الغنة (نّ / مّ)", "Ghunnah", "غنة بمقدار حركتين في النون والميم المشددتين", "Nasal sound held 2 counts on doubled Noon/Meem"),
    MADD(0xFFE11D48, "المد", "Madd", "إطالة الصوت بحرف المد حركتين أو 4–6 حركات", "Elongation of vowel sound (2 to 6 counts)"),
    QALQALAH(0xFF3B82F6, "القلقلة (قطب جد)", "Qalqalah", "اهتزاز الحرف الساكن من حروف (ق ط ب ج د)", "Echoing bounce on quiescent Qaf, Ta, Ba, Jim, Dal"),
    IKHFA(0xFFF59E0B, "الإخفاء", "Ikhfa", "نطق النون الساكنة والتنوين بين الإظهار والإدغام مع غنة", "Concealing Noon Sakinah/Tanween before 15 letters"),
    IDGHAM(0xFF8B5CF6, "الإدغام (يرملون)", "Idgham", "إدخال النون الساكنة والتنوين في حروف (يرملون)", "Merging Noon Sakinah/Tanween into Ya, Ra, Meem, Lam, Waw, Noon"),
    IQLAB(0xFF06B6D4, "الإقلاب (ب)", "Iqlab", "قلب النون الساكنة أو التنوين ميماً مخفاة عند الباء", "Turning Noon Sakinah/Tanween into hidden Meem before Ba")
}

data class SurahMeta(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val meaningArabic: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val startGlobalAyah: Int,
    val juzStart: Int
)

data class JuzMeta(
    val number: Int,
    val nameArabic: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int
)

data class WordMeaningItem(
    val position: Int,
    val textArabic: String,
    val translationEn: String,
    val transliteration: String = ""
)

data class AyahItem(
    val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val textArabic: String,
    val primaryTranslation: String,
    val secondaryTranslation: String? = null,
    val tafsirText: String? = null,
    val juz: Int = 1,
    val page: Int = 1,
    val hizbQuarter: Int = 1,
    val ruku: Int = 1,
    val hasSajda: Boolean = false,
    val words: List<WordMeaningItem> = emptyList()
)

data class TranslationEdition(
    val identifier: String,
    val name: String,
    val language: String,
    val author: String
)

data class TafsirEdition(
    val identifier: String,
    val nameEn: String,
    val nameAr: String,
    val language: String
)

enum class ReciterAudioMode {
    AYAH_BY_AYAH,
    FULL_SURAH
}

data class ReciterEdition(
    val identifier: String,
    val everyAyahFolder: String,
    val nameEn: String,
    val nameAr: String,
    val style: String,
    val kbps: Int,
    val audioMode: ReciterAudioMode = ReciterAudioMode.AYAH_BY_AYAH,
    val mp3QuranServer: String? = null,
    val cdnEditionId: String? = null,
    val cdnBitrate: Int = 128,
    val rewayaAr: String = "حفص عن عاصم",
    val rewayaEn: String = "Hafs 'an Asim",
    val availableSurahs: Set<Int>? = null
)

data class ThematicVerseRef(
    val surahNumber: Int,
    val ayahNumber: Int,
    val titleEn: String,
    val titleAr: String,
    val arabicSnippet: String,
    val translationSnippet: String
)

data class ThematicTopic(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val verses: List<ThematicVerseRef>
)

data class BookmarkItem(
    val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val arabicPreview: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class SearchHit(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val matchedText: String,
    val isArabicMatch: Boolean
)

data class HifzSurahProgress(
    val surahNumber: Int,
    val memorizedAyahs: Int,
    val totalAyahs: Int,
    val lastReviewedAt: Long,
    val nextReviewDueAt: Long,
    val masteryStage: Int // 1 = New, 2 = Reviewing, 3 = Solid
)

data class DownloadedAudioInfo(
    val reciterId: String,
    val surahNumber: Int,
    val ayahCount: Int,
    val sizeBytes: Long,
    val downloadedAt: Long
)
