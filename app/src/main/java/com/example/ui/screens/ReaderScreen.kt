package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioProgressState
import com.example.data.local.UserSettings
import com.example.model.ArabicScriptStyle
import com.example.model.AyahItem
import com.example.model.BookmarkItem
import com.example.model.MushafPageStyle
import com.example.model.QuranCatalog
import com.example.model.ReadingMode
import com.example.model.TajweedParser
import com.example.ui.components.AudioPlayerBar
import com.example.ui.components.PremiumButton
import com.example.ui.components.PremiumButtonStyle
import com.example.ui.components.RubElHizbBadge
import com.example.ui.components.ShimmerListSkeleton
import com.example.ui.components.SurahOrnamentalBanner
import com.example.ui.state.AppStrings
import com.example.ui.state.ReaderScreenState
import com.example.ui.state.SurahLoadState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.utils.AyahImageSharer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    readerState: ReaderScreenState,
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    bookmarks: List<BookmarkItem>,
    audioState: AudioPlaybackState,
    audioProgressFlow: StateFlow<AudioProgressState> = remember { MutableStateFlow(AudioProgressState()) },
    onBack: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onRetry: () -> Unit,
    onCycleReadingMode: (ReadingMode) -> Unit,
    onOpenSettings: () -> Unit,
    onPlayFromAyah: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyahAudio: () -> Unit,
    onPrevAyahAudio: () -> Unit,
    onToggleRepeat: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onReciterSelected: (String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleBookmark: (AyahItem) -> Unit,
    onOpenTafsir: (AyahItem?) -> Unit,
    onSelectMushafAyah: (AyahItem?) -> Unit,
    onWordTapped: (AyahItem, Int, String) -> Unit,
    onDismissWordPopup: () -> Unit,
    onToggleHifzMode: () -> Unit,
    onToggleHideWords: () -> Unit,
    onToggleRevealWord: (String) -> Unit,
    onRevealAllWords: (List<AyahItem>) -> Unit,
    onHideAllWords: () -> Unit,
    onUpdateHifzRepeatParams: (Int, Int, Int, Int) -> Unit,
    onStartHifzLoop: () -> Unit,
    onMarkSurahMemorized: (Int, Int) -> Unit,
    onSurahCompleted: (Int) -> Unit,
    onTriggerRandomAyah: () -> Unit
) {
    BackHandler { onBack() }

    val surah = QuranCatalog.getSurah(readerState.surahNumber)
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val bookmarkedAyahNumbers = remember(bookmarks, readerState.surahNumber) {
        bookmarks.filter { it.surahNumber == readerState.surahNumber }
            .map { it.ayahNumber }
            .toSet()
    }

    // Script/font choice always takes effect (mushaf page style only
    // changes the mushaf page layout, it must not mask the font choice).
    val arabicFont = when (settings.scriptStyle) {
        ArabicScriptStyle.UTHMANI -> AmiriFontFamily
        else -> ScheherazadeFontFamily
    }

    LaunchedEffect(readerState.scrollSignal, readerState.loadState) {
        if (readerState.loadState is SurahLoadState.Success &&
            settings.readingMode != ReadingMode.MUSHAF_FLOW &&
            settings.readingMode != ReadingMode.TAJWEED_MUSHAF
        ) {
            val targetIdx = readerState.loadState.ayahs.indexOfFirst {
                it.numberInSurah == readerState.targetAyahNumber
            }
            if (targetIdx >= 0) {
                val targetItem = (targetIdx + 1).coerceAtLeast(0)
                val info = listState.layoutInfo
                val visible = info.visibleItemsInfo.firstOrNull { it.index == targetItem }
                val viewport = info.viewportEndOffset - info.viewportStartOffset
                when {
                    // Already comfortably on screen: don't move at all.
                    visible != null && visible.offset >= 0 &&
                        visible.offset + visible.size <= viewport -> Unit
                    // Nearby (next ayah): short smooth glide, no jump.
                    visible != null || kotlin.math.abs(targetItem - listState.firstVisibleItemIndex) <= 2 ->
                        listState.animateScrollToItem(targetItem, -(viewport / 4))
                    // Far away (opening a surah): instant, animated jumps lag.
                    else -> listState.scrollToItem(targetItem)
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.clipToBounds(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().clipToBounds()) {
                TopAppBar(
                    title = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (isArabicUi) "سورة ${surah.nameArabic}" else surah.nameEnglish,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = if (isArabicUi) CairoFontFamily else null,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val infoText = if (isArabicUi) {
                                "${strings.juzLabel} ${QuranCatalog.toArabicDigits(surah.juzStart)} • ${QuranCatalog.toArabicDigits(surah.ayahCount)} ${strings.ayahsLabel}"
                            } else {
                                "${strings.juzLabel} ${surah.juzStart} • ${surah.ayahCount} ${strings.ayahsLabel}"
                            }
                            Text(
                                text = infoText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("reader_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (audioState.isActive && audioState.surahNumber == surah.number) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayFromAyah(surah.number, 1)
                                }
                            },
                            modifier = Modifier.testTag("reader_play_surah_button")
                        ) {
                            val playingThis = audioState.isActive && audioState.surahNumber == surah.number && audioState.isPlaying
                            Icon(
                                imageVector = if (playingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = strings.playFromHere,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("reader_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = readerState.hifzModeActive,
                        onClick = onToggleHifzMode,
                        leadingIcon = {
                            Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = {
                            Text(
                                text = strings.hifzModeToggle,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        modifier = Modifier.testTag("reader_hifz_toggle")
                    )

                    val nextMode = when (settings.readingMode) {
                        ReadingMode.VERSE_BY_VERSE -> ReadingMode.TAJWEED_MUSHAF
                        ReadingMode.TAJWEED_MUSHAF -> ReadingMode.MUSHAF_FLOW
                        ReadingMode.MUSHAF_FLOW -> ReadingMode.TRANSLATION_ONLY
                        ReadingMode.TRANSLATION_ONLY -> ReadingMode.VERSE_BY_VERSE
                    }
                    val modeLabel = when (settings.readingMode) {
                        ReadingMode.VERSE_BY_VERSE -> strings.verseByVerseMode
                        ReadingMode.TAJWEED_MUSHAF -> strings.tajweedMode
                        ReadingMode.MUSHAF_FLOW -> strings.mushafMode
                        ReadingMode.TRANSLATION_ONLY -> strings.translationOnlyMode
                    }
                    AssistChip(
                        onClick = { onCycleReadingMode(nextMode) },
                        label = {
                            Text(
                                text = modeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AutoStories,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        modifier = Modifier.testTag("reader_mode_toggle")
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f))
            }
        },
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                AudioPlayerBar(
                    audioState = audioState,
                    progressFlow = audioProgressFlow,
                    strings = strings,
                    isArabicUi = isArabicUi,
                    onTogglePlayPause = onTogglePlayPause,
                    onPrevious = onPrevAyahAudio,
                    onNext = onNextAyahAudio,
                    onToggleRepeat = onToggleRepeat,
                    onSpeedSelected = onSpeedSelected,
                    onReciterSelected = onReciterSelected,
                    onClose = onStopAudio,
                    onOpenCurrentSurah = onOpenSurah
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = readerState.loadState) {
                is SurahLoadState.Loading -> {
                    ShimmerListSkeleton(
                        itemCount = 5,
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                }

                is SurahLoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.offlineErrorHint,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        PremiumButton(
                            text = strings.retry,
                            icon = Icons.Filled.Refresh,
                            style = PremiumButtonStyle.EMERALD_PRIMARY,
                            onClick = onRetry,
                            modifier = Modifier.testTag("reader_retry_button")
                        )
                    }
                }

                is SurahLoadState.Success -> {
                    val ayahs = state.ayahs
                    val showBismillah = surah.number != 1 && surah.number != 9

                    if (settings.readingMode == ReadingMode.MUSHAF_FLOW ||
                        settings.readingMode == ReadingMode.TAJWEED_MUSHAF
                    ) {
                        MushafFlowView(
                            surahNumber = surah.number,
                            ayahs = ayahs,
                            showBismillah = showBismillah,
                            tajweedColored = settings.readingMode == ReadingMode.TAJWEED_MUSHAF,
                            settings = settings,
                            strings = strings,
                            isArabicUi = isArabicUi,
                            audioState = audioState,
                            arabicFont = arabicFont,
                            onSelectAyah = onSelectMushafAyah,
                            onOpenSurah = onOpenSurah
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "surah_banner") {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier.pointerInput(Unit) {
                                            detectTapGestures(onDoubleTap = { onTriggerRandomAyah() })
                                        }
                                    ) {
                                        SurahOrnamentalBanner(
                                            surah = surah,
                                            isArabicUi = isArabicUi,
                                            showBismillah = showBismillah
                                        )
                                    }
                                    if (readerState.hifzModeActive) {
                                        HifzControlPanel(
                                            readerState = readerState,
                                            totalAyahsInSurah = surah.ayahCount,
                                            strings = strings,
                                            isArabicUi = isArabicUi,
                                            onToggleHideWords = onToggleHideWords,
                                            onRevealAll = { onRevealAllWords(ayahs) },
                                            onHideAll = onHideAllWords,
                                            onUpdateRepeatParams = onUpdateHifzRepeatParams,
                                            onStartRangeLoop = onStartHifzLoop,
                                            onMarkMemorized = {
                                                onMarkSurahMemorized(surah.number, surah.ayahCount)
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        if (isArabicUi) "تم تسجيل السورة في خطة الحفظ والمراجعة" else "Surah saved to Hifz & review queue"
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    if (settings.tajweedColorsInVerseMode) {
                                        TajweedLegendCard(isArabicUi = isArabicUi)
                                    }
                                    if (!readerState.hifzModeActive && settings.readingMode == ReadingMode.VERSE_BY_VERSE) {
                                        Text(
                                            text = strings.tapWordHint,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            items(
                                items = ayahs,
                                key = { it.numberInSurah },
                                contentType = { "ayah_card" }
                            ) { ayah ->
                                val isPlayingThis = audioState.isActive &&
                                    audioState.surahNumber == ayah.surahNumber &&
                                    audioState.ayahNumber == ayah.numberInSurah
                                val isBookmarked = ayah.numberInSurah in bookmarkedAyahNumbers

                                AyahVerseCard(
                                    ayah = ayah,
                                    settings = settings,
                                    hifzModeActive = readerState.hifzModeActive,
                                    hideWordsActive = readerState.hideWordsActive,
                                    revealedWordKeys = readerState.revealedWordKeys,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    isHighlighted = isPlayingThis,
                                    isBookmarked = isBookmarked,
                                    arabicFont = arabicFont,
                                    onPlayClick = {
                                        if (isPlayingThis) onTogglePlayPause()
                                        else onPlayFromAyah(ayah.surahNumber, ayah.numberInSurah)
                                    },
                                    onTafsirClick = { onOpenTafsir(ayah) },
                                    onBookmarkClick = { onToggleBookmark(ayah) },
                                    onCopyClick = {
                                        val copyText = "${ayah.textArabic}\n\n${ayah.primaryTranslation}\n— ${surah.nameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah}"
                                        clipboard.setText(AnnotatedString(copyText))
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(strings.copiedMessage)
                                        }
                                    },
                                    onShareClick = {
                                        val shareText = "${ayah.textArabic}\n\n${ayah.primaryTranslation}\n(${surah.nameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah})"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(intent, strings.shareAction))
                                    },
                                    onShareImageClick = {
                                        AyahImageSharer.shareAyahAsImage(context, ayah, settings.showTranslation)
                                    },
                                    onWordTapped = { idx, word -> onWordTapped(ayah, idx, word) },
                                    onToggleRevealWord = onToggleRevealWord
                                )
                            }

                            item(key = "surah_footer_nav") {
                                SurahNavigationFooter(
                                    surahNumber = surah.number,
                                    isArabicUi = isArabicUi,
                                    onOpenSurah = onOpenSurah,
                                    onSurahCompleted = onSurahCompleted
                                )
                            }

                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }

    readerState.selectedTafsirAyah?.let { ayah ->
        TafsirBottomSheet(
            ayah = ayah,
            strings = strings,
            isArabicUi = isArabicUi,
            onDismiss = { onOpenTafsir(null) }
        )
    }

    readerState.selectedMushafAyah?.let { ayah ->
        MushafAyahActionSheet(
            ayah = ayah,
            isBookmarked = ayah.numberInSurah in bookmarkedAyahNumbers,
            strings = strings,
            isArabicUi = isArabicUi,
            onDismiss = { onSelectMushafAyah(null) },
            onPlay = {
                onPlayFromAyah(ayah.surahNumber, ayah.numberInSurah)
                onSelectMushafAyah(null)
            },
            onOpenTafsir = {
                onSelectMushafAyah(null)
                onOpenTafsir(ayah)
            },
            onShareImage = {
                AyahImageSharer.shareAyahAsImage(context, ayah, settings.showTranslation)
                onSelectMushafAyah(null)
            },
            onToggleBookmark = {
                onToggleBookmark(ayah)
                onSelectMushafAyah(null)
            }
        )
    }

    readerState.selectedWordPopup?.let { (arMeaning, wordItem) ->
        WordMeaningDialog(
            arabicExplanation = arMeaning,
            word = wordItem,
            strings = strings,
            onDismiss = onDismissWordPopup
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahVerseCard(
    ayah: AyahItem,
    settings: UserSettings,
    hifzModeActive: Boolean,
    hideWordsActive: Boolean,
    revealedWordKeys: Set<String>,
    strings: AppStrings,
    isArabicUi: Boolean,
    isHighlighted: Boolean,
    isBookmarked: Boolean,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onPlayClick: () -> Unit,
    onTafsirClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onShareImageClick: () -> Unit,
    onWordTapped: (Int, String) -> Unit,
    onToggleRevealWord: (String) -> Unit
) {
    val border = if (isHighlighted) {
        BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(0.85.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f))
    }

    val onSurface = MaterialTheme.colorScheme.onSurface
    val wordsList = remember(ayah.textArabic) {
        ayah.textArabic.split(" ").filter { it.isNotBlank() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.surahNumber}_${ayah.numberInSurah}"),
        shape = RoundedCornerShape(20.dp),
        border = border,
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RubElHizbBadge(
                        numberText = if (isArabicUi) QuranCatalog.toArabicDigits(ayah.numberInSurah) else ayah.numberInSurah.toString(),
                        size = 36.dp
                    )
                    if (ayah.hasSajda) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = strings.sajdaIndicator,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier.testTag("ayah_play_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isHighlighted) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = strings.playFromHere,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onTafsirClick,
                        modifier = Modifier.testTag("ayah_tafsir_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = strings.tafsirAction,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier.testTag("ayah_bookmark_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = strings.bookmarkAction,
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShareImageClick,
                        modifier = Modifier.testTag("ayah_share_image_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = strings.shareImageAction,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onCopyClick) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = strings.shareAction,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.shareAction,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (settings.readingMode != ReadingMode.TRANSLATION_ONLY) {
                if (hifzModeActive && hideWordsActive) {
                    // Hifz Hide-Words interactive mode (tap each word pill to reveal/hide)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            wordsList.forEachIndexed { idx, word ->
                                val key = "${ayah.numberInSurah}:$idx"
                                val isRevealed = key in revealedWordKeys
                                Surface(
                                    onClick = { onToggleRevealWord(key) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isRevealed) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isRevealed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.testTag("hifz_word_${ayah.numberInSurah}_$idx")
                                ) {
                                    Text(
                                        text = if (isRevealed) word else "• • •",
                                        fontFamily = arabicFont,
                                        fontSize = (settings.arabicFontSizeSp * 0.85f).sp,
                                        color = if (isRevealed) onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Normal or Tajweed-colored Arabic text with tap-any-word for Word-by-Word meaning
                    val goldMarkerColor = MaterialTheme.colorScheme.secondary
                    val annotatedArabic = remember(
                        ayah.textArabic,
                        ayah.numberInSurah,
                        settings.tajweedColorsInVerseMode,
                        onSurface
                    ) {
                        buildAnnotatedString {
                            var cursor = 0
                            wordsList.forEachIndexed { idx, w ->
                                pushStringAnnotation(tag = "WORD", annotation = "$idx|$w")
                                if (settings.tajweedColorsInVerseMode) {
                                    append(TajweedParser.buildTajweedAnnotatedString(w, onSurface, darkSurface = true))
                                } else {
                                    append(w)
                                }
                                pop()
                                append(" ")
                                cursor += w.length + 1
                            }
                            withStyle(SpanStyle(color = goldMarkerColor, fontWeight = FontWeight.Bold)) {
                                append("﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾")
                            }
                        }
                    }

                    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = annotatedArabic,
                            fontFamily = arabicFont,
                            fontSize = settings.arabicFontSizeSp.sp,
                            lineHeight = (settings.arabicFontSizeSp * 1.75f).sp,
                            color = onSurface,
                            textAlign = TextAlign.Start,
                            onTextLayout = { textLayout = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(annotatedArabic) {
                                    detectTapGestures { offset ->
                                        val layout = textLayout ?: return@detectTapGestures
                                        val pos = layout.getOffsetForPosition(offset)
                                        val hit = annotatedArabic.getStringAnnotations("WORD", pos, pos).firstOrNull()
                                        if (hit != null) {
                                            val idx = hit.item.substringBefore("|").toIntOrNull() ?: 0
                                            val word = hit.item.substringAfter("|")
                                            onWordTapped(idx, word)
                                        }
                                    }
                                }
                        )
                    }
                }
            }

            // English Translation (Saheeh International)
            if (settings.showTranslation || settings.readingMode == ReadingMode.TRANSLATION_ONLY) {
                if (ayah.primaryTranslation.isNotBlank()) {
                    Text(
                        text = ayah.primaryTranslation,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = settings.translationFontSizeSp.sp,
                            lineHeight = (settings.translationFontSizeSp * 1.48f).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (settings.showSecondaryTranslation && !ayah.secondaryTranslation.isNullOrBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Text(
                        text = ayah.secondaryTranslation,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (settings.translationFontSizeSp - 1f).coerceAtLeast(12f).sp,
                            lineHeight = (settings.translationFontSizeSp * 1.42f).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
                    )
                }
            }

            // Inline Tafsir Al-Muyassar under each Ayah
            if (settings.showInlineTafsir && !ayah.tafsirText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.tafsirTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        val isArabicTafsir = ayah.tafsirText.any { it in '\u0600'..'\u06FF' }
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isArabicTafsir) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Text(
                                text = ayah.tafsirText,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 21.sp),
                                fontFamily = if (isArabicTafsir) CairoFontFamily else null,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafFlowView(
    surahNumber: Int,
    ayahs: List<AyahItem>,
    showBismillah: Boolean,
    tajweedColored: Boolean,
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    audioState: AudioPlaybackState,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onSelectAyah: (AyahItem) -> Unit,
    onOpenSurah: (Int, Int) -> Unit
) {
    val surah = QuranCatalog.getSurah(surahNumber)
    val pages = remember(ayahs) { ayahs.groupBy { it.page }.entries.toList() }
    val isIndoPak = settings.mushafPageStyle == MushafPageStyle.INDOPAK
    val mushafListState = rememberLazyListState()

    val playingAyahNum = if (audioState.isActive && audioState.surahNumber == surahNumber) {
        audioState.ayahNumber
    } else -1

    // Line offset (px, inside its page card) of the playing ayah, reported
    // by the card once laid out. Lets the list keep the exact line visible
    // even inside a page card taller than the screen.
    val activeAyahOffsets = remember { mutableStateMapOf<Int, Int>() }
    val headerCount = 1 + if (tajweedColored) 1 else 0

    LaunchedEffect(playingAyahNum, settings.autoScrollAudio, activeAyahOffsets[playingAyahNum]) {
        if (!settings.autoScrollAudio || playingAyahNum <= 0) return@LaunchedEffect
        if (mushafListState.isScrollInProgress) return@LaunchedEffect
        val pageIdx = pages.indexOfFirst { (_, pageAyahs) ->
            pageAyahs.any { it.numberInSurah == playingAyahNum }
        }
        if (pageIdx < 0) return@LaunchedEffect
        val itemIndex = headerCount + pageIdx
        val ayahOffset = activeAyahOffsets[playingAyahNum]
        val info = mushafListState.layoutInfo
        val viewport = info.viewportEndOffset - info.viewportStartOffset
        if (viewport <= 0) return@LaunchedEffect
        val visible = info.visibleItemsInfo.firstOrNull { it.index == itemIndex }
        if (visible != null && ayahOffset != null) {
            // Keep the playing line about a third down the screen.
            val delta = (visible.offset + ayahOffset) - viewport / 3
            if (kotlin.math.abs(delta) > 48) {
                mushafListState.animateScrollBy(delta.toFloat(), tween(450))
            }
        } else if (visible == null) {
            // Page off-screen: go straight there (precise offset if known);
            // once composed the card reports its line and we glide to it.
            val targetOffset = if (ayahOffset != null) {
                (ayahOffset - viewport / 3).coerceAtLeast(0)
            } else 0
            if (kotlin.math.abs(itemIndex - mushafListState.firstVisibleItemIndex) <= 1) {
                mushafListState.animateScrollToItem(itemIndex, targetOffset)
            } else {
                mushafListState.scrollToItem(itemIndex, targetOffset)
            }
        }
    }

    LazyColumn(
        state = mushafListState,
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "mushaf_banner") {
            SurahOrnamentalBanner(
                surah = surah,
                isArabicUi = isArabicUi,
                showBismillah = showBismillah
            )
        }

        if (tajweedColored) {
            item(key = "tajweed_legend") {
                TajweedLegendCard(isArabicUi = isArabicUi)
            }
        }

        items(
            items = pages,
            key = { it.key },
            contentType = { "mushaf_page" }
        ) { (pageNum, pageAyahs) ->
            val activeInPage = if (pageAyahs.any { it.numberInSurah == playingAyahNum }) playingAyahNum else -1
            MushafPageCard(
                pageNum = pageNum,
                pageAyahs = pageAyahs,
                activeAyahNumber = activeInPage,
                tajweedColored = tajweedColored,
                isIndoPak = isIndoPak,
                pageStyleLabel = if (isArabicUi) settings.mushafPageStyle.labelAr else settings.mushafPageStyle.labelEn,
                arabicFontSizeSp = settings.arabicFontSizeSp,
                isArabicUi = isArabicUi,
                arabicFont = arabicFont,
                onSelectAyah = onSelectAyah,
                onActiveAyahOffset = { ayahNum, offsetPx ->
                    if (activeAyahOffsets[ayahNum] != offsetPx) {
                        activeAyahOffsets[ayahNum] = offsetPx
                    }
                }
            )
        }

        item(key = "mushaf_footer") {
            SurahNavigationFooter(
                surahNumber = surahNumber,
                isArabicUi = isArabicUi,
                onOpenSurah = onOpenSurah,
                onSurahCompleted = { /* handled below via navigation footer */ }
            )
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun MushafPageCard(
    pageNum: Int,
    pageAyahs: List<AyahItem>,
    activeAyahNumber: Int,
    tajweedColored: Boolean,
    isIndoPak: Boolean,
    pageStyleLabel: String,
    arabicFontSizeSp: Float,
    isArabicUi: Boolean,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onSelectAyah: (AyahItem) -> Unit,
    onActiveAyahOffset: (Int, Int) -> Unit = { _, _ -> }
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val highlightBg = MaterialTheme.colorScheme.primaryContainer
    val defaultTextColor = MaterialTheme.colorScheme.onSurface

    // Base page text (with tajweed colours) is built ONCE per page. The audio
    // highlight is then a cheap span overlay, instead of re-parsing tajweed
    // for the whole page on every ayah change during playback.
    val basePage = remember(pageAyahs, tajweedColored, defaultTextColor, goldColor) {
        val ranges = HashMap<Int, IntRange>()
        val text = buildAnnotatedString {
            pageAyahs.forEach { ayah ->
                pushStringAnnotation(tag = "AYAH", annotation = ayah.numberInSurah.toString())
                val start = length
                if (tajweedColored) {
                    append(
                        TajweedParser.buildTajweedAnnotatedString(
                            text = ayah.textArabic,
                            defaultColor = defaultTextColor,
                            darkSurface = true
                        )
                    )
                } else {
                    append(ayah.textArabic)
                }
                ranges[ayah.numberInSurah] = start until length
                withStyle(SpanStyle(color = goldColor, fontWeight = FontWeight.Bold)) {
                    append(" ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾ ")
                }
                pop()
            }
        }
        text to ranges
    }
    val annotatedText = remember(basePage, activeAyahNumber, highlightBg, primaryColor) {
        val (base, ranges) = basePage
        val range = ranges[activeAyahNumber]
        if (range == null) base
        else buildAnnotatedString {
            append(base)
            addStyle(
                SpanStyle(background = highlightBg, color = primaryColor),
                range.first, range.last + 1
            )
        }
    }

    var textLayoutResult by remember(pageNum) { mutableStateOf<TextLayoutResult?>(null) }
    var textTopInCardPx by remember(pageNum) { mutableStateOf(0) }
    val cardPaddingPx = with(LocalDensity.current) { 20.dp.roundToPx() }

    // Report where the playing ayah's line sits inside this card so the
    // list can auto-scroll and keep that exact line on screen.
    LaunchedEffect(activeAyahNumber, textLayoutResult, textTopInCardPx) {
        val layout = textLayoutResult ?: return@LaunchedEffect
        val range = basePage.second[activeAyahNumber] ?: return@LaunchedEffect
        val line = layout.getLineForOffset(range.first)
        val lineTop = layout.getLineTop(line).toInt()
        onActiveAyahOffset(activeAyahNumber, cardPaddingPx + textTopInCardPx + lineTop)
    }

    Card(
        shape = RoundedCornerShape(if (isIndoPak) 14.dp else 22.dp),
        border = BorderStroke(
            if (isIndoPak) 2.dp else 1.2.dp,
            MaterialTheme.colorScheme.secondary.copy(alpha = if (isIndoPak) 0.65f else 0.45f)
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabicUi) "اضغط على أي آية للتلاوة أو التفسير" else "Tap any verse for Tafsir, Bookmark, or Recitation",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = "$pageStyleLabel • ص ${if (isArabicUi) QuranCatalog.toArabicDigits(pageNum) else pageNum}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = annotatedText,
                    fontFamily = arabicFont,
                    fontSize = arabicFontSizeSp.sp,
                    lineHeight = (arabicFontSizeSp * if (isIndoPak) 2.15f else 1.92f).sp,
                    textAlign = TextAlign.Justify,
                    onTextLayout = { textLayoutResult = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { textTopInCardPx = it.positionInParent().y.toInt() }
                        .pointerInput(annotatedText) {
                            detectTapGestures(
                                onDoubleTap = {
                                    pageAyahs.firstOrNull()?.let(onSelectAyah)
                                },
                                onTap = { offset ->
                                    val layout = textLayoutResult ?: return@detectTapGestures
                                    val pos = layout.getOffsetForPosition(offset)
                                    val hit = annotatedText.getStringAnnotations("AYAH", pos, pos).firstOrNull()
                                    val ayahNum = hit?.item?.toIntOrNull()
                                    if (ayahNum != null) {
                                        pageAyahs.firstOrNull { it.numberInSurah == ayahNum }?.let(onSelectAyah)
                                    }
                                }
                            )
                        }
                )
            }
        }
    }
}

@Composable
private fun SurahNavigationFooter(
    surahNumber: Int,
    isArabicUi: Boolean,
    onOpenSurah: (Int, Int) -> Unit,
    onSurahCompleted: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (surahNumber > 1) {
            val prev = QuranCatalog.getSurah(surahNumber - 1)
            PremiumButton(
                text = if (isArabicUi) "السابق: ${prev.nameArabic}" else "← ${prev.nameEnglish}",
                style = PremiumButtonStyle.OUTLINED_GLASS,
                onClick = { onOpenSurah(prev.number, 1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("prev_surah_button")
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (surahNumber < 114) {
            val next = QuranCatalog.getSurah(surahNumber + 1)
            PremiumButton(
                text = if (isArabicUi) "التالي: ${next.nameArabic}" else "${next.nameEnglish} →",
                style = PremiumButtonStyle.EMERALD_PRIMARY,
                onClick = {
                    onSurahCompleted(surahNumber)
                    onOpenSurah(next.number, 1)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("next_surah_button")
            )
        } else {
            PremiumButton(
                text = if (isArabicUi) "ختم القرآن الكريم" else "Finish Quran",
                style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                onClick = { onSurahCompleted(114) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
