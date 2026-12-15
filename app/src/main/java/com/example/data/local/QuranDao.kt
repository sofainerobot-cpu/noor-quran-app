package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    @Query(
        """
        SELECT * FROM cached_ayahs 
        WHERE surahNumber = :surahNumber 
          AND scriptEdition = :scriptEdition 
          AND primaryTranslationEdition = :primaryTranslation 
          AND secondaryTranslationEdition = :secondaryTranslation 
          AND tafsirEdition = :tafsirEdition 
        ORDER BY numberInSurah ASC
        """
    )
    suspend fun getCachedSurahAyahs(
        surahNumber: Int,
        scriptEdition: String,
        primaryTranslation: String,
        secondaryTranslation: String,
        tafsirEdition: String
    ): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAnyCachedSurahAyahs(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query(
        """
        SELECT * FROM cached_ayahs 
        WHERE textArabic LIKE '%' || :query || '%' 
           OR primaryTranslation LIKE '%' || :query || '%' 
        ORDER BY surahNumber ASC, numberInSurah ASC 
        LIMIT 40
        """
    )
    suspend fun searchCachedAyahs(query: String): List<CachedAyahEntity>

    @Query("SELECT * FROM downloaded_surahs ORDER BY surahNumber ASC")
    fun observeDownloadedSurahs(): Flow<List<DownloadedSurahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markSurahDownloaded(entity: DownloadedSurahEntity)

    @Query("DELETE FROM downloaded_surahs WHERE surahNumber = :surahNumber")
    suspend fun removeDownloadedSurah(surahNumber: Int)

    @Query("DELETE FROM cached_ayahs WHERE surahNumber = :surahNumber")
    suspend fun deleteCachedSurah(surahNumber: Int)

    @Query("DELETE FROM cached_ayahs")
    suspend fun clearAllCachedAyahs()

    @Query("DELETE FROM downloaded_surahs")
    suspend fun clearAllDownloadedMarkers()

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getBookmark(surahNumber: Int, ayahNumber: Int): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    // Word-by-word meanings
    @Query("SELECT * FROM word_meanings WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC, position ASC")
    suspend fun getWordsForSurah(surahNumber: Int): List<WordMeaningEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordMeaningEntity>)

    // Offline audio downloads
    @Query("SELECT * FROM downloaded_audio ORDER BY downloadedAt DESC")
    fun observeDownloadedAudio(): Flow<List<DownloadedAudioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedAudio(entity: DownloadedAudioEntity)

    @Query("DELETE FROM downloaded_audio WHERE audioKey = :audioKey")
    suspend fun deleteDownloadedAudio(audioKey: String)

    // Hifz memorization progress
    @Query("SELECT * FROM hifz_progress ORDER BY nextReviewDueAt ASC")
    fun observeHifzProgress(): Flow<List<HifzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHifzProgress(entity: HifzProgressEntity)

    @Query("DELETE FROM hifz_progress WHERE surahNumber = :surahNumber")
    suspend fun deleteHifzProgress(surahNumber: Int)
}
