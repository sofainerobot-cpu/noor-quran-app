package com.example.model

data class RuqyahItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val textArabic: String,
    val translationEn: String,
    val benefitAr: String,
    val benefitEn: String,
    val surahNumber: Int? = null,
    val startAyah: Int = 1,
    val endAyah: Int = 1,
    val repeatHintAr: String = "٣ مرات",
    val repeatHintEn: String = "3 times"
)

data class HadithItem(
    val id: String,
    val textAr: String,
    val textEn: String,
    val narratorAr: String,
    val narratorEn: String,
    val sourceAr: String,
    val sourceEn: String
)

data class TasbihPreset(
    val id: String,
    val textAr: String,
    val transliteration: String,
    val virtueAr: String,
    val virtueEn: String,
    val recommendedTarget: Int
)

data class KidsSurahCard(
    val surahNumber: Int,
    val subtitleAr: String,
    val subtitleEn: String,
    val accentColorHex: Long
)

object RuqyahData {
    val items = listOf(
        RuqyahItem(
            id = "ruqyah_fatihah",
            titleAr = "سورة الفاتحة (أم الكتاب والشافية)",
            titleEn = "Surah Al-Fatihah (The Cure)",
            textArabic = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۝ ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ ۝ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ۝ مَٰلِكِ يَوْمِ ٱلدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ ۝ صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
            translationEn = "In the name of Allah, the Entirely Merciful, the Especially Merciful. All praise is due to Allah, Lord of the worlds...",
            benefitAr = "أعظم سورة في القرآن، وصفها النبي ﷺ بأنها رقية وشافية بإذن الله",
            benefitEn = "Greatest surah in the Quran; described by the Prophet ﷺ as a healing Ruqyah",
            surahNumber = 1, startAyah = 1, endAyah = 7,
            repeatHintAr = "٧ مرات أو ٣ مرات", repeatHintEn = "3 or 7 times"
        ),
        RuqyahItem(
            id = "ruqyah_kursi",
            titleAr = "آية الكرسي (البقرة ٢٥٥)",
            titleEn = "Ayat al-Kursi (Al-Baqarah 2:255)",
            textArabic = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ",
            translationEn = "Allah - there is no deity except Him, the Ever-Living, the Sustainer of existence. Neither drowsiness overtakes Him nor sleep...",
            benefitAr = "حصن عظيم من الشيطان وشروره، من قرأها لم يزل عليه من الله حافظ",
            benefitEn = "Mighty shield of protection; whoever recites it remains under Allah's safeguard",
            surahNumber = 2, startAyah = 255, endAyah = 255,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_baqarah_end",
            titleAr = "خواتيم سورة البقرة (٢٨٥–٢٨٦)",
            titleEn = "Last Two Verses of Al-Baqarah (2:285-286)",
            textArabic = "ءَامَنَ ٱلرَّسُولُ بِمَآ أُنزِلَ إِلَيْهِ مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ ۚ كُلٌّ ءَامَنَ بِٱللَّهِ وَمَلَٰٓئِكَتِهِۦ وَكُتُبِهِۦ وَرُسُلِهِۦ... لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translationEn = "The Messenger has believed in what was revealed to him from his Lord, and so have the believers... Allah does not charge a soul except with its capacity.",
            benefitAr = "من قرأهما في ليلة كفتاه من كل شر وسوء",
            benefitEn = "Whoever recites them at night, they will suffice him against all harm",
            surahNumber = 2, startAyah = 285, endAyah = 286,
            repeatHintAr = "مرة واحدة أو ٣ مرات", repeatHintEn = "1 or 3 times"
        ),
        RuqyahItem(
            id = "ruqyah_ikhlas",
            titleAr = "سورة الإخلاص",
            titleEn = "Surah Al-Ikhlas",
            textArabic = "قُلْ هُوَ ٱللَّهُ أَحَدٌ ۝ ٱللَّهُ ٱلصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ",
            translationEn = "Say, He is Allah, Who is One. Allah, the Eternal Refuge.",
            benefitAr = "تعدل ثلث القرآن وتُقرأ في الرقية ثلاث مرات",
            benefitEn = "Equals a third of the Quran; recited three times for protection",
            surahNumber = 112, startAyah = 1, endAyah = 4,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_falaq",
            titleAr = "سورة الفلق",
            titleEn = "Surah Al-Falaq",
            textArabic = "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            translationEn = "Say, I seek refuge in the Lord of daybreak from the evil of that which He created and from the evil of an envier...",
            benefitAr = "للاستعاذة من العين والحسد والسحر وشر كل مخلوق",
            benefitEn = "Protection from envy, evil eye, magic, and all hidden harms",
            surahNumber = 113, startAyah = 1, endAyah = 5,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_nas",
            titleAr = "سورة الناس",
            titleEn = "Surah Al-Nas",
            textArabic = "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ ۝ مَلِكِ ٱلنَّاسِ ۝ إِلَٰهِ ٱلنَّاسِ ۝ مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ ۝ ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ ۝ مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ",
            translationEn = "Say, I seek refuge in the Lord of mankind from the evil of the retreating whisperer...",
            benefitAr = "للحماية من الوسوسة والهم والقلق بإذن الله",
            benefitEn = "Protection from anxiety, whispers, and spiritual distress",
            surahNumber = 114, startAyah = 1, endAyah = 6,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_yunus_81",
            titleAr = "آيات إبطال السحر (يونس ٨١–٨٢)",
            titleEn = "Verses of Protection & Truth (Yunus 10:81-82)",
            textArabic = "فَلَمَّآ أَلْقَوْا۟ قَالَ مُوسَىٰ مَا جِئْتُم بِهِ ٱلسِّحْرُ ۖ إِنَّ ٱللَّهَ سَيُبْطِلُهُۥٓ ۖ إِنَّ ٱللَّهَ لَا يُصْلِحُ عَمَلَ ٱلْمُفْسِدِينَ ۝ وَيُحِقُّ ٱللَّهُ ٱلْحَقَّ بِكَلِمَٰتِهِۦ وَلَوْ كَرِهَ ٱلْمُجْرِمُونَ",
            translationEn = "Musa said: What you have brought is magic; indeed, Allah will expose and nullify it. Allah establishes the truth by His words.",
            benefitAr = "من آيات القرآن المجربة في الرقية والسكينة واليقين بنصر الله",
            benefitEn = "Quranic verses affirming Allah nullifies harm and establishes truth",
            surahNumber = 10, startAyah = 81, endAyah = 82,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_isra_82",
            titleAr = "آية الشفاء والرحمة (الإسراء ٨٢)",
            titleEn = "Verse of Healing & Mercy (Al-Isra 17:82)",
            textArabic = "وَنُنَزِّلُ مِنَ ٱلْقُرْءَانِ مَا هُوَ شِفَآءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ ۙ وَلَا يَزِيدُ ٱلظَّٰلِمِينَ إِلَّا خَسَارًا",
            translationEn = "And We send down of the Quran that which is healing and mercy for the believers.",
            benefitAr = "القرآن شفاء لأمراض القلوب والأبدان برحمة الله",
            benefitEn = "The Quran is a healing and mercy for believers' hearts and bodies",
            surahNumber = 17, startAyah = 82, endAyah = 82,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_dua_shifa",
            titleAr = "دعاء النبي ﷺ للشفاء",
            titleEn = "Prophetic Ruqyah Dua for Healing",
            textArabic = "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ البَاسَ، اشْفِ وَأَنْتَ الشَّافِي، لاَ شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لاَ يُغَادِرُ سَقَمًا",
            translationEn = "O Allah, Lord of mankind, remove the harm and heal, for You are the Healer. There is no healing except Your healing, a healing that leaves behind no illness.",
            benefitAr = "دعاء نبوي صحيح متفق عليه لرقية المريض وطلب الشفاء التام",
            benefitEn = "Authentic Prophetic supplication (Bukhari & Muslim) for complete healing",
            surahNumber = null,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        ),
        RuqyahItem(
            id = "ruqyah_dua_jibril",
            titleAr = "رقية جبريل عليه السلام",
            titleEn = "Ruqyah of Angel Jibril (Muslim)",
            textArabic = "بِسْمِ اللهِ أَرْقِيكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اللهُ يَشْفِيكَ، بِسْمِ اللهِ أَرْقِيكَ",
            translationEn = "In the name of Allah I perform Ruqyah for you from everything that harms you, from the evil of every soul or envious eye. May Allah heal you.",
            benefitAr = "رقية جبريل للنبي ﷺ عند المرض، رواه مسلم",
            benefitEn = "Authentic Ruqyah recited by Jibril for the Prophet ﷺ (Sahih Muslim)",
            surahNumber = null,
            repeatHintAr = "٣ مرات", repeatHintEn = "3 times"
        )
    )
}

