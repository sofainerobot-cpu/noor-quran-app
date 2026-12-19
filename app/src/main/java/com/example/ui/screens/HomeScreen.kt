package com.example.ui.screens

import com.example.ui.components.RegisterScrollToTop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.local.UserSettings
import com.example.model.AppLanguage
import com.example.model.AyahItem
import com.example.model.HadithItem
import com.example.model.JuzMeta
import com.example.model.QuranCatalog
import com.example.model.SurahMeta
import com.example.model.ThematicCatalog
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.components.FridayKahfReminderCard
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.PremiumGradientCard
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.RamadanCompanionCard
import com.example.ui.components.ReadingStreakAndResumeCard
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.TimeOfDayAyahCard
import com.example.ui.components.rememberVoiceSearchLauncher
import com.example.ui.state.AppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.utils.AyahImageSharer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    searchQuery: String,
    downloadedSurahs: Set<Int>,
    dailyVerse: ThematicVerseRef,
    dailyHadith: HadithItem,
    timeOfDayReflection: ThematicCatalog.TimeOfDayReflection,
    isFriday: Boolean,
    isRamadan: Boolean,
    prayerTimes: PrayerTimesResult?,
    onSearchQueryChange: (String) -> Unit,
    onVoiceSearchQuery: (String) -> Unit,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenSpiritualTab: () -> Unit,
    onListenSurah: (Int) -> Unit,
    onLogTaraweeh: (Int) -> Unit,
    onTriggerRandomAyah: () -> Unit,
    scrollToTopBus: com.example.ui.components.ScrollToTopBus? = null,
    modifier: Modifier = Modifier,
    remoteConfig: com.example.admin.AppRemoteConfig = com.example.admin.AppRemoteConfig()
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Surahs, 1 = Juz
    val clipboard = LocalClipboardManager.current
    val launchVoiceSearch = rememberVoiceSearchLauncher(
        isArabicUi = isArabicUi,
        promptHint = strings.voiceSearchHint,
        onResult = onVoiceSearchQuery
    )

    val jumpTarget = remember(searchQuery) { QuranCatalog.parseJumpToAyah(searchQuery) }

    // Built only once the user actually searches: indexing on every entry
    // delayed the mushaf tab opening.
    val surahIndex = remember(searchQuery.isNotEmpty()) {
        if (searchQuery.isEmpty()) emptyList()
        else QuranCatalog.surahs.map {
            com.example.model.SearchNormalize.indexText(it.nameArabic, it.nameEnglish, it.meaningEnglish)
        }
    }
    val filteredSurahs = remember(searchQuery, surahIndex) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            QuranCatalog.surahs
        } else {
            QuranCatalog.surahs.filterIndexed { i, s ->
                (surahIndex.getOrNull(i)?.let { com.example.model.SearchNormalize.matchesNormalized(q, it) } ?: false) ||
                    s.number.toString() == q
            }
        }
    }

    val lastReadSurah = QuranCatalog.getSurah(settings.lastReadSurah)
    val quickSurahNumbers = remember { listOf(1, 18, 36, 55, 67, 112) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    val mainListState = rememberLazyListState()
    RegisterScrollToTop(scrollToTopBus, mainListState)

        LazyColumn(
            state = mainListState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        Text(
                            text = remoteConfig.appTitle.ifBlank { strings.appTitle },
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = remoteConfig.appSubtitle.ifBlank { strings.appSubtitle },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCycleTheme,
                            modifier = Modifier.testTag("home_theme_cycle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Brightness6,
                                contentDescription = strings.themeLabel,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Surface(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("home_language_toggle")
                        ) {
                            Text(
                                text = if (settings.appLanguage == AppLanguage.ARABIC) "EN" else "عربي",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (remoteConfig.announcementEnabled && remoteConfig.announcement.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = remoteConfig.announcement,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Hero Continue Reading + Daily Ayah
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.2.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            RoundedCornerShape(24.dp)
                        )
                        .testTag("hero_continue_card"),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quran_hero),
                            contentDescription = "Illuminated Islamic archway hero artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xD908231C),
                                            Color(0xEB0B3126)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = Color(0xFFF3D38A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.continueReading,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF3D38A)
                                    )
                                }
                                PremiumButton(
                                    text = if (isArabicUi) {
                                        "${lastReadSurah.nameArabic} : ${QuranCatalog.toArabicDigits(settings.lastReadAyah)}"
                                    } else {
                                        "${lastReadSurah.nameEnglish} ${settings.lastReadSurah}:${settings.lastReadAyah}"
                                    },
                                    onClick = { onOpenSurah(settings.lastReadSurah, settings.lastReadAyah) },
                                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("continue_reading_button")
                                )
                            }

                            // «نور اليوم» (Noor of Today) — shareable as image & double-tap for random Ayah
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.11f),
                                border = BorderStroke(0.8.dp, Color(0x55DFB96B)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(dailyVerse) {
                                        detectTapGestures(
                                            onTap = { onOpenSurah(dailyVerse.surahNumber, dailyVerse.ayahNumber) },
                                            onDoubleTap = { onTriggerRandomAyah() }
                                        )
                                    }
                                    .testTag("daily_verse_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color(0xFFF3D38A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = strings.noorAlYawm,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFF3D38A)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = onTriggerRandomAyah,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .testTag("home_random_ayah_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Shuffle,
                                                    contentDescription = strings.randomAyahTitle,
                                                    tint = Color(0xFFF3D38A),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val sMeta = QuranCatalog.getSurah(dailyVerse.surahNumber)
                                                    val item = AyahItem(
                                                        globalNumber = sMeta.startGlobalAyah + dailyVerse.ayahNumber - 1,
                                                        surahNumber = dailyVerse.surahNumber,
                                                        numberInSurah = dailyVerse.ayahNumber,
                                                        textArabic = dailyVerse.arabicSnippet,
                                                        primaryTranslation = dailyVerse.translationSnippet
                                                    )
                                                    AyahImageSharer.shareAyahAsImage(context, item, showTranslation = true)
                                                },
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .testTag("noor_share_image_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Image,
                                                    contentDescription = strings.shareImageAction,
                                                    tint = Color(0xFFF3D38A),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = dailyVerse.arabicSnippet,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 22.sp,
                                            lineHeight = 36.sp,
                                            color = Color.White,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Text(
                                        text = dailyVerse.translationSnippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Smart Resume «أكمل من حيث توقفت» + Reading Streak Flame & Weekly Progress Ring
            item {
                ReadingStreakAndResumeCard(
                    settings = settings,
                    strings = strings,
                    isArabicUi = isArabicUi,
                    onResumeClick = onOpenSurah
                )
            }

            // Auto-activated Ramadan Mode (countdown & Taraweeh tracker)
            if (isRamadan) {
                item {
                    RamadanCompanionCard(
                        prayerTimes = prayerTimes,
                        taraweehRakahs = settings.taraweehRakahsToday,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onLogTaraweeh = onLogTaraweeh
                    )
                }
            }

            // Auto-activated Friday Mode (Surah Al-Kahf reminder)
            if (isFriday) {
                item {
                    FridayKahfReminderCard(
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onReadKahf = { onOpenSurah(18, 1) },
                        onListenKahf = { onListenSurah(18) }
                    )
                }
            }

            // Daily Hadith Card
            item {
                PremiumGradientCard(
                    isHighlighted = false,
                    modifier = Modifier.testTag("daily_hadith_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatQuote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.hadithOfTheDay,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("${dailyHadith.textAr}\n(${dailyHadith.sourceAr})")
                                    )
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = strings.shareAction,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "«${dailyHadith.textAr}»",
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (!isArabicUi) {
                            Text(
                                text = dailyHadith.textEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = if (isArabicUi) {
                                "${dailyHadith.narratorAr} • ${dailyHadith.sourceAr}"
                            } else {
                                "${dailyHadith.narratorEn} • ${dailyHadith.sourceEn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Ayah of the Moment (based on time of day + Adhkar reminder)
            item {
                TimeOfDayAyahCard(
                    reflection = timeOfDayReflection,
                    isArabicUi = isArabicUi,
                    onOpenVerse = onOpenSurah,
                    onOpenAdhkar = onOpenSpiritualTab
                )
            }

            // Quick Surahs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PremiumSectionHeader(
                        title = if (isArabicUi) "سور مختارة" else "Quick Access",
                        isArabicUi = isArabicUi
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickSurahNumbers, key = { it }) { surahNum ->
                            val meta = QuranCatalog.getSurah(surahNum)
                            AssistChip(
                                onClick = { onOpenSurah(surahNum, 1) },
                                label = {
                                    Text(
                                        text = if (isArabicUi) meta.nameArabic else meta.nameEnglish,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.BookmarkAdded,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.testTag("quick_surah_$surahNum")
                            )
                        }
                    }
                }
            }

            // Filter & Jump to Ayah
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(strings.searchSurahsPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                }
                            }
                            IconButton(
                                onClick = launchVoiceSearch,
                                modifier = Modifier.testTag("home_voice_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = strings.voiceSearchHint,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_surah_filter_input")
                )
            }

            if (jumpTarget != null) {
                item {
                    val (sNum, aNum) = jumpTarget
                    val meta = QuranCatalog.getSurah(sNum)
                    PremiumGradientCard(
                        isHighlighted = true,
                        onClick = { onOpenSurah(sNum, aNum) },
                        modifier = Modifier.testTag("home_jump_to_ayah_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabicUi) {
                                    "${strings.jumpToAyahLabel}: سورة ${meta.nameArabic} ($sNum:$aNum)"
                                } else {
                                    "${strings.jumpToAyahLabel}: ${meta.nameEnglish} $sNum:$aNum"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            PremiumButton(
                                text = strings.readNow,
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = { onOpenSurah(sNum, aNum) },
                                style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PremiumSectionHeader(
                        title = if (isArabicUi) "فهرس المصحف الشريف" else "Holy Quran Index",
                        isArabicUi = isArabicUi
                    )
                    PrimaryTabRow(
                        selectedTabIndex = selectedSubTab,
                        containerColor = Color.Transparent,
                        modifier = Modifier.clipToBounds()
                    ) {
                        Tab(
                            selected = selectedSubTab == 0,
                            onClick = { selectedSubTab = 0 },
                            text = {
                                Text(
                                    text = strings.surahsTab,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("tab_surahs")
                        )
                        Tab(
                            selected = selectedSubTab == 1,
                            onClick = { selectedSubTab = 1 },
                            text = {
                                Text(
                                    text = strings.juzTab,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("tab_juz")
                        )
                    }
                }
            }

            if (selectedSubTab == 0) {
                items(
                    items = filteredSurahs,
                    key = { it.number },
                    contentType = { "surah_row" }
                ) { surah ->
                    SurahIndexRow(
                        surah = surah,
                        isDownloaded = surah.number in downloadedSurahs,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onClick = { onOpenSurah(surah.number, 1) }
                    )
                }
            } else {
                items(
                    items = QuranCatalog.juzList,
                    key = { it.number },
                    contentType = { "juz_row" }
                ) { juz ->
                    JuzIndexRow(
                        juz = juz,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onClick = { onOpenSurah(juz.startSurah, juz.startAyah) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(92.dp)) }
        }
    }
}

@Composable
private fun SurahIndexRow(
    surah: SurahMeta,
    isDownloaded: Boolean,
    strings: AppStrings,
    isArabicUi: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_item_${surah.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RubElHizbBadge(
                numberText = if (isArabicUi) QuranCatalog.toArabicDigits(surah.number) else surah.number.toString(),
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isArabicUi) "سورة ${surah.nameArabic}" else surah.nameEnglish,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isDownloaded) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = strings.downloadedBadge,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                val revLabel = if (surah.isMakki) strings.makki else strings.madani
                val countLabel = if (isArabicUi) {
                    "${QuranCatalog.toArabicDigits(surah.ayahCount)} ${strings.ayahsLabel}"
                } else {
                    "${surah.ayahCount} ${strings.ayahsLabel}"
                }
                Text(
                    text = if (isArabicUi) {
                        "$revLabel • $countLabel • ${surah.nameEnglish}"
                    } else {
                        "${surah.meaningEnglish} • $revLabel • $countLabel"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = surah.nameArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun JuzIndexRow(
    juz: JuzMeta,
    strings: AppStrings,
    isArabicUi: Boolean,
    onClick: () -> Unit
) {
    val startSurah = QuranCatalog.getSurah(juz.startSurah)
    val endSurah = QuranCatalog.getSurah(juz.endSurah)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("juz_item_${juz.number}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RubElHizbBadge(
                numberText = if (isArabicUi) QuranCatalog.toArabicDigits(juz.number) else juz.number.toString(),
                size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabicUi) {
                        "${strings.juzLabel} ${QuranCatalog.toArabicDigits(juz.number)}"
                    } else {
                        "${strings.juzLabel} ${juz.number}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabicUi) {
                        "من ${startSurah.nameArabic} (${juz.startAyah}) إلى ${endSurah.nameArabic} (${juz.endAyah})"
                    } else {
                        "${startSurah.nameEnglish} ${juz.startAyah} – ${endSurah.nameEnglish} ${juz.endAyah}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = juz.nameArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
