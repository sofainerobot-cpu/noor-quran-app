package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.data.local.UserSettings
import com.example.model.AccentStyle
import com.example.model.AppLanguage
import com.example.model.ArabicScriptStyle
import com.example.model.MushafPageStyle
import com.example.model.QuranCatalog
import com.example.model.ReadingMode
import com.example.ui.state.AppStrings
import com.example.ui.theme.AppThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAccentStyleChange: (AccentStyle) -> Unit,
    onMushafPageStyleChange: (MushafPageStyle) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReadingModeChange: (ReadingMode) -> Unit,
    onScriptChange: (ArabicScriptStyle) -> Unit,
    onArabicSizeChange: (Float) -> Unit,
    onTranslationSizeChange: (Float) -> Unit,
    onShowTranslationChange: (Boolean) -> Unit,
    onShowInlineTafsirChange: (Boolean) -> Unit,
    onTajweedColorsChange: (Boolean) -> Unit,
    onPrimaryTranslationChange: (String) -> Unit,
    onDualTranslationChange: (Boolean) -> Unit,
    onSecondaryTranslationChange: (String) -> Unit,
    onTafsirChange: (String) -> Unit,
    onReciterChange: (String) -> Unit,
    onAutoScrollChange: (Boolean) -> Unit,
    onPageTurnSoundChange: (Boolean) -> Unit,
    onButtonClickSoundChange: (Boolean) -> Unit,
    onAdhanSoundChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button")
                ) {
                    Text(strings.close)
                }
            }

            // App Language
            Text(text = strings.languageLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = settings.appLanguage == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang.label) },
                        modifier = Modifier.testTag("lang_chip_${lang.code}")
                    )
                }
            }

            // Theme Mode
            Text(text = strings.themeLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val themes = listOf(
                    AppThemeMode.SYSTEM to (if (isArabicUi) "تلقائي" else "System"),
                    AppThemeMode.LIGHT to (if (isArabicUi) "فاتح" else "Light"),
                    AppThemeMode.SEPIA to (if (isArabicUi) "ورق المصحف" else "Sepia"),
                    AppThemeMode.DARK to (if (isArabicUi) "ليلي" else "Night")
                )
                themes.forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                    )
                }
            }

            // Accent Color Personalization
            Text(text = strings.accentColorLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentStyle.entries.forEach { accent ->
                    val swatch = when (accent) {
                        AccentStyle.EMERALD -> Color(0xFF148F77)
                        AccentStyle.GOLD -> Color(0xFFDFB96B)
                        AccentStyle.TEAL -> Color(0xFF0F8E9B)
                    }
                    FilterChip(
                        selected = settings.accentStyle == accent,
                        onClick = { onAccentStyleChange(accent) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                        },
                        label = { Text(if (isArabicUi) accent.labelAr else accent.labelEn) },
                        modifier = Modifier.testTag("accent_chip_${accent.name.lowercase()}")
                    )
                }
            }

            // Mushaf Page Style (Madinah / Indo-Pak)
            Text(text = strings.mushafPageStyleLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MushafPageStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.mushafPageStyle == style,
                        onClick = { onMushafPageStyleChange(style) },
                        label = { Text(if (isArabicUi) style.labelAr else style.labelEn) },
                        modifier = Modifier.testTag("mushaf_style_${style.name.lowercase()}")
                    )
                }
            }

            // Reading Mode
            Text(text = strings.readingModeLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val modes = listOf(
                    ReadingMode.VERSE_BY_VERSE to strings.verseByVerseMode,
                    ReadingMode.TAJWEED_MUSHAF to strings.tajweedMode,
                    ReadingMode.MUSHAF_FLOW to strings.mushafMode,
                    ReadingMode.TRANSLATION_ONLY to strings.translationOnlyMode
                )
                modes.forEach { (mode, label) ->
                    FilterChip(
                        selected = settings.readingMode == mode,
                        onClick = { onReadingModeChange(mode) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("reading_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Arabic Script Style
            Text(text = strings.scriptLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ArabicScriptStyle.entries.forEach { script ->
                    FilterChip(
                        selected = settings.scriptStyle == script,
                        onClick = { onScriptChange(script) },
                        label = { Text(if (isArabicUi) script.labelAr else script.labelEn) },
                        modifier = Modifier.testTag("script_chip_${script.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider()

            // Font sizes
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.arabicFontSizeLabel, style = MaterialTheme.typography.titleSmall)
                    Text("${settings.arabicFontSizeSp.roundToInt()} sp", style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = settings.arabicFontSizeSp,
                    onValueChange = onArabicSizeChange,
                    valueRange = 20f..44f,
                    modifier = Modifier.testTag("arabic_size_slider")
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.translationFontSizeLabel, style = MaterialTheme.typography.titleSmall)
                    Text("${settings.translationFontSizeSp.roundToInt()} sp", style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = settings.translationFontSizeSp,
                    onValueChange = onTranslationSizeChange,
                    valueRange = 12f..24f,
                    modifier = Modifier.testTag("translation_size_slider")
                )
            }

            HorizontalDivider()

            // Show Translation switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.showTranslationLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.showTranslation,
                    onCheckedChange = onShowTranslationChange,
                    modifier = Modifier.testTag("show_translation_switch")
                )
            }

            // Show Inline Tafsir switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.showInlineTafsirLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.showInlineTafsir,
                    onCheckedChange = onShowInlineTafsirChange,
                    modifier = Modifier.testTag("show_inline_tafsir_switch")
                )
            }

            // Tajweed colors in Verse mode switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.tajweedColorsLabel, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.tajweedColorsInVerseMode,
                    onCheckedChange = onTajweedColorsChange,
                    modifier = Modifier.testTag("tajweed_verse_colors_switch")
                )
            }

            // Primary translation dropdown
            var primaryMenu by remember { mutableStateOf(false) }
            val currentPrimary = QuranCatalog.translationEditions.firstOrNull {
                it.identifier == settings.primaryTranslation
            } ?: QuranCatalog.translationEditions.first()

            Column {
                Text(strings.primaryTranslationLabel, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { primaryMenu = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${currentPrimary.language} — ${currentPrimary.name}")
                }
                DropdownMenu(
                    expanded = primaryMenu,
                    onDismissRequest = { primaryMenu = false }
                ) {
                    QuranCatalog.translationEditions.forEach { ed ->
                        DropdownMenuItem(
                            text = { Text("${ed.language} — ${ed.name}") },
                            onClick = {
                                onPrimaryTranslationChange(ed.identifier)
                                primaryMenu = false
                            }
                        )
                    }
                }
            }

            // Dual side-by-side translation toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.dualTranslationLabel, style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = settings.showSecondaryTranslation,
                    onCheckedChange = onDualTranslationChange,
                    modifier = Modifier.testTag("dual_translation_switch")
                )
            }

            if (settings.showSecondaryTranslation) {
                var secMenu by remember { mutableStateOf(false) }
                val currentSec = QuranCatalog.translationEditions.firstOrNull {
                    it.identifier == settings.secondaryTranslation
                } ?: QuranCatalog.translationEditions[4]

                Column {
                    Text(strings.secondaryTranslationLabel, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { secMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${currentSec.language} — ${currentSec.name}")
                    }
                    DropdownMenu(
                        expanded = secMenu,
                        onDismissRequest = { secMenu = false }
                    ) {
                        QuranCatalog.translationEditions.forEach { ed ->
                            DropdownMenuItem(
                                text = { Text("${ed.language} — ${ed.name}") },
                                onClick = {
                                    onSecondaryTranslationChange(ed.identifier)
                                    secMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Tafsir Edition
            var tafsirMenu by remember { mutableStateOf(false) }
            val currentTafsir = QuranCatalog.tafsirEditions.firstOrNull {
                it.identifier == settings.tafsirEdition
            } ?: QuranCatalog.tafsirEditions.first()

            Column {
                Text(strings.tafsirEditionLabel, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { tafsirMenu = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isArabicUi) currentTafsir.nameAr else currentTafsir.nameEn)
                }
                DropdownMenu(
                    expanded = tafsirMenu,
                    onDismissRequest = { tafsirMenu = false }
                ) {
                    QuranCatalog.tafsirEditions.forEach { ed ->
                        DropdownMenuItem(
                            text = { Text(if (isArabicUi) ed.nameAr else ed.nameEn) },
                            onClick = {
                                onTafsirChange(ed.identifier)
                                tafsirMenu = false
                            }
                        )
                    }
                }
            }

            // Reciter
            var reciterMenu by remember { mutableStateOf(false) }
            val currentReciter = QuranCatalog.reciters.firstOrNull {
                it.identifier == settings.reciterEdition
            } ?: QuranCatalog.reciters.first()

            Column {
                Text(strings.reciterLabel, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { reciterMenu = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isArabicUi) currentReciter.nameAr else currentReciter.nameEn)
                }
                DropdownMenu(
                    expanded = reciterMenu,
                    onDismissRequest = { reciterMenu = false }
                ) {
                    QuranCatalog.reciters.forEach { rec ->
                        DropdownMenuItem(
                            text = { Text(if (isArabicUi) rec.nameAr else rec.nameEn) },
                            onClick = {
                                onReciterChange(rec.identifier)
                                reciterMenu = false
                            }
                        )
                    }
                }
            }

            // Auto scroll
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.autoScrollLabel, style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = settings.autoScrollAudio,
                    onCheckedChange = onAutoScrollChange,
                    modifier = Modifier.testTag("auto_scroll_switch")
                )
            }

            HorizontalDivider()

            // Sound Design (Page Turn, Gentle Click, Adhan)
            Text(
                text = strings.soundsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.pageTurnSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.pageTurnSoundEnabled,
                    onCheckedChange = onPageTurnSoundChange,
                    modifier = Modifier.testTag("page_turn_sound_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.buttonClickSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.buttonClickSoundEnabled,
                    onCheckedChange = onButtonClickSoundChange,
                    modifier = Modifier.testTag("button_click_sound_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.adhanSoundLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(
                    checked = settings.adhanSoundEnabled,
                    onCheckedChange = onAdhanSoundChange,
                    modifier = Modifier.testTag("adhan_sound_switch")
                )
            }
        }
    }
}
