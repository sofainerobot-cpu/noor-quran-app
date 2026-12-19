package com.example.admin

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec

/**
 * Sends FCM HTTP v1 messages directly from the owner's phone.
 *
 * There is no server and no secret in the APK: the owner pastes his
 * Firebase service-account JSON into the admin panel once; it is
 * stored in Firestore doc `config/fcm_sender`, which security rules
 * restrict to the owner account only, and read back only inside the
 * signed-in admin panel at send time. The key is never logged.
 *
 * Flow: build an RS256 JWT from the service account, exchange it at
 * oauth2.googleapis.com/token for an access token (scope
 * firebase.messaging), then POST data-only high-priority messages to
 * fcm.googleapis.com/v1 — to the `all_users` topic for broadcasts,
 * or to each selected device token.
 */
object FcmSender {

    data class Result(
        val success: Int,
        val failure: Int,
        val errors: List<String>
    )

    /** Basic shape check before saving a pasted service-account JSON. */
    fun isValidServiceAccount(json: String): Boolean = runCatching {
        val obj = JSONObject(json)
        obj.optString("client_email").contains("@") &&
            obj.optString("private_key").contains("PRIVATE KEY") &&
            obj.optString("project_id").isNotBlank()
    }.getOrDefault(false)

    suspend fun send(
        serviceAccountJson: String,
        title: String,
        body: String,
        link: String,
        notificationId: String,
        topic: String?,
        tokens: List<String>
    ): Result = withContext(Dispatchers.IO) {
        val targets = mutableListOf<Pair<String, String>>() // ("topic"|"token") to value
        if (!topic.isNullOrBlank()) targets.add("topic" to topic)
        tokens.filter { it.isNotBlank() }.distinct()
            .forEach { targets.add("token" to it) }
        if (targets.isEmpty()) {
            return@withContext Result(0, 0, listOf("لا توجد أجهزة لديها رمز إشعارات."))
        }

        val account = try {
            JSONObject(serviceAccountJson)
        } catch (e: Exception) {
            return@withContext Result(0, targets.size, listOf("ملف مفتاح الإرسال غير صالح."))
        }
        val projectId = account.optString("project_id")
        val accessToken = try {
            fetchAccessToken(account)
        } catch (e: Exception) {
            return@withContext Result(
                0, targets.size,
                listOf("تعذّرت المصادقة مع Firebase: ${e.message?.take(160).orEmpty()}")
            )
        }

        var success = 0
        var failure = 0
        val errors = mutableListOf<String>()
        for ((kind, value) in targets) {
            val message = JSONObject().put(
                "message", JSONObject()
                    .put(kind, value)
                    .put(
                        "data", JSONObject()
                            .put("title", title)
                            .put("body", body)
                            .put("link", link)
                            .put("notificationId", notificationId)
                    )
                    .put("android", JSONObject().put("priority", "HIGH"))
            )
            val (code, responseBody) = try {
                postJson(
                    "https://fcm.googleapis.com/v1/projects/$projectId/messages:send",
                    message.toString(),
                    "Bearer $accessToken"
                )
            } catch (e: Exception) {
                -1 to (e.message?.take(160).orEmpty())
            }
            if (code in 200..299) {
                success++
            } else {
                failure++
                if (errors.size < 3) {
                    errors.add("HTTP $code: ${responseBody.take(160)}")
                }
            }
        }
        Result(success, failure, errors)
    }

    private fun fetchAccessToken(account: JSONObject): String {
        val nowSec = System.currentTimeMillis() / 1000
        val header = JSONObject().put("alg", "RS256").put("typ", "JWT")
        val claims = JSONObject()
            .put("iss", account.getString("client_email"))
            .put("scope", "https://www.googleapis.com/auth/firebase.messaging")
            .put("aud", "https://oauth2.googleapis.com/token")
            .put("iat", nowSec)
            .put("exp", nowSec + 3600)
        val unsigned = base64Url(header.toString().toByteArray(Charsets.UTF_8)) +
            "." + base64Url(claims.toString().toByteArray(Charsets.UTF_8))
        val signature = Signature.getInstance("SHA256withRSA").apply {
            initSign(parsePrivateKey(account.getString("private_key")))
            update(unsigned.toByteArray(Charsets.UTF_8))
        }.sign()
        val jwt = unsigned + "." + base64Url(signature)

        val form = "grant_type=" +
            URLEncoder.encode("urn:ietf:params:oauth:grant-type:jwt-bearer", "UTF-8") +
            "&assertion=" + URLEncoder.encode(jwt, "UTF-8")
        val (code, responseBody) = postForm("https://oauth2.googleapis.com/token", form)
        if (code !in 200..299) {
            throw IllegalStateException("HTTP $code")
        }
        return JSONObject(responseBody).getString("access_token")
    }

    private fun parsePrivateKey(pem: String) =
        KeyFactory.getInstance("RSA").generatePrivate(
            PKCS8EncodedKeySpec(
                Base64.decode(
                    pem.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replace("\\s".toRegex(), ""),
                    Base64.DEFAULT
                )
            )
        )

    private fun base64Url(bytes: ByteArray): String =
        Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )

    private fun postJson(
        url: String,
        json: String,
        authorization: String
    ): Pair<Int, String> = post(url, json, "application/json; charset=UTF-8", authorization)

    private fun postForm(url: String, form: String): Pair<Int, String> =
        post(url, form, "application/x-www-form-urlencoded", null)

    private fun post(
        url: String,
        payload: String,
        contentType: String,
        authorization: String?
    ): Pair<Int, String> {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", contentType)
            if (authorization != null) {
                connection.setRequestProperty("Authorization", authorization)
            }
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use {
                it.write(payload)
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream
            else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                .orEmpty()
            return code to text
        } finally {
            connection.disconnect()
        }
    }
}
