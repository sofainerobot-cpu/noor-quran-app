package com.example.prayer

/**
 * Prayer-time calculation conventions. Angles are the well-known published
 * values for each authority (Fajr / Isha solar depression angles); [apiMethod]
 * is the matching Aladhan API method id so online and offline times use the
 * same convention. Makkah (Umm al-Qura) Isha is a fixed interval after Maghrib
 * instead of an angle.
 */
enum class PrayerCalculationMethod(
    val apiMethod: Int,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int?,
    val labelAr: String,
    val labelEn: String
) {
    MWL(3, 18.0, 17.0, null, "رابطة العالم الإسلامي", "Muslim World League"),
    ISNA(2, 15.0, 15.0, null, "أمريكا الشمالية (ISNA)", "North America (ISNA)"),
    EGYPTIAN(5, 19.5, 17.5, null, "الهيئة المصرية العامة للمساحة", "Egyptian General Authority"),
    MAKKAH(4, 18.5, 0.0, 90, "أم القرى — مكة المكرمة", "Umm al-Qura, Makkah"),
    KARACHI(1, 18.0, 18.0, null, "جامعة العلوم الإسلامية — كراتشي", "Univ. of Islamic Sciences, Karachi"),
    DIYANET(13, 18.0, 17.0, null, "الشؤون الدينية التركية", "Turkey (Diyanet)"),
    UOIF(12, 12.0, 12.0, null, "اتحاد المنظمات الإسلامية — فرنسا", "France (UOIF)"),
    SINGAPORE(11, 20.0, 18.0, null, "سنغافورة", "Singapore");

    companion object {
        fun fromName(name: String?): PrayerCalculationMethod =
            entries.firstOrNull { it.name == name } ?: MWL
    }
}

/** Asr shadow factor: 1 for Maliki/Shafi'i/Hanbali, 2 for Hanafi. */
enum class AsrMadhab(
    val shadowFactor: Double,
    val apiSchool: Int,
    val labelAr: String,
    val labelEn: String
) {
    STANDARD(1.0, 0, "الجمهور (مالكي، شافعي، حنبلي)", "Standard (Maliki, Shafi'i, Hanbali)"),
    HANAFI(2.0, 1, "حنفي", "Hanafi");

    companion object {
        fun fromName(name: String?): AsrMadhab =
            entries.firstOrNull { it.name == name } ?: STANDARD
    }
}
