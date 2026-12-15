package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class QuranComVersesResponse(
    val verses: List<QuranComVerseDto> = emptyList(),
    val pagination: QuranComPaginationDto? = null
)

data class QuranComPaginationDto(
    val current_page: Int = 1,
    val total_pages: Int = 1
)

data class QuranComVerseDto(
    val id: Int = 0,
    val verse_number: Int = 1,
    val words: List<QuranComWordDto> = emptyList()
)

data class QuranComWordDto(
    val position: Int = 1,
    val char_type_name: String = "word",
    val text_uthmani: String? = null,
    val text: String? = null,
    val translation: QuranComWordTextDto? = null,
    val transliteration: QuranComWordTextDto? = null
)

data class QuranComWordTextDto(
    val text: String? = null
)

interface QuranComApiService {
    @GET("verses/by_chapter/{chapter}")
    suspend fun getChapterWords(
        @Path("chapter") chapter: Int,
        @Query("words") words: Boolean = true,
        @Query("word_fields") wordFields: String = "text_uthmani",
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 50
    ): QuranComVersesResponse

    companion object {
        private const val BASE_URL = "https://api.quran.com/api/v4/"

        fun create(): QuranComApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranComApiService::class.java)
        }
    }
}
