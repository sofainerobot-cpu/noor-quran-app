package com.example

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.LocalButtonSoundEnabled
import com.example.model.AppLanguage
import com.example.ui.components.AudioPlayerBar
import com.example.ui.components.FloatingQuranNavBar
import com.example.ui.components.LightConfettiOverlay
import com.example.ui.components.NavTabSpec
import com.example.ui.components.NoorQuranSplashOverlay
import com.example.ui.components.RandomAyahDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SpiritualScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.state.MainTab
import com.example.ui.state.QuranViewModel
import com.example.ui.state.stringsFor
import com.example.ui.theme.QuranAppTheme
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInfo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuranAppRoot()
        }
    }
}

@Composable
fun QuranAppRoot(
    viewModel: QuranViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val scrollToTopBus = remember { com.example.ui.components.ScrollToTopBus() }
    val homeSearch by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val exploreState by viewModel.exploreState.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloadedSurahs by viewModel.downloadedSurahs.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val hifzProgress by viewModel.hifzProgress.collectAsStateWithLifecycle()
    val prayerState by viewModel.prayerState.collectAsStateWithLifecycle()
    val adhkarCounts by viewModel.adhkarCounts.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val celebrationMessage by viewModel.celebrationMessage.collectAsStateWithLifecycle()
    val randomAyahPopup by viewModel.randomAyahPopup.collectAsStateWithLifecycle()

    val isArabicUi = settings.appLanguage == AppLanguage.ARABIC
    val strings = remember(settings.appLanguage) { stringsFor(settings.appLanguage) }
    val layoutDirection = if (isArabicUi) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    LaunchedEffect(Unit) {
        AppUpdateChecker.schedulePeriodicCheck(context)
        availableUpdate = AppUpdateChecker.check(context)
    }

    val timeOfDayReflection = remember(isArabicUi) { viewModel.currentTimeOfDayReflection() }
    val isFriday = remember { viewModel.isFridayMode() }
    val isRamadan = remember { viewModel.isRamadanMode() }

    // Hardware accelerometer shake detector for Random Ayah
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeMs = 0L
        var currentAccel = SensorManager.GRAVITY_EARTH
        var prevAccel = SensorManager.GRAVITY_EARTH
        var netAccel = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                prevAccel = currentAccel
                currentAccel = sqrt(x * x + y * y + z * z)
                val delta = currentAccel - prevAccel
                netAccel = netAccel * 0.85f + delta
                val now = System.currentTimeMillis()
                if (netAccel > 13.5f && now - lastShakeMs > 1500L) {
                    lastShakeMs = now
                    viewModel.showRandomAyah()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    QuranAppTheme(
        themeMode = settings.themeMode,
        accentStyle = settings.accentStyle,
        isArabicUi = isArabicUi
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides layoutDirection,
            LocalButtonSoundEnabled provides settings.buttonClickSoundEnabled
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                if (readerState.isOpen) {
                    ReaderScreen(
                        readerState = readerState,
                        settings = settings,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        bookmarks = bookmarks,
                        audioState = audioState,
                        audioProgressFlow = viewModel.audioProgressState,
                        onBack = { viewModel.closeReader() },
                        onOpenSurah = { surah, ayah ->
                            viewModel.openSurah(surah, ayah, playPageTurnSound = true)
                        },
                        onRetry = { viewModel.retryLoadCurrentSurah() },
                        onCycleReadingMode = { viewModel.setReadingMode(it) },
                        onOpenSettings = { viewModel.openSettings(true) },
                        onPlayFromAyah = { surah, ayah -> viewModel.playFromAyah(surah, ayah) },
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onNextAyahAudio = { viewModel.nextAyahAudio() },
                        onPrevAyahAudio = { viewModel.prevAyahAudio() },
                        onToggleRepeat = { viewModel.toggleRepeatAyah() },
                        onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
                        onReciterSelected = { viewModel.setReciter(it) },
                        onStopAudio = { viewModel.stopAudio() },
                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                        onOpenTafsir = { viewModel.openTafsirSheet(it) },
                        onSelectMushafAyah = { viewModel.selectMushafAyah(it) },
                        onWordTapped = { ayah, idx, word -> viewModel.onWordTapped(ayah, idx, word) },
                        onDismissWordPopup = { viewModel.dismissWordPopup() },
                        onToggleHifzMode = { viewModel.toggleHifzMode() },
                        onToggleHideWords = { viewModel.toggleHideWords() },
                        onToggleRevealWord = { viewModel.toggleRevealWord(it) },
                        onRevealAllWords = { viewModel.revealAllWords(it) },
                        onHideAllWords = { viewModel.hideAllWords() },
                        onUpdateHifzRepeatParams = { repeat, pause, start, end ->
                            viewModel.setHifzRepeatParams(repeat, pause, start, end)
                        },
                        onStartHifzLoop = { viewModel.startHifzLoop() },
                        onMarkSurahMemorized = { surahNum, count ->
                            viewModel.recordMemorizedAyahs(surahNum, count)
                        },
                        onSurahCompleted = { surahNum ->
                            viewModel.notifySurahCompleted(surahNum)
                        },
                        onTriggerRandomAyah = { viewModel.showRandomAyah() }
                    )
                } else {
                    val navTabs = remember(strings) { listOf(
                        NavTabSpec(
                            tab = MainTab.HOME,
                            label = strings.homeTab,
                            activeIcon = Icons.AutoMirrored.Filled.MenuBook,
                            inactiveIcon = Icons.AutoMirrored.Outlined.MenuBook,
                            testTag = "nav_home"
                        ),
                        NavTabSpec(
                            tab = MainTab.STUDY,
                            label = strings.studyTab,
                            activeIcon = Icons.Filled.Psychology,
                            inactiveIcon = Icons.Outlined.Psychology,
                            testTag = "nav_study"
                        ),
                        NavTabSpec(
                            tab = MainTab.PRAYER,
                            label = strings.prayerTab,
                            activeIcon = Icons.Filled.Explore,
                            inactiveIcon = Icons.Outlined.Explore,
                            testTag = "nav_prayer"
                        ),
                        NavTabSpec(
                            tab = MainTab.SPIRITUAL,
                            label = strings.spiritualTab,
                            activeIcon = Icons.Filled.AutoAwesome,
                            inactiveIcon = Icons.Outlined.AutoAwesome,
                            testTag = "nav_spiritual"
                        ),
                        NavTabSpec(
                            tab = MainTab.LIBRARY,
                            label = strings.libraryTab,
                            activeIcon = Icons.Filled.Bookmarks,
                            inactiveIcon = Icons.Outlined.Bookmarks,
                            testTag = "nav_library"
                        )
                    ) }

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            Column {
                                AudioPlayerBar(
                                    audioState = audioState,
                                    progressFlow = viewModel.audioProgressState,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onTogglePlayPause = { viewModel.togglePlayPause() },
                                    onPrevious = { viewModel.prevAyahAudio() },
                                    onNext = { viewModel.nextAyahAudio() },
                                    onToggleRepeat = { viewModel.toggleRepeatAyah() },
                                    onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
                                    onReciterSelected = { viewModel.setReciter(it) },
                                    onClose = { viewModel.stopAudio() },
                                    onOpenCurrentSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) }
                                )
                                FloatingQuranNavBar(
                                    items = navTabs,
                                    selectedTab = selectedTab,
                                    onSelect = { tab ->
                                        // Re-tapping the current tab scrolls its list back to top
                                        if (tab == selectedTab) scrollToTopBus.trigger()
                                        else viewModel.selectTab(tab)
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .clipToBounds()
                        ) {
                            // Mushaf (HOME) stays composed while hidden so tapping its
                            // bottom-nav button returns instantly instead of rebuilding
                            // the whole index screen. Other tabs behave as before.
                            val homeVisible = selectedTab == MainTab.HOME
                            HomeScreen(
                                    scrollToTopBus = if (homeVisible) scrollToTopBus else null,
                                    modifier = if (homeVisible) Modifier else Modifier
                                        .drawWithContent { }
                                        .clearAndSetSemantics { }
                                        .pointerInput(Unit) {
                                            awaitPointerEventScope {
                                                while (true) {
                                                    awaitPointerEvent(PointerEventPass.Initial)
                                                        .changes.forEach { it.consume() }
                                                }
                                            }
                                        },
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    searchQuery = homeSearch,
                                    downloadedSurahs = downloadedSurahs,
                                    dailyVerse = viewModel.dailyVerse,
                                    dailyHadith = viewModel.dailyHadith,
                                    timeOfDayReflection = timeOfDayReflection,
                                    isFriday = isFriday,
                                    isRamadan = isRamadan,
                                    prayerTimes = prayerState.prayerTimes,
                                    onSearchQueryChange = { viewModel.updateHomeSearch(it) },
                                    onVoiceSearchQuery = { spoken ->
                                        viewModel.handleVoiceQuery(spoken, fromLibrary = false)
                                    },
                                    onOpenSurah = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onOpenSettings = { viewModel.openSettings(true) },
                                    onCycleTheme = { viewModel.cycleThemeMode() },
                                    onToggleLanguage = {
                                        val next = if (settings.appLanguage == AppLanguage.ARABIC) {
                                            AppLanguage.ENGLISH
                                        } else {
                                            AppLanguage.ARABIC
                                        }
                                        viewModel.setAppLanguage(next)
                                    },
                                    onOpenSpiritualTab = { viewModel.selectTab(MainTab.SPIRITUAL) },
                                    onListenSurah = { surahNum -> viewModel.playFromAyah(surahNum, 1) },
                                    onLogTaraweeh = { rakahs -> viewModel.logTaraweehRakahs(rakahs) },
                                    onTriggerRandomAyah = { viewModel.showRandomAyah() }
                            )
                            when (selectedTab) {
                                MainTab.HOME -> Unit
                                MainTab.STUDY -> StudyHubScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    hifzProgress = hifzProgress,
                                    onStartHifzSurah = { surahNum ->
                                        viewModel.openSurah(surahNum, 1, enableHifzMode = true)
                                    },
                                    onSetDailyGoal = { goal -> viewModel.setHifzDailyGoal(goal) },
                                    onMarkReviewed = { prog -> viewModel.markSurahReviewed(prog) },
                                    onListenVerse = { surah, ayah -> viewModel.playFromAyah(surah, ayah) },
                                    onPlayAyahRange = { surah, start, end, repeat ->
                                        viewModel.playAyahRange(surah, start, end, repeat)
                                    },
                                    onOpenVerseInReader = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onQuizScoreSaved = { score -> viewModel.saveBestTajweedScore(score) },
                                    onSetKhatmahDays = { days -> viewModel.setKhatmahDays(days) },
                                    onLogKhatmahPages = { pages -> viewModel.logKhatmahPages(pages) },
                                    onResetKhatmah = { viewModel.resetKhatmah() },
                                    onOpenKhatmahPortion = { viewModel.openKhatmahCurrentPortion() },
                                    onToggleKidsSurah = { surah -> viewModel.toggleKidsMemorizedSurah(surah) }
                                )

                                MainTab.PRAYER -> PrayerScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    prayerState = prayerState,
                                    countdownTextFlow = viewModel.prayerCountdownText,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    isRamadan = isRamadan,
                                    onRequestGpsLocation = { viewModel.fetchPrayerWithGps() },
                                    onSelectCity = { city -> viewModel.selectManualCity(city) },
                                    onRefreshTimes = { viewModel.refreshCurrentPrayerTimes() },
                                    onToggleAdhan = { enabled -> viewModel.setAdhanNotificationsEnabled(enabled) },
                                    onToggleCountdownNotification = { enabled -> viewModel.setCountdownNotificationEnabled(enabled) },
                                    onToggleAdhanSound = { enabled -> viewModel.setAdhanSound(enabled) },
                                    onAdhanVoiceChange = { voiceId -> viewModel.setAdhanVoice(voiceId) },
                                    onLogTaraweeh = { rakahs -> viewModel.logTaraweehRakahs(rakahs) }
                                )

                                MainTab.SPIRITUAL -> SpiritualScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    adhkarCounts = adhkarCounts,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onTapDhikr = { id, target -> viewModel.tapDhikr(id, target) },
                                    onResetDhikr = { id -> viewModel.resetDhikr(id) },
                                    onTapTasbih = { viewModel.incrementTasbih() },
                                    onResetTasbih = { viewModel.resetTasbih() },
                                    onSetTasbihTarget = { tgt -> viewModel.setTasbihTarget(tgt) },
                                    onSetTasbihPreset = { idx -> viewModel.setTasbihPreset(idx) },
                                    onPlayAyahRange = { surah, start, end, repeat ->
                                        viewModel.playAyahRange(surah, start, end, repeat)
                                    },
                                    onOpenVerse = { surah, ayah -> viewModel.openSurah(surah, ayah) }
                                )

                                MainTab.LIBRARY -> LibraryScreen(
                                    scrollToTopBus = scrollToTopBus,
                                    settings = settings,
                                    exploreState = exploreState,
                                    bookmarks = bookmarks,
                                    downloadedSurahs = downloadedSurahs,
                                    downloadedAudio = downloadedAudio,
                                    libraryState = libraryState,
                                    strings = strings,
                                    isArabicUi = isArabicUi,
                                    onQueryChange = { viewModel.updateExploreQuery(it) },
                                    onVoiceSearchQuery = { spoken ->
                                        viewModel.handleVoiceQuery(spoken, fromLibrary = true)
                                    },
                                    onSearchSubmit = { viewModel.submitSearch() },
                                    onOpenVerse = { surah, ayah -> viewModel.openSurah(surah, ayah) },
                                    onSaveBookmarkNote = { bm, note -> viewModel.saveBookmarkNote(bm, note) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onDownloadSurahText = { viewModel.downloadSurah(it) },
                                    onRemoveOfflineSurahText = { viewModel.removeOfflineSurah(it) },
                                    onDownloadJuzAmma = { viewModel.downloadJuzAmma() },
                                    onClearAllDownloads = { viewModel.clearAllDownloads() },
                                    onDownloadSurahAudio = { reciterId, surahNum ->
                                        viewModel.downloadSurahAudio(reciterId, surahNum)
                                    },
                                    onDeleteSurahAudio = { reciterId, surahNum ->
                                        viewModel.deleteSurahAudio(reciterId, surahNum)
                                    },
                                    onReciterSelected = { viewModel.setReciter(it) }
                                )
                            }
                        }
                    }
                }

                if (showSettings) {
                    SettingsSheet(
                        settings = settings,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onDismiss = { viewModel.openSettings(false) },
                        onThemeModeChange = { viewModel.setThemeMode(it) },
                        onAccentStyleChange = { viewModel.setAccentStyle(it) },
                        onMushafPageStyleChange = { viewModel.setMushafPageStyle(it) },
                        onLanguageChange = { viewModel.setAppLanguage(it) },
                        onReadingModeChange = { viewModel.setReadingMode(it) },
                        onScriptChange = { viewModel.setScriptStyle(it) },
                        onArabicSizeChange = { viewModel.setArabicFontSize(it) },
                        onTranslationSizeChange = { viewModel.setTranslationFontSize(it) },
                        onShowTranslationChange = { viewModel.setShowTranslation(it) },
                        onShowInlineTafsirChange = { viewModel.setShowInlineTafsir(it) },
                        onTajweedColorsChange = { viewModel.setTajweedColorsInVerseMode(it) },
                        onPrimaryTranslationChange = { viewModel.setPrimaryTranslation(it) },
                        onDualTranslationChange = { viewModel.setShowSecondaryTranslation(it) },
                        onSecondaryTranslationChange = { viewModel.setSecondaryTranslation(it) },
                        onTafsirChange = { viewModel.setTafsirEdition(it) },
                        onReciterChange = { viewModel.setReciter(it) },
                        onAutoScrollChange = { viewModel.setAutoScrollAudio(it) },
                        onPageTurnSoundChange = { viewModel.setPageTurnSound(it) },
                        onButtonClickSoundChange = { viewModel.setButtonClickSound(it) },
                        onAdhanSoundChange = { viewModel.setAdhanSound(it) },
                        onAdhanVoiceChange = { viewModel.setAdhanVoice(it) }
                    )
                }

                randomAyahPopup?.let { verse ->
                    RandomAyahDialog(
                        verse = verse,
                        strings = strings,
                        isArabicUi = isArabicUi,
                        onDismiss = { viewModel.dismissRandomAyah() },
                        onAnother = { viewModel.showRandomAyah() },
                        onOpenInReader = { s, a -> viewModel.openSurah(s, a) },
                        onListen = { s, a -> viewModel.playFromAyah(s, a) }
                    )
                }

                LightConfettiOverlay(
                    message = celebrationMessage,
                    onFinished = { viewModel.clearCelebration() }
                )

                availableUpdate?.let { update ->
                    var downloading by remember(update.versionCode) { mutableStateOf(false) }
                    var progress by remember(update.versionCode) { mutableStateOf<Float?>(null) }
                    var downloadedFile by remember(update.versionCode) { mutableStateOf<java.io.File?>(null) }
                    var updateError by remember(update.versionCode) { mutableStateOf(false) }
                    var needPermission by remember(update.versionCode) { mutableStateOf(false) }
                    val updateScope = rememberCoroutineScope()
                    AlertDialog(
                        onDismissRequest = { if (!downloading) availableUpdate = null },
                        title = { Text(if (isArabicUi) "تحديث جديد 🌙" else "New update 🌙") },
                        text = {
                            Column {
                                Text(
                                    when {
                                        needPermission -> if (isArabicUi)
                                            "اسمح للتطبيق يثبّت التحديثات من الإعدادات، ومن بعد اضغط «تثبيت الآن»."
                                        else "Allow this app to install updates in settings, then tap Install now."
                                        updateError -> if (isArabicUi)
                                            "ما قدرناش نحمّلو التحديث. تأكد من الكنكسيو وعاود."
                                        else "Download failed. Check your connection and retry."
                                        downloading -> if (isArabicUi)
                                            "راه يتحمّل التحديث داخل التطبيق… ${progress?.let { (it * 100).toInt().toString() + "%" } ?: ""}"
                                        else "Downloading the update inside the app… ${progress?.let { (it * 100).toInt().toString() + "%" } ?: ""}"
                                        else -> if (isArabicUi)
                                            "النسخة ${update.versionName} من نور القرآن واجدة. اضغط «تحديث الآن» يتحمّل هنا قدامك ويتثبت مباشرة."
                                        else "Version ${update.versionName} of Noor Quran is available. Tap Update to download it here and install directly."
                                    }
                                )
                                if (downloading) {
                                    val pr = progress
                                    if (pr != null) LinearProgressIndicator(
                                        progress = { pr },
                                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                                    ) else LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !downloading,
                                onClick = {
                                    val ready = downloadedFile
                                    if (ready != null) {
                                        when (AppUpdateChecker.installApk(context, ready)) {
                                            AppUpdateChecker.InstallResult.NEED_PERMISSION -> needPermission = true
                                            AppUpdateChecker.InstallResult.STARTED -> { needPermission = false; availableUpdate = null }
                                            AppUpdateChecker.InstallResult.FAILED -> updateError = true
                                        }
                                    } else {
                                        downloading = true; updateError = false; progress = null
                                        updateScope.launch {
                                            runCatching {
                                                AppUpdateChecker.downloadApk(context, update) { progress = it }
                                            }.onSuccess { file ->
                                                downloadedFile = file; downloading = false
                                                when (AppUpdateChecker.installApk(context, file)) {
                                                    AppUpdateChecker.InstallResult.NEED_PERMISSION -> needPermission = true
                                                    AppUpdateChecker.InstallResult.STARTED -> availableUpdate = null
                                                    AppUpdateChecker.InstallResult.FAILED -> updateError = true
                                                }
                                            }.onFailure {
                                                downloading = false; updateError = true
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    when {
                                        downloadedFile != null -> if (isArabicUi) "تثبيت الآن" else "Install now"
                                        updateError -> if (isArabicUi) "عاود التحميل" else "Retry"
                                        else -> if (isArabicUi) "تحديث الآن" else "Update now"
                                    }
                                )
                            }
                        },
                        dismissButton = {
                            if (!downloading) TextButton(onClick = { availableUpdate = null }) {
                                Text(if (isArabicUi) "لاحقًا" else "Later")
                            }
                        }
                    )
                }

                if (showSplash) {
                    NoorQuranSplashOverlay(
                        isArabicUi = isArabicUi,
                        onDismiss = { showSplash = false }
                    )
                }
            }
        }
    }
}
