package com.example.prayer

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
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
    val hijri: AlAdhanHijriDto? = null,
    val gregorian: AlAdhanGregorianDto? = null
)

data class AlAdhanGregorianDto(
    val date: String = "" // dd-MM-yyyy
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

data class AlAdhanCalendarResponse(
    val code: Int = 200,
    val status: String = "OK",
    val data: List<AlAdhanDataDto>? = null
)

interface PrayerApiService {
    /** A whole month of timings in one request, cached for background alarms. */
    @GET("calendar/{year}/{month}")
    suspend fun getCalendarByCoords(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 3
    ): AlAdhanCalendarResponse

    @GET("timings/{timestamp}")
    suspend fun getTimingsByCoords(
        @Path("timestamp") timestampSeconds: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 3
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

/**
 * Live online city lookup using Open-Meteo Geocoding API so users can search ANY town/city
 * in any country when online, strictly excluding Israel.
 */
object GlobalCityGeocoder {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun searchCities(
        query: String,
        countryCode: String? = null,
        languageCode: String = "ar"
    ): List<CityOption> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        if (PrayerLocationsCatalog.isBlockedRegion(countryCode, trimmed, trimmed)) {
            return@withContext emptyList()
        }

        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val ccParam = if (!countryCode.isNullOrBlank()) "&countryCode=${countryCode.uppercase()}" else ""
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=25&language=$languageCode&format=json$ccParam"
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val body = resp.body?.string() ?: return@withContext emptyList()
                val arr = JSONObject(body).optJSONArray("results") ?: return@withContext emptyList()

                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val code = obj.optString("country_code", "").uppercase()
                        val countryName = obj.optString("country", "")
                        if (PrayerLocationsCatalog.isBlockedRegion(code, countryName, countryName)) continue
                        val name = obj.optString("name", "").trim()
                        val admin1 = obj.optString("admin1", "").trim()
                        val lat = obj.optDouble("latitude", Double.NaN)
                        val lon = obj.optDouble("longitude", Double.NaN)
                        if (name.isBlank() || lat.isNaN() || lon.isNaN()) continue
                        val catalogCountry = WorldCountriesData.byCode[code]
                        val displayName = if (admin1.isNotBlank() && !admin1.equals(name, ignoreCase = true)) {
                            "$name ($admin1)"
                        } else {
                            name
                        }
                        add(
                            CityOption(
                                cityAr = displayName,
                                cityEn = displayName,
                                countryAr = catalogCountry?.nameAr ?: countryName,
                                countryEn = catalogCountry?.nameEn ?: countryName,
                                latitude = lat,
                                longitude = lon,
                                countryCode = code
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
