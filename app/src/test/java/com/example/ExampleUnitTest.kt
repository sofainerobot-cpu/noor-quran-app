package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.local.UserSettings
import com.example.model.AccentStyle
import com.example.model.AdhkarCategory
import com.example.model.AdhkarData
import com.example.model.AsmaUlHusnaData
import com.example.model.DailyHadithCatalog
import com.example.model.KhatmahHelper
import com.example.model.KidsSurahsCatalog
import com.example.model.MushafPageStyle
import com.example.model.ProphetsData
import com.example.model.QuranCatalog
import com.example.model.RuqyahData
import com.example.model.TajweedLessonsData
import com.example.model.TajweedParser
import com.example.model.TasbihCatalog
import com.example.model.ThematicCatalog
import com.example.model.WordDictionary
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.PrayerLocationsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import java.util.TimeZone

class ExampleUnitTest {
    @Test
    fun quranCatalog_hasAll114SurahsAnd6236Ayahs() {
        assertEquals(114, QuranCatalog.surahs.size)
        assertEquals(30, QuranCatalog.juzList.size)
        val totalAyahs = QuranCatalog.surahs.sumOf { it.ayahCount }
        assertEquals(6236, totalAyahs)
        val lastSurah = QuranCatalog.getSurah(114)
        assertEquals(6236, lastSurah.startGlobalAyah + lastSurah.ayahCount - 1)
    }

    @Test
    fun recitersAndAudioUrls_areValidForOver100Reciters() {
        assertTrue(QuranCatalog.reciters.size >= 100)
        assertEquals(QuranCatalog.reciters.size, QuranCatalog.reciters.map { it.identifier }.toSet().size)
        assertTrue(QuranCatalog.reciters.all { it.nameAr.isNotBlank() && it.nameEn.isNotBlank() })

        val url = QuranCatalog.audioUrlForAyah("ar.alafasy", 2, 255)
        assertEquals("https://everyayah.com/data/Alafasy_128kbps/002255.mp3", url)
        val sudaisUrl = QuranCatalog.audioUrlForAyah("ar.sudais", 1, 1)
        assertTrue(sudaisUrl.contains("001001.mp3"))

        val fullSurahReciters = QuranCatalog.reciters.filter { !it.mp3QuranServer.isNullOrBlank() }
        assertTrue(fullSurahReciters.size >= 50)
        fullSurahReciters.forEach { rec ->
            val fullUrls = QuranCatalog.fullSurahUrls(rec.identifier, 1)
            assertTrue("Missing full surah URL for ${rec.identifier}", fullUrls.any { it.startsWith("https://") })
        }

        QuranCatalog.reciters.forEach { rec ->
            val candidates = QuranCatalog.candidateAudioUrlsForAyah(rec.identifier, 1, 1)
            assertTrue("Missing fallback audio URL for ${rec.identifier}", candidates.isNotEmpty())
        }
        assertTrue(QuranCatalog.estimatedSurahSizeBytes(2, "ar.alafasy") > 0L)
    }

    @Test
    fun jumpToAyah_parsesLatinAndArabicNumerals() {
        assertEquals(2 to 255, QuranCatalog.parseJumpToAyah("2:255"))
        assertEquals(2 to 255, QuranCatalog.parseJumpToAyah("٢:٢٥٥"))
        assertEquals(null, QuranCatalog.parseJumpToAyah("2:999"))
        assertEquals(null, QuranCatalog.parseJumpToAyah("115:1"))
    }

    @Test
    fun tajweedParser_detectsRulesAndUsesCache() {
        val sample = "إِنَّا أَعْطَيْنَٰكَ ٱلْكَوْثَرَ قُلْ هُوَ ٱللَّهُ أَحَدٌ مَن يَعْمَلْ مِن بَعْدِ مِنْ شَرِّ ٱلضَّآلِّينَ"
        val annotated1 = TajweedParser.buildTajweedAnnotatedString(sample, Color.White, darkSurface = true)
        val annotated2 = TajweedParser.buildTajweedAnnotatedString(sample, Color.White, darkSurface = true)
        assertEquals(annotated1, annotated2)
        val distinctColors = annotated1.spanStyles.map { it.item.color }.toSet()
        assertTrue(distinctColors.size >= 3)
        assertTrue(TajweedLessonsData.lessons.size >= 6)
        assertTrue(TajweedLessonsData.quizQuestions.size >= 5)
    }

    @Test
    fun adhkarProphetsAndWordDictionary_arePopulated() {
        AdhkarCategory.entries.forEach { cat ->
            assertTrue(AdhkarData.items.any { it.category == cat })
        }
        assertTrue(ProphetsData.stories.size >= 15)
        assertTrue(ProphetsData.stories.all { it.relatedVerses.isNotEmpty() })
        assertNotNull(WordDictionary.lookup("ٱللَّهُ"))
    }

