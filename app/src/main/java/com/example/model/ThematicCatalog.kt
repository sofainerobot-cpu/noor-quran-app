package com.example.model

object ThematicCatalog {

    val dailyFeaturedVerses = listOf(
        ThematicVerseRef(
            surahNumber = 94,
            ayahNumber = 5,
            titleEn = "Ease After Hardship",
            titleAr = "مع العسر يسراً",
            arabicSnippet = "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            translationSnippet = "For indeed, with hardship [will be] ease."
        ),
        ThematicVerseRef(
            surahNumber = 2,
            ayahNumber = 286,
            titleEn = "Mercy & Capacity",
            titleAr = "لا يكلف الله نفساً إلا وسعها",
            arabicSnippet = "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            translationSnippet = "Allah does not charge a soul except [with that within] its capacity."
        ),
        ThematicVerseRef(
            surahNumber = 13,
            ayahNumber = 28,
            titleEn = "Tranquility of Hearts",
            titleAr = "طمأنينة القلوب",
            arabicSnippet = "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            translationSnippet = "Unquestionably, by the remembrance of Allah hearts are assured."
        ),
        ThematicVerseRef(
            surahNumber = 2,
            ayahNumber = 152,
            titleEn = "Remembrance & Gratitude",
            titleAr = "فاذكروني أذكركم",
            arabicSnippet = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            translationSnippet = "So remember Me; I will remember you. And be grateful to Me and do not deny Me."
        )
    )

