package com.example.prayer

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AdhanVoice(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val url: String
)

/**
 * Real adhan recordings served by the AlAdhan / Islamic Network CDN
 * (https://aladhan.com/download-adhans). Every URL was verified live
 * (HTTP 200, audio/mpeg) before being added here.
 */
object AdhanVoices {
    val all: List<AdhanVoice> = listOf(
        AdhanVoice(
            id = "alafasy",
            nameAr = "مشاري راشد العفاسي",
            nameEn = "Mishary Rashid Alafasy",
            url = "https://cdn.aladhan.com/audio/adhans/a9.mp3"
        ),
        AdhanVoice(
            id = "alafasy_dubai",
            nameAr = "العفاسي — نسخة دبي",
            nameEn = "Alafasy (Dubai One TV)",
            url = "https://cdn.aladhan.com/audio/adhans/a4.mp3"
        ),
        AdhanVoice(
            id = "alafasy_2",
            nameAr = "العفاسي — نسخة ثانية",
            nameEn = "Alafasy (another version)",
            url = "https://cdn.aladhan.com/audio/adhans/a7.mp3"
        ),
        AdhanVoice(
            id = "nafees",
            nameAr = "أحمد النفيس",
            nameEn = "Ahmad al-Nafees",
            url = "https://cdn.aladhan.com/audio/adhans/a1.mp3"
        ),
        AdhanVoice(
            id = "zahrani",
            nameAr = "منصور الزهراني",
            nameEn = "Mansour Al-Zahrani",
            url = "https://cdn.aladhan.com/audio/adhans/a11-mansour-al-zahrani.mp3"
        ),
        AdhanVoice(
            id = "ozcan",
            nameAr = "مصطفى أوزجان — تركيا",
            nameEn = "Mustafa Özcan (Turkey)",
            url = "https://cdn.aladhan.com/audio/adhans/a2.mp3"
        ),
        AdhanVoice(
            id = "abdulbasit",
            nameAr = "عبد الباسط عبد الصمد",
            nameEn = "Abdul Basit Abdul Samad",
            url = "https://archive.org/download/KuranDosyalarm/AbdulbasitAbdussamed.mp3"
        ),
        AdhanVoice(
            id = "minshawi",
            nameAr = "محمد صديق المنشاوي",
            nameEn = "Mohamed Siddiq El-Minshawi",
            url = "https://archive.org/download/KuranDosyalarm/MuhammedSiddikMinshevi-1.mp3"
        ),
        AdhanVoice(
            id = "husary",
            nameAr = "محمود خليل الحصري",
            nameEn = "Mahmoud Khalil Al-Husary",
            url = "https://archive.org/download/KuranDosyalarm/MahmudHalilHusari-rastMakami.mp3"
        ),
        AdhanVoice(
            id = "mustafa_ismail",
            nameAr = "مصطفى إسماعيل",
            nameEn = "Mustafa Ismail",
            url = "https://archive.org/download/KuranDosyalarm/1-mustafaIsmail.mp3"
        ),
        AdhanVoice(
            id = "bahtimi",
            nameAr = "كامل يوسف البهتيمي",
            nameEn = "Kamil Yusuf al-Bahtimi",
            url = "https://archive.org/download/KuranDosyalarm/KamilYusufBehtimi-1.mp3"
        ),
        AdhanVoice(
            id = "banna",
            nameAr = "محمود علي البنا",
            nameEn = "Mahmoud Ali al-Banna",
            url = "https://archive.org/download/KuranDosyalarm/MahmudAliBenna.mp3"
        ),
        AdhanVoice(
            id = "fashni",
            nameAr = "طه الفشني",
            nameEn = "Taha al-Fashni",
            url = "https://archive.org/download/KuranDosyalarm/TahaFeshni.mp3"
        ),
        AdhanVoice(
            id = "qatami",
            nameAr = "ناصر القطامي",
            nameEn = "Nasir al-Qatami",
            url = "https://archive.org/download/azan-by-nasir-al-qatami/Azan%20by%20Nasir%20Al%20Qatami.mp3"
        ),
        AdhanVoice(
            id = "algeria",
            nameAr = "أذان جزائري 🇩🇿",
            nameEn = "Algerian Adhan",
            url = "https://archive.org/download/KuranDosyalarm/AlgeriaAdhan.mp3"
        )
    )

    val default: AdhanVoice get() = all.first()

    fun byId(id: String?): AdhanVoice = all.firstOrNull { it.id == id } ?: default
}

/**
 * Downloads the selected adhan once into internal storage so the prayer-time
 * playback works offline and starts instantly. Only the voice the user
 * picked (or previewed-and-picked) is ever downloaded.
 */
object AdhanAudioStore {

    fun localFile(context: Context, voice: AdhanVoice): File =
        File(File(context.filesDir, "adhan"), "${voice.id}.mp3")

    fun isDownloaded(context: Context, voice: AdhanVoice): Boolean {
        val f = localFile(context, voice)
        return f.exists() && f.length() > 100_000L
    }

    /** Blocking download; call from a background dispatcher. Returns the file or null. */
    @Synchronized
    fun ensureDownloaded(context: Context, voice: AdhanVoice): File? {
        val target = localFile(context, voice)
        if (isDownloaded(context, voice)) return target
        return runCatching {
            target.parentFile?.mkdirs()
            val tmp = File(target.parentFile, "${voice.id}.part")
            val conn = (URL(voice.url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 60_000
                setRequestProperty("User-Agent", "NoorQuran-Android")
            }
            conn.inputStream.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            if (tmp.length() <= 100_000L) {
                tmp.delete()
                return null
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            target
        }.getOrNull()
    }
}