    @Test
    fun prayerQiblaAndOfflineFallback_computeSensibleValues() {
        val bearingCairo = PrayerLocationsCatalog.calculateQiblaBearing(30.0444, 31.2357)
        assertTrue(bearingCairo in 125.0..145.0)
        val offline = PrayerLocationsCatalog.computeOfflineFallback(30.0444, 31.2357, "Cairo")
        assertTrue(offline.fajr.contains(":"))
        assertTrue(offline.maghrib.contains(":"))
        assertTrue(PrayerLocationsCatalog.countries.size >= 190)
        assertTrue(PrayerLocationsCatalog.cities.size >= 250)
    }

    @Test
    fun prayerCatalog_strictlyExcludesIsraelEverywhere() {
        assertFalse(PrayerLocationsCatalog.countries.any {
            it.code.equals("IL", ignoreCase = true) ||
                it.nameEn.contains("israel", ignoreCase = true) ||
                it.nameAr.contains("إسرائيل") ||
                it.nameAr.contains("اسرائيل")
        })
        assertFalse(PrayerLocationsCatalog.cities.any {
            it.countryCode.equals("IL", ignoreCase = true) ||
                it.countryEn.contains("israel", ignoreCase = true) ||
                it.countryAr.contains("إسرائيل") ||
                it.countryAr.contains("اسرائيل")
        })
        assertTrue(PrayerLocationsCatalog.isBlockedRegion("IL", "Israel", "إسرائيل"))
        val ilLocaleFallback = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale(
            tz = TimeZone.getTimeZone("Asia/Jerusalem"),
            locale = Locale("en", "IL")
        )
        assertFalse(ilLocaleFallback.countryCode.equals("IL", ignoreCase = true))
    }

    @Test
    fun prayerAutoDetection_adaptsToTimezoneAndLocale() {
        val cairo = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale(
            tz = TimeZone.getTimeZone("Africa/Cairo"),
            locale = Locale("ar", "EG")
        )
        assertEquals("Cairo", cairo.cityEn)

        val london = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale(
            tz = TimeZone.getTimeZone("Europe/London"),
            locale = Locale("en", "GB")
        )
        assertEquals("London", london.cityEn)

        val newYork = PrayerLocationsCatalog.detectCityFromTimezoneAndLocale(
            tz = TimeZone.getTimeZone("America/New_York"),
            locale = Locale("en", "US")
        )
        assertEquals("New York", newYork.cityEn)
    }

    @Test
    fun ruqyah99NamesHadithTasbihKhatmahKidsAndHijri_areComplete() {
        assertTrue(RuqyahData.items.size >= 10)
        assertTrue(RuqyahData.items.any { it.surahNumber == 1 })
        assertEquals(99, AsmaUlHusnaData.names.size)
        assertEquals((1..99).toList(), AsmaUlHusnaData.names.map { it.number })
        assertTrue(DailyHadithCatalog.hadiths.size >= 10)
        assertTrue(DailyHadithCatalog.hadithOfDay().textAr.isNotBlank())
        assertTrue(TasbihCatalog.presets.size >= 5)
        assertEquals(21, KhatmahHelper.dailyPagesForPlan(30))
        assertEquals(1, KhatmahHelper.juzForPage(1))
        assertEquals(30, KhatmahHelper.juzForPage(604))
        assertTrue(KidsSurahsCatalog.surahs.size >= 12)

        val hijri = HijriCalendarHelper.gregorianToHijri(2025, 3, 1)
        assertEquals(1446, hijri.year)
        assertEquals(9, hijri.month)
        assertEquals(1, hijri.day)
        assertTrue(HijriCalendarHelper.islamicEvents.size >= 8)
    }

    @Test
    fun signatureFeaturesPersonalizationAndSounds_areValid() {
        val defaults = UserSettings()
        assertFalse(defaults.pageTurnSoundEnabled)
        assertFalse(defaults.buttonClickSoundEnabled)
        assertTrue(defaults.adhanSoundEnabled)
        assertEquals(AccentStyle.EMERALD, defaults.accentStyle)
        assertEquals(MushafPageStyle.MADINAH, defaults.mushafPageStyle)

        assertEquals(18 to 1, QuranCatalog.findSurahOrAyahFromVoice("سورة الكهف"))
        assertEquals(2 to 255, QuranCatalog.findSurahOrAyahFromVoice("البقرة 255"))
        assertEquals(2 to 255, QuranCatalog.findSurahOrAyahFromVoice("2:255"))
        assertEquals(36 to 1, QuranCatalog.findSurahOrAyahFromVoice("Surah Ya-Sin"))

        assertEquals(81, ThematicCatalog.ayahForTimeOfDay(7).verse.surahNumber)
        assertEquals(13, ThematicCatalog.ayahForTimeOfDay(13).verse.surahNumber)
        assertEquals(20, ThematicCatalog.ayahForTimeOfDay(18).verse.surahNumber)
        assertEquals(73, ThematicCatalog.ayahForTimeOfDay(23).verse.surahNumber)
        assertTrue(ThematicCatalog.randomCuratedVerse().arabicSnippet.isNotBlank())
    }
}
