package com.example.prayer

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class CityOption(
    val cityAr: String,
    val cityEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val countryCode: String = "",
    val divisionAr: String = "",
    val divisionEn: String = "",
    val divisionCode: String = ""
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

    val countries: List<CountryOption>
        get() = WorldCountriesData.countries

    val cities: List<CityOption> by lazy {
        (WorldCitiesArabAndAfrica.cities + WorldCitiesAsiaEuropeAmericas.cities)
            .filterNot { isBlockedRegion(it.countryCode, it.countryEn, it.countryAr) }
    }

    val citiesByCountryCode: Map<String, List<CityOption>> by lazy {
        cities.groupBy { it.countryCode.uppercase() }
    }

    val cachedDefaultDetectedCity: CityOption by lazy {
        detectCityFromTimezoneAndLocale()
    }

    fun isBlockedRegion(code: String?, countryEn: String?, countryAr: String?): Boolean {
        if (code.equals("IL", ignoreCase = true)) return true
        if (countryEn?.contains("israel", ignoreCase = true) == true) return true
        if (countryAr?.contains("إسرائيل") == true || countryAr?.contains("اسرائيل") == true) return true
        return false
    }

    fun citiesForCountry(countryCode: String): List<CityOption> {
        return citiesByCountryCode[countryCode.uppercase()] ?: emptyList()
    }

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
            "Asia/Gaza" to "Gaza",
            "Asia/Hebron" to "Hebron",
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
            "Europe/Rome" to "Rome",
            "America/New_York" to "New York",
            "America/Chicago" to "Chicago",
            "America/Los_Angeles" to "Los Angeles",
            "America/Toronto" to "Toronto",
            "Australia/Sydney" to "Sydney"
        )

        tzCityMap[tzId]?.let { targetEn ->
            cities.firstOrNull { it.cityEn == targetEn }?.let { return it }
        }

        // Match by country from Locale if available (remap IL -> PS Al-Quds)
        val rawCountry = locale.country.uppercase()
        val localeCountry = if (rawCountry == "IL") "PS" else rawCountry
        citiesByCountryCode[localeCountry]?.firstOrNull()?.let { return it }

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
     * Offline astronomical calculation (NOAA solar approximation) used when
     * the device has no internet. Uses the same convention the user selected
     * for the online API: Fajr/Isha angles from [method] (Makkah Isha is a
     * fixed interval after Maghrib) and the Asr shadow factor from [madhab].
     * At high latitudes, where the sun never reaches the Fajr/Isha angle, the
     * angle-based portion-of-night rule is applied instead of clamping.
     */
    fun computeOfflineFallback(
        lat: Double,
        lon: Double,
        cityLabel: String,
        method: PrayerCalculationMethod = PrayerCalculationMethod.MWL,
        madhab: AsrMadhab = AsrMadhab.STANDARD,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerTimesResult {
        val cal = calendar
        val tzHours = cal.timeZone.getOffset(cal.timeInMillis) / 3_600_000.0
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = (2.0 * PI / 365.0) * (dayOfYear - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma)

        val dhuhrHours = 12.0 + tzHours - lon / 15.0 - eqTime / 60.0

        /** Hours from solar noon for a zenith angle, or null if the sun never reaches it today. */
        fun hourAngleOrNull(zenithDeg: Double): Double? {
            val latRad = Math.toRadians(lat)
            val zenithRad = Math.toRadians(zenithDeg)
            val cosHa = (cos(zenithRad) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
            if (cosHa < -1.0 || cosHa > 1.0) return null
            return Math.toDegrees(acos(cosHa)) / 15.0
        }

        fun hourAngle(zenithDeg: Double): Double =
            hourAngleOrNull(zenithDeg) ?: (Math.toDegrees(acos(0.999)) / 15.0)

        val sunriseDiff = hourAngle(90.833)
        val sunriseHours = dhuhrHours - sunriseDiff
        val maghribHours = dhuhrHours + sunriseDiff + 0.02
        // Night length for the high-latitude portion-of-night rule.
        val nightHours = (24.0 - 2.0 * sunriseDiff).coerceAtLeast(0.0)

        val fajrHours = hourAngleOrNull(90.0 + method.fajrAngle)
            ?.let { dhuhrHours - it }
            ?: (sunriseHours - (method.fajrAngle / 60.0) * nightHours)

        val ishaHours = method.ishaIntervalMinutes?.let { maghribHours + it / 60.0 }
            ?: hourAngleOrNull(90.0 + method.ishaAngle)
                ?.let { dhuhrHours + it }
            ?: (maghribHours + (method.ishaAngle / 60.0) * nightHours)

        val asrAlt = atan2(1.0, madhab.shadowFactor + tan(abs(Math.toRadians(lat) - decl)))
        val asrZenith = 90.0 - Math.toDegrees(asrAlt)
        val asrDiff = hourAngle(asrZenith)

        fun fmt(hours: Double): String {
            // Round to the nearest minute instead of truncating.
            val totalMin = ((kotlin.math.floor(hours * 60.0 + 0.5).toInt()) % 1440 + 1440) % 1440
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
            fajr = fmt(fajrHours),
            sunrise = fmt(sunriseHours),
            dhuhr = fmt(dhuhrHours + 0.03),
            asr = fmt(dhuhrHours + asrDiff),
            maghrib = fmt(maghribHours),
            isha = fmt(ishaHours),
            hijriDateAr = "${hijri.day} ${HijriCalendarHelper.monthNameAr(hijri.month)} ${hijri.year} هـ",
            hijriDateEn = "${hijri.day} ${HijriCalendarHelper.monthNameEn(hijri.month)} ${hijri.year} AH",
            gregorianDate = gDate,
            cityLabel = cityLabel,
            isFromApi = false
        )
    }
}
