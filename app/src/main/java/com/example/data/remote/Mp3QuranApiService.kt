package com.example.data.remote

import android.content.Context
import com.example.model.ReciterAudioMode
import com.example.model.ReciterEdition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Syncs live reciter directories from mp3quran.net API v3 (Arabic & English names)
 * and api.alquran.cloud audio editions, caching them to app storage for instant offline startup.
 */
object RemoteRecitersSync {

    private const val CACHE_FILE = "reciters_cache_v1.json"
    private const val CACHE_TTL_MS = 7L * 24L * 60L * 60L * 1000L

    private fun buildClient(cacheDir: File): OkHttpClient {
        val cache = Cache(File(cacheDir, "reciters_http_cache"), 8L * 1024L * 1024L)
        return OkHttpClient.Builder()
            .cache(cache)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    fun loadCachedReciters(filesDir: File): List<ReciterEdition> {
        val file = File(filesDir, CACHE_FILE)
        if (!file.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(file.readText())
            parseStoredReciters(arr)
        }.getOrDefault(emptyList())
    }

    suspend fun syncAndSave(filesDir: File, cacheDir: File): List<ReciterEdition> = withContext(Dispatchers.IO) {
        val cacheFile = File(filesDir, CACHE_FILE)
        val cached = loadCachedReciters(filesDir)
        if (cached.isNotEmpty() && cacheFile.exists() && (System.currentTimeMillis() - cacheFile.lastModified() < CACHE_TTL_MS)) {
            return@withContext cached
        }

        val client = buildClient(cacheDir)
        val merged = mutableMapOf<String, ReciterEdition>()

        // 1. Fetch MP3Quran API v3 (Arabic + English)
        runCatching {
            val arJson = fetchString(client, "https://www.mp3quran.net/api/v3/reciters?language=ar")
            val enJson = fetchString(client, "https://www.mp3quran.net/api/v3/reciters?language=eng")
            if (arJson != null) {
                val enById = mutableMapOf<Int, Pair<String, Map<Int, String>>>()
                if (enJson != null) {
                    val enArr = JSONObject(enJson).optJSONArray("reciters")
                    if (enArr != null) {
                        for (i in 0 until enArr.length()) {
                            val r = enArr.optJSONObject(i) ?: continue
                            val id = r.optInt("id", -1)
                            val enName = r.optString("name", "").trim()
                            val moshafMap = mutableMapOf<Int, String>()
                            val mArr = r.optJSONArray("moshaf")
                            if (mArr != null) {
                                for (m in 0 until mArr.length()) {
                                    val mo = mArr.optJSONObject(m) ?: continue
                                    moshafMap[mo.optInt("id", m)] = mo.optString("name", "").trim()
                                }
                            }
                            if (id > 0 && enName.isNotBlank()) {
                                enById[id] = enName to moshafMap
                            }
                        }
                    }
                }

                val arArr = JSONObject(arJson).optJSONArray("reciters")
                if (arArr != null) {
                    for (i in 0 until arArr.length()) {
                        val r = arArr.optJSONObject(i) ?: continue
                        val id = r.optInt("id", -1)
                        val arName = r.optString("name", "").trim()
                        if (id <= 0 || arName.isBlank()) continue
                        val (enName, enMoshafNames) = enById[id] ?: (arName to emptyMap())
                        val moshafArr = r.optJSONArray("moshaf") ?: continue
                        for (m in 0 until moshafArr.length()) {
                            val mo = moshafArr.optJSONObject(m) ?: continue
                            val mId = mo.optInt("id", m)
                            val rawServer = mo.optString("server", "").trim()
                            val surahTotal = mo.optInt("surah_total", 0)
                            if (rawServer.isBlank() || surahTotal < 20) continue
                            val server = normalizeServerUrl(rawServer)
                            val rewayaAr = mo.optString("name", "حفص عن عاصم").substringBefore(" -").trim().ifBlank { "حفص عن عاصم" }
                            val rewayaEn = enMoshafNames[mId]?.substringBefore(" -")?.trim()?.ifBlank { "Hafs 'an Asim" } ?: "Hafs 'an Asim"
                            val surahListStr = mo.optString("surah_list", "")
                            val available = surahListStr.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet().takeIf { it.isNotEmpty() }

                            val recKey = "mp3q.${id}_$mId"
                            val arDisplay = if (moshafArr.length() > 1 && rewayaAr.isNotBlank()) "$arName ($rewayaAr)" else arName
                            val enDisplay = if (moshafArr.length() > 1 && rewayaEn.isNotBlank()) "$enName ($rewayaEn)" else enName
                            merged[recKey] = ReciterEdition(
                                identifier = recKey,
                                everyAyahFolder = "Alafasy_128kbps",
                                nameEn = enDisplay,
                                nameAr = arDisplay,
                                style = "Full Surah",
                                kbps = 128,
                                audioMode = ReciterAudioMode.FULL_SURAH,
                                mp3QuranServer = server,
                                rewayaAr = rewayaAr,
                                rewayaEn = rewayaEn,
                                availableSurahs = available
                            )
                        }
                    }
                }
            }
        }

        // 2. Fetch AlQuran Cloud Audio Editions (reliable CDN ayah-by-ayah & full-surah)
        runCatching {
            val cdnJson = fetchString(client, "https://api.alquran.cloud/v1/edition/format/audio")
            if (cdnJson != null) {
                val arr = JSONObject(cdnJson).optJSONArray("data")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val ed = arr.optJSONObject(i) ?: continue
                        val id = ed.optString("identifier", "").trim()
                        val lang = ed.optString("language", "").trim()
                        val name = ed.optString("name", "").trim()
                        val engName = ed.optString("englishName", "").trim()
                        if (id.isBlank() || lang != "ar") continue
                        if (!merged.containsKey(id)) {
                            merged[id] = ReciterEdition(
                                identifier = id,
                                everyAyahFolder = "Alafasy_128kbps",
                                nameEn = engName.ifBlank { name },
                                nameAr = name.ifBlank { engName },
                                style = "CDN",
                                kbps = 128,
                                audioMode = ReciterAudioMode.AYAH_BY_AYAH,
                                cdnEditionId = id,
                                cdnBitrate = 128
                            )
                        }
                    }
                }
            }
        }

