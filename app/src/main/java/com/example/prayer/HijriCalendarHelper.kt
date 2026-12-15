package com.example.prayer

import kotlin.math.floor

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int
)

data class IslamicEventItem(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

object HijriCalendarHelper {

    private val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val monthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun monthNameAr(month: Int): String = monthsAr[(month - 1).coerceIn(0, 11)]
    fun monthNameEn(month: Int): String = monthsEn[(month - 1).coerceIn(0, 11)]

    val islamicEvents = listOf(
        IslamicEventItem(1, 1, "رأس السنة الهجرية", "Islamic New Year", "بداية العام الهجري الجديد وهجرة النبي ﷺ", "First day of Muharram and the Hijri calendar year"),
        IslamicEventItem(1, 10, "يوم عاشوراء", "Day of Ashura", "صيامه يكفر السنة الماضية، وفيه نجا الله موسى عليه السلام", "Recommended fast expiating the past year's minor sins"),
        IslamicEventItem(3, 12, "شهر ربيع الأول (الهجرة النبوية)", "Rabi' al-Awwal Milestone", "ذكرى الهجرة وبناء المسجد النبوي بالمدينة", "Commemorating the Prophetic Hijrah and Madinah masjid"),
        IslamicEventItem(7, 27, "ذكرى الإسراء والمعراج", "Isra' and Mi'raj", "ليلة أُسرِيَ بالنبي ﷺ وفرضت الصلوات الخمس", "Night Journey when the five daily prayers were prescribed"),
        IslamicEventItem(8, 15, "ليلة النصف من شعبان", "Mid-Sha'ban", "الاستعداد الروحي لاستقبال شهر رمضان المبارك", "Spiritual preparation ahead of the blessed month of Ramadan"),
        IslamicEventItem(9, 1, "بداية شهر رمضان المبارك", "Start of Ramadan", "شهر الصيام والقيام وتلاوة القرآن الكريم", "The blessed month of fasting, Taraweeh, and Quran"),
        IslamicEventItem(9, 27, "العشر الأواخر وليلة القدر", "Laylat al-Qadr (Last 10 Nights)", "خير من ألف شهر، في الوتر من العشر الأواخر", "The Night of Decree, better than a thousand months"),
        IslamicEventItem(10, 1, "عيد الفطر المبارك", "Eid al-Fitr", "يوم الفرح والشكر وزكاة الفطر وصلاة العيد", "Festival of breaking the fast after Ramadan"),
        IslamicEventItem(12, 9, "يوم عرفة", "Day of Arafah", "أعظم أيام السنة، صيامه لغير الحاج يكفر سنتين", "Greatest day of Hajj; fasting expiates two years of sins"),
        IslamicEventItem(12, 10, "عيد الأضحى المبارك", "Eid al-Adha", "يوم النحر والتكبير وأيام التشريق المباركة", "Festival of Sacrifice and remembrance of Prophet Ibrahim")
    )

    fun daysInHijriMonth(year: Int, month: Int): Int {
        // Odd months have 30 days, even have 29; 12th month has 30 in leap years
        if (month % 2 == 1) return 30
        if (month == 12 && isHijriLeapYear(year)) return 30
        return 29
    }

    fun isHijriLeapYear(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    /**
     * Standard Kuwaiti / Tabular Hijri conversion accurate within +/- 1 day offline.
     */
    fun gregorianToHijri(gYear: Int, gMonth: Int, gDay: Int): HijriDate {
        val m = if (gMonth > 2) gMonth else gMonth + 12
        val y = if (gMonth > 2) gYear else gYear - 1
        val a = floor(y / 100.0).toInt()
        val b = 2 - a + floor(a / 4.0).toInt()
        val jd = floor(365.25 * (y + 4716)).toInt() +
            floor(30.6001 * (m + 1)).toInt() + gDay + b - 1524

        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) *
            (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) *
            (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) *
            (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) *
            (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30
        return HijriDate(hYear, hMonth.coerceIn(1, 12), hDay.coerceIn(1, 30))
    }

    fun startDayOfWeekForHijriMonth(hYear: Int, hMonth: Int): Int {
        // Returns 0 = Sunday .. 6 = Saturday
        val jd = hijriToJulianDay(hYear, hMonth, 1)
        return ((jd + 1) % 7 + 7) % 7
    }

    private fun hijriToJulianDay(year: Int, month: Int, day: Int): Int {
        return day + floor(29.5 * (month - 1)).toInt() + (year - 1) * 354 +
            floor((3 + 11 * year) / 30.0).toInt() + 1948439
    }
}
