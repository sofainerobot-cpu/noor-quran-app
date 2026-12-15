package com.example.prayer

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class CityOption(
    val cityAr: String,
    val cityEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double
)

data class PrayerTimesResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDateAr: String,
    val hijriDateEn: String,
    val gregorianDate: String,
    val cityLabel: String,
    val isFromApi: Boolean
)

object PrayerLocationsCatalog {
    val cities = listOf(
        CityOption("الجزائر", "Algiers", "الجزائر", "Algeria", 36.7538, 3.0588),
        CityOption("وهران", "Oran", "الجزائر", "Algeria", 35.6971, -0.6308),
        CityOption("قسنطينة", "Constantine", "الجزائر", "Algeria", 36.3650, 6.6147),
        CityOption("القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357),
        CityOption("الإسكندرية", "Alexandria", "مصر", "Egypt", 31.2001, 29.9187),
        CityOption("الرباط", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416),
        CityOption("الدار البيضاء", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898),
        CityOption("تونس", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815),
        CityOption("طرابلس", "Tripoli", "ليبيا", "Libya", 32.8872, 13.1913),
        CityOption("الخرطوم", "Khartoum", "السودان", "Sudan", 15.5007, 32.5599),
        CityOption("نواكشوط", "Nouakchott", "موريتانيا", "Mauritania", 18.0735, -15.9582),
        CityOption("مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.4225, 39.8262),
        CityOption("المدينة المنورة", "Madinah", "السعودية", "Saudi Arabia", 24.4672, 39.6111),
        CityOption("الرياض", "Riyadh", "السعودية", "Saudi Arabia", 24.7136, 46.6753),
        CityOption("جدة", "Jeddah", "السعودية", "Saudi Arabia", 21.4858, 39.1925),
        CityOption("عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284),
        CityOption("القدس", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137),
        CityOption("بيروت", "Beirut", "لبنان", "Lebanon", 33.8938, 35.5018),
        CityOption("دمشق", "Damascus", "سوريا", "Syria", 33.5138, 36.2765),
        CityOption("بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661),
        CityOption("صنعاء", "Sana'a", "اليمن", "Yemen", 15.3694, 44.1910),
        CityOption("دبي", "Dubai", "الإمارات", "UAE", 25.2048, 55.2708),
        CityOption("أبوظبي", "Abu Dhabi", "الإمارات", "UAE", 24.4539, 54.3773),
        CityOption("الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310),
        CityOption("الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774),
        CityOption("مسقط", "Muscat", "عُمان", "Oman", 23.5880, 58.3829),
        CityOption("المنامة", "Manama", "البحرين", "Bahrain", 26.2285, 50.5860),
        CityOption("إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784),
        CityOption("أنقرة", "Ankara", "تركيا", "Turkey", 39.9334, 32.8597),
        CityOption("كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011),
        CityOption("لاهور", "Lahore", "باكستان", "Pakistan", 31.5204, 74.3587),
        CityOption("دكا", "Dhaka", "بنغلاديش", "Bangladesh", 23.8103, 90.4125),
        CityOption("كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869),
        CityOption("جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456),
        CityOption("سنغافورة", "Singapore", "سنغافورة", "Singapore", 1.3521, 103.8198),
        CityOption("لندن", "London", "المملكة المتحدة", "UK", 51.5072, -0.1276),
        CityOption("باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522),
        CityOption("بروكسل", "Brussels", "بلجيكا", "Belgium", 50.8503, 4.3517),
        CityOption("أمستردام", "Amsterdam", "هولندا", "Netherlands", 52.3676, 4.9041),
        CityOption("برلين", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050),
        CityOption("مدريد", "Madrid", "إسبانيا", "Spain", 40.4168, -3.7038),
        CityOption("نيويورك", "New York", "الولايات المتحدة", "USA", 40.7128, -74.0060),
        CityOption("شيكاغو", "Chicago", "الولايات المتحدة", "USA", 41.8781, -87.6298),
        CityOption("لوس أنجلوس", "Los Angeles", "الولايات المتحدة", "USA", 34.0522, -118.2437),
        CityOption("تورونتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832),
        CityOption("سيدني", "Sydney", "أستراليا", "Australia", -33.8688, 151.2093)
    )

    /**
     * Automatically infers a realistic initial city from device TimeZone ID / Locale
     * without ever hardcoding Makkah as a blind default.
     */
    fun detectCityFromTimezoneAndLocale(
        tz: TimeZone = TimeZone.getDefault(),
        locale: Locale = Locale.getDefault()
    ): CityOption {
        val tzId = tz.id
        val tzCityMap = mapOf(
            "Africa/Algiers" to "Algiers",
            "Africa/Cairo" to "Cairo",
            "Africa/Casablanca" to "Casablanca",
            "Africa/Tunis" to "Tunis",
            "Africa/Tripoli" to "Tripoli",
            "Africa/Khartoum" to "Khartoum",
            "Africa/Nouakchott" to "Nouakchott",
            "Asia/Riyadh" to "Riyadh",
            "Asia/Dubai" to "Dubai",
            "Asia/Qatar" to "Doha",
            "Asia/Kuwait" to "Kuwait City",
            "Asia/Muscat" to "Muscat",
            "Asia/Bahrain" to "Manama",
            "Asia/Amman" to "Amman",
            "Asia/Jerusalem" to "Jerusalem",
            "Asia/Gaza" to "Jerusalem",
            "Asia/Hebron" to "Jerusalem",
            "Asia/Beirut" to "Beirut",
            "Asia/Damascus" to "Damascus",
            "Asia/Baghdad" to "Baghdad",
            "Asia/Aden" to "Sana'a",
            "Europe/Istanbul" to "Istanbul",
            "Asia/Istanbul" to "Istanbul",
            "Asia/Karachi" to "Karachi",
            "Asia/Dhaka" to "Dhaka",
            "Asia/Kuala_Lumpur" to "Kuala Lumpur",
            "Asia/Jakarta" to "Jakarta",
            "Asia/Singapore" to "Singapore",
            "Europe/London" to "London",
            "Europe/Paris" to "Paris",
            "Europe/Brussels" to "Brussels",
            "Europe/Amsterdam" to "Amsterdam",
            "Europe/Berlin" to "Berlin",
            "Europe/Madrid" to "Madrid",
            "America/New_York" to "New York",
            "America/Chicago" to "Chicago",
            "America/Los_Angeles" to "Los Angeles",
            "America/Toronto" to "Toronto",
            "Australia/Sydney" to "Sydney"
        )

        tzCityMap[tzId]?.let { targetEn ->
            cities.firstOrNull { it.cityEn == targetEn }?.let { return it }
        }

        // Match by country from Locale if available
        val localeCountry = locale.country
        val countryMap = mapOf(
            "DZ" to "Algiers", "EG" to "Cairo", "MA" to "Casablanca", "TN" to "Tunis",
            "LY" to "Tripoli", "SA" to "Riyadh", "AE" to "Dubai", "QA" to "Doha",
            "KW" to "Kuwait City", "OM" to "Muscat", "BH" to "Manama", "JO" to "Amman",
            "PS" to "Jerusalem", "LB" to "Beirut", "SY" to "Damascus", "IQ" to "Baghdad",
            "YE" to "Sana'a", "SD" to "Khartoum", "TR" to "Istanbul", "PK" to "Karachi",
            "BD" to "Dhaka", "MY" to "Kuala Lumpur", "ID" to "Jakarta", "GB" to "London",
            "FR" to "Paris", "DE" to "Berlin", "BE" to "Brussels", "NL" to "Amsterdam",
            "ES" to "Madrid", "US" to "New York", "CA" to "Toronto", "AU" to "Sydney"
        )
        countryMap[localeCountry]?.let { targetEn ->
            cities.firstOrNull { it.cityEn == targetEn }?.let { return it }
        }

        // Match closest longitude based on UTC offset (15 degrees per hour)
        val offsetHours = tz.rawOffset / 3_600_000.0
        val estimatedLon = offsetHours * 15.0
        return cities.minByOrNull { abs(it.longitude - estimatedLon) } ?: cities.first()
    }

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LON = 39.8262

    fun calculateQiblaBearing(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    fun distanceToMakkahKm(lat: Double, lon: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (r * c).toInt()
    }

    /**
     * Offline astronomical approximation (Muslim World League 18°/17°) when device has no internet.
     */
    fun computeOfflineFallback(lat: Double, lon: Double, cityLabel: String): PrayerTimesResult {
        val cal = Calendar.getInstance()
        val tzHours = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3_600_000.0
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = (2.0 * PI / 365.0) * (dayOfYear - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma)

        val dhuhrHours = 12.0 + tzHours - lon / 15.0 - eqTime / 60.0

        fun hourAngle(angleDeg: Double): Double {
            val latRad = Math.toRadians(lat)
            val zenithRad = Math.toRadians(angleDeg)
            val cosHa = (cos(zenithRad) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
            val clamped = cosHa.coerceIn(-0.999, 0.999)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        val sunriseDiff = hourAngle(90.833)
        val fajrDiff = hourAngle(108.0)
        val ishaDiff = hourAngle(107.0)
        val asrAlt = atan2(1.0, 1.0 + tan(abs(Math.toRadians(lat) - decl)))
        val asrZenith = 90.0 - Math.toDegrees(asrAlt)
        val asrDiff = hourAngle(asrZenith)

        fun fmt(hours: Double): String {
            val totalMin = ((hours * 60.0).toInt() % 1440 + 1440) % 1440
            val h = totalMin / 60
            val m = totalMin % 60
            return String.format(Locale.US, "%02d:%02d", h, m)
        }

        val gDate = String.format(
            Locale.US,
            "%02d-%02d-%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR)
        )
        val hijri = HijriCalendarHelper.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )

        return PrayerTimesResult(
            fajr = fmt(dhuhrHours - fajrDiff),
            sunrise = fmt(dhuhrHours - sunriseDiff),
            dhuhr = fmt(dhuhrHours + 0.03),
            asr = fmt(dhuhrHours + asrDiff),
            maghrib = fmt(dhuhrHours + sunriseDiff + 0.02),
            isha = fmt(dhuhrHours + ishaDiff),
            hijriDateAr = "${hijri.day} ${HijriCalendarHelper.monthNameAr(hijri.month)} ${hijri.year} هـ",
            hijriDateEn = "${hijri.day} ${HijriCalendarHelper.monthNameEn(hijri.month)} ${hijri.year} AH",
            gregorianDate = gDate,
            cityLabel = cityLabel,
            isFromApi = false
        )
    }
}
