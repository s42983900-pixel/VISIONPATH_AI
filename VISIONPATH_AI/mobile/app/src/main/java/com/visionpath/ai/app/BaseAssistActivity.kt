package com.visionpath.ai.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.visionpath.ai.emergency.EmergencyManager
import com.visionpath.ai.voice_assistant.HapticManager
import com.visionpath.ai.voice_assistant.SpeechManager
import com.visionpath.ai.voice_assistant.VoiceCommand
import com.visionpath.ai.voice_assistant.VoiceCommandListener
import kotlinx.coroutines.launch

/** Shared voice, vibration, voice-command and emergency behaviour for every screen. */
abstract class BaseAssistActivity : AppCompatActivity() {
    protected lateinit var speech: SpeechManager
    protected lateinit var haptics: HapticManager
    protected lateinit var emergency: EmergencyManager
    private var voice: VoiceCommandListener? = null

    private val emergencyPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) triggerEmergency()
        else speech.speak("Emergency alerts need SMS and location permission. Please allow them in settings.", true)
    }

    private val audioPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) listenForCommand() else speech.speak("Microphone permission is needed for voice commands.", true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speech = SpeechManager(this)
        haptics = HapticManager(this)
        emergency = EmergencyManager(this, speech)
    }

    protected fun has(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    /** Screens override this to react to Scan / ReadText / Navigate / Stop / Repeat. */
    protected open fun onVoiceCommand(command: VoiceCommand) {
        if (command is VoiceCommand.Emergency) triggerEmergency()
        else speech.speak("Sorry, I did not understand. You can say scan, read text, navigate, or emergency.", true)
    }

    protected fun listenForCommand() {
        if (!has(Manifest.permission.RECORD_AUDIO)) { audioPermission.launch(Manifest.permission.RECORD_AUDIO); return }
        speech.speak("Listening", urgent = true)
        Handler(Looper.getMainLooper()).postDelayed({
            if (voice == null) voice = VoiceCommandListener(this) { onVoiceCommand(it) }
            voice?.listen()
        }, 900)   // wait for the prompt to finish so the microphone does not hear it
    }

    protected fun triggerEmergency() {
        val needed = arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION)
        if (needed.any { !has(it) }) { emergencyPermissions.launch(needed); return }
        haptics.danger()
        lifecycleScope.launch { emergency.trigger() }
    }

    /** Emergency must be a deliberate press-and-hold so it is not triggered by accident. */
    protected fun wireEmergencyButton(button: android.view.View) {
        button.setOnClickListener { speech.speak("Press and hold the button to send an emergency alert.", true) }
        button.setOnLongClickListener { triggerEmergency(); true }
    }

    override fun onDestroy() {
        voice?.destroy()
        speech.shutdown()
        super.onDestroy()
    }
}
