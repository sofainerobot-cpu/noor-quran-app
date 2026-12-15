package com.example.prayer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class IpDetectedLocation(
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

object IpLocationDetector {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    suspend fun detectLocationByIp(): IpDetectedLocation? = withContext(Dispatchers.IO) {
        tryIpWhoIs() ?: tryIpApiCo()
    }

    private fun tryIpWhoIs(): IpDetectedLocation? {
        return runCatching {
            val req = Request.Builder()
                .url("https://ipwho.is/")
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = JSONObject(body)
                if (!json.optBoolean("success", false)) return null
                val lat = json.optDouble("latitude", Double.NaN)
                val lon = json.optDouble("longitude", Double.NaN)
                val city = json.optString("city", "")
                val rawCountry = json.optString("country", "")
                val countryCode = json.optString("country_code", "")
                if (lat.isNaN() || lon.isNaN() || city.isBlank()) return null
                val country = if (PrayerLocationsCatalog.isBlockedRegion(countryCode, rawCountry, rawCountry)) "Palestine" else rawCountry
                IpDetectedLocation(city, country, lat, lon)
            }
        }.getOrNull()
    }

    private fun tryIpApiCo(): IpDetectedLocation? {
        return runCatching {
            val req = Request.Builder()
                .url("https://ipapi.co/json/")
                .header("Accept", "application/json")
                .header("User-Agent", "NoorQuranAndroid/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = JSONObject(body)
                val lat = json.optDouble("latitude", Double.NaN)
                val lon = json.optDouble("longitude", Double.NaN)
                val city = json.optString("city", "")
                val rawCountry = json.optString("country_name", "")
                val countryCode = json.optString("country_code", "")
                if (lat.isNaN() || lon.isNaN() || city.isBlank()) return null
                val country = if (PrayerLocationsCatalog.isBlockedRegion(countryCode, rawCountry, rawCountry)) "Palestine" else rawCountry
                IpDetectedLocation(city, country, lat, lon)
            }
        }.getOrNull()
    }
}
