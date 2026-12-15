package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.AyahItem
import com.example.model.QuranCatalog
import java.io.File
import java.io.FileOutputStream

object AyahImageSharer {

    fun shareAyahAsImage(
        context: Context,
        ayah: AyahItem,
        showTranslation: Boolean
    ) {
        val surah = QuranCatalog.getSurah(ayah.surahNumber)
        val width = 1080

        val amiri = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        val cairo = ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5F1E6")
            textSize = 54f
            typeface = amiri
        }

        val arabicText = "${ayah.textArabic} ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾"
        val arabicLayout = StaticLayout.Builder
            .obtain(arabicText, 0, arabicText.length, arabicPaint, width - 160)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.25f)
            .build()

        val translationPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C6DCD4")
            textSize = 31f
            typeface = cairo
        }

        val translationLayout = if (showTranslation && ayah.primaryTranslation.isNotBlank()) {
            StaticLayout.Builder
                .obtain(ayah.primaryTranslation, 0, ayah.primaryTranslation.length, translationPaint, width - 180)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(8f, 1.15f)
                .build()
        } else null

        val contentHeight = arabicLayout.height + (translationLayout?.height ?: 0)
        val height = (460 + contentHeight).coerceIn(920, 2200)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep Emerald Obsidian background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#081B16"),
                    Color.parseColor("#0F362B"),
                    Color.parseColor("#091E18")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle radial glow behind text
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#18DFB96B")
        }
        canvas.drawCircle(width / 2f, height * 0.45f, 360f, glowPaint)

        // Double Gold Islamic border frame
        val goldOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DFB96B")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val goldInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#66DFB96B")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 36f, 36f, goldOuter)
        canvas.drawRoundRect(RectF(52f, 52f, width - 52f, height - 52f), 28f, 28f, goldInner)

        // Header ornament & Surah title
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DFB96B")
            textSize = 36f
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DFB96B")
        }
        val cx = width / 2f
        val dPath = Path().apply {
            moveTo(cx, 82f)
            lineTo(cx + 14f, 96f)
            lineTo(cx, 110f)
            lineTo(cx - 14f, 96f)
            close()
        }
        canvas.drawPath(dPath, diamondPaint)

        val surahHeader = "سورة ${surah.nameArabic}  •  ${surah.nameEnglish} (${ayah.surahNumber}:${ayah.numberInSurah})"
        canvas.drawText(surahHeader, cx, 160f, headerPaint)

        // Gold divider line
        canvas.drawLine(cx - 160f, 188f, cx + 160f, 188f, goldInner)

        // Draw Arabic Quran text
        canvas.save()
        canvas.translate(80f, 235f)
        arabicLayout.draw(canvas)
        canvas.restore()

        // Draw English translation
        if (translationLayout != null) {
            val transTop = 235f + arabicLayout.height + 36f
            canvas.save()
            canvas.translate(90f, transTop)
            translationLayout.draw(canvas)
            canvas.restore()
        }

        // Footer branding
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DFB96B")
            textSize = 28f
            typeface = Typeface.create(cairo, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("نور القرآن  |  Noor Quran", cx, height - 76f, footerPaint)

        val shareDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(shareDir, "ayah_${ayah.surahNumber}_${ayah.numberInSurah}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$arabicText\n(${surah.nameArabic} ${ayah.surahNumber}:${ayah.numberInSurah})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Ayah Image"))
    }
}
