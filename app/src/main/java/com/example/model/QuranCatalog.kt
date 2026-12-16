package com.example.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object QuranCatalog {

    private data class RawSurah(
        val number: Int,
        val nameArabic: String,
        val nameEnglish: String,
        val meaningEnglish: String,
        val meaningArabic: String,
        val ayahCount: Int,
        val isMakki: Boolean,
        val juzStart: Int
    )

    private val rawSurahs = listOf(
        RawSurah(1, "الفاتحة", "Al-Fatiha", "The Opening", "فاتحة الكتاب", 7, true, 1),
        RawSurah(2, "البقرة", "Al-Baqarah", "The Cow", "البقرة", 286, false, 1),
        RawSurah(3, "آل عمران", "Aal-E-Imran", "Family of Imran", "آل عمران", 200, false, 3),
        RawSurah(4, "النساء", "An-Nisa", "The Women", "النساء", 176, false, 4),
        RawSurah(5, "المائدة", "Al-Ma'idah", "The Table Spread", "المائدة", 120, false, 6),
        RawSurah(6, "الأنعام", "Al-An'am", "The Cattle", "الأنعام", 165, true, 7),
        RawSurah(7, "الأعراف", "Al-A'raf", "The Heights", "الأعراف", 206, true, 8),
        RawSurah(8, "الأنفال", "Al-Anfal", "The Spoils of War", "الأنفال", 75, false, 9),
        RawSurah(9, "التوبة", "At-Tawbah", "The Repentance", "التوبة", 129, false, 10),
        RawSurah(10, "يونس", "Yunus", "Jonah", "يونس", 109, true, 11),
        RawSurah(11, "هود", "Hud", "Hud", "هود", 123, true, 11),
        RawSurah(12, "يوسف", "Yusuf", "Joseph", "يوسف", 111, true, 12),
        RawSurah(13, "الرعد", "Ar-Ra'd", "The Thunder", "الرعد", 43, false, 13),
        RawSurah(14, "إبراهيم", "Ibrahim", "Abraham", "إبراهيم", 52, true, 13),
        RawSurah(15, "الحجر", "Al-Hijr", "The Rocky Tract", "الحجر", 99, true, 14),
        RawSurah(16, "النحل", "An-Nahl", "The Bee", "النحل", 128, true, 14),
        RawSurah(17, "الإسراء", "Al-Isra", "The Night Journey", "الإسراء", 111, true, 15),
        RawSurah(18, "الكهف", "Al-Kahf", "The Cave", "الكهف", 110, true, 15),
        RawSurah(19, "مريم", "Maryam", "Mary", "مريم", 98, true, 16),
        RawSurah(20, "طه", "Ta-Ha", "Ta-Ha", "طه", 135, true, 16),
        RawSurah(21, "الأنبياء", "Al-Anbiya", "The Prophets", "الأنبياء", 112, true, 17),
        RawSurah(22, "الحج", "Al-Hajj", "The Pilgrimage", "الحج", 78, false, 17),
        RawSurah(23, "المؤمنون", "Al-Mu'minun", "The Believers", "المؤمنون", 118, true, 18),
        RawSurah(24, "النور", "An-Nur", "The Light", "النور", 64, false, 18),
        RawSurah(25, "الفرقان", "Al-Furqan", "The Criterion", "الفرقان", 77, true, 18),
        RawSurah(26, "الشعراء", "Ash-Shu'ara", "The Poets", "الشعراء", 227, true, 19),
        RawSurah(27, "النمل", "An-Naml", "The Ant", "النمل", 93, true, 19),
        RawSurah(28, "القصص", "Al-Qasas", "The Stories", "القصص", 88, true, 20),
        RawSurah(29, "العنكبوت", "Al-Ankabut", "The Spider", "العنكبوت", 69, true, 20),
        RawSurah(30, "الروم", "Ar-Rum", "The Romans", "الروم", 60, true, 21),
        RawSurah(31, "لقمان", "Luqman", "Luqman", "لقمان", 34, true, 21),
        RawSurah(32, "السجدة", "As-Sajdah", "The Prostration", "السجدة", 30, true, 21),
        RawSurah(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", "الأحزاب", 73, false, 21),
        RawSurah(34, "سبأ", "Saba", "Sheba", "سبأ", 54, true, 22),
        RawSurah(35, "فاطر", "Fatir", "Originator", "فاطر", 45, true, 22),
        RawSurah(36, "يس", "Ya-Sin", "Ya Sin", "يس", 83, true, 22),
        RawSurah(37, "الصافات", "As-Saffat", "Those Who Set the Ranks", "الصافات", 182, true, 23),
        RawSurah(38, "ص", "Sad", "The Letter Sad", "ص", 88, true, 23),
        RawSurah(39, "الزمر", "Az-Zumar", "The Troops", "الزمر", 75, true, 23),
        RawSurah(40, "غافر", "Ghafir", "The Forgiver", "غافر", 85, true, 24),
        RawSurah(41, "فصلت", "Fussilat", "Explained in Detail", "فصلت", 54, true, 24),
        RawSurah(42, "الشورى", "Ash-Shuraa", "The Consultation", "الشورى", 53, true, 25),
        RawSurah(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", "الزخرف", 89, true, 25),
        RawSurah(44, "الدخان", "Ad-Dukhan", "The Smoke", "الدخان", 59, true, 25),
        RawSurah(45, "الجاثية", "Al-Jathiyah", "The Crouching", "الجاثية", 37, true, 25),
        RawSurah(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", "الأحقاف", 35, true, 26),
        RawSurah(47, "محمد", "Muhammad", "Muhammad", "محمد", 38, false, 26),
        RawSurah(48, "الفتح", "Al-Fath", "The Victory", "الفتح", 29, false, 26),
        RawSurah(49, "الحجرات", "Al-Hujurat", "The Rooms", "الحجرات", 18, false, 26),
        RawSurah(50, "ق", "Qaf", "The Letter Qaf", "ق", 45, true, 26),
        RawSurah(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", "الذاريات", 60, true, 26),
        RawSurah(52, "الطور", "At-Tur", "The Mount", "الطور", 49, true, 27),
        RawSurah(53, "النجم", "An-Najm", "The Star", "النجم", 62, true, 27),
        RawSurah(54, "القمر", "Al-Qamar", "The Moon", "القمر", 55, true, 27),
        RawSurah(55, "الرحمن", "Ar-Rahman", "The Beneficent", "الرحمن", 78, false, 27),
        RawSurah(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", "الواقعة", 96, true, 27),
        RawSurah(57, "الحديد", "Al-Hadid", "The Iron", "الحديد", 29, false, 27),
        RawSurah(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", "المجادلة", 22, false, 28),
        RawSurah(59, "الحشر", "Al-Hashr", "The Exile", "الحشر", 24, false, 28),
        RawSurah(60, "الممتحنة", "Al-Mumtahanah", "She That Is Examined", "الممتحنة", 13, false, 28),
        RawSurah(61, "الصف", "As-Saf", "The Ranks", "الصف", 14, false, 28),
        RawSurah(62, "الجمعة", "Al-Jumu'ah", "The Congregation", "الجمعة", 11, false, 28),
        RawSurah(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", "المنافقون", 11, false, 28),
        RawSurah(64, "التغابن", "At-Taghabun", "The Mutual Disillusion", "التغابن", 18, false, 28),
        RawSurah(65, "الطلاق", "At-Talaq", "The Divorce", "الطلاق", 12, false, 28),
        RawSurah(66, "التحريم", "At-Tahrim", "The Prohibition", "التحريم", 12, false, 28),
        RawSurah(67, "الملك", "Al-Mulk", "The Sovereignty", "الملك", 30, true, 29),
        RawSurah(68, "القلم", "Al-Qalam", "The Pen", "القلم", 52, true, 29),
        RawSurah(69, "الحاقة", "Al-Haqqah", "The Reality", "الحاقة", 52, true, 29),
        RawSurah(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", "المعارج", 44, true, 29),
        RawSurah(71, "نوح", "Nuh", "Noah", "نوح", 28, true, 29),
        RawSurah(72, "الجن", "Al-Jinn", "The Jinn", "الجن", 28, true, 29),
        RawSurah(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", "المزمل", 20, true, 29),
        RawSurah(74, "المدثر", "Al-Muddaththir", "The Cloaked One", "المدثر", 56, true, 29),
        RawSurah(75, "القيامة", "Al-Qiyamah", "The Resurrection", "القيامة", 40, true, 29),
        RawSurah(76, "الإنسان", "Al-Insan", "The Man", "الإنسان", 31, false, 29),
        RawSurah(77, "المرسلات", "Al-Mursalat", "The Emissaries", "المرسلات", 50, true, 29),
        RawSurah(78, "النبأ", "An-Naba", "The Tidings", "النبأ", 40, true, 30),
        RawSurah(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", "النازعات", 46, true, 30),
        RawSurah(80, "عبس", "Abasa", "He Frowned", "عبس", 42, true, 30),
        RawSurah(81, "التكوير", "At-Takwir", "The Overthrowing", "التكوير", 29, true, 30),
        RawSurah(82, "الانفطار", "Al-Infitar", "The Cleaving", "الانفطار", 19, true, 30),
        RawSurah(83, "المطففين", "Al-Mutaffifin", "The Defrauding", "المطففين", 36, true, 30),
        RawSurah(84, "الانشقاق", "Al-Inshiqaq", "The Sundering", "الانشقاق", 25, true, 30),
        RawSurah(85, "البروج", "Al-Buruj", "The Mansions of the Stars", "البروج", 22, true, 30),
        RawSurah(86, "الطارق", "At-Tariq", "The Nightcomer", "الطارق", 17, true, 30),
        RawSurah(87, "الأعلى", "Al-A'la", "The Most High", "الأعلى", 19, true, 30),
        RawSurah(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", "الغاشية", 26, true, 30),
        RawSurah(89, "الفجر", "Al-Fajr", "The Dawn", "الفجر", 30, true, 30),
        RawSurah(90, "البلد", "Al-Balad", "The City", "البلد", 20, true, 30),
        RawSurah(91, "الشمس", "Ash-Shams", "The Sun", "الشمس", 15, true, 30),
        RawSurah(92, "الليل", "Al-Layl", "The Night", "الليل", 21, true, 30),
        RawSurah(93, "الضحى", "Ad-Duhaa", "The Morning Hours", "الضحى", 11, true, 30),
        RawSurah(94, "الشرح", "Ash-Sharh", "The Relief", "الشرح", 8, true, 30),
        RawSurah(95, "التين", "At-Tin", "The Fig", "التين", 8, true, 30),
        RawSurah(96, "العلق", "Al-Alaq", "The Clot", "العلق", 19, true, 30),
        RawSurah(97, "القدر", "Al-Qadr", "The Power", "القدر", 5, true, 30),
        RawSurah(98, "البينة", "Al-Bayyinah", "The Clear Proof", "البينة", 8, false, 30),
        RawSurah(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", "الزلزلة", 8, false, 30),
        RawSurah(100, "العاديات", "Al-Adiyat", "The Courser", "العاديات", 11, true, 30),
        RawSurah(101, "القارعة", "Al-Qari'ah", "The Calamity", "القارعة", 11, true, 30),
        RawSurah(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", "التكاثر", 8, true, 30),
        RawSurah(103, "العصر", "Al-Asr", "The Declining Day", "العصر", 3, true, 30),
        RawSurah(104, "الهمزة", "Al-Humazah", "The Traducer", "الهمزة", 9, true, 30),
        RawSurah(105, "الفيل", "Al-Fil", "The Elephant", "الفيل", 5, true, 30),
        RawSurah(106, "قريش", "Quraysh", "Quraysh", "قريش", 4, true, 30),
        RawSurah(107, "الماعون", "Al-Ma'un", "The Small Kindnesses", "الماعون", 7, true, 30),
        RawSurah(108, "الكوثر", "Al-Kawthar", "The Abundance", "الكوثر", 3, true, 30),
        RawSurah(109, "الكافرون", "Al-Kafirun", "The Disbelievers", "الكافرون", 6, true, 30),
        RawSurah(110, "النصر", "An-Nasr", "The Divine Support", "النصر", 3, false, 30),
        RawSurah(111, "المسد", "Al-Masad", "The Palm Fiber", "المسد", 5, true, 30),
        RawSurah(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", "الإخلاص", 4, true, 30),
        RawSurah(113, "الفلق", "Al-Falaq", "The Daybreak", "الفلق", 5, true, 30),
        RawSurah(114, "الناس", "An-Nas", "Mankind", "الناس", 6, true, 30)
    )

    val surahs: List<SurahMeta> = buildList {
        var offset = 1
        for (s in rawSurahs) {
            add(
                SurahMeta(
                    number = s.number,
                    nameArabic = s.nameArabic,
                    nameEnglish = s.nameEnglish,
                    meaningEnglish = s.meaningEnglish,
                    meaningArabic = s.meaningArabic,
                    ayahCount = s.ayahCount,
                    isMakki = s.isMakki,
                    startGlobalAyah = offset,
                    juzStart = s.juzStart
                )
            )
            offset += s.ayahCount
        }
    }

    fun getSurah(number: Int): SurahMeta = surahs.getOrElse(number - 1) { surahs.first() }

    val juzList: List<JuzMeta> = listOf(
        JuzMeta(1, "آلم", 1, 1, 2, 141),
        JuzMeta(2, "سيقول", 2, 142, 2, 252),
        JuzMeta(3, "تلك الرسل", 2, 253, 3, 92),
        JuzMeta(4, "لن تنالوا", 3, 93, 4, 23),
        JuzMeta(5, "والمحصنات", 4, 24, 4, 147),
        JuzMeta(6, "لا يحب الله", 4, 148, 5, 81),
        JuzMeta(7, "وإذا سمعوا", 5, 82, 6, 110),
        JuzMeta(8, "ولو أننا", 6, 111, 7, 87),
        JuzMeta(9, "قال الملأ", 7, 88, 8, 40),
        JuzMeta(10, "واعلموا", 8, 41, 9, 92),
        JuzMeta(11, "يعتذرون", 9, 93, 11, 5),
        JuzMeta(12, "وما من دابة", 11, 6, 12, 52),
        JuzMeta(13, "وما أبرئ", 12, 53, 14, 52),
        JuzMeta(14, "ربما", 15, 1, 16, 128),
        JuzMeta(15, "سبحان الذي", 17, 1, 18, 74),
        JuzMeta(16, "قال ألم", 18, 75, 20, 135),
        JuzMeta(17, "اقترب للناس", 21, 1, 22, 78),
        JuzMeta(18, "قد أفلح", 23, 1, 25, 20),
        JuzMeta(19, "وقال الذين", 25, 21, 27, 55),
        JuzMeta(20, "أمن خلق", 27, 56, 29, 45),
        JuzMeta(21, "اتل ما أوحي", 29, 46, 33, 30),
        JuzMeta(22, "ومن يقنت", 33, 31, 36, 27),
        JuzMeta(23, "وما لي", 36, 28, 39, 31),
        JuzMeta(24, "فمن أظلم", 39, 32, 41, 46),
        JuzMeta(25, "إليه يرد", 41, 47, 45, 37),
        JuzMeta(26, "حم", 46, 1, 51, 30),
        JuzMeta(27, "قال فما خطبكم", 51, 31, 57, 29),
        JuzMeta(28, "قد سمع الله", 58, 1, 66, 12),
        JuzMeta(29, "تبارك الذي", 67, 1, 77, 50),
        JuzMeta(30, "عم", 78, 1, 114, 6)
    )

    val translationEditions = listOf(
        TranslationEdition("en.sahih", "Saheeh International", "English", "Al-Muntada Al-Islami"),
        TranslationEdition("en.pickthall", "Marmaduke Pickthall", "English", "M. Pickthall"),
        TranslationEdition("en.yusufali", "Abdullah Yusuf Ali", "English", "A. Yusuf Ali"),
        TranslationEdition("en.hilali", "Hilali & Khan", "English", "Al-Hilali & Khan"),
        TranslationEdition("fr.hamidullah", "Muhammad Hamidullah", "Français", "M. Hamidullah"),
        TranslationEdition("ur.jalandhry", "Fateh Muhammad Jalandhry", "اردو", "F. M. Jalandhry"),
        TranslationEdition("id.indonesian", "Kementerian Agama", "Bahasa Indonesia", "Kemenag RI"),
        TranslationEdition("tr.diyanet", "Diyanet İşleri", "Türkçe", "Diyanet"),
        TranslationEdition("es.cortes", "Julio Cortés", "Español", "Julio Cortés"),
        TranslationEdition("de.bubenheim", "Bubenheim & Elyas", "Deutsch", "Bubenheim & Elyas")
    )

    val tafsirEditions = listOf(
        TafsirEdition("ar.muyassar", "Tafsir Al-Muyassar (Arabic)", "التفسير الميسر", "ar"),
        TafsirEdition("ar.jalalayn", "Tafsir Al-Jalalayn (Arabic)", "تفسير الجلالين", "ar"),
        TafsirEdition("en.maududi", "Tafhim al-Qur'an (English)", "تفهيم القرآن", "en")
    )

    private val _recitersFlow = MutableStateFlow(RecitersCatalog.bundledReciters)
    val recitersFlow: StateFlow<List<ReciterEdition>> = _recitersFlow.asStateFlow()

    val reciters: List<ReciterEdition>
        get() = _recitersFlow.value

    fun mergeDynamicReciters(dynamicList: List<ReciterEdition>) {
        if (dynamicList.isEmpty()) return
        val base = RecitersCatalog.bundledReciters
        val existingIds = base.mapTo(HashSet()) { it.identifier }
        val existingServers = base.mapNotNullTo(HashSet()) { it.mp3QuranServer?.lowercase() }
        val existingCdn = base.mapNotNullTo(HashSet()) { it.cdnEditionId?.lowercase() }

        val extras = dynamicList.filter { rec ->
            if (rec.identifier in existingIds) return@filter false
            val srv = rec.mp3QuranServer?.lowercase()
            if (srv != null && srv in existingServers) return@filter false
            val cdn = rec.cdnEditionId?.lowercase()
            if (cdn != null && cdn in existingCdn && rec.mp3QuranServer == null) return@filter false
            existingIds.add(rec.identifier)
            if (srv != null) existingServers.add(srv)
            true
        }
        _recitersFlow.value = base + extras
    }

    fun getReciter(reciterId: String): ReciterEdition =
        _recitersFlow.value.firstOrNull { it.identifier == reciterId } ?: _recitersFlow.value.first()

    fun globalAyahNumber(surahNumber: Int, ayahNumber: Int): Int {
        val surah = getSurah(surahNumber)
        return surah.startGlobalAyah + ayahNumber.coerceIn(1, surah.ayahCount) - 1
    }

    fun audioUrlForAyah(reciterId: String, surahNumber: Int, ayahNumber: Int): String {
        val reciter = getReciter(reciterId)
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        if (!reciter.everyAyahFolder.isBlank() && reciter.audioMode == ReciterAudioMode.AYAH_BY_AYAH && reciter.everyAyahFolder != "Alafasy_128kbps") {
            return "https://everyayah.com/data/${reciter.everyAyahFolder}/$s$a.mp3"
        }
        if (reciter.identifier == "ar.alafasy") {
            return "https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3"
        }
        if (!reciter.cdnEditionId.isNullOrBlank()) {
            val gAyah = globalAyahNumber(surahNumber, ayahNumber)
            return "https://cdn.islamic.network/quran/audio/${reciter.cdnBitrate}/${reciter.cdnEditionId}/$gAyah.mp3"
        }
        val srv = reciter.mp3QuranServer
        if (!srv.isNullOrBlank() && reciter.audioMode == ReciterAudioMode.FULL_SURAH) {
            return "${srv.trimEnd('/')}/$s.mp3"
        }
        return "https://everyayah.com/data/${reciter.everyAyahFolder}/$s$a.mp3"
    }

    fun fullSurahUrls(reciterId: String, surahNumber: Int): List<String> {
        val reciter = getReciter(reciterId)
        val s = surahNumber.toString().padStart(3, '0')
        return buildList {
            val srv = reciter.mp3QuranServer
            val available = reciter.availableSurahs
            if (!srv.isNullOrBlank() && (available == null || surahNumber in available)) {
                add("${srv.trimEnd('/')}/$s.mp3")
            }
            val cdn = reciter.cdnEditionId
            if (!cdn.isNullOrBlank()) {
                // NOTE: audio-surah/64 returns 403 on the CDN (verified);
                // use the edition bitrate (128) which works.
                add("https://cdn.islamic.network/quran/audio-surah/${reciter.cdnBitrate}/$cdn/$surahNumber.mp3")
            }
        }
    }

    fun candidateAudioUrlsForAyah(reciterId: String, surahNumber: Int, ayahNumber: Int): List<String> {
        val reciter = getReciter(reciterId)
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        val gAyah = globalAyahNumber(surahNumber, ayahNumber)
        return buildList {
            // Lightest first for instant start on weak connections:
            // CDN 64kbps ayah (~50KB) before everyayah 128kbps (~147KB).
            reciter.cdnEditionId?.takeIf { it.isNotBlank() }?.let { cdn ->
                add("https://cdn.islamic.network/quran/audio/64/$cdn/$gAyah.mp3")
            }
            if (reciter.everyAyahFolder.isNotBlank() &&
                (reciter.everyAyahFolder != "Alafasy_128kbps" || reciter.identifier == "ar.alafasy" || reciter.identifier == "ar.alafasy64")
            ) {
                add("https://everyayah.com/data/${reciter.everyAyahFolder}/$s$a.mp3")
            }
            reciter.cdnEditionId?.takeIf { it.isNotBlank() && reciter.cdnBitrate != 64 }?.let { cdn ->
                add("https://cdn.islamic.network/quran/audio/${reciter.cdnBitrate}/$cdn/$gAyah.mp3")
            }
            add("https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3")
        }.distinct()
    }

    fun estimatedSurahSizeBytes(surahNumber: Int, reciterId: String): Long {
        val surah = getSurah(surahNumber)
        val kbps = getReciter(reciterId).kbps
        // Average ~9 seconds per ayah across the Quran
        return surah.ayahCount.toLong() * 9L * (kbps * 1000L / 8L)
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format("%.0f KB", kb)
        val mb = kb / 1024.0
        return String.format("%.1f MB", mb)
    }

    fun parseJumpToAyah(query: String): Pair<Int, Int>? {
        val normalized = query.trim().map { ch ->
            if (ch in '٠'..'٩') ('0' + (ch - '٠')) else ch
        }.joinToString("")
        val parts = normalized.split(":", "/", "-", " ").filter { it.isNotBlank() }
        if (parts.size != 2) return null
        val surahNum = parts[0].toIntOrNull() ?: return null
        val ayahNum = parts[1].toIntOrNull() ?: return null
        if (surahNum !in 1..114) return null
        val surah = getSurah(surahNum)
        if (ayahNum !in 1..surah.ayahCount) return null
        return surahNum to ayahNum
    }

    fun normalizeArabicForSearch(input: String): String {
        val digitsNormalized = input.map { ch ->
            if (ch in '٠'..'٩') ('0' + (ch - '٠')) else ch
        }.joinToString("")
        val noDiacritics = digitsNormalized.replace(Regex("[\u064B-\u065F\u0670]"), "")
        return buildString(noDiacritics.length) {
            for (ch in noDiacritics) {
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> append('ا')
                    'ة' -> append('ه')
                    'ى' -> append('ي')
                    else -> append(ch)
                }
            }
        }.trim()
    }

    fun findSurahOrAyahFromVoice(spoken: String): Pair<Int, Int>? {
        parseJumpToAyah(spoken)?.let { return it }

        val cleaned = normalizeArabicForSearch(spoken)
            .lowercase()
            .replace("سوره ", "")
            .replace("سورة ", "")
            .replace("surah ", "")
            .replace("surat ", "")
            .replace("آيه ", " ")
            .replace("ايه ", " ")
            .replace("ayah ", " ")
            .replace("verse ", " ")
            .trim()

        if (cleaned.isBlank()) return null

        val trailingNumber = Regex("(\\d+)\\s*$").find(cleaned)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val textWithoutNumber = cleaned.replace(Regex("\\s*\\d+\\s*$"), "").trim()

        if (textWithoutNumber.isEmpty() && trailingNumber != null && trailingNumber in 1..114) {
            return trailingNumber to 1
        }

        val matchedSurah = surahs.firstOrNull { s ->
            val arNorm = normalizeArabicForSearch(s.nameArabic)
            val enNorm = s.nameEnglish.lowercase().replace("-", "").replace("'", "")
            val queryEn = textWithoutNumber.replace("-", "").replace("'", "")
            arNorm == textWithoutNumber ||
                enNorm == queryEn ||
                arNorm.contains(textWithoutNumber) ||
                (queryEn.length >= 3 && enNorm.contains(queryEn))
        }

        return matchedSurah?.let { surah ->
            val ayah = (trailingNumber ?: 1).coerceIn(1, surah.ayahCount)
            surah.number to ayah
        }
    }

    fun toArabicDigits(number: Int): String {
        val arabicChars = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicChars[ch - '0'] else ch
        }.joinToString("")
    }

    /**
     * Bundled offline fallback ayahs for Surah 1, 112, 113, 114 so first launch
     * works gracefully even without connectivity.
     */
    fun getBundledSurahFallback(surahNumber: Int): List<AyahItem> = when (surahNumber) {
        1 -> listOf(
            AyahItem(1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", tafsirText = "أبتدئ قراءة القرآن باسم الله مستعيناً به، والرحمن ذو الرحمة العامة، والرحيم بالمؤمنين."),
            AyahItem(2, 1, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "[All] praise is [due] to Allah, Lord of the worlds -", tafsirText = "الثناء الكامل على الله بصفاته الحسنى ونعمه الظاهرة والباطنة، وهو مالك كل شيء ومربيه."),
            AyahItem(3, 1, 3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "The Entirely Merciful, the Especially Merciful,", tafsirText = "الرحمن الذي وسعت رحمته جميع الخلق، والرحيم بالمؤمنين."),
            AyahItem(4, 1, 4, "مَٰلِكِ يَوْمِ ٱلدِّينِ", "Sovereign of the Day of Recompense.", tafsirText = "المتفرد بالملك والحكم يوم القيامة يوم الجزاء والحساب."),
            AyahItem(5, 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", tafsirText = "نخصك وحدك بالعبادة ولا نطلب العون في أمورنا إلا منك سبحانك."),
            AyahItem(6, 1, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "Guide us to the straight path -", tafsirText = "دلّنا وأرشدنا ووفقنا إلى الطريق الواضح الذي لا اعوجاج فيه، وهو الإسلام."),
            AyahItem(7, 1, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", tafsirText = "طريق المنعم عليهم من النبيين والصديقين والشهداء والصالحين، لا طريق المغضوب عليهم ولا الضالين.")
        )
        112 -> listOf(
            AyahItem(6222, 112, 1, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "Say, \"He is Allah, [who is] One,", tafsirText = "قل أيها الرسول: هو الله الواحد الأحد المتفرد بالألوهية والربوبية والأسماء والصفات.", juz = 30, page = 604),
            AyahItem(6223, 112, 2, "ٱللَّهُ ٱلصَّمَدُ", "Allah, the Eternal Refuge.", tafsirText = "الله الذي تقصده الخلائق في قضاء حوائجها، الغني عن كل ما سواه.", juz = 30, page = 604),
            AyahItem(6224, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", tafsirText = "ليس له ولد ولا والد ولا صاحبة، تعالى وتنزه عن ذلك.", juz = 30, page = 604),
            AyahItem(6225, 112, 4, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.\"", tafsirText = "ولم يكن له مثيل ولا نظير ولا شبيه في أسمائه وصفاته وأفعاله.", juz = 30, page = 604)
        )
        113 -> listOf(
            AyahItem(6226, 113, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "Say, \"I seek refuge in the Lord of daybreak", tafsirText = "قل: أعتصم وأستجير برب الصبح الذي يفلقه ويشق ظلمته.", juz = 30, page = 604),
            AyahItem(6227, 113, 2, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", tafsirText = "من شر جميع المخلوقات وأذاها.", juz = 30, page = 604),
            AyahItem(6228, 113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", tafsirText = "ومن شر ليل شديد الظلمة إذا دخل وتغلغل.", juz = 30, page = 604),
            AyahItem(6229, 113, 4, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "And from the evil of the blowers in knots", tafsirText = "ومن شر الساحرات اللاتي ينفخن في العقد.", juz = 30, page = 604),
            AyahItem(6230, 113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.\"", tafsirText = "ومن شر حاسد يتمنى زوال النعمة عن غيره إذا أظهر حسده.", juz = 30, page = 604)
        )
        114 -> listOf(
            AyahItem(6231, 114, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "Say, \"I seek refuge in the Lord of mankind,", tafsirText = "قل: أستجير وأعتصم برب الناس وحده القادر على رد شر الوسواس.", juz = 30, page = 604),
            AyahItem(6232, 114, 2, "مَلِكِ ٱلنَّاسِ", "The Sovereign of mankind.", tafsirText = "ملك الناس المتصرف فيهم، الغني عنهم.", juz = 30, page = 604),
            AyahItem(6233, 114, 3, "إِلَٰهِ ٱلنَّاسِ", "The God of mankind,", tafsirText = "معبودهم بحق الذي لا معبود بحق سواه.", juz = 30, page = 604),
            AyahItem(6234, 114, 4, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "From the evil of the retreating whisperer -", tafsirText = "من أذى الشيطان الذي يوسوس عند الغفلة ويخنس عند ذكر الله.", juz = 30, page = 604),
            AyahItem(6235, 114, 5, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "Who whispers [evil] into the breasts of mankind -", tafsirText = "الذي يبث الشك والشر في قلوب الناس.", juz = 30, page = 604),
            AyahItem(6236, 114, 6, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "From among the jinn and mankind.\"", tafsirText = "من شياطين الجن وشياطين الإنس.", juz = 30, page = 604)
        )
        else -> emptyList()
    }
}
