package com.example.data.repository

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.local.QuranDao
import com.example.data.local.UserSettings
import com.example.data.local.WordMeaningEntity
import com.example.data.remote.QuranApiService
import com.example.data.remote.QuranComApiService
import com.example.data.remote.RemoteRecitersSync
import com.example.data.remote.SurahEditionDto
import com.example.model.AyahItem
import com.example.model.BookmarkItem
import com.example.model.DownloadedAudioInfo
import com.example.model.HifzSurahProgress
import com.example.model.QuranCatalog
import com.example.model.ReciterAudioMode
import com.example.model.SearchHit
import com.example.model.TajweedParser
import com.example.model.WordMeaningItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.HttpException
import java.io.File
import java.util.concurrent.TimeUnit

class QuranRepository(
    private val context: Context,
    private val api: QuranApiService,
    private val wordApi: QuranComApiService,
    private val dao: QuranDao
) {
    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    // Instant in-memory cache keyed by "$surahNumber:$script:$primary:$secondary:$tafsir".
    // Bounded LRU: full surahs with translations/tafsir are large, and an
    // unbounded cache is an OOM risk on low-end phones.
    private val memorySurahCache = object : LinkedHashMap<String, List<AyahItem>>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<AyahItem>>?): Boolean =
            size > MAX_MEMORY_SURAHS
    }

    private fun memoryGet(key: String): List<AyahItem>? =
        synchronized(memorySurahCache) { memorySurahCache[key] }

    private fun memoryPut(key: String, value: List<AyahItem>) {
        synchronized(memorySurahCache) { memorySurahCache[key] = value }
    }

    private fun memoryEvictSurah(surahNumber: Int) {
        synchronized(memorySurahCache) {
            memorySurahCache.keys.removeAll { it.startsWith("$surahNumber:") }
        }
    }

    suspend fun syncAndLoadCachedReciters() = withContext(Dispatchers.IO) {
        val localCached = RemoteRecitersSync.loadCachedReciters(context.filesDir)
        if (localCached.isNotEmpty()) {
            QuranCatalog.mergeDynamicReciters(localCached)
        }
        val refreshed = RemoteRecitersSync.syncAndSave(context.filesDir, context.cacheDir)
        if (refreshed.isNotEmpty()) {
            QuranCatalog.mergeDynamicReciters(refreshed)
        }
    }

    val downloadedSurahsFlow: Flow<Set<Int>> = dao.observeDownloadedSurahs().map { list ->
        list.map { it.surahNumber }.toSet()
    }

    val downloadedAudioFlow: Flow<List<DownloadedAudioInfo>> = dao.observeDownloadedAudio().map { list ->
        list.map {
            DownloadedAudioInfo(
                reciterId = it.reciterId,
                surahNumber = it.surahNumber,
                ayahCount = it.ayahCount,
                sizeBytes = it.sizeBytes,
                downloadedAt = it.downloadedAt
            )
        }
    }

    val hifzProgressFlow: Flow<List<HifzSurahProgress>> = dao.observeHifzProgress().map { list ->
        list.map {
            HifzSurahProgress(
                surahNumber = it.surahNumber,
                memorizedAyahs = it.memorizedAyahs,
                totalAyahs = it.totalAyahs,
                lastReviewedAt = it.lastReviewedAt,
                nextReviewDueAt = it.nextReviewDueAt,
                masteryStage = it.masteryStage
            )
        }
    }

    val bookmarksFlow: Flow<List<BookmarkItem>> = dao.observeBookmarks().map { list ->
        list.map { entity ->
            BookmarkItem(
                id = entity.id,
                surahNumber = entity.surahNumber,
                ayahNumber = entity.ayahNumber,
                surahNameArabic = entity.surahNameArabic,
                surahNameEnglish = entity.surahNameEnglish,
                arabicPreview = entity.arabicPreview,
                note = entity.note,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun loadSurahAyahs(
        surahNumber: Int,
        settings: UserSettings,
        forceRefresh: Boolean = false
    ): Result<List<AyahItem>> {
        val script = settings.scriptStyle.editionId
        val primary = settings.primaryTranslation
        val secondary = if (settings.showSecondaryTranslation) settings.secondaryTranslation else ""
        val tafsir = settings.tafsirEdition

        val cacheKey = "$surahNumber:$script:$primary:$secondary:$tafsir"

        if (!forceRefresh) {
            memoryGet(cacheKey)?.let { inMem ->
                return Result.success(inMem)
            }
            val cached = dao.getCachedSurahAyahs(surahNumber, script, primary, secondary, tafsir)
            // Only a complete surah counts as cached; a partial set (e.g. an
            // interrupted earlier write) must be re-fetched, not served forever.
            if (cached.size == QuranCatalog.getSurah(surahNumber).ayahCount) {
                val cachedWords = dao.getWordsForSurah(surahNumber).groupBy { it.ayahNumber }
                val mapped = cached.map { entity ->
                    entity.toDomain(
                        cachedWords[entity.numberInSurah]?.map {
                            WordMeaningItem(it.position, it.textArabic, it.translationEn, it.transliteration)
                        } ?: emptyList()
                    )
                }
                memoryPut(cacheKey, mapped)
                withContext(Dispatchers.Default) {
                    TajweedParser.prewarm(mapped.take(30).map { it.textArabic }, Color(0xFFE7F2EC), darkSurface = true)
                }
                return Result.success(mapped)
            }
        }

        val editionsList = buildList {
            add(script)
            add(primary)
            if (secondary.isNotBlank() && secondary != primary) add(secondary)
            if (tafsir.isNotBlank()) add(tafsir)
        }.distinct()

        return try {
            val response = api.getSurahEditions(surahNumber, editionsList.joinToString(","))
            val items = mapEditionsToAyahItems(
                surahNumber = surahNumber,
                editions = response.data,
                script = script,
                primary = primary,
                secondary = secondary,
                tafsir = tafsir
            )
            if (items.isNotEmpty()) {
                dao.insertAyahs(items.map { it.toEntity(script, primary, secondary, tafsir) })
                val wordsByAyah = fetchAndCacheWords(surahNumber)
                val hydrated = items.map { it.copy(words = wordsByAyah[it.numberInSurah] ?: emptyList()) }
                memoryPut(cacheKey, hydrated)
                Result.success(hydrated)
            } else {
                fallbackOrFailure(surahNumber, Exception("Empty Surah response"))
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                val minimalResponse = api.getSurahEditions(surahNumber, "$script,$primary")
                val items = mapEditionsToAyahItems(
                    surahNumber = surahNumber,
                    editions = minimalResponse.data,
                    script = script,
                    primary = primary,
                    secondary = "",
                    tafsir = ""
                )
                if (items.isNotEmpty()) {
                    // Store under the minimal key only: caching this under the
                    // full secondary/tafsir key would poison the cache and the
                    // missing editions would never be fetched again.
                    dao.insertAyahs(items.map { it.toEntity(script, primary, "", "") })
                    return Result.success(items)
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (_: Exception) {
            }
            fallbackOrFailure(surahNumber, e)
        }
    }

    suspend fun prefetchSurah(surahNumber: Int, settings: UserSettings) = withContext(Dispatchers.IO) {
        if (surahNumber !in 1..114) return@withContext
        runCatching {
            loadSurahAyahs(surahNumber, settings, forceRefresh = false)
        }
    }

    suspend fun fetchAndCacheWords(surahNumber: Int): Map<Int, List<WordMeaningItem>> {
        val existing = dao.getWordsForSurah(surahNumber)
        if (existing.isNotEmpty()) {
            return existing.groupBy { it.ayahNumber }.mapValues { entry ->
                entry.value.map { WordMeaningItem(it.position, it.textArabic, it.translationEn, it.transliteration) }
            }
        }

        return try {
            val allEntities = mutableListOf<WordMeaningEntity>()
            var page = 1
            var totalPages = 1
            while (page <= totalPages && page <= 6) {
                val resp = wordApi.getChapterWords(chapter = surahNumber, page = page, perPage = 50)
                totalPages = resp.pagination?.total_pages ?: 1
                for (verse in resp.verses) {
                    for (w in verse.words) {
                        if (w.char_type_name != "end") {
                            val arabic = w.text_uthmani ?: w.text ?: ""
                            if (arabic.isNotBlank()) {
                                allEntities.add(
                                    WordMeaningEntity(
                                        wordKey = "$surahNumber:${verse.verse_number}:${w.position}",
                                        surahNumber = surahNumber,
                                        ayahNumber = verse.verse_number,
                                        position = w.position,
                                        textArabic = arabic,
                                        translationEn = w.translation?.text ?: "",
                                        transliteration = w.transliteration?.text ?: ""
                                    )
                                )
                            }
                        }
                    }
                }
                page++
            }
            if (allEntities.isNotEmpty()) {
                dao.insertWords(allEntities)
            }
            allEntities.groupBy { it.ayahNumber }.mapValues { entry ->
                entry.value.map { WordMeaningItem(it.position, it.textArabic, it.translationEn, it.transliteration) }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun downloadSurahOffline(surahNumber: Int, settings: UserSettings): Result<Unit> {
        val result = loadSurahAyahs(surahNumber, settings, forceRefresh = true)
        return result.map { ayahs ->
            dao.markSurahDownloaded(
                DownloadedSurahEntity(
                    surahNumber = surahNumber,
                    scriptEdition = settings.scriptStyle.editionId,
                    primaryTranslationEdition = settings.primaryTranslation,
                    tafsirEdition = settings.tafsirEdition,
                    ayahCount = ayahs.size
                )
            )
        }
    }

    suspend fun removeOfflineSurah(surahNumber: Int) {
        memoryEvictSurah(surahNumber)
        dao.removeDownloadedSurah(surahNumber)
        dao.deleteCachedSurah(surahNumber)
    }

    suspend fun clearAllDownloads() {
        synchronized(memorySurahCache) { memorySurahCache.clear() }
        dao.clearAllDownloadedMarkers()
        dao.clearAllCachedAyahs()
    }

    // --- Offline Audio Downloading & Stream Caching ---
    private fun sanitizeFolderKey(reciterId: String): String =
        reciterId.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun getLocalAyahAudioFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val folder = sanitizeFolderKey(reciterId)
        val dir = File(context.filesDir, "audio/$folder/$surahNumber")
        return File(dir, "${ayahNumber.toString().padStart(3, '0')}.mp3")
    }

    fun getLocalFullSurahAudioFile(reciterId: String, surahNumber: Int): File {
        val folder = sanitizeFolderKey(reciterId)
        val dir = File(context.filesDir, "audio/$folder")
        return File(dir, "${surahNumber.toString().padStart(3, '0')}_full.mp3")
    }

    fun getCachedStreamAyahFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val folder = sanitizeFolderKey(reciterId)
        val dir = File(context.cacheDir, "audio_stream/$folder/$surahNumber")
        return File(dir, "${ayahNumber.toString().padStart(3, '0')}.mp3")
    }

    suspend fun prefetchAyahAudio(reciterId: String, surahNumber: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        val reciter = QuranCatalog.getReciter(reciterId)
        if (reciter.audioMode == ReciterAudioMode.FULL_SURAH) return@withContext
        val permanent = getLocalAyahAudioFile(reciterId, surahNumber, ayahNumber)
        if (permanent.exists() && permanent.length() > 0L) return@withContext

        val cacheFile = getCachedStreamAyahFile(reciterId, surahNumber, ayahNumber)
        if (cacheFile.exists() && cacheFile.length() > 0L) return@withContext

        cacheFile.parentFile?.mkdirs()
        for (url in QuranCatalog.candidateAudioUrlsForAyah(reciterId, surahNumber, ayahNumber)) {
            val ok = downloadUrlToFile(url, cacheFile)
            if (ok) {
                trimStreamCacheIfNeeded(File(context.cacheDir, "audio_stream"))
                return@withContext
            }
        }
    }

    private fun trimStreamCacheIfNeeded(root: File, maxBytes: Long = 45L * 1024L * 1024L) {
        if (!root.exists()) return
        val files = root.walkTopDown().filter { it.isFile }.toList()
        var total = files.sumOf { it.length() }
        if (total <= maxBytes) return
        for (f in files.sortedBy { it.lastModified() }) {
            val len = f.length()
            if (f.delete()) {
                total -= len
                if (total <= maxBytes * 0.75) break
            }
        }
    }

    private fun downloadUrlToFile(url: String, target: File): Boolean = runCatching {
        val request = Request.Builder().url(url).build()
        downloadClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return@runCatching false
            val body = resp.body ?: return@runCatching false
            val tmp = File(target.parentFile, "${target.name}.tmp")
            tmp.outputStream().use { out ->
                body.byteStream().copyTo(out)
            }
            if (tmp.length() > 0L) {
                if (target.exists()) target.delete()
                tmp.renameTo(target)
                true
            } else {
                tmp.delete()
                false
            }
        }
    }.getOrDefault(false)

    suspend fun downloadSurahAudio(
        reciterId: String,
        surahNumber: Int,
        onProgress: (completedAyahs: Int, totalAyahs: Int) -> Unit
    ): Result<DownloadedAudioInfo> = withContext(Dispatchers.IO) {
        val surah = QuranCatalog.getSurah(surahNumber)
        val reciter = QuranCatalog.getReciter(reciterId)

        try {
            var totalBytes = 0L
            if (reciter.audioMode == ReciterAudioMode.FULL_SURAH) {
                val targetFile = getLocalFullSurahAudioFile(reciterId, surahNumber)
                targetFile.parentFile?.mkdirs()
                var ok = targetFile.exists() && targetFile.length() > 0L
                if (!ok) {
                    val urls = QuranCatalog.fullSurahUrls(reciterId, surahNumber)
                    for (url in urls) {
                        if (downloadUrlToFile(url, targetFile)) {
                            ok = true
                            break
                        }
                    }
                }
                if (ok) {
                    totalBytes = targetFile.length()
                    onProgress(surah.ayahCount, surah.ayahCount)
                } else {
                    // Fallback: download ayah-by-ayah if full surah host unavailable
                    val folder = sanitizeFolderKey(reciterId)
                    val dir = File(context.filesDir, "audio/$folder/$surahNumber")
                    if (!dir.exists()) dir.mkdirs()
                    for (ayah in 1..surah.ayahCount) {
                        val ayahFile = File(dir, "${ayah.toString().padStart(3, '0')}.mp3")
                        if (!ayahFile.exists() || ayahFile.length() == 0L) {
                            val downloaded = QuranCatalog.candidateAudioUrlsForAyah(reciterId, surahNumber, ayah)
                                .any { downloadUrlToFile(it, ayahFile) }
                            if (!downloaded) throw Exception("Failed downloading Ayah $ayah")
                        }
                        totalBytes += ayahFile.length()
                        onProgress(ayah, surah.ayahCount)
                    }
                }
            } else {
                val folder = sanitizeFolderKey(reciterId)
                val dir = File(context.filesDir, "audio/$folder/$surahNumber")
                if (!dir.exists()) dir.mkdirs()

                for (ayah in 1..surah.ayahCount) {
                    val targetFile = File(dir, "${ayah.toString().padStart(3, '0')}.mp3")
                    if (!targetFile.exists() || targetFile.length() == 0L) {
                        val downloaded = QuranCatalog.candidateAudioUrlsForAyah(reciterId, surahNumber, ayah)
                            .any { downloadUrlToFile(it, targetFile) }
                        if (!downloaded) throw Exception("Failed downloading Ayah $ayah")
                    }
                    totalBytes += targetFile.length()
                    onProgress(ayah, surah.ayahCount)
                }
            }

            val entity = DownloadedAudioEntity(
                audioKey = "$reciterId:$surahNumber",
                reciterId = reciterId,
                surahNumber = surahNumber,
                ayahCount = surah.ayahCount,
                sizeBytes = totalBytes
            )
            dao.insertDownloadedAudio(entity)
            Result.success(
                DownloadedAudioInfo(
                    reciterId = reciterId,
                    surahNumber = surahNumber,
                    ayahCount = surah.ayahCount,
                    sizeBytes = totalBytes,
                    downloadedAt = entity.downloadedAt
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSurahAudio(reciterId: String, surahNumber: Int) = withContext(Dispatchers.IO) {
        val folder = sanitizeFolderKey(reciterId)
        val dir = File(context.filesDir, "audio/$folder/$surahNumber")
        if (dir.exists()) dir.deleteRecursively()
        val fullFile = getLocalFullSurahAudioFile(reciterId, surahNumber)
        if (fullFile.exists()) fullFile.delete()
        // Also clean legacy folder path if any existed
        val legacyDir = File(context.filesDir, "audio/${QuranCatalog.getReciter(reciterId).everyAyahFolder}/$surahNumber")
        if (legacyDir.exists()) legacyDir.deleteRecursively()
        dao.deleteDownloadedAudio("$reciterId:$surahNumber")
    }

    // --- Hifz Progress ---
    suspend fun markSurahHifzProgress(
        surahNumber: Int,
        memorizedAyahs: Int,
        masteryStage: Int
    ) {
        val surah = QuranCatalog.getSurah(surahNumber)
        val now = System.currentTimeMillis()
        val reviewIntervalDays = when (masteryStage) {
            1 -> 1L
            2 -> 3L
            else -> 7L
        }
        dao.upsertHifzProgress(
            HifzProgressEntity(
                surahNumber = surahNumber,
                memorizedAyahs = memorizedAyahs.coerceIn(1, surah.ayahCount),
                totalAyahs = surah.ayahCount,
                lastReviewedAt = now,
                nextReviewDueAt = now + reviewIntervalDays * 86_400_000L,
                masteryStage = masteryStage.coerceIn(1, 3)
            )
        )
    }

    suspend fun markSurahReviewed(surahNumber: Int, current: HifzSurahProgress) {
        val nextStage = (current.masteryStage + 1).coerceAtMost(3)
        markSurahHifzProgress(surahNumber, current.memorizedAyahs, nextStage)
    }

    suspend fun deleteHifzProgress(surahNumber: Int) {
        dao.deleteHifzProgress(surahNumber)
    }

    // --- Bookmarks ---
    suspend fun toggleBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        arabicPreview: String,
        note: String = ""
    ): Boolean {
        val existing = dao.getBookmark(surahNumber, ayahNumber)
        return if (existing != null) {
            dao.deleteBookmark(surahNumber, ayahNumber)
            false
        } else {
            val surah = QuranCatalog.getSurah(surahNumber)
            dao.insertBookmark(
                BookmarkEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahNameArabic = surah.nameArabic,
                    surahNameEnglish = surah.nameEnglish,
                    arabicPreview = arabicPreview,
                    note = note
                )
            )
            true
        }
    }

    suspend fun updateBookmarkNote(
        surahNumber: Int,
        ayahNumber: Int,
        arabicPreview: String,
        note: String
    ) {
        val existing = dao.getBookmark(surahNumber, ayahNumber)
        val surah = QuranCatalog.getSurah(surahNumber)
        dao.insertBookmark(
            BookmarkEntity(
                id = existing?.id ?: 0,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahNameArabic = surah.nameArabic,
                surahNameEnglish = surah.nameEnglish,
                arabicPreview = arabicPreview,
                note = note,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBookmarkById(id: Long) {
        dao.deleteBookmarkById(id)
    }

    // --- Search ---
    suspend fun searchQuran(query: String, translationEdition: String): Result<List<SearchHit>> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return Result.success(emptyList())

        val containsArabic = trimmed.any { it in '\u0600'..'\u06FF' }
        val editionToSearch = if (containsArabic) "quran-simple-clean" else translationEdition

        return try {
            val remoteHits = try {
                val response = api.searchQuran(trimmed, editionToSearch)
                response.data.matches.take(40).map { match ->
                    SearchHit(
                        surahNumber = match.surah.number,
                        ayahNumber = match.numberInSurah,
                        surahNameArabic = match.surah.name,
                        surahNameEnglish = match.surah.englishName,
                        matchedText = match.text,
                        isArabicMatch = containsArabic
                    )
                }
            } catch (http: HttpException) {
                if (http.code() == 404) emptyList() else throw http
            }
            if (remoteHits.isNotEmpty()) {
                Result.success(remoteHits)
            } else {
                val localMatches = dao.searchCachedAyahs(trimmed).map { cached ->
                    val meta = QuranCatalog.getSurah(cached.surahNumber)
                    SearchHit(
                        surahNumber = cached.surahNumber,
                        ayahNumber = cached.numberInSurah,
                        surahNameArabic = meta.nameArabic,
                        surahNameEnglish = meta.nameEnglish,
                        matchedText = if (containsArabic) cached.textArabic else cached.primaryTranslation,
                        isArabicMatch = containsArabic
                    )
                }
                Result.success(localMatches)
            }
        } catch (e: Exception) {
            val localMatches = dao.searchCachedAyahs(trimmed).map { cached ->
                val meta = QuranCatalog.getSurah(cached.surahNumber)
                SearchHit(
                    surahNumber = cached.surahNumber,
                    ayahNumber = cached.numberInSurah,
                    surahNameArabic = meta.nameArabic,
                    surahNameEnglish = meta.nameEnglish,
                    matchedText = if (containsArabic) cached.textArabic else cached.primaryTranslation,
                    isArabicMatch = containsArabic
                )
            }
            if (localMatches.isNotEmpty()) Result.success(localMatches) else Result.failure(e)
        }
    }

    private suspend fun fallbackOrFailure(surahNumber: Int, error: Exception): Result<List<AyahItem>> {
        val anyCached = dao.getAnyCachedSurahAyahs(surahNumber)
        if (anyCached.isNotEmpty()) {
            val wordsByAyah = dao.getWordsForSurah(surahNumber).groupBy { it.ayahNumber }
            return Result.success(
                anyCached.map { entity ->
                    entity.toDomain(
                        wordsByAyah[entity.numberInSurah]?.map {
                            WordMeaningItem(it.position, it.textArabic, it.translationEn, it.transliteration)
                        } ?: emptyList()
                    )
                }
            )
        }
        val bundled = QuranCatalog.getBundledSurahFallback(surahNumber)
        if (bundled.isNotEmpty()) {
            return Result.success(bundled)
        }
        return Result.failure(error)
    }

    private fun mapEditionsToAyahItems(
        surahNumber: Int,
        editions: List<SurahEditionDto>,
        script: String,
        primary: String,
        secondary: String,
        tafsir: String
    ): List<AyahItem> {
        val arabicEdition = editions.firstOrNull { it.edition.identifier == script }
            ?: editions.firstOrNull { it.edition.language == "ar" && it.edition.type == "quran" }
            ?: return emptyList()

        val primaryEdition = editions.firstOrNull { it.edition.identifier == primary }
        val secondaryEdition = if (secondary.isNotBlank()) {
            editions.firstOrNull { it.edition.identifier == secondary }
        } else null
        val tafsirDto = if (tafsir.isNotBlank()) {
            editions.firstOrNull { it.edition.identifier == tafsir }
        } else null

        return arabicEdition.ayahs.mapIndexed { index, ayah ->
            val cleanArabic = if (surahNumber != 1 && surahNumber != 9 && ayah.numberInSurah == 1) {
                stripBismillahPrefix(ayah.text)
            } else {
                ayah.text
            }
            AyahItem(
                globalNumber = ayah.number,
                surahNumber = surahNumber,
                numberInSurah = ayah.numberInSurah,
                textArabic = cleanArabic,
                primaryTranslation = primaryEdition?.ayahs?.getOrNull(index)?.text ?: "",
                secondaryTranslation = secondaryEdition?.ayahs?.getOrNull(index)?.text,
                tafsirText = tafsirDto?.ayahs?.getOrNull(index)?.text,
                juz = ayah.juz,
                page = ayah.page,
                hizbQuarter = ayah.hizbQuarter,
                ruku = ayah.ruku,
                hasSajda = ayah.sajda.isSajda
            )
        }
    }

    private fun stripBismillahPrefix(text: String): String {
        val prefixes = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ",
            "بِسْمِ اللهِ الرَّحْمنِ الرَّحِيمِ ",
            "بسم الله الرحمن الرحيم "
        )
        for (prefix in prefixes) {
            if (text.startsWith(prefix)) {
                return text.removePrefix(prefix).trim()
            }
        }
        return text
    }

    private fun CachedAyahEntity.toDomain(words: List<WordMeaningItem> = emptyList()) = AyahItem(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        numberInSurah = numberInSurah,
        textArabic = textArabic,
        primaryTranslation = primaryTranslation,
        secondaryTranslation = secondaryTranslation,
        tafsirText = tafsirText,
        juz = juz,
        page = page,
        hizbQuarter = hizbQuarter,
        ruku = ruku,
        hasSajda = hasSajda,
        words = words
    )

    private fun AyahItem.toEntity(
        script: String,
        primary: String,
        secondary: String,
        tafsir: String
    ) = CachedAyahEntity(
        cacheKey = "$surahNumber:$numberInSurah:$script:$primary:$secondary:$tafsir",
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        numberInSurah = numberInSurah,
        scriptEdition = script,
        primaryTranslationEdition = primary,
        secondaryTranslationEdition = secondary,
        tafsirEdition = tafsir,
        textArabic = textArabic,
        primaryTranslation = primaryTranslation,
        secondaryTranslation = secondaryTranslation,
        tafsirText = tafsirText,
        juz = juz,
        page = page,
        hizbQuarter = hizbQuarter,
        ruku = ruku,
        hasSajda = hasSajda
    )

    private companion object {
        const val MAX_MEMORY_SURAHS = 4
    }
}
