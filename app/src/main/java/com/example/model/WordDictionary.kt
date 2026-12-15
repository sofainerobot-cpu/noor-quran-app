package com.example.model

/**
 * Built-in offline fallback dictionary of frequent Quranic words & phrases
 * used alongside Quran.com API v4 word-by-word meanings when offline or loading.
 */
object WordDictionary {

    data class Entry(val transliteration: String, val meaningEn: String, val meaningAr: String)

    private fun normalizeArabic(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            when {
                c in '\u064B'..'\u065F' || c in '\u06D6'..'\u06ED' || c == '\u0670' || c == '\u0640' -> Unit
                c == 'ٱ' || c == 'أ' || c == 'إ' || c == 'آ' -> sb.append('ا')
                c == 'ى' -> sb.append('ي')
                c == 'ة' -> sb.append('ه')
                c in '\u0621'..'\u064A' -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private val entries: Map<String, Entry> = mapOf(
        "بسم" to Entry("bismi", "In the name of", "ابتداءً باسم الله والاستعانة به"),
        "الله" to Entry("Allahu", "Allah (God)", "لفظ الجلالة، الإله الحق المعبود وحده"),
        "الرحمن" to Entry("ar-Rahmani", "The Entirely Merciful", "ذو الرحمة الواسعة الشاملة لجميع الخلق"),
        "الرحيم" to Entry("ar-Rahimi", "The Especially Merciful", "الموصل رحمته الخاصة بالمؤمنين"),
        "الحمد" to Entry("al-hamdu", "All praise and thanks", "الثناء الكامل على الله بصفات كماله"),
        "لله" to Entry("lillahi", "to Allah / for Allah", "مختص بالله وحده"),
        "رب" to Entry("Rabbi", "Lord / Sustainer", "المالك المربي المدبر لشؤون خلقه"),
        "العالمين" to Entry("al-'alamin", "of the worlds", "كل ما سوى الله من العوالم والمخلوقات"),
        "مالك" to Entry("Maliki", "Sovereign / Master", "المتصرف المالك للأمر كله"),
        "يوم" to Entry("yawmi", "Day", "الوقت والزمان، والمراد يوم القيامة"),
        "الدين" to Entry("ad-din", "of Recompense / Judgment", "الجزاء والحساب"),
        "اياك" to Entry("iyyaka", "You alone", "نخصك وحدك دون سواك"),
        "نعبد" to Entry("na'budu", "we worship", "نخضع ونذل بالطاعة والمحبة"),
        "نستعين" to Entry("nasta'in", "we ask for help", "نطلب العون والتوفيق"),
        "اهدنا" to Entry("ihdina", "Guide us", "دلّنا وأرشدنا وثبتنا"),
        "الصراط" to Entry("as-sirata", "the path", "الطريق الواضح المستقيم"),
        "المستقيم" to Entry("al-mustaqim", "the straight", "الذي لا اعوجاج فيه"),
        "صراط" to Entry("sirata", "the path of", "طريق ومنهج"),
        "الذين" to Entry("alladhina", "those who", "اسم موصول للجمع"),
        "انعمت" to Entry("an'amta", "You bestowed favor", "تفضلت عليهم بالهداية والإيمان"),
        "عليهم" to Entry("'alayhim", "upon them", "عليهم"),
        "غير" to Entry("ghayri", "not (of)", "سوى / خلاف"),
        "المغضوب" to Entry("al-maghdubi", "those who earned anger", "الذين علموا الحق وتركوه عناداً"),
        "ولا" to Entry("wa la", "and not", "وحرف نفي وعطف"),
        "الضالين" to Entry("ad-dallin", "those who went astray", "التائهين عن الحق بجهل"),
        "قل" to Entry("qul", "Say", "أمر للنبي ﷺ وللأمة بالبيان والبلاغ"),
        "هو" to Entry("huwa", "He is", "ضمير غائب يعود على الله تعالى"),
        "احد" to Entry("Ahad", "the One", "الواحد المتفرد في ذاته وصفاته"),
        "الصمد" to Entry("as-Samad", "the Eternal Refuge", "السيد الذي تقصده الخلائق في حوائجها"),
        "لم" to Entry("lam", "not", "أداة نفي وجزم"),
        "يلد" to Entry("yalid", "beget", "ليس له ولد"),
        "يولد" to Entry("yulad", "be born", "ليس له والد"),
        "كفوا" to Entry("kufuwan", "equivalent / comparable", "مثيل أو نظير أو شبيه"),
        "اعوذ" to Entry("a'udhu", "I seek refuge", "ألتجئ وأعتصم وأتحصن"),
        "برب" to Entry("bi-Rabbi", "in the Lord of", "برب وخالق ومدبر"),
        "الفلق" to Entry("al-falaq", "the daybreak", "الصبح الذي ينفلق عن ظلمة الليل"),
        "من" to Entry("min", "from", "حرف جر"),
        "شر" to Entry("sharri", "the evil of", "الأذى والضرر"),
        "ما" to Entry("ma", "what / that which", "الذي"),
        "خلق" to Entry("khalaq", "He created", "أوجده الله وقدره"),
        "الناس" to Entry("an-nas", "mankind", "البشر والإنسان"),
        "ملك" to Entry("Malik", "Sovereign / King", "المتصرف في الخلق"),
        "اله" to Entry("Ilah", "God / Deity", "المعبود بحق"),
        "الحي" to Entry("al-Hayy", "the Ever-Living", "ذي الحياة الكاملة الدائمة"),
        "القيوم" to Entry("al-Qayyum", "the Sustainer", "القائم بنفسه المقيم لغيره"),
        "ان" to Entry("inna", "indeed", "حرف توكيد"),
        "مع" to Entry("ma'a", "with", "مقارن ومصاحب"),
        "العسر" to Entry("al-'usr", "hardship", "الشدة والضيق"),
        "يسرا" to Entry("yusra", "ease", "الفرج والسعة والسهولة"),
        "ربنا" to Entry("Rabbana", "Our Lord", "يا ربنا وخالقنا"),
        "اتنا" to Entry("atina", "grant us", "أعطنا وهب لنا"),
        "الدنيا" to Entry("ad-dunya", "this world", "الحياة الدنيا"),
        "حسنه" to Entry("hasanah", "good", "الخير والعافية والبركة"),
        "الاخره" to Entry("al-akhirah", "the Hereafter", "الدار الآخرة"),
        "وقنا" to Entry("wa qina", "and protect us", "واحفظنا واصرف عنا"),
        "عذاب" to Entry("'adhab", "punishment", "العقوبة والألم"),
        "النار" to Entry("an-nar", "the Fire", "جهنم أعاذنا الله منها"),
        "سبحان" to Entry("Subhana", "Exalted / Glory be to", "تنزيه الله عن كل نقص"),
        "يا" to Entry("ya", "O", "أداة نداء"),
        "ايها" to Entry("ayyuha", "O you", "أداة نداء وتنبيه"),
        "امنوا" to Entry("amanu", "believed", "صدقوا بالله ورسوله وعملوا الصالحات"),
        "اتقوا" to Entry("ittaqu", "fear / be mindful of", "اجعلوا بينكم وبين عذاب الله وقاية بالطاعة"),
        "الصلاه" to Entry("as-salah", "the prayer", "العبادة المفروضة ذات الركوع والسجود"),
        "الزكاه" to Entry("az-zakah", "the obligatory charity", "الصدقة المفروضة تطهيراً للمال"),
        "الصبر" to Entry("as-sabr", "patience", "حبس النفس على الطاعة وعن المعصية وعلى البلاء"),
        "الجنه" to Entry("al-jannah", "Paradise", "دار النعيم المقيم للمتقين"),
        "الارض" to Entry("al-ard", "the earth", "الكوكب والأرض التي نمشي عليها"),
        "السماوات" to Entry("as-samawat", "the heavens", "السماوات السبع الطباق"),
        "الشمس" to Entry("ash-shams", "the sun", "الشمس المنيرة"),
        "القمر" to Entry("al-qamar", "the moon", "القمر"),
        "الليل" to Entry("al-layl", "the night", "وقت الظلام والسكون"),
        "النهار" to Entry("an-nahar", "the day", "وقت الضياء والعمل"),
        "القلب" to Entry("al-qalb", "the heart", "الفؤاد ومحل الإيمان"),
        "القلوب" to Entry("al-qulub", "the hearts", "القلوب والأفئدة"),
        "ذكر" to Entry("dhikr", "remembrance", "تسبيح الله وذكره وتلاوة كتابه"),
        "تطمين" to Entry("tatma'innu", "find rest / assurance", "تسكن وتستقر وتأمن"),
        "تطمئن" to Entry("tatma'innu", "find rest / assurance", "تسكن وتستقر وتأمن"),
        "رحمه" to Entry("rahmah", "mercy", "الرفق والإحسان والفضل من الله"),
        "هدي" to Entry("hudan", "guidance", "البيان والإرشاد إلى الحق"),
        "نور" to Entry("nur", "light", "الضياء والهداية"),
        "كتاب" to Entry("kitab", "Book / Scripture", "القرآن الكريم أو الكتاب المكتوب"),
        "مبين" to Entry("mubin", "clear / manifest", "واضح الدلالة والحجة"),
        "غفور" to Entry("Ghafur", "All-Forgiving", "كثير المغفرة لذنوب عباده"),
        "عليم" to Entry("'Alim", "All-Knowing", "المحيط علمه بكل شيء"),
        "حكيم" to Entry("Hakim", "All-Wise", "الذي يضع كل شيء في موضعه بحكمة"),
        "سميع" to Entry("Sami'", "All-Hearing", "الذي يسمع كل الأصوات"),
        "بصير" to Entry("Basir", "All-Seeing", "الذي يرى كل شيء لا يخفى عليه خافية"),
        "قدير" to Entry("Qadir", "All-Powerful", "كامل القدرة لا يعجزه شيء")
    )

    fun lookup(wordArabic: String): Entry? {
        val norm = normalizeArabic(wordArabic)
        entries[norm]?.let { return it }
        // Try stripping single-letter conjunction prefix و / ف / ب / ل
        if (norm.length > 3 && (norm[0] == 'و' || norm[0] == 'ف' || norm[0] == 'ب' || norm[0] == 'ل')) {
            entries[norm.substring(1)]?.let { return it }
        }
        return null
    }
}