object DailyHadithCatalog {
    val hadiths = listOf(
        HadithItem("h1", "خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ", "The best among you are those who learn the Quran and teach it.", "عثمان بن عفان رضي الله عنه", "Uthman ibn Affan (RA)", "صحيح البخاري", "Sahih al-Bukhari"),
        HadithItem("h2", "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى", "Actions are judged by intentions, and every person will get what they intended.", "عمر بن الخطاب رضي الله عنه", "Umar ibn al-Khattab (RA)", "متفق عليه", "Bukhari & Muslim"),
        HadithItem("h3", "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الجَنَّةِ", "Whoever treads a path in search of knowledge, Allah makes easy for him a path to Paradise.", "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)", "صحيح مسلم", "Sahih Muslim"),
        HadithItem("h4", "الدُّعَاءُ هُوَ العِبَادَةُ", "Supplication (Dua) is the essence of worship.", "النعمان بن بشير رضي الله عنه", "Al-Nu'man ibn Bashir (RA)", "سنن أبي داود والترمذي", "Abu Dawud & Tirmidhi"),
        HadithItem("h5", "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ", "The most beloved deeds to Allah are those done consistently, even if small.", "عائشة رضي الله عنها", "Aishah (RA)", "متفق عليه", "Bukhari & Muslim"),
        HadithItem("h6", "الْمَاهِرُ بِالْقُرْآنِ مَعَ السَّفَرَةِ الْكِرَامِ الْبَرَرَةِ، وَالَّذِي يَقْرَأُ الْقُرْآنَ وَيَتَتَعْتَعُ فِيهِ وَهُوَ عَلَيْهِ شَاقٌّ لَهُ أَجْرَانِ", "The one who recites the Quran skillfully will be with the noble angels, and the one who struggles with it receives a double reward.", "عائشة رضي الله عنها", "Aishah (RA)", "صحيح مسلم", "Sahih Muslim"),
        HadithItem("h7", "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ", "Your smile in the face of your brother is charity.", "أبو ذر رضي الله عنه", "Abu Dharr (RA)", "سنن الترمذي", "Jami' at-Tirmidhi"),
        HadithItem("h8", "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ", "Two words light on the tongue, heavy on the Scale, beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.", "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)", "متفق عليه", "Bukhari & Muslim"),
        HadithItem("h9", "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ", "The Most Merciful shows mercy to those who are merciful. Show mercy to those on earth, and the One in heaven will show mercy to you.", "عبد الله بن عمرو رضي الله عنهما", "Abdullah ibn Amr (RA)", "أبو داود والترمذي", "Abu Dawud & Tirmidhi"),
        HadithItem("h10", "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا", "Charity never decreases wealth, and Allah only increases a servant who forgives in honor.", "أبو هريرة رضي الله عنه", "Abu Hurairah (RA)", "صحيح مسلم", "Sahih Muslim"),
        HadithItem("h11", "عَجَبًا لِأَمْرِ المُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ، إِنْ أَصَابَتْهُ سَرَّاءُ شَكَرَ فَكَانَ خَيْرًا لَهُ، وَإِنْ أَصَابَتْهُ ضَرَّاءُ صَبَرَ فَكَانَ خَيْرًا لَهُ", "Wondrous is the affair of the believer, for all of his affairs are good: in ease he is grateful, and in hardship he is patient.", "صهيب الرومي رضي الله عنه", "Suhayb al-Rumi (RA)", "صحيح مسلم", "Sahih Muslim"),
        HadithItem("h12", "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ", "None of you truly believes until he loves for his brother what he loves for himself.", "أنس بن مالك رضي الله عنه", "Anas ibn Malik (RA)", "متفق عليه", "Bukhari & Muslim")
    )

