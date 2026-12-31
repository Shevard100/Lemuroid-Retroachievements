package com.swordfish.lemuroid.app.shared.achievements

import android.os.Build
import com.swordfish.lemuroid.BuildConfig
import com.swordfish.lemuroid.lib.achievements.RetroAchievementsStore
import com.swordfish.libretrodroid.session.AchievementHttpRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Never log requests from here: they carry the password or the API token. */
object RetroAchievementsHttp {
    private const val LOGIN_URL = "https://retroachievements.org/dorequest.php"

    private val client =
        OkHttpClient
            .Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .build()

    class Response(
        // 0 when the server could not be reached.
        val status: Int,
        val body: ByteArray,
    )

    /** RetroAchievements requires every emulator to identify itself with its own user agent. */
    private fun userAgent(coreName: String?): String {
        val version = BuildConfig.VERSION_NAME.substringBefore('-')
        val base = "LemuroidRA/$version (Android ${Build.VERSION.RELEASE})"
        return if (coreName != null) "$base ${coreName}_libretro" else base
    }

    suspend fun execute(
        request: AchievementHttpRequest,
        coreName: String,
    ): Response {
        val builder =
            Request
                .Builder()
                .url(request.url)
                .header("User-Agent", userAgent(coreName))

        if (request.postData.isNotEmpty()) {
            val type = request.contentType.toMediaTypeOrNull()
            builder.post(request.postData.toByteArray().toRequestBody(type))
        }

        return send(builder.build())
    }

    /** Exchanges the password for an API token. Fails with the message of the server, when any. */
    suspend fun login(
        username: String,
        password: String,
    ): Result<RetroAchievementsStore.Account> =
        runCatching {
            val form =
                FormBody
                    .Builder()
                    .add("r", "login2")
                    .add("u", username)
                    .add("p", password)
                    .build()

            val response =
                send(
                    Request
                        .Builder()
                        .url(LOGIN_URL)
                        .header("User-Agent", userAgent(null))
                        .post(form)
                        .build(),
                )

            if (response.status == 0) throw IOException("No connection to retroachievements.org")

            val json = JSONObject(response.body.decodeToString())
            if (!json.optBoolean("Success")) {
                throw IOException(json.optString("Error", "HTTP ${response.status}"))
            }

            RetroAchievementsStore.Account(json.getString("User"), json.getString("Token"))
        }

    private suspend fun send(request: Request): Response =
        withContext(Dispatchers.IO) {
            try {
                client.newCall(request).execute().use {
                    Response(it.code, it.body?.bytes() ?: ByteArray(0))
                }
            } catch (e: IOException) {
                Response(0, ByteArray(0))
            }
        }
}
