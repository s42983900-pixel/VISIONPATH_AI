package com.visionpath.ai.app

import android.content.Context
import com.visionpath.ai.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(message: String) : Exception(message)

/** Stores the login token and a few user settings on the phone. */
object SessionStore {
    private fun prefs(c: Context) = c.getSharedPreferences("visionpath_session", Context.MODE_PRIVATE)
    fun token(c: Context): String? = prefs(c).getString("token", null)
    fun name(c: Context): String? = prefs(c).getString("name", null)
    fun save(c: Context, token: String, name: String) =
        prefs(c).edit().putString("token", token).putString("name", name).apply()
    fun clear(c: Context) = prefs(c).edit().clear().apply()
    fun cacheContacts(c: Context, json: String) = prefs(c).edit().putString("contacts", json).apply()
    fun cachedContacts(c: Context): String = prefs(c).getString("contacts", "[]") ?: "[]"
    fun safetyNoticeShown(c: Context) = prefs(c).getBoolean("safety_shown", false)
    fun markSafetyNoticeShown(c: Context) = prefs(c).edit().putBoolean("safety_shown", true).apply()
}

/** Minimal REST client for the Flask backend (no extra libraries). */
object ApiClient {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun request(context: Context, method: String, path: String, body: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) {
            val conn = URL("${BuildConfig.API_BASE_URL}/api$path").openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("Content-Type", "application/json")
                SessionStore.token(context)?.let { conn.setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    conn.doOutput = true
                    conn.outputStream.use { it.write(body.toString().toByteArray()) }
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
                val json = if (text.isBlank()) JSONObject() else JSONObject(text)
                if (code !in 200..299) throw ApiException(json.optString("error", "Request failed ($code)"))
                json
            } finally {
                conn.disconnect()
            }
        }

    /** Best-effort logging that must not block or crash the app (e.g. when offline). */
    fun fireAndForget(context: Context, method: String, path: String, body: JSONObject? = null) {
        val app = context.applicationContext
        scope.launch { try { request(app, method, path, body) } catch (_: Exception) { } }
    }
}
