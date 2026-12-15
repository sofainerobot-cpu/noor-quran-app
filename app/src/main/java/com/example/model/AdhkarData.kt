package com.example.model

enum class AdhkarCategory(val titleAr: String, val titleEn: String) {
    MORNING("أذكار الصباح", "Morning Adhkar"),
    EVENING("أذكار المساء", "Evening Adhkar"),
    AFTER_PRAYER("أذكار بعد الصلاة", "After Prayer"),
    SLEEP("أذكار النوم", "Before Sleep")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val textArabic: String,
    val translationEn: String,
    val virtueAr: String,
    val virtueEn: String,
    val targetCount: Int
)

object AdhkarData {
    val items = listOf(
        // Morning
        DhikrItem(
            id = "m1",
            category = AdhkarCategory.MORNING,
            textArabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            translationEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah alone.",
            virtueAr = "حصن المسلم — أذكار الصباح (مرة واحدة)",
            virtueEn = "Hisn al-Muslim • Morning (1x)",
            targetCount = 1
        ),
        DhikrItem(
            id = "m2",
            category = AdhkarCategory.MORNING,
            textArabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            translationEn = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant... forgive me, for none forgives sins except You.",
            virtueAr = "سيد الاستغفار — من قالها موقناً بها فمات من يومه دخل الجنة",
            virtueEn = "Sayyid al-Istighfar (Master Supplication for Forgiveness) • 1x",
            targetCount = 1
        ),
        DhikrItem(
            id = "m3",
            category = AdhkarCategory.MORNING,
            textArabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            translationEn = "In the name of Allah with whose name nothing is harmed on earth nor in the heavens, and He is The All-Hearing, The All-Knowing.",
            virtueAr = "من قالها ثلاثاً لم يضره شيء بإذن الله",
            virtueEn = "Recite 3 times for protection from all harm",
            targetCount = 3
        ),
        DhikrItem(
            id = "m4",
            category = AdhkarCategory.MORNING,
            textArabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            translationEn = "Glory be to Allah and praise Him.",
            virtueAr = "من قالها مائة مرة حُطّت خطاياه وإن كانت مثل زبد البحر",
            virtueEn = "Recite 100 times for immense forgiveness",
            targetCount = 100
        ),
        DhikrItem(
            id = "m5",
            category = AdhkarCategory.MORNING,
            textArabic = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            translationEn = "Allah is sufficient for me. There is no deity except Him. Upon Him I rely, and He is the Lord of the Mighty Throne.",
            virtueAr = "من قالها سبع مرات كفاه الله ما أهمه",
            virtueEn = "Recite 7 times; Allah suffices you in all worries",
            targetCount = 7
        ),

        // Evening
        DhikrItem(
            id = "e1",
            category = AdhkarCategory.EVENING,
            textArabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            translationEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            virtueAr = "حصن المسلم — أذكار المساء (مرة واحدة)",
            virtueEn = "Hisn al-Muslim • Evening (1x)",
            targetCount = 1
        ),
        DhikrItem(
            id = "e2",
            category = AdhkarCategory.EVENING,
            textArabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            translationEn = "I seek refuge in the perfect words of Allah from the evil of that which He has created.",
            virtueAr = "من قالها حين يمسي ثلاث مرات لم تضره حُمَة تلك الليلة",
            virtueEn = "Recite 3 times in the evening for night protection",
            targetCount = 3
        ),
        DhikrItem(
            id = "e3",
            category = AdhkarCategory.EVENING,
            textArabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            translationEn = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad ﷺ as my Prophet.",
            virtueAr = "من قالها ثلاثاً كان حقاً على الله أن يرضيه يوم القيامة",
            virtueEn = "Recite 3 times",
            targetCount = 3
        ),
        DhikrItem(
            id = "e4",
            category = AdhkarCategory.EVENING,
            textArabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            translationEn = "O Allah, send Your peace and blessings upon our Prophet Muhammad.",
            virtueAr = "من صلى عليّ حين يصبح عشراً وحين يمسي عشراً أدركته شفاعتي",
            virtueEn = "Recite 10 times morning & evening",
            targetCount = 10
        ),

        // After Prayer
        DhikrItem(
            id = "p1",
            category = AdhkarCategory.AFTER_PRAYER,
            textArabic = "أَسْتَغْفِرُ اللَّهَ",
            translationEn = "I seek the forgiveness of Allah.",
            virtueAr = "كان النبي ﷺ إذا انصرف من صلاته استغفر ثلاثاً",
            virtueEn = "Say 3 times immediately after Salam",
            targetCount = 3
        ),
        DhikrItem(
            id = "p2",
            category = AdhkarCategory.AFTER_PRAYER,
            textArabic = "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            translationEn = "O Allah, You are Peace and from You comes peace. Blessed are You, O Owner of Majesty and Honor.",
            virtueAr = "دعاء ثابت بعد السلام من الصلاة",
            virtueEn = "Sunnah supplication after Fard prayer (1x)",
            targetCount = 1
        ),
        DhikrItem(
            id = "p3",
            category = AdhkarCategory.AFTER_PRAYER,
            textArabic = "سُبْحَانَ اللَّهِ",
            translationEn = "Glory be to Allah.",
            virtueAr = "ثلاثاً وثلاثين مرة دبر كل صلاة",
            virtueEn = "33 times after each obligatory prayer",
            targetCount = 33
        ),
        DhikrItem(
            id = "p4",
            category = AdhkarCategory.AFTER_PRAYER,
            textArabic = "الْحَمْدُ لِلَّهِ",
            translationEn = "All praise is due to Allah.",
            virtueAr = "ثلاثاً وثلاثين مرة دبر كل صلاة",
            virtueEn = "33 times after each obligatory prayer",
            targetCount = 33
        ),
        DhikrItem(
            id = "p5",
            category = AdhkarCategory.AFTER_PRAYER,
            textArabic = "اللَّهُ أَكْبَرُ",
            translationEn = "Allah is the Greatest.",
            virtueAr = "ثلاثاً وثلاثين مرة، وتختم بـ لا إله إلا الله وحده لا شريك له",
            virtueEn = "33 times after each obligatory prayer",
            targetCount = 33
        ),

        // Sleep
        DhikrItem(
            id = "s1",
            category = AdhkarCategory.SLEEP,
            textArabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            translationEn = "In Your name, O Allah, I die and I live.",
            virtueAr = "يُقال عند أخذ المضجع للنوم",
            virtueEn = "Recite upon lying down to sleep (1x)",
            targetCount = 1
        ),
        DhikrItem(
            id = "s2",
            category = AdhkarCategory.SLEEP,
            textArabic = "سُبْحَانَ اللَّهِ (٣٣) ، وَالْحَمْدُ لِلَّهِ (٣٣) ، وَاللَّهُ أَكْبَرُ (٣٤)",
            translationEn = "SubhanAllah (33), Alhamdulillah (33), Allahu Akbar (34).",
            virtueAr = "تسبيح الزهراء رضي الله عنها — خير لكما من خادم",
            virtueEn = "Tasbih Fatimah before sleep",
            targetCount = 1
        ),
        DhikrItem(
            id = "s3",
            category = AdhkarCategory.SLEEP,
            textArabic = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            translationEn = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            virtueAr = "يُقال ثلاث مرات عند النوم",
            virtueEn = "Recite 3 times before sleeping",
            targetCount = 3
        ),
        DhikrItem(
            id = "s4",
            category = AdhkarCategory.SLEEP,
            textArabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            translationEn = "In Your name my Lord, I lie down and in Your name I rise...",
            virtueAr = "دعاء النوم المأثور (مرة واحدة)",
            virtueEn = "Prophetic sleep supplication (1x)",
            targetCount = 1
        )
    )
}
