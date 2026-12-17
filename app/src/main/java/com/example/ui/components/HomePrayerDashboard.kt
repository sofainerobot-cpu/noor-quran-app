package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.prayer.PrayerTimesResult
import com.example.ui.state.AppStrings
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NoorMinTouchTarget
import com.example.ui.theme.NoorRadius
import com.example.ui.theme.NoorSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.StateFlow

/**
 * Home dashboard: location, Hijri + Gregorian date, next prayer with a large
 * live countdown, and today's five prayers (next one highlighted). Tapping
 * opens the Prayer tab. Uses theme colors only, so it follows the emerald/gold
 * identity in light, sepia and dark, RTL and LTR.
 *
 * The per-second countdown is collected in [CountdownText] only, so the rest
 * of Home does not recompose every second (battery / low-end phones).
 */
@Composable
fun HomePrayerDashboard(
    prayerTimes: PrayerTimesResult?,
    nextPrayerNameAr: String,
    nextPrayerNameEn: String,
    countdownTextFlow: StateFlow<String>,
    strings: AppStrings,
    isArabicUi: Boolean,
    onOpenPrayerTab: () -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    val gregorianToday = remember(isArabicUi) {
        val locale = if (isArabicUi) Locale("ar") else Locale.ENGLISH
        val pattern = if (isArabicUi) "EEEE، d MMMM yyyy" else "EEEE, d MMMM yyyy"
        SimpleDateFormat(pattern, locale).format(Date())
    }
    val nextName = if (isArabicUi) nextPrayerNameAr else nextPrayerNameEn
    val cardDescription = if (isArabicUi) {
        "${strings.prayerTitle}. ${strings.nextPrayerLabel}: $nextName"
    } else {
        "${strings.prayerTitle}. ${strings.nextPrayerLabel}: $nextName"
    }

    NoorHero(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NoorMinTouchTarget)
            .clickable(onClick = onOpenPrayerTab)
            .semantics { contentDescription = cardDescription }
            .testTag("home_prayer_dashboard"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(NoorSpacing.sm)
        ) {
            // Location + dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = NoorPalette.Champagne,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(NoorSpacing.xs))
                    Text(
                        text = prayerTimes?.cityLabel ?: strings.prayerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    val hijri = if (isArabicUi) prayerTimes?.hijriDateAr else prayerTimes?.hijriDateEn
                    if (!hijri.isNullOrBlank()) {
                        Text(
                            text = hijri,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NoorPalette.Champagne,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = gregorianToday,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            if (prayerTimes == null) {
                Text(
                    text = if (isArabicUi) {
                        "جارٍ تحميل مواقيت الصلاة… اضغط لفتح مواقيت الصلاة"
                    } else {
                        "Loading prayer times… Tap to open Prayer Times"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            } else {
                // Next prayer + large countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.nextPrayerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NoorPalette.Champagne
                        )
                        Text(
                            text = nextName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = androidx.compose.ui.graphics.Color.White,
                            maxLines = 1
                        )
                    }
                    if (isVisible) {
                        CountdownText(countdownTextFlow)
                    } else {
                        // Home stays composed while hidden for instant return;
                        // do not collect the per-second flow off-screen.
                        Text(
                            text = "--:--:--",
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 40.sp,
                                lineHeight = 46.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = NoorPalette.Champagne,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(NoorSpacing.xs))

                // Today's five prayers
                val prayers = listOf(
                    Triple("الفجر", "Fajr", prayerTimes.fajr),
                    Triple("الظهر", "Dhuhr", prayerTimes.dhuhr),
                    Triple("العصر", "Asr", prayerTimes.asr),
                    Triple("المغرب", "Maghrib", prayerTimes.maghrib),
                    Triple("العشاء", "Isha", prayerTimes.isha)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(NoorSpacing.xs)
                ) {
                    prayers.forEach { (ar, en, time) ->
                        val isNext = en == nextPrayerNameEn
                        Surface(
                            shape = RoundedCornerShape(NoorRadius.small),
                            color = if (isNext) NoorPalette.Champagne else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.10f),
                            border = if (isNext) {
                                BorderStroke(1.dp, NoorPalette.Champagne)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = NoorMinTouchTarget)
                                .semantics {
                                    contentDescription = "${if (isArabicUi) ar else en} $time"
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = NoorSpacing.xs,
                                    vertical = NoorSpacing.sm
                                ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isArabicUi) ar else en,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isNext) {
                                        NoorPalette.DeepEmerald
                                    } else {
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f)
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = time,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) {
                                        NoorPalette.DeepEmerald
                                    } else {
                                        androidx.compose.ui.graphics.Color.White
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Isolated so only this text recomposes once per second. */
@Composable
private fun CountdownText(countdownTextFlow: StateFlow<String>) {
    val countdown by countdownTextFlow.collectAsStateWithLifecycle()
    Text(
        text = countdown,
        style = TextStyle(
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 40.sp,
            lineHeight = 46.sp,
            fontFeatureSettings = "tnum"
        ),
        color = NoorPalette.Champagne,
        maxLines = 1,
        modifier = Modifier.testTag("home_prayer_countdown")
    )
}
