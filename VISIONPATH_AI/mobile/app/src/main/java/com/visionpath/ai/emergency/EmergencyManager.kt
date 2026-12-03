package com.visionpath.ai.emergency

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.telephony.SmsManager
import com.google.android.gms.location.LocationServices
import com.visionpath.ai.app.ApiClient
import com.visionpath.ai.app.SessionStore
import com.visionpath.ai.voice_assistant.SpeechManager
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * Sends an SMS with the user's location to their emergency contacts and records the alert on the server.
 * If the server is unreachable it falls back to the contacts cached on the phone.
 */
class EmergencyManager(private val context: Context, private val speech: SpeechManager) {

    @SuppressLint("MissingPermission")
    suspend fun trigger() {
        speech.speak("Sending emergency alert", urgent = true)
        val location = try {
            LocationServices.getFusedLocationProviderClient(context).lastLocation.await()
        } catch (e: Exception) { null }

        val body = JSONObject().put("message", "Emergency assistance requested")
        if (location != null) body.put("latitude", location.latitude).put("longitude", location.longitude)

        val contacts: JSONArray = try {
            val res = ApiClient.request(context, "POST", "/emergency/alert", body)
            res.getJSONArray("contacts").also { SessionStore.cacheContacts(context, it.toString()) }
        } catch (e: Exception) {
            JSONArray(SessionStore.cachedContacts(context))
        }

        if (contacts.length() == 0) {
            speech.speak("No emergency contacts are saved. Please ask someone to add contacts.", urgent = true)
            return
        }

        val who = SessionStore.name(context) ?: "A VisionPath user"
        val where = if (location != null) " Location: https://maps.google.com/?q=${location.latitude},${location.longitude}" else " Location unknown."
        val text = "EMERGENCY: $who needs help.$where"

        val sms: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            context.getSystemService(SmsManager::class.java)
        else @Suppress("DEPRECATION") SmsManager.getDefault()

        var sent = 0
        for (i in 0 until contacts.length()) {
            try {
                val phone = contacts.getJSONObject(i).getString("phone")
                sms.sendMultipartTextMessage(phone, null, sms.divideMessage(text), null, null)
                sent++
            } catch (e: Exception) { /* try the next contact */ }
        }
        speech.speak(
            if (sent > 0) "Emergency message sent to $sent contacts." else "I could not send the message. Please call for help.",
            urgent = true
        )
    }
}
