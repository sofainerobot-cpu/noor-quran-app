package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight

/**
 * Deterministic Arabic Tajweed rule analyzer that highlights Ghunnah, Madd, Qalqalah,
 * Ikhfa, Idgham, and Iqlab directly inside Uthmani/Simple Quranic text.
 */
object TajweedParser {

    private val shadda = '\u0651'
    private val sukun = '\u0652'
    private val uthmaniSukun = '\u06E1' // ۡ
    private val fathatan = '\u064B'
    private val dammatan = '\u064C'
    private val kasratan = '\u064D'
    private val superscriptAlef = '\u0670' // ٰ
    private val maddah = '\u0653' // ٓ
    private val smallHighMeem = '\u06E2' // ۢ

    private val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val idghamLetters = setOf('ي', 'ر', 'م', 'ل', 'و', 'ن')
    private val ikhfaLetters = setOf(
        'ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش',
        'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك'
    )
    private val maddLetters = setOf('ا', 'و', 'ي', 'ى', superscriptAlef)
    private val hamzaLetters = setOf('ء', 'أ', 'إ', 'آ', 'ؤ', 'ئ')

    private fun isDiacritic(c: Char): Boolean {
        return c in '\u064B'..'\u065F' || c in '\u06D6'..'\u06ED' || c == superscriptAlef
    }

    private fun isSukun(c: Char): Boolean = c == sukun || c == uthmaniSukun

    private fun isTanween(c: Char): Boolean = c == fathatan || c == dammatan || c == kasratan

    private val parsedCache = object : LinkedHashMap<String, AnnotatedString>(600, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AnnotatedString>?): Boolean =
            size > 600
    }
    private val cacheLock = Any()

    fun prewarm(texts: List<String>, defaultColor: Color, darkSurface: Boolean = true) {
        for (t in texts) {
            buildTajweedAnnotatedString(t, defaultColor, darkSurface)
        }
    }

    /**
     * Returns an AnnotatedString where each character cluster matching a Tajweed rule
     * is styled with the rule's color.
     */
    fun buildTajweedAnnotatedString(
        text: String,
        defaultColor: Color,
        darkSurface: Boolean = false
    ): AnnotatedString {
        val cacheKey = "${text.hashCode()}|${text.length}|${defaultColor.value}|$darkSurface"
        synchronized(cacheLock) {
            parsedCache[cacheKey]?.let { return it }
        }
        val ruleColors = Array<TajweedRule?>(text.length) { null }
        val n = text.length

        var i = 0
        while (i < n) {
            val ch = text[i]
            if (ch.isWhitespace() || isDiacritic(ch)) {
                i++
                continue
            }

            // Collect cluster [i .. clusterEnd)
            var clusterEnd = i + 1
            while (clusterEnd < n && isDiacritic(text[clusterEnd])) {
                clusterEnd++
            }
            val clusterDiacritics = text.substring(i + 1, clusterEnd)

            // Find next base letter after optional whitespace
            var nextLetterIdx = clusterEnd
            while (nextLetterIdx < n && (text[nextLetterIdx].isWhitespace() || isDiacritic(text[nextLetterIdx]))) {
                nextLetterIdx++
            }
            val nextBaseLetter: Char? = if (nextLetterIdx < n) text[nextLetterIdx] else null

            // 1. Small High Meem (Iqlab indicator in Uthmani)
            if (clusterDiacritics.contains(smallHighMeem)) {
                markRange(ruleColors, i, clusterEnd, TajweedRule.IQLAB)
            }

            // 2. Ghunnah: Noon or Meem with Shadda
            if ((ch == 'ن' || ch == 'م') && clusterDiacritics.contains(shadda)) {
                markRange(ruleColors, i, clusterEnd, TajweedRule.GHUNNAH)
            }

            // 3. Noon Sakinah or Tanween rules (Iqlab, Idgham, Ikhfa)
            val hasSukun = clusterDiacritics.any { isSukun(it) }
            val hasTanween = clusterDiacritics.any { isTanween(it) }
            val isBareNoon = ch == 'ن' && clusterDiacritics.isEmpty() // Uthmani often leaves assimilated noon bare
            val isNoonTrigger = (ch == 'ن' && (hasSukun || isBareNoon)) || hasTanween

            if (isNoonTrigger && nextBaseLetter != null) {
                when {
                    nextBaseLetter == 'ب' -> {
                        markRange(ruleColors, i, clusterEnd, TajweedRule.IQLAB)
                    }
                    nextBaseLetter in idghamLetters -> {
                        markRange(ruleColors, i, clusterEnd, TajweedRule.IDGHAM)
                        if (nextLetterIdx < n) {
                            var nextEnd = nextLetterIdx + 1
                            while (nextEnd < n && isDiacritic(text[nextEnd])) nextEnd++
                            markRange(ruleColors, nextLetterIdx, nextEnd, TajweedRule.IDGHAM)
                        }
                    }
                    nextBaseLetter in ikhfaLetters -> {
                        markRange(ruleColors, i, clusterEnd, TajweedRule.IKHFA)
                    }
                }
            }

            // 4. Qalqalah: ق ط ب ج د with sukun or at end of verse/pause
            if (ch in qalqalahLetters && (hasSukun || nextBaseLetter == null)) {
                markRange(ruleColors, i, clusterEnd, TajweedRule.QALQALAH)
            }

            // 5. Madd: maddah symbol or madd letter followed by hamza or shadda
            if (clusterDiacritics.contains(maddah) ||
                (ch in maddLetters && (clusterDiacritics.contains(maddah) || nextBaseLetter in hamzaLetters))
            ) {
                markRange(ruleColors, i, clusterEnd, TajweedRule.MADD)
            } else if (clusterDiacritics.contains(superscriptAlef)) {
                markRange(ruleColors, i, clusterEnd, TajweedRule.MADD)
            }

            i = clusterEnd
        }

        val built = buildAnnotatedString {
            var runStart = 0
            while (runStart < n) {
                val rule = ruleColors[runStart]
                var runEnd = runStart + 1
                while (runEnd < n && ruleColors[runEnd] == rule) {
                    runEnd++
                }
                val color = if (rule != null) Color(rule.colorHex) else defaultColor
                val weight = if (rule != null && !darkSurface) FontWeight.SemiBold else FontWeight.Normal
                pushStyle(SpanStyle(color = color, fontWeight = weight))
                append(text.substring(runStart, runEnd))
                pop()
                runStart = runEnd
            }
        }
        synchronized(cacheLock) {
            parsedCache[cacheKey] = built
        }
        return built
    }

    private fun markRange(arr: Array<TajweedRule?>, start: Int, end: Int, rule: TajweedRule) {
        for (idx in start until end) {
            if (arr[idx] == null) {
                arr[idx] = rule
            }
        }
    }
}
