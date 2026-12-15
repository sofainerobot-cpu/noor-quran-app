package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
    @PrimaryKey val cacheKey: String,
    val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val scriptEdition: String,
    val primaryTranslationEdition: String,
    val secondaryTranslationEdition: String,
    val tafsirEdition: String,
    val textArabic: String,
    val primaryTranslation: String,
    val secondaryTranslation: String?,
    val tafsirText: String?,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val ruku: Int,
    val hasSajda: Boolean
)

@Entity(tableName = "downloaded_surahs")
data class DownloadedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val scriptEdition: String,
    val primaryTranslationEdition: String,
    val tafsirEdition: String,
    val ayahCount: Int,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val arabicPreview: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "word_meanings")
data class WordMeaningEntity(
    @PrimaryKey val wordKey: String, // "{surahNumber}:{ayahNumber}:{position}"
    val surahNumber: Int,
    val ayahNumber: Int,
    val position: Int,
    val textArabic: String,
    val translationEn: String,
    val transliteration: String
)

@Entity(tableName = "downloaded_audio")
data class DownloadedAudioEntity(
    @PrimaryKey val audioKey: String, // "{reciterId}:{surahNumber}"
    val reciterId: String,
    val surahNumber: Int,
    val ayahCount: Int,
    val sizeBytes: Long,
    val downloadedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hifz_progress")
data class HifzProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val memorizedAyahs: Int,
    val totalAyahs: Int,
    val lastReviewedAt: Long,
    val nextReviewDueAt: Long,
    val masteryStage: Int
)
