package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class SajdaValue(val isSajda: Boolean)

class SajdaValueAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): SajdaValue {
        val flag = when (reader.peek()) {
            JsonReader.Token.BOOLEAN -> reader.nextBoolean()
            JsonReader.Token.BEGIN_OBJECT -> {
                reader.skipValue()
                true
            }
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                false
            }
            else -> {
                reader.skipValue()
                false
            }
        }
        return SajdaValue(flag)
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: SajdaValue?) {
        writer.value(value?.isSajda ?: false)
    }
}

data class SurahEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>
)

data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>,
    val edition: EditionDto
)

data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val manzil: Int = 1,
    val page: Int = 1,
    val ruku: Int = 1,
    val hizbQuarter: Int = 1,
    val sajda: SajdaValue = SajdaValue(false)
)

data class EditionDto(
    val identifier: String,
    val language: String,
    val name: String,
    val englishName: String,
    val format: String,
    val type: String
)

data class SearchResponse(
    val code: Int,
    val status: String,
    val data: SearchDataDto
)

data class SearchDataDto(
    val count: Int = 0,
    val matches: List<SearchMatchDto> = emptyList()
)

data class SearchMatchDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: SearchSurahDto
)

data class SearchSurahDto(
    val number: Int,
    val name: String,
    val englishName: String
)

interface QuranApiService {
    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String
    ): SurahEditionsResponse

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchQuran(
        @Path("keyword", encoded = false) keyword: String,
        @Path("edition") edition: String
    ): SearchResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        fun create(): QuranApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.NONE // never log requests in the shipped build
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .add(SajdaValueAdapter())
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
