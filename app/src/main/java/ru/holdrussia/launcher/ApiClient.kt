package ru.holdrussia.launcher

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class ApiServer(
    val id: String,
    val name: String,
    val online: Int,
    val capacity: Int,
    val status: String
)

data class LauncherConfig(
    val appName: String,
    val latestVersion: String,
    val minimumVersion: String,
    val maintenance: Boolean,
    val message: String
)

object LauncherApi {
    private const val BASE_URL = "https://hold-russia-test-api.onrender.com"
    private const val TIMEOUT_MS = 20_000

    suspend fun getServers(): List<ApiServer> = withContext(Dispatchers.IO) {
        val root = request("/api/v1/servers")
        val data = root.optJSONArray("data") ?: JSONArray()
        buildList {
            for (index in 0 until data.length()) {
                val item = data.optJSONObject(index) ?: continue
                add(
                    ApiServer(
                        id = item.optString("id"),
                        name = item.optString("name", "Сервер"),
                        online = item.optInt("online", 0).coerceAtLeast(0),
                        capacity = item.optInt("capacity", 0).coerceAtLeast(0),
                        status = item.optString("status", "offline")
                    )
                )
            }
        }
    }

    suspend fun getConfig(): LauncherConfig = withContext(Dispatchers.IO) {
        val root = request("/api/v1/launcher/config")
        val data = root.optJSONObject("data")
            ?: throw IOException("API вернул пустую конфигурацию")
        LauncherConfig(
            appName = data.optString("appName", "HOLD RUSSIA"),
            latestVersion = data.optString("latestVersion", "—"),
            minimumVersion = data.optString("minimumVersion", "—"),
            maintenance = data.optBoolean("maintenance", false),
            message = data.optString("message", "")
        )
    }

    private fun request(path: String): JSONObject {
        val connection = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IOException("HTTP $code: ${body.take(180)}")
            }
            val json = JSONObject(body)
            if (!json.optBoolean("success", false)) {
                throw IOException(json.optString("message", "API вернул ошибку"))
            }
            return json
        } finally {
            connection.disconnect()
        }
    }
}
