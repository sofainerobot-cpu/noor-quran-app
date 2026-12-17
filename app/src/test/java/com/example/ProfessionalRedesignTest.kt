package com.example

import com.example.model.SearchNormalize
import com.example.data.local.UserSettings
import com.example.model.AdhkarCategory
import com.example.model.AdhkarData
import com.example.prayer.AsrMadhab
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerLocationsCatalog
import com.example.update.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ProfessionalRedesignTest {

    private fun minutes(hhmm: String): Int {
        val parts = hhmm.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }

    private fun calendar(tz: String, year: Int, month: Int, day: Int): Calendar =
        Calendar.getInstance(TimeZone.getTimeZone(tz)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun searchNormalize_findsAsmaAllahWithAndWithoutArticleAndTashkeel() {
        assertTrue(SearchNormalize.matches("القدوس", "الْقُدُّوسُ"))
        assertTrue(SearchNormalize.matches("قدوس", "الْقُدُّوسُ"))
        assertTrue(SearchNormalize.matches("الرحمن", "ٱلرَّحْمَٰن"))
        assertFalse(SearchNormalize.matches("القدوس", "الملك"))
    }

    @Test
    fun offlinePrayer_algiers_orderedTimes() {
        val cal = calendar("Africa/Algiers", 2026, 12, 17)
        val t = PrayerLocationsCatalog.computeOfflineFallback(
            36.7538, 3.0588, "Algiers",
            PrayerCalculationMethod.MWL, AsrMadhab.STANDARD, cal
        )
        assertTrue(minutes(t.fajr) < minutes(t.sunrise))
        assertTrue(minutes(t.sunrise) < minutes(t.dhuhr))
        assertTrue(minutes(t.dhuhr) < minutes(t.asr))
        assertTrue(minutes(t.asr) < minutes(t.maghrib))
        assertTrue(minutes(t.maghrib) < minutes(t.isha))
    }

    @Test
    fun offlinePrayer_hanafiAsrIsLaterThanStandard() {
        val cal = calendar("Africa/Algiers", 2026, 12, 17)
        val standard = PrayerLocationsCatalog.computeOfflineFallback(
            36.7538, 3.0588, "Algiers",
            PrayerCalculationMethod.MWL, AsrMadhab.STANDARD, cal
        )
        val hanafi = PrayerLocationsCatalog.computeOfflineFallback(
            36.7538, 3.0588, "Algiers",
            PrayerCalculationMethod.MWL, AsrMadhab.HANAFI, cal
        )
        assertTrue(minutes(hanafi.asr) > minutes(standard.asr))
        assertEquals(standard.fajr, hanafi.fajr)
        assertEquals(standard.maghrib, hanafi.maghrib)
    }

    @Test
    fun offlinePrayer_isnaFajrLaterThanMwl_andMakkahIshaIsMaghribPlus90() {
        val cal = calendar("Africa/Algiers", 2026, 12, 17)
        val mwl = PrayerLocationsCatalog.computeOfflineFallback(
            36.7538, 3.0588, "Algiers",
            PrayerCalculationMethod.MWL, AsrMadhab.STANDARD, cal
        )
        val isna = PrayerLocationsCatalog.computeOfflineFallback(
            36.7538, 3.0588, "Algiers",
            PrayerCalculationMethod.ISNA, AsrMadhab.STANDARD, cal
        )
        assertTrue(minutes(isna.fajr) > minutes(mwl.fajr))
        assertTrue(minutes(isna.isha) < minutes(mwl.isha))

        val makkah = PrayerLocationsCatalog.computeOfflineFallback(
            21.4225, 39.8262, "Makkah",
            PrayerCalculationMethod.MAKKAH, AsrMadhab.STANDARD,
            calendar("Asia/Riyadh", 2026, 12, 17)
        )
        assertEquals(90, minutes(makkah.isha) - minutes(makkah.maghrib))
    }

    @Test
    fun offlinePrayer_highLatitudeSummer_stillProducesOrderedFajrAndIsha() {
        // Tromsø in June: the sun never reaches the MWL Fajr/Isha angles.
        val t = PrayerLocationsCatalog.computeOfflineFallback(
            69.6492, 18.9553, "Tromso",
            PrayerCalculationMethod.MWL, AsrMadhab.STANDARD,
            calendar("Europe/Oslo", 2026, 6, 21)
        )
        assertTrue(t.fajr.contains(":"))
        assertTrue(t.isha.contains(":"))
        assertTrue(minutes(t.fajr) < minutes(t.sunrise))
        assertTrue(minutes(t.isha) > minutes(t.maghrib))
    }

    @Test
    fun calculationMethod_unknownNameFallsBackToMwl() {
        assertEquals(PrayerCalculationMethod.MWL, PrayerCalculationMethod.fromName(null))
        assertEquals(PrayerCalculationMethod.MWL, PrayerCalculationMethod.fromName("NOPE"))
        assertEquals(PrayerCalculationMethod.EGYPTIAN, PrayerCalculationMethod.fromName("EGYPTIAN"))
        assertEquals(AsrMadhab.STANDARD, AsrMadhab.fromName(null))
        assertEquals(AsrMadhab.HANAFI, AsrMadhab.fromName("HANAFI"))
    }

    @Test
    fun personalData_defaultsAreEmptyAndSafe() {
        val settings = UserSettings()
        assertTrue(settings.searchHistory.isEmpty())
        assertTrue(settings.favoriteAdhkarIds.isEmpty())
        assertTrue(settings.recentSurahs.isEmpty())
        assertEquals(0, settings.prayersDoneMaskToday)
    }

    @Test
    fun adhkarCatalog_allCategoriesPresentWithUniqueIdsAndPositiveTargets() {
        val ids = AdhkarData.items.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        AdhkarCategory.entries.forEach { category ->
            assertTrue(AdhkarData.items.any { it.category == category })
        }
        assertTrue(AdhkarData.items.all { it.targetCount > 0 && it.textArabic.isNotBlank() })
    }

    @Test
    fun updateApkUrl_onlyGitHubHttpsAllowed() {
        assertTrue(AppUpdateChecker.isAllowedApkUrl(AppUpdateChecker.APK_URL))
        assertTrue(
            AppUpdateChecker.isAllowedApkUrl(
                "https://release-assets.githubusercontent.com/x/noor-quran.apk"
            )
        )
        assertFalse(AppUpdateChecker.isAllowedApkUrl("https://evil.example.com/noor-quran.apk"))
        assertFalse(AppUpdateChecker.isAllowedApkUrl("http://github.com/x/noor-quran.apk"))
        assertFalse(AppUpdateChecker.isAllowedApkUrl("not a url"))
    }
}

class AdhanIdempotencyTest {
    @org.junit.Test fun samePrayerSameDayPlaysOnce() {
        val now = 1_700_000_000_000L
        val key = com.example.prayer.AdhanIdempotency.keyFor(205, now)
        org.junit.Assert.assertTrue(
            com.example.prayer.AdhanIdempotency.shouldPlay(null, 0L, key, now))
        org.junit.Assert.assertFalse(
            com.example.prayer.AdhanIdempotency.shouldPlay(key, now, key, now + 4_000L))
        org.junit.Assert.assertFalse(
            com.example.prayer.AdhanIdempotency.shouldPlay(key, now, key, now + 3_600_000L))
    }
    @org.junit.Test fun differentPrayerOrDayPlays() {
        val now = 1_700_000_000_000L
        val isha = com.example.prayer.AdhanIdempotency.keyFor(205, now)
        val fajr = com.example.prayer.AdhanIdempotency.keyFor(201, now)
        val tomorrow = com.example.prayer.AdhanIdempotency.keyFor(205, now + 86_400_000L)
        org.junit.Assert.assertTrue(
            com.example.prayer.AdhanIdempotency.shouldPlay(isha, now, fajr, now + 60_000L))
        org.junit.Assert.assertTrue(
            com.example.prayer.AdhanIdempotency.shouldPlay(isha, now, tomorrow, now + 86_400_000L))
        org.junit.Assert.assertNotEquals(isha, tomorrow)
    }
}
