package com.example.model

data class ProphetStory(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val titleAr: String,
    val titleEn: String,
    val storyAr: String,
    val storyEn: String,
    val relatedVerses: List<Pair<Int, Int>>, // Surah to Ayah
    val keyVerseArabic: String
)

object ProphetsData {
    val stories = listOf(
        ProphetStory(
            id = "adam",
            nameAr = "آدم عليه السلام",
            nameEn = "Adam (AS)",
            titleAr = "أبو البشر وأول الأنبياء",
            titleEn = "Father of Humanity & First Prophet",
            storyAr = "خلق الله تعالى آدم عليه السلام بيده من تراب الأرض ونفخ فيه من روحه، وعلّمه الأسماء كلها، وأمر الملائكة بالسجود له تكريماً فامتنع إبليس استكباراً. أسكنه الله وزوجه حواء الجنة، ثم أنزلهما إلى الأرض بعد أن تاب الله عليهما وجعله في الأرض خليفة ليعمرها بعبادة الله وحده.",
            storyEn = "Allah created Adam from clay, breathed His spirit into him, and taught him the names of all things. All angels bowed in honor except Iblis out of arrogance. After slipping in Paradise and sincerely repenting, Allah forgave Adam and Hawwa and appointed Adam as the first steward and prophet on earth.",
            relatedVerses = listOf(2 to 30, 2 to 37, 7 to 23),
            keyVerseArabic = "قَالَا رَبَّنَا ظَلَمْنَآ أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ ٱلْخَٰسِرِينَ"
        ),
        ProphetStory(
            id = "idris",
            nameAr = "إدريس عليه السلام",
            nameEn = "Idris (AS)",
            titleAr = "الصديق النبي المرفوع مكاناً علياً",
            titleEn = "The Truthful Prophet Raised High",
            storyAr = "أحد الأنبياء الصالحين بعد آدم عليه السلام، كان صدّيقاً نبياً كثير الذكر والعبادة والعلم، وأول من خطّ بالقلم، ورفعه الله مكاناً علياً لصدقه وإخلاصه في الدعوة إلى التوحيد.",
            storyEn = "Mentioned in the Quran as a truthful prophet of high spiritual rank, Idris (AS) dedicated his life to worship, wisdom, and guiding people toward truth, and Allah raised him to an exalted station.",
            relatedVerses = listOf(19 to 56, 21 to 85),
            keyVerseArabic = "وَٱذْكُرْ فِى ٱلْكِتَٰبِ إِدْرِيسَ ۚ إِنَّهُۥ كَانَ صِدِّيقًا نَّبِيًّا"
        ),
        ProphetStory(
            id = "nuh",
            nameAr = "نوح عليه السلام",
            nameEn = "Nuh (AS)",
            titleAr = "شيخ المرسلين وصاحب السفينة",
            titleEn = "Builder of the Ark",
            storyAr = "دعا نوح عليه السلام قومه إلى عبادة الله وحده تسعمائة وخمسين عاماً ليلاً ونهاراً سراً وجهاراً، فلم يؤمن معه إلا قليل. فأمره الله ببناء السفينة، وحين جاء الطوفان نجّى الله نوحاً ومن آمن معه في الفلك المشحون وأغرق الظالمين.",
            storyEn = "Nuh (AS) called his people to monotheism tirelessly for 950 years. Only a humble few believed. Commanded by Allah, he built the Ark; when the floodwaters rose, Allah saved Nuh and the believers aboard while the rejecters perished.",
            relatedVerses = listOf(11 to 37, 29 to 14, 71 to 1),
            keyVerseArabic = "فَٱصْنَعِ ٱلْفُلْكَ بِأَعْيُنِنَا وَوَحْيِنَا"
        ),
        ProphetStory(
            id = "hud",
            nameAr = "هود عليه السلام",
            nameEn = "Hud (AS)",
            titleAr = "رسول الله إلى قوم عاد",
            titleEn = "Messenger to the People of 'Ad",
            storyAr = "أُرسل هود إلى قبيلة عاد بالأحقاف، وكانوا أصحاب قوة وأجسام عظيمة وبنيان شاهق، فاغتروا بقوتهم وعبدوا الأصنام. دعاهم هود إلى التوحيد والاستغفار فكذبوه، فأهلكهم الله بريح صرصر عاتية ونجّى هوداً والذين آمنوا معه.",
            storyEn = "Sent to the mighty civilization of 'Ad, who took pride in towering monuments and physical strength, Hud (AS) urged them to worship Allah alone and abandon oppression. When they persisted in arrogance, a fierce wind destroyed them while Hud and the believers were saved.",
            relatedVerses = listOf(7 to 65, 11 to 50, 69 to 6),
            keyVerseArabic = "وَإِلَىٰ عَادٍ أَخَاهُمْ هُودًا ۚ قَالَ يَٰقَوْمِ ٱعْبُدُوا۟ ٱللَّهَ مَا لَكُم مِّنْ إِلَٰهٍ غَيْرُهُۥ"
        ),
        ProphetStory(
            id = "salih",
            nameAr = "صالح عليه السلام",
            nameEn = "Salih (AS)",
            titleAr = "رسول الله إلى ثمود وآية الناقة",
            titleEn = "Messenger to Thamud",
            storyAr = "أرسل الله صالحاً عليه السلام إلى قوم ثمود الذين كانوا ينحتون من الجبال بيوتاً، وأيدّه الله بمعجزة الناقة، وأمرهم ألا يمسّوها بسوء. لكنهم عقروا الناقة عناداً، فأخذتهم الصيحة والرجفة بعد ثلاثة أيام ونجى صالح ومن آمن معه.",
            storyEn = "Salih (AS) was sent to Thamud, skilled stone-carvers of mountainous homes. Allah granted them the miraculous she-camel as a clear sign, warning them not to harm her. After they slew the camel in defiance, a mighty blast overtook them while Salih and his followers were saved.",
            relatedVerses = listOf(7 to 73, 11 to 61, 91 to 11),
            keyVerseArabic = "يَٰقَوْمِ هَٰذِهِۦ نَاقَةُ ٱللَّهِ لَكُمْ ءَايَةً فَذَرُوهَا تَأْكُلْ فِىٓ أَرْضِ ٱللَّهِ"
        ),
        ProphetStory(
            id = "ibrahim",
            nameAr = "إبراهيم عليه السلام",
            nameEn = "Ibrahim (AS)",
            titleAr = "خليل الرحمن وإمام الحنفاء",
            titleEn = "Friend of Allah (Khalilullah)",
            storyAr = "نشأ إبراهيم عليه السلام متفكراً في ملكوت السماوات والأرض، وكسّر أصنام قومه إقامةً للحجة، فألقوه في النار فجعلها الله برداً وسلاماً عليه. هاجر في سبيل الله ورزقه الله إسماعيل وإسحاق، وبنى مع ابنه إسماعيل قواعد البيت الحرام بمكة ودعا للذرية الصالحة.",
            storyEn = "Ibrahim (AS) rejected idol worship through pure reason and devotion. When thrown into a blazing fire by his people, Allah commanded the fire to be cool and peaceful. Tested with immense trials, he and his son Ismail later raised the foundations of the Sacred Kaaba in Makkah.",
            relatedVerses = listOf(2 to 127, 21 to 69, 14 to 37),
            keyVerseArabic = "قُلْنَا يَٰنَارُ كُونِى بَرْدًا وَسَلَٰمًا عَلَىٰٓ إِبْرَٰهِيمَ"
        ),
        ProphetStory(
            id = "lut",
            nameAr = "لوط عليه السلام",
            nameEn = "Lut (AS)",
            titleAr = "الداعي إلى الطهر والعفاف",
            titleEn = "Messenger of Moral Purity",
            storyAr = "آمن لوط عليه السلام بعمه إبراهيم وهاجر ثم أرسله الله إلى أهل سدوم ينهاهم عن الفواحش وقطع السبيل، فكذبوه وهمّوا بإخراجه، فأنجاه الله وأهله إلا امرأته، وأمطر على القرية الظالمة حجارة من سجيل.",
            storyEn = "Nephew of Ibrahim (AS), Lut was sent to warn his townspeople against grave moral corruption and injustice. When they refused to repent, angels instructed Lut and his faithful family to depart by night before the city was overturned.",
            relatedVerses = listOf(7 to 80, 11 to 77, 15 to 61),
            keyVerseArabic = "إِنَّا مُنجُوكَ وَأَهْلَكَ"
        ),
        ProphetStory(
            id = "ismail",
            nameAr = "إسماعيل عليه السلام",
            nameEn = "Ismail (AS)",
            titleAr = "صادق الوعد وصاحب الذبيح",
            titleEn = "The Truthful in Promise",
            storyAr = "نشأ إسماعيل عليه السلام في وادي مكة المبارك عند بئر زمزم، وكان مطيعاً لربه ووالده حين استسلم لأمر الله في رؤيا الذبح ففداه الله بذبح عظيم، وشارك أباه إبراهيم في بناء الكعبة المشرفة.",
            storyEn = "Raised in the barren valley of Makkah beside the blessed spring of Zamzam, Ismail (AS) demonstrated extraordinary submission when tested alongside his father Ibrahim, and together they built the Kaaba.",
            relatedVerses = listOf(19 to 54, 37 to 102, 2 to 127),
            keyVerseArabic = "قَالَ يَٰٓأَبَتِ ٱفْعَلْ مَا تُؤْمَرُ ۖ سَتَجِدُنِىٓ إِن شَآءَ ٱللَّهُ مِنَ ٱلصَّٰبِرِينَ"
        ),
        ProphetStory(
            id = "ishaq_yaqub",
            nameAr = "إسحاق ويعقوب عليهما السلام",
            nameEn = "Ishaq & Yaqub (AS)",
            titleAr = "سلسلة النبوة والبركة",
            titleEn = "Prophets of Faith & Patience",
            storyAr = "بشّرت الملائكة إبراهيم وسارة بإسحاق ومن وراء إسحاق يعقوب. وعاش يعقوب (إسرائيل) عليه السلام صابراً محتسباً عند فقد ابنه يوسف، حتى ردّ الله عليه بصره وجمع شمل أسرته في مصر.",
            storyEn = "Ishaq (AS) was blessed with prophethood and a righteous son, Yaqub (AS), who modeled steadfast patience ('Sabr Jamil') during years of grief over losing Yusuf until Allah reunited the entire family.",
            relatedVerses = listOf(11 to 71, 12 to 86, 21 to 72),
            keyVerseArabic = "قَالَ إِنَّمَآ أَشْكُوا۟ بَثِّى وَحُزْنِىٓ إِلَى ٱللَّهِ"
        ),
        ProphetStory(
            id = "yusuf",
            nameAr = "يوسف عليه السلام",
            nameEn = "Yusuf (AS)",
            titleAr = "أحسن القصص والعفة والصبر",
            titleEn = "The Best of Stories",
            storyAr = "رأى يوسف عليه السلام أحد عشر كوكباً والشمس والقمر له ساجدين، فألقاه إخوته في البئر غيرةً، ثم بيع في مصر وابتُلي في بيت العزيز والسجن فصبر وعفّ، ثم مكّن الله له في الأرض فصار على خزائن مصر، وعفا عن إخوته وقال: لا تثريب عليكم اليوم.",
            storyEn = "Thrown into a well by jealous brothers, sold into Egypt, and unjustly imprisoned despite his integrity, Yusuf (AS) never lost trust in Allah. Raised from prison to stewardship of Egypt during famine, he forgave his brothers with grace.",
            relatedVerses = listOf(12 to 4, 12 to 90, 12 to 92),
            keyVerseArabic = "قَالَ لَا تَثْرِيبَ عَلَيْكُمُ ٱلْيَوْمَ ۖ يَغْفِرُ ٱللَّهُ لَكُمْ ۖ وَهُوَ أَرْحَمُ ٱلرَّٰحِمِينَ"
        ),
        ProphetStory(
            id = "ayyub",
            nameAr = "أيوب عليه السلام",
            nameEn = "Ayyub (AS)",
            titleAr = "إمام الصابرين الشاكرين",
            titleEn = "Exemplar of Steadfast Patience",
            storyAr = "ابتُلي أيوب عليه السلام في ماله وأهله وجسده سنوات طويلة، فلم يجزع ولم يشتكِ إلا إلى ربه بأدب وتواضع، فأمره الله أن يضرب الأرض برجله فأنبع له عين ماء باردة شُفي بها وردّ الله عليه أهله ومثلهم معهم.",
            storyEn = "Tested severely with the loss of wealth, children, and health for years, Ayyub (AS) remained grateful and prayerful. Allah answered his humble call with a healing spring and restored his family and blessings twofold.",
            relatedVerses = listOf(21 to 83, 38 to 41, 38 to 44),
            keyVerseArabic = "أَنِّى مَسَّنِىَ ٱلضُّرُّ وَأَنتَ أَرْحَمُ ٱلرَّٰحِمِينَ"
        ),
        ProphetStory(
            id = "shuayb",
            nameAr = "شعيب عليه السلام",
            nameEn = "Shu'ayb (AS)",
            titleAr = "خطيب الأنبياء ورسول أهل مدين",
            titleEn = "Messenger to Madyan",
            storyAr = "أُرسل شعيب عليه السلام إلى أهل مدين الذين كانوا يبخسون الناس أشياءهم وينقصون المكيال والميزان، فوعظهم بأبلغ بيان لدين الله والعدل في المعاملات، فأبوا إلا الاستكبار فأخذتهم الرجفة وعذاب يوم الظلة.",
            storyEn = "Known for his eloquence, Shu'ayb (AS) was sent to Madyan to establish monotheism and economic honesty in weights and measures. Those who mocked the truth perished, while Shu'ayb and the believers were rescued.",
            relatedVerses = listOf(7 to 85, 11 to 84, 26 to 177),
            keyVerseArabic = "أَوْفُوا۟ ٱلْكَيْلَ وَٱلْمِيزَانَ بِٱلْقِسْطِ ۖ وَلَا تَبْخَسُوا۟ ٱلنَّاسَ أَشْيَآءَهُمْ"
        ),
        ProphetStory(
            id = "musa",
            nameAr = "موسى وهارون عليهما السلام",
            nameEn = "Musa & Harun (AS)",
            titleAr = "كليم الله ومنقذ بني إسرائيل",
            titleEn = "The One Who Spoke With Allah",
            storyAr = "حفظ الله موسى عليه السلام رضيعاً في التابوت حتى تربّى في قصر فرعون، ثم هاجر إلى مدين، وعاد نبياً مرسلاً ومعه أخوه هارون وأيّده الله بالعصا واليد البيضاء. واجه طغيان فرعون وأنجى الله بني إسرائيل بشقّ البحر، وأنزل عليه التوراة على جبل الطور.",
            storyEn = "Protected in infancy in the Nile and raised in Pharaoh's own palace, Musa (AS) was chosen at Mount Tur alongside his brother Harun (AS). Armed with the staff and shining hand, he confronted Pharaoh's tyranny, led his people through the parted sea, and received the Torah.",
            relatedVerses = listOf(20 to 25, 26 to 62, 28 to 7),
            keyVerseArabic = "قَالَ كَلَّآ ۖ إِنَّ مَعِىَ رَبِّى سَيَهْدِينِ"
        ),
        ProphetStory(
            id = "dawud_sulaiman",
            nameAr = "داود وسليمان عليهما السلام",
            nameEn = "Dawud & Sulaiman (AS)",
            titleAr = "الملكان النبيان الشاكران",
            titleEn = "Prophet-Kings of Wisdom & Gratitude",
            storyAr = "آتى الله داود عليه السلام الملك والحكمة والزبور، وألان له الحديد، وكانت الجبال والطير تسبّح معه. وورثه ابنه سليمان عليه السلام، وسخّر الله له الريح والجن وعلّمه منطق الطير والنمل، فكان دائم الشكر والحمد لنعم ربه.",
            storyEn = "Allah granted Dawud (AS) kingship, the Psalms (Zabur), softened iron, and mountains singing Allah's praise with him. His son Sulaiman (AS) inherited wisdom, understood the speech of birds and ants, and used his vast kingdom in humble gratitude.",
            relatedVerses = listOf(21 to 79, 27 to 19, 34 to 10),
            keyVerseArabic = "رَبِّ أَوْزِعْنِىٓ أَنْ أَشْكُرَ نِعْمَتَكَ ٱلَّتِىٓ أَنْعَمْتَ عَلَىَّ وَعَلَىٰ وَٰلِدَىَّ"
        ),
        ProphetStory(
            id = "yunus",
            nameAr = "يونس عليه السلام",
            nameEn = "Yunus (AS)",
            titleAr = "ذو النون وصاحب التسبيح في الظلمات",
            titleEn = "Prophet in the Belly of the Whale",
            storyAr = "خرج يونس عليه السلام مغاضباً قبل أن يُؤذن له، فركب السفينة ثم التُقِمَ في بطن الحوت، فنادى ربه في الظلمات: لا إله إلا أنت سبحانك إني كنت من الظالمين، فاستجاب الله له ونجّاه، وآمن قومه في نينوى فكشف الله عنهم العذاب.",
            storyEn = "After leaving his town prematurely and being swallowed by a great whale in the deep sea, Yunus (AS) called out in profound repentance from the depths of darkness. Allah answered him, cast him safely ashore, and guided his entire city of Nineveh to believe.",
            relatedVerses = listOf(21 to 87, 37 to 139, 10 to 98),
            keyVerseArabic = "فَنَادَىٰ فِى ٱلظُّلُمَٰتِ أَن لَّآ إِلَٰهَ إِلَّآ أَنتَ سُبْحَٰنَكَ إِنِّى كُنتُ مِنَ ٱلظَّٰلِمِينَ"
        ),
        ProphetStory(
            id = "zakariyya_yahya",
            nameAr = "زكريا ويحيى عليهما السلام",
            nameEn = "Zakariyya & Yahya (AS)",
            titleAr = "دعاء الكبر وبشارة يحيى",
            titleEn = "Answered Prayer & Pure Devotion",
            storyAr = "دعا زكريا عليه السلام ربه دعاءً خفياً وقد اشتعل الرأس شيباً أن يرزقه ولداً صالحاً، فبشّرته الملائكة بيحيى عليه السلام، الذي آتاه الله الحكم صبياً وكان تقياً باراً بوالديه.",
            storyEn = "In advanced old age, Zakariyya (AS) whispered a heartfelt prayer for a righteous heir. Allah answered him with the glad tidings of Yahya (AS), endowed with wisdom, compassion, and devotion from youth.",
            relatedVerses = listOf(19 to 3, 19 to 12, 3 to 38),
            keyVerseArabic = "قَالَ رَبِّ إِنِّى وَهَنَ ٱلْعَظْمُ مِنِّى وَٱشْتَعَلَ ٱلرَّأْسُ شَيْبًا وَلَمْ أَكُنۢ بِدُعَآئِكَ رَبِّ شَقِيًّا"
        ),
        ProphetStory(
            id = "isa",
            nameAr = "عيسى عليه السلام",
            nameEn = "Isa (AS)",
            titleAr = "كلمة الله وروح منه وابن مريم",
            titleEn = "Isa ibn Maryam — Messiah & Prophet",
            storyAr = "اصطفى الله السيدة مريم عليها السلام وطهّرها وبشّرها بولادة عيسى عليه السلام من غير أب آيةً للعالمين. فتكلّم في المهد صبياً: إني عبد الله آتاني الكتاب وجعلني نبياً، وأيّده الله بالإنجيل وإبراء الأكمه والأبرص وإحياء الموتى بإذن الله، ثم رفعه الله إليه.",
            storyEn = "Born miraculously to the pure Maryam (AS), Isa (AS) spoke from the cradle declaring himself a servant and prophet of Allah. Given the Injil and clear miracles by Allah's leave—healing the blind and raising the dead—he called people to worship Allah alone until Allah raised him up.",
            relatedVerses = listOf(3 to 45, 19 to 30, 4 to 157),
            keyVerseArabic = "قَالَ إِنِّى عَبْدُ ٱللَّهِ ءَاتَىٰنِىَ ٱلْكِتَٰبَ وَجَعَلَنِى نَبِيًّا"
        ),
        ProphetStory(
            id = "muhammad",
            nameAr = "محمد ﷺ",
            nameEn = "Muhammad ﷺ",
            titleAr = "خاتم الأنبياء ورحمة للعالمين",
            titleEn = "Seal of the Prophets & Mercy to All Worlds",
            storyAr = "وُلد سيدنا محمد بن عبد الله ﷺ بمكة المكرمة وعُرف بالصادق الأمين، ونزل عليه الوحي بالقرآن الكريم في غار حراء وعمره أربعون عاماً. دعا إلى التوحيد ومكارم الأخلاق ثلاث عشرة سنة بمكة ثم هاجر إلى المدينة المنورة وأقام دولة العدل والإسلام، وبعثه الله رحمة للعالمين وأتمّ به الدين.",
            storyEn = "Known as Al-Sadiq Al-Amin in Makkah, Muhammad ﷺ received the first revelation of the Holy Quran in Cave Hira at age forty. Through thirteen years of steadfast endurance in Makkah and ten transformative years in Madinah, he established justice, mercy, and the final complete message for all humanity.",
            relatedVerses = listOf(21 to 107, 33 to 40, 68 to 4, 96 to 1),
            keyVerseArabic = "وَمَآ أَرْسَلْنَٰكَ إِلَّا رَحْمَةً لِّلْعَٰلَمِينَ"
        )
    )
}
