package com.example.ui.components

import android.util.Base64
import java.io.File
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

/**
 * Splash: owner-approved animated identity (2026-12-20). A 3-second
 * video: the thin gold arch around «نور القرآن» lights up gradually
 * over the emerald mushaf scene, then dismisses into Home.
 */
@Composable
fun NoorQuranSplashOverlay(
    isArabicUi: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    previewProgress: Float? = null
) {
    val context = LocalContext.current
    val videoView = remember { VideoView(context) }

    LaunchedEffect(Unit) {
        if (previewProgress != null) return@LaunchedEffect
        delay(3300)
        onDismiss()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { videoView.stopPlayback() } }
    }

    Box(modifier.fillMaxSize().background(Color(0xFF04120D))) {
        AndroidView(
            factory = {
                videoView.apply {
                    val splashFile = File(context.cacheDir, "noor_splash.mp4")
                    if (!splashFile.exists() || splashFile.length() == 0L) {
                        val b64 = context.assets.open("noor_splash.mp4.b64")
                            .bufferedReader().readText()
                        splashFile.writeBytes(Base64.decode(b64, Base64.DEFAULT))
                    }
                    setVideoPath(splashFile.absolutePath)
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        start()
                    }
                    setOnCompletionListener { onDismiss() }
                    setOnErrorListener { _, _, _ -> onDismiss(); true }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