    fun hadithOfDay(): HadithItem {
        val dayIndex = (System.currentTimeMillis() / 86_400_000L).toInt()
        return hadiths[dayIndex.mod(hadiths.size)]
    }
}

object TasbihCatalog {
    val presets = listOf(
        TasbihPreset("subhanallah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "تغرس بها نخلة في الجنة وتُمحى الخطايا", "Glory be to Allah — plants a palm tree in Paradise", 33),
        TasbihPreset("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "تملأ الميزان يوم القيامة", "All praise is for Allah — fills the Scale of deeds", 33),
        TasbihPreset("allahuakbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "تعظيمٌ لله وجلبٌ للطمأنينة والقوة", "Allah is the Greatest — brings peace and strength", 33),
        TasbihPreset("istighfar", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", "Astaghfirullah al-Azim", "مفتاح الرزق وتفريج الكربات ومغفرة الذنوب", "Seeking Allah's forgiveness — opens doors of relief", 100),
        TasbihPreset("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", "من صلى على النبي ﷺ واحدةً صلى الله عليه عشراً", "Sending blessings on the Prophet ﷺ earns 10 blessings from Allah", 100),
        TasbihPreset("hawqala", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", "كنزٌ من كنوز الجنة", "A treasure from the treasures of Paradise", 33),
        TasbihPreset("tahlil", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", "La ilaha illAllahu wahdahu la sharika lah", "أفضل الذكر وأثقله في الميزان", "The best remembrance and heaviest on the Scale", 100)
    )
}

object KhatmahHelper {
    const val TOTAL_MUSHAF_PAGES = 604

    // Approximate starting page of every Juz (1..30) in the standard Madinah Mushaf
    private val juzStartPages = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    fun juzForPage(page: Int): Int {
        val p = page.coerceIn(1, TOTAL_MUSHAF_PAGES)
        for (i in juzStartPages.indices.reversed()) {
            if (p >= juzStartPages[i]) return i + 1
        }
        return 1
    }

    fun surahAyahForPage(page: Int): Pair<Int, Int> {
        val juz = juzForPage(page)
        val juzMeta = QuranCatalog.juzList.getOrNull(juz - 1) ?: return 1 to 1
        return juzMeta.startSurah to juzMeta.startAyah
    }

    fun dailyPagesForPlan(totalDays: Int): Int {
        return kotlin.math.ceil(TOTAL_MUSHAF_PAGES.toDouble() / totalDays.coerceAtLeast(1)).toInt()
    }
}

object KidsSurahsCatalog {
    val surahs = listOf(
        KidsSurahCard(1, "أم القرآن • البداية الجميلة", "The Opening • Foundation of Salah", 0xFF10B981),
        KidsSurahCard(112, "سورة التوحيد • ثلث القرآن", "Pure Oneness of Allah", 0xFFD4AF37),
        KidsSurahCard(113, "الحفظ من كل شر", "Seeking Allah's Protection", 0xFF0EA5E9),
        KidsSurahCard(114, "الوقاية من الوسوسة", "Protection for Our Hearts", 0xFF8B5CF6),
        KidsSurahCard(108, "أقصر سورة • نهر في الجنة", "Shortest Surah • River in Jannah", 0xFFF59E0B),
        KidsSurahCard(103, "قيمة الوقت والعمل الصالح", "Value of Time & Kindness", 0xFFEC4899),
        KidsSurahCard(105, "قصة أصحاب الفيل وحماية الكعبة", "Story of the Elephant & Kaaba", 0xFF14B8A6),
        KidsSurahCard(106, "شكر نعم الله على قريش", "Thanking Allah for Safety", 0xFF6366F1),
        KidsSurahCard(107, "مساعدة اليتيم والمسكين", "Helping Orphans & the Needy", 0xFFEF4444),
        KidsSurahCard(109, "الثبات على ديننا الحنيف", "Loving & Keeping Our Faith", 0xFF22C55E),
        KidsSurahCard(110, "نصر الله والاستغفار", "Victory of Allah & Gratitude", 0xFF3B82F6),
        KidsSurahCard(111, "عاقبة الظلم والأذى", "Lesson in Humility", 0xFFF97316),
        KidsSurahCard(95, "تكريم الله للإنسان", "Allah Created Us Best", 0xFFA855F7),
        KidsSurahCard(94, "إن مع العسر يسراً", "With Hardship Comes Ease", 0xFF06B6D4),
        KidsSurahCard(93, "بشرى النبي ﷺ ورعاية الله", "Allah Never Leaves Us", 0xFFEAB308)
    )
}