        val list = merged.values.toList()
        if (list.isNotEmpty()) {
            runCatching {
                cacheFile.writeText(serializeReciters(list).toString())
            }
            list
        } else {
            cached
        }
    }

    private fun fetchString(client: OkHttpClient, url: String): String? {
        val req = Request.Builder().url(url).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            return resp.body?.string()
        }
    }

    private fun normalizeServerUrl(raw: String): String {
        val https = raw.trim().replace("http://", "https://")
        return if (https.endsWith("/")) https else "$https/"
    }

    private fun serializeReciters(list: List<ReciterEdition>): JSONArray {
        val arr = JSONArray()
        for (r in list) {
            val o = JSONObject()
            o.put("id", r.identifier)
            o.put("ea", r.everyAyahFolder)
            o.put("en", r.nameEn)
            o.put("ar", r.nameAr)
            o.put("st", r.style)
            o.put("kb", r.kbps)
            o.put("mode", r.audioMode.name)
            r.mp3QuranServer?.let { o.put("srv", it) }
            r.cdnEditionId?.let { o.put("cdn", it) }
            o.put("cbr", r.cdnBitrate)
            o.put("rar", r.rewayaAr)
            o.put("ren", r.rewayaEn)
            r.availableSurahs?.let { o.put("av", it.joinToString(",")) }
            arr.put(o)
        }
        return arr
    }

    private fun parseStoredReciters(arr: JSONArray): List<ReciterEdition> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id")
            if (id.isBlank()) continue
            val avStr = o.optString("av", "")
            val av = if (avStr.isNotBlank()) avStr.split(",").mapNotNull { it.toIntOrNull() }.toSet() else null
            add(
                ReciterEdition(
                    identifier = id,
                    everyAyahFolder = o.optString("ea", "Alafasy_128kbps"),
                    nameEn = o.optString("en", id),
                    nameAr = o.optString("ar", id),
                    style = o.optString("st", "Full Surah"),
                    kbps = o.optInt("kb", 128),
                    audioMode = runCatching { ReciterAudioMode.valueOf(o.optString("mode")) }
                        .getOrDefault(ReciterAudioMode.FULL_SURAH),
                    mp3QuranServer = o.optString("srv", "").takeIf { it.isNotBlank() },
                    cdnEditionId = o.optString("cdn", "").takeIf { it.isNotBlank() },
                    cdnBitrate = o.optInt("cbr", 128),
                    rewayaAr = o.optString("rar", "حفص عن عاصم"),
                    rewayaEn = o.optString("ren", "Hafs 'an Asim"),
                    availableSurahs = av
                )
            )
        }
    }
}
