package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.model.AyahItem
import com.example.model.QuranCatalog
import com.example.model.ThematicCatalog
import com.example.model.ThematicVerseRef
import com.example.prayer.PrayerTimesResult
import com.example.ui.state.AppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.utils.AyahImageSharer
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@Composable
fun rememberVoiceSearchLauncher(
    isArabicUi: Boolean,
    promptHint: String,
    onResult: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                onResult(spoken)
            }
        }
    }
    return {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isArabicUi) "ar-SA" else "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptHint)
        }
        runCatching {
            launcher.launch(intent)
        }.onFailure {
            Toast.makeText(
                context,
                if (isArabicUi) "البحث الصوتي غير متوفر على هذا الجهاز" else "Voice recognition is unavailable on this device",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

/**
 * Prominent «أكمل من حيث توقفت» smart resume card paired with a reading streak flame & 7-day ring.
 */
@Composable
fun ReadingStreakAndResumeCard(
    settings: UserSettings,
    strings: AppStrings,
    isArabicUi: Boolean,
    onResumeClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lastSurah = QuranCatalog.getSurah(settings.lastReadSurah)
    val completedDaysCount = remember(settings.weeklyReadDaysMask) {
        Integer.bitCount(settings.weeklyReadDaysMask and 0x7F)
    }
    val progressRatio = (completedDaysCount / 7f).coerceIn(0f, 1f)
    val surahProgress = (settings.lastReadAyah.toFloat() / lastSurah.ayahCount.toFloat()).coerceIn(0f, 1f)
    val ringBg = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val ringFg = MaterialTheme.colorScheme.secondary
    val ringPrimary = MaterialTheme.colorScheme.primary

    PremiumGradientCard(
        isHighlighted = true,
        onClick = { onResumeClick(settings.lastReadSurah, settings.lastReadAyah) },
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_resume_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Weekly Progress Ring + Streak Flame
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(68.dp)) {
                    val strokeW = 6.dp.toPx()
                    drawArc(
                        color = ringBg,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(ringPrimary, ringFg, ringPrimary)),
                        startAngle = -90f,
                        sweepAngle = 360f * progressRatio.coerceAtLeast(if (settings.readingStreakDays > 0) 0.14f else 0f),
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = strings.streakLabel,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isArabicUi) {
                            "${QuranCatalog.toArabicDigits(settings.readingStreakDays.coerceAtLeast(1))} ي"
                        } else {
                            "${settings.readingStreakDays.coerceAtLeast(1)}d"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = strings.resumeWhereStopped,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = if (isArabicUi) {
                        "سورة ${lastSurah.nameArabic} • الآية ${QuranCatalog.toArabicDigits(settings.lastReadAyah)}"
                    } else {
                        "Surah ${lastSurah.nameEnglish} • Ayah ${settings.lastReadAyah}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabicUi) {
                        "إنجاز الأسبوع: ${QuranCatalog.toArabicDigits(completedDaysCount)}/٧ أيام • التقدم ${(surahProgress * 100).toInt()}٪"
                    } else {
                        "Weekly ring: $completedDaysCount/7 days • Surah ${(surahProgress * 100).toInt()}%"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            PremiumButton(
                text = strings.readNow,
                icon = Icons.AutoMirrored.Filled.MenuBook,
                style = PremiumButtonStyle.EMERALD_PRIMARY,
                onClick = { onResumeClick(settings.lastReadSurah, settings.lastReadAyah) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.testTag("smart_resume_button")
            )
        }
    }
}

/**
 * Time-of-day Ayah & Adhkar reminder card.
 */
@Composable
fun TimeOfDayAyahCard(
    reflection: ThematicCatalog.TimeOfDayReflection,
    isArabicUi: Boolean,
    onOpenVerse: (Int, Int) -> Unit,
    onOpenAdhkar: () -> Unit,
    modifier: Modifier = Modifier
) {
    PremiumGradientCard(
        onClick = { onOpenVerse(reflection.verse.surahNumber, reflection.verse.ayahNumber) },
        modifier = modifier
            .fillMaxWidth()
            .testTag("time_of_day_ayah_card")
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
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isArabicUi) reflection.periodAr else reflection.periodEn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    onClick = onOpenAdhkar,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("time_of_day_adhkar_btn")
                ) {
                    Text(
                        text = if (isArabicUi) "افتح الأذكار" else "Open Adhkar",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = reflection.verse.arabicSnippet,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 33.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!isArabicUi) {
                Text(
                    text = reflection.verse.translationSnippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (isArabicUi) reflection.adhkarHintAr else reflection.adhkarHintEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Automatic Friday Surah Al-Kahf reminder card.
 */
@Composable
fun FridayKahfReminderCard(
    strings: AppStrings,
    isArabicUi: Boolean,
    onReadKahf: () -> Unit,
    onListenKahf: () -> Unit,
    modifier: Modifier = Modifier
) {
    PremiumGradientCard(
        isHighlighted = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("friday_kahf_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.fridayReminderTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = if (isArabicUi) {
                    "«من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين»"
                } else {
                    "Whoever reads Surah Al-Kahf on Friday will have a light shining between the two Fridays."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumButton(
                    text = if (isArabicUi) "اقرأ سورة الكهف" else "Read Al-Kahf",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                    onClick = onReadKahf,
                    modifier = Modifier.weight(1f)
                )
                PremiumButton(
                    text = if (isArabicUi) "استمع" else "Listen",
                    icon = Icons.Filled.Headphones,
                    style = PremiumButtonStyle.OUTLINED_GLASS,
                    onClick = onListenKahf,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Auto-activated Ramadan Mode card showing Iftar/Suhoor countdown and Taraweeh tracker (0..20 rakahs).
 */
@Composable
fun RamadanCompanionCard(
    prayerTimes: PrayerTimesResult?,
    taraweehRakahs: Int,
    strings: AppStrings,
    isArabicUi: Boolean,
    onLogTaraweeh: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            tick = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val countdownInfo = remember(prayerTimes, tick) {
        computeRamadanIftarOrSuhoor(prayerTimes)
    }

    PremiumGradientCard(
        isHighlighted = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("ramadan_companion_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightsStay,
                        contentDescription = null,
                        tint = Color(0xFFF6D988),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.ramadanModeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = if (isArabicUi) {
                        if (countdownInfo.isWaitingForIftar) "متبقي للإفطار" else "متبقي للسحور"
                    } else {
                        if (countdownInfo.isWaitingForIftar) "Until Iftar" else "Until Suhoor"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = countdownInfo.formattedCountdown,
                    fontFamily = CairoFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFDFB96B)
                )
                if (prayerTimes != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isArabicUi) "الفجر: ${prayerTimes.fajr}" else "Suhoor/Fajr: ${prayerTimes.fajr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isArabicUi) "المغرب: ${prayerTimes.maghrib}" else "Iftar/Maghrib: ${prayerTimes.maghrib}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Taraweeh tracker
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabicUi) "متابعة صلاة التراويح" else "Taraweeh Tracker",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabicUi) {
                                "${QuranCatalog.toArabicDigits(taraweehRakahs)} / ٢٠ ركعة اليوم"
                            } else {
                                "$taraweehRakahs / 20 Rakahs today"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onLogTaraweeh((taraweehRakahs - 2).coerceAtLeast(0)) },
                            modifier = Modifier.testTag("taraweeh_minus_2")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "-2")
                        }
                        IconButton(
                            onClick = { onLogTaraweeh((taraweehRakahs + 2).coerceAtMost(20)) },
                            modifier = Modifier.testTag("taraweeh_plus_2")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "+2", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

private data class RamadanCountdownInfo(
    val isWaitingForIftar: Boolean,
    val formattedCountdown: String
)

private fun computeRamadanIftarOrSuhoor(prayerTimes: PrayerTimesResult?): RamadanCountdownInfo {
    val cal = Calendar.getInstance()
    val nowSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
        cal.get(Calendar.MINUTE) * 60 +
        cal.get(Calendar.SECOND)

    fun parseSec(hhmm: String?, defH: Int, defM: Int): Int {
        val parts = hhmm?.split(":") ?: return defH * 3600 + defM * 60
        val h = parts.getOrNull(0)?.toIntOrNull() ?: defH
        val m = parts.getOrNull(1)?.toIntOrNull() ?: defM
        return h * 3600 + m * 60
    }

    val fajrSec = parseSec(prayerTimes?.fajr, 4, 45)
    val maghribSec = parseSec(prayerTimes?.maghrib, 18, 15)

    val isWaitingForIftar = nowSec in fajrSec until maghribSec
    val diffSec = when {
        nowSec < fajrSec -> fajrSec - nowSec
        nowSec < maghribSec -> maghribSec - nowSec
        else -> (86400 - nowSec) + fajrSec
    }

    val hrs = diffSec / 3600
    val mins = (diffSec % 3600) / 60
    val secs = diffSec % 60
    return RamadanCountdownInfo(
        isWaitingForIftar = isWaitingForIftar,
        formattedCountdown = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    )
}

/**
 * Interactive Random Ayah dialog triggered via phone Shake or Double-Tap.
 */
@Composable
fun RandomAyahDialog(
    verse: ThematicVerseRef,
    strings: AppStrings,
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    onAnother: () -> Unit,
    onOpenInReader: (Int, Int) -> Unit,
    onListen: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val surah = QuranCatalog.getSurah(verse.surahNumber)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = strings.randomAyahTitle,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isArabicUi) {
                        "سورة ${surah.nameArabic} • الآية ${QuranCatalog.toArabicDigits(verse.ayahNumber)}"
                    } else {
                        "Surah ${surah.nameEnglish} (${verse.surahNumber}:${verse.ayahNumber})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = verse.arabicSnippet,
                                fontFamily = AmiriFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = verse.translationSnippet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PremiumButton(
                        text = strings.playFromHere,
                        icon = Icons.Filled.PlayArrow,
                        style = PremiumButtonStyle.EMERALD_PRIMARY,
                        onClick = { onListen(verse.surahNumber, verse.ayahNumber) },
                        modifier = Modifier.weight(1f)
                    )
                    PremiumButton(
                        text = strings.shareImageAction,
                        icon = Icons.Filled.Image,
                        style = PremiumButtonStyle.GOLD_HIGHLIGHT,
                        onClick = {
                            val ayahItem = AyahItem(
                                globalNumber = surah.startGlobalAyah + verse.ayahNumber - 1,
                                surahNumber = verse.surahNumber,
                                numberInSurah = verse.ayahNumber,
                                textArabic = verse.arabicSnippet,
                                primaryTranslation = verse.translationSnippet
                            )
                            AyahImageSharer.shareAyahAsImage(context, ayahItem, showTranslation = true)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onOpenInReader(verse.surahNumber, verse.ayahNumber)
            }) {
                Text(strings.readNow, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onAnother) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isArabicUi) "آية أخرى" else "Another")
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.close)
                }
            }
        }
    )
}