    val topics = listOf(
        ThematicTopic(
            id = "rabbana_duas",
            titleEn = "Rabbana Duas",
            titleAr = "أدعية ربنا في القرآن",
            subtitleEn = "Supplications beginning with 'Our Lord' revealed in the Qur'an",
            subtitleAr = "أدعية مباركة من كتاب الله تبدأ بـ «ربنا»",
            verses = listOf(
                ThematicVerseRef(
                    surahNumber = 2,
                    ayahNumber = 201,
                    titleEn = "Good in Both Worlds",
                    titleAr = "حسنة الدنيا والآخرة",
                    arabicSnippet = "رَبَّنَآ ءَاتِنَا فِى ٱلدُّنْيَا حَسَنَةً وَفِى ٱلْـَٔاخِرَةِ حَسَنَةً وَقِنَا عَذَابَ ٱلنَّارِ",
                    translationSnippet = "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire."
                ),
                ThematicVerseRef(
                    surahNumber = 3,
                    ayahNumber = 8,
                    titleEn = "Steadfast Hearts",
                    titleAr = "الثبات على الهداية",
                    arabicSnippet = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً",
                    translationSnippet = "Our Lord, let not our hearts deviate after You have guided us and grant us from Yourself mercy."
                ),
                ThematicVerseRef(
                    surahNumber = 25,
                    ayahNumber = 74,
                    titleEn = "Righteous Family",
                    titleAr = "قرة أعين",
                    arabicSnippet = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَٰجِنَا وَذُرِّيَّٰتِنَا قُرَّةَ أَعْيُنٍ",
                    translationSnippet = "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us an example for the righteous."
                ),
                ThematicVerseRef(
                    surahNumber = 14,
                    ayahNumber = 40,
                    titleEn = "Establishing Prayer",
                    titleAr = "إقامة الصلاة",
                    arabicSnippet = "رَبِّ ٱجْعَلْنِى مُقِيمَ ٱلصَّلَوٰةِ وَمِن ذُرِّيَّتِى ۚ رَبَّنَا وَتَقَبَّلْ دُعَآءِ",
                    translationSnippet = "My Lord, make me an establisher of prayer, and [many] from my descendants. Our Lord, and accept my supplication."
                ),
                ThematicVerseRef(
                    surahNumber = 59,
                    ayahNumber = 10,
                    titleEn = "Pure Hearts & Forgiveness",
                    titleAr = "سلامة الصدر والمغفرة",
                    arabicSnippet = "رَبَّنَا ٱغْفِرْ لَنَا وَلِإِخْوَٰنِنَا ٱلَّذِينَ سَبَقُونَا بِٱلْإِيمَٰنِ",
                    translationSnippet = "Our Lord, forgive us and our brothers who preceded us in faith and put not in our hearts [any] resentment toward those who have believed."
                )
            )
        ),
        ThematicTopic(
            id = "prophets",
            titleEn = "Prophets in the Qur'an",
            titleAr = "الأنبياء في القرآن",
            subtitleEn = "Inspiring moments and prayers of the noble Messengers",
            subtitleAr = "محطات وأدعية الأنبياء عليهم السلام",
            verses = listOf(
                ThematicVerseRef(
                    surahNumber = 21,
                    ayahNumber = 87,
                    titleEn = "Prophet Yunus (AS)",
                    titleAr = "دعاء يونس عليه السلام",
                    arabicSnippet = "لَّآ إِلَٰهَ إِلَّآ أَنتَ سُبْحَٰنَكَ إِنِّى كُنتُ مِنَ ٱلظَّٰلِمِينَ",
                    translationSnippet = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers."
                ),
                ThematicVerseRef(
                    surahNumber = 20,
                    ayahNumber = 25,
                    titleEn = "Prophet Musa (AS)",
                    titleAr = "دعاء موسى عليه السلام",
                    arabicSnippet = "رَبِّ ٱشْرَحْ لِى صَدْرِى * وَيَسِّرْ لِىٓ أَمْرِى",
                    translationSnippet = "My Lord, expand for me my breast [with assurance] and ease for me my task."
                ),
                ThematicVerseRef(
                    surahNumber = 21,
                    ayahNumber = 83,
                    titleEn = "Prophet Ayyub (AS)",
                    titleAr = "دعاء أيوب عليه السلام",
                    arabicSnippet = "أَنِّى مَسَّنِىَ ٱلضُّرُّ وَأَنتَ أَرْحَمُ ٱلرَّٰحِمِينَ",
                    translationSnippet = "Indeed, adversity has touched me, and You are the Most Merciful of the merciful."
                ),
                ThematicVerseRef(
                    surahNumber = 12,
                    ayahNumber = 86,
                    titleEn = "Prophet Yaqub (AS)",
                    titleAr = "توكل يعقوب عليه السلام",
                    arabicSnippet = "إِنَّمَآ أَشْكُوا۟ بَثِّى وَحُزْنِىٓ إِلَى ٱللَّهِ",
                    translationSnippet = "I only complain of my suffering and my grief to Allah, and I know from Allah that which you do not know."
                )
            )
        ),
        ThematicTopic(
            id = "etiquettes",
            titleEn = "Character & Etiquettes",
            titleAr = "الأخلاق والآداب",
            subtitleEn = "Qur'anic guidance on humility, parents, speech, and mercy",
            subtitleAr = "هداية القرآن في بر الوالدين وحسن الخلق والقول السديد",
            verses = listOf(
                ThematicVerseRef(
                    surahNumber = 17,
                    ayahNumber = 23,
                    titleEn = "Kindness to Parents",
                    titleAr = "بر الوالدين",
                    arabicSnippet = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوٓا۟ إِلَّآ إِيَّاهُ وَبِٱلْوَٰلِدَيْنِ إِحْسَٰنًا",
                    translationSnippet = "And your Lord has decreed that you not worship except Him, and to parents, good treatment."
                ),
                ThematicVerseRef(
                    surahNumber = 31,
                    ayahNumber = 18,
                    titleEn = "Humility & Moderation",
                    titleAr = "التواضع وخفض الصوت",
                    arabicSnippet = "وَلَا تُصَعِّرْ خَدَّكَ لِلنَّاسِ وَلَا تَمْشِ فِى ٱلْأَرْضِ مَرَحًا",
                    translationSnippet = "And do not turn your cheek [in contempt] toward people and do not walk through the earth exultantly."
                ),
                ThematicVerseRef(
                    surahNumber = 49,
                    ayahNumber = 11,
                    titleEn = "Respect & Brotherhood",
                    titleAr = "الاحترام والأخوة",
                    arabicSnippet = "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ لَا يَسْخَرْ قَوْمٌ مِّن قَوْمٍ",
                    translationSnippet = "O you who have believed, let not a people ridicule [another] people; perhaps they may be better than them."
                ),
                ThematicVerseRef(
                    surahNumber = 41,
                    ayahNumber = 34,
                    titleEn = "Repel Evil with Good",
                    titleAr = "ادفع بالتي هي أحسن",
                    arabicSnippet = "ٱدْفَعْ بِٱلَّتِى هِىَ أَحْسَنُ فَإِذَا ٱلَّذِى بَيْنَكَ وَبَيْنَهُۥ عَدَٰوَةٌ كَأَنَّهُۥ وَلِىٌّ حَمِيمٌ",
                    translationSnippet = "Repel [evil] by that [deed] which is better; and thereupon the one whom between you and him is enmity [will become] as though he was a devoted friend."
                )
            )
        ),
        ThematicTopic(
            id = "patience_comfort",
            titleEn = "Solace & Patience",
            titleAr = "السكينة والصبر",
            subtitleEn = "Verses of reassurance, trust in Allah, and inner peace",
            subtitleAr = "آيات الطمأنينة واليقين والتوكل على الله",
            verses = listOf(
                ThematicVerseRef(
                    surahNumber = 2,
                    ayahNumber = 255,
                    titleEn = "Ayat al-Kursi",
                    titleAr = "آية الكرسي",
                    arabicSnippet = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ",
                    translationSnippet = "Allah - there is no deity except Him, the Ever-Living, the Sustainer of [all] existence."
                ),
                ThematicVerseRef(
                    surahNumber = 65,
                    ayahNumber = 3,
                    titleEn = "Reliance on Allah",
                    titleAr = "ومن يتوكل على الله",
                    arabicSnippet = "وَمَن يَتَوَكَّلْ عَلَى ٱللَّهِ فَهُوَ حَسْبُهُۥ",
                    translationSnippet = "And whoever relies upon Allah - then He is sufficient for him."
                ),
                ThematicVerseRef(
                    surahNumber = 39,
                    ayahNumber = 53,
                    titleEn = "Never Despair of Mercy",
                    titleAr = "لا تقنطوا من رحمة الله",
                    arabicSnippet = "قُلْ يَٰعِبَادِىَ ٱلَّذِينَ أَسْرَفُوا۟ عَلَىٰٓ أَنفُسِهِمْ لَا تَقْنَطُوا۟ مِن رَّحْمَةِ ٱللَّهِ",
                    translationSnippet = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah.'"
                )
            )
        )
    )

