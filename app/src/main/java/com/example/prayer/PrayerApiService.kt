package com.example.prayer

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class AlAdhanResponse(
    val code: Int = 200,
    val status: String = "OK",
    val data: AlAdhanDataDto? = null
)

data class AlAdhanDataDto(
    val timings: AlAdhanTimingsDto? = null,
    val date: AlAdhanDateDto? = null
)

data class AlAdhanTimingsDto(
    val Fajr: String = "05:00",
    val Sunrise: String = "06:20",
    val Dhuhr: String = "12:15",
    val Asr: String = "15:30",
    val Maghrib: String = "18:00",
    val Isha: String = "19:20"
)

data class AlAdhanDateDto(
    val readable: String = "",
    val hijri: AlAdhanHijriDto? = null
)

data class AlAdhanHijriDto(
    val date: String = "",
    val day: String = "",
    val year: String = "",
    val weekday: AlAdhanLocalizedDto? = null,
    val month: AlAdhanLocalizedDto? = null
)

data class AlAdhanLocalizedDto(
    val en: String = "",
    val ar: String = ""
)

interface PrayerApiService {
    @GET("timings/{timestamp}")
    suspend fun getTimingsByCoords(
        @Path("timestamp") timestampSeconds: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 3,
        @Query("school") school: Int = 0
    ): AlAdhanResponse

    companion object {
        private const val BASE_URL = "https://api.aladhan.com/v1/"

        fun create(): PrayerApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PrayerApiService::class.java)
        }
    }
}
