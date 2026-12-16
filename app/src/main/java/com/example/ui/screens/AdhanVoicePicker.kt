package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prayer.AdhanAudioStore
import com.example.prayer.AdhanVoice
import com.example.prayer.AdhanVoices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Adhan voice list: tap a row to select it (the choice is persisted and the
 * recording is downloaded once for offline prayer-time playback), tap ▶ to
 * preview that voice, ⏹ to stop the preview.
 */
@Composable
fun AdhanVoicePicker(
    selectedVoiceId: String,
    isArabicUi: Boolean,
    onVoiceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var playingId by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var loadingId by remember { mutableStateOf<String?>(null) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadedIds by remember {
        mutableStateOf(
            AdhanVoices.all.filter { AdhanAudioStore.isDownloaded(context, it) }.map { it.id }.toSet()
        )
    }
    val player = remember { MediaPlayer() }

    fun stopPreview() {
        runCatching { player.stop() }
        runCatching { player.reset() }
        playingId = null
        loadingId = null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { player.stop() }
            runCatching { player.release() }
        }
    }

    fun togglePreview(voice: AdhanVoice) {
        if (playingId == voice.id) {
            stopPreview()
            return
        }
        stopPreview()
        // Bundled 20s preview clip (~118KB in res/raw): plays instantly,
        // no network. Streaming the full 3-5MB recording spun for ages
        // on a weak connection.
        val resId = when (voice.id) {
            "alafasy" -> com.example.R.raw.adhan_preview_alafasy
            "alafasy_dubai" -> com.example.R.raw.adhan_preview_alafasy_dubai
            "alafasy_2" -> com.example.R.raw.adhan_preview_alafasy_2
            "nafees" -> com.example.R.raw.adhan_preview_nafees
            "zahrani" -> com.example.R.raw.adhan_preview_zahrani
            "ozcan" -> com.example.R.raw.adhan_preview_ozcan
            "abdulbasit" -> com.example.R.raw.adhan_preview_abdulbasit
            "minshawi" -> com.example.R.raw.adhan_preview_minshawi
            "husary" -> com.example.R.raw.adhan_preview_husary
            "mustafa_ismail" -> com.example.R.raw.adhan_preview_mustafa_ismail
            "bahtimi" -> com.example.R.raw.adhan_preview_bahtimi
            "banna" -> com.example.R.raw.adhan_preview_banna
            "fashni" -> com.example.R.raw.adhan_preview_fashni
            "qatami" -> com.example.R.raw.adhan_preview_qatami
            "algeria" -> com.example.R.raw.adhan_preview_algeria
            else -> 0
        }
        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            if (resId != 0) {
                context.resources.openRawResourceFd(resId).use { afd ->
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
            } else if (AdhanAudioStore.isDownloaded(context, voice)) {
                player.setDataSource(AdhanAudioStore.localFile(context, voice).absolutePath)
            } else {
                player.setDataSource(voice.url)
            }
            player.setOnCompletionListener { stopPreview() }
            player.setOnErrorListener { _, _, _ -> stopPreview(); true }
            player.prepare() // local clip: instant
            player.start()
            playingId = voice.id
        }.onFailure { stopPreview() }
    }

    fun select(voice: AdhanVoice) {
        onVoiceSelected(voice.id)
        if (voice.id !in downloadedIds && downloadingId != voice.id) {
            downloadingId = voice.id
            scope.launch {
                val file = withContext(Dispatchers.IO) {
                    AdhanAudioStore.ensureDownloaded(context, voice)
                }
                if (file != null) downloadedIds = downloadedIds + voice.id
                if (downloadingId == voice.id) downloadingId = null
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp)
                .testTag("adhan_voice_toggle"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabicUi) "صوت الأذان — اختر المؤذن" else "Adhan voice — choose the muezzin",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (!expanded) {
                    val sel = AdhanVoices.byId(selectedVoiceId)
                    Text(
                        text = if (isArabicUi) sel.nameAr else sel.nameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = if (expanded) {
                    if (isArabicUi) "إخفاء" else "Hide"
                } else {
                    if (isArabicUi) "إظهار" else "Show"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Hide muezzins" else "Show muezzins",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
        if (expanded) AdhanVoices.all.forEach { voice ->
            val selected = voice.id == selectedVoiceId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { select(voice) }
                    .padding(vertical = 4.dp)
                    .testTag("adhan_voice_${voice.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabicUi) voice.nameAr else voice.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                    val status = when {
                        downloadingId == voice.id ->
                            if (isArabicUi) "يتحمّل للتشغيل بلا إنترنت…" else "Downloading for offline playback…"
                        voice.id in downloadedIds ->
                            if (isArabicUi) "محمّل — يخدم بلا إنترنت" else "Downloaded — works offline"
                        selected ->
                            if (isArabicUi) "المختار" else "Selected"
                        else -> null
                    }
                    if (status != null) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (loadingId == voice.id) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                }
                IconButton(
                    onClick = { togglePreview(voice) },
                    modifier = Modifier.testTag("adhan_preview_${voice.id}")
                ) {
                    Icon(
                        imageVector = if (playingId == voice.id) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isArabicUi) "معاينة الصوت" else "Preview voice",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}