    data class TimeOfDayReflection(
        val periodAr: String,
        val periodEn: String,
        val adhkarHintAr: String,
        val adhkarHintEn: String,
        val verse: ThematicVerseRef
    )

    fun ayahForTimeOfDay(hourOfDay: Int): TimeOfDayReflection = when (hourOfDay) {
        in 4..11 -> TimeOfDayReflection(
            periodAr = "إشراقة الصباح",
            periodEn = "Morning Light",
            adhkarHintAr = "وقت أذكار الصباح • ابدأ يومك بالذكر",
            adhkarHintEn = "Morning Adhkar time • Start your day with remembrance",
            verse = ThematicVerseRef(
                surahNumber = 81,
                ayahNumber = 18,
                titleEn = "Dawn Breathing Forth",
                titleAr = "والصبح إذا تنفس",
                arabicSnippet = "وَٱلصُّبْحِ إِذَا تَنَفَّسَ",
                translationSnippet = "And by the dawn when it breathes."
            )
        )
        in 12..15 -> TimeOfDayReflection(
            periodAr = "سكينة الظهيرة",
            periodEn = "Midday Tranquility",
            adhkarHintAr = "جدد نشاطك بأذكار ما بعد الصلاة",
            adhkarHintEn = "Refresh your heart with post-prayer Dhikr",
            verse = ThematicVerseRef(
                surahNumber = 13,
                ayahNumber = 28,
                titleEn = "Tranquility of Hearts",
                titleAr = "طمأنينة القلوب",
                arabicSnippet = "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
                translationSnippet = "Unquestionably, by the remembrance of Allah hearts are assured."
            )
        )
        in 16..20 -> TimeOfDayReflection(
            periodAr = "نفحة المساء",
            periodEn = "Evening Serenity",
            adhkarHintAr = "وقت أذكار المساء • حصن قلبك قبل الغروب",
            adhkarHintEn = "Evening Adhkar time • Guard your heart at dusk",
            verse = ThematicVerseRef(
                surahNumber = 20,
                ayahNumber = 130,
                titleEn = "Praise Before Sunset",
                titleAr = "التسبيح قبل الغروب",
                arabicSnippet = "وَسَبِّحْ بِحَمْدِ رَبِّكَ قَبْلَ طُلُوعِ ٱلشَّمْسِ وَقَبْلَ غُرُوبِهَا",
                translationSnippet = "And exalt Allah with praise of your Lord before the rising of the sun and before its setting."
            )
        )
        else -> TimeOfDayReflection(
            periodAr = "هدوء الليل والوتر",
            periodEn = "Night Peace",
            adhkarHintAr = "أذكار النوم والقيام • حصّن نفسك بآية الكرسي",
            adhkarHintEn = "Sleep Adhkar & Qiyam • Recite Ayat al-Kursi",
            verse = ThematicVerseRef(
                surahNumber = 73,
                ayahNumber = 6,
                titleEn = "Stillness of Night",
                titleAr = "ناشئة الليل",
                arabicSnippet = "إِنَّ نَاشِئَةَ ٱلَّيْلِ هِىَ أَشَدُّ وَطْـًٔا وَأَقْوَمُ قِيلًا",
                translationSnippet = "Indeed, the hours of the night are more effective for concurrence [of heart and tongue] and more suitable for words."
            )
        )
    }

    fun randomCuratedVerse(): ThematicVerseRef {
        val pool = dailyFeaturedVerses + topics.flatMap { it.verses }
        return pool.random()
    }
}
