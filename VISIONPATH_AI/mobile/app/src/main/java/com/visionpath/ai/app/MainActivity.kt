package com.visionpath.ai.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.visionpath.ai.R
import com.visionpath.ai.voice_assistant.VoiceCommand

/** Screen 2: home. Voice assistant, scan, read text, navigation, emergency. */
class MainActivity : BaseAssistActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnScan).setOnClickListener { openScan(readText = false) }
        findViewById<Button>(R.id.btnRead).setOnClickListener { openScan(readText = true) }
        findViewById<Button>(R.id.btnNavigate).setOnClickListener { openNavigation() }
        findViewById<Button>(R.id.btnContacts).setOnClickListener {
            startActivity(Intent(this, ContactsActivity::class.java))
        }
        findViewById<Button>(R.id.btnVoice).setOnClickListener { listenForCommand() }
        wireEmergencyButton(findViewById(R.id.btnEmergency))
        findViewById<Button>(R.id.btnSignOut).setOnClickListener {
            SessionStore.clear(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        val greeting = "Welcome ${SessionStore.name(this) ?: ""}. " +
            "You can scan your surroundings, read text, navigate, or press and hold emergency."
        if (!SessionStore.safetyNoticeShown(this)) {
            speech.speak(getString(R.string.safety_notice), urgent = true)
            SessionStore.markSafetyNoticeShown(this)
        }
        speech.speak(greeting)
    }

    private fun openScan(readText: Boolean) =
        startActivity(Intent(this, DetectionActivity::class.java).putExtra("read_text", readText))

    private fun openNavigation() = startActivity(Intent(this, NavigationActivity::class.java))

    override fun onVoiceCommand(command: VoiceCommand) {
        when (command) {
            VoiceCommand.Scan -> openScan(false)
            VoiceCommand.ReadText -> openScan(true)
            VoiceCommand.Navigate -> openNavigation()
            else -> super.onVoiceCommand(command)
        }
    }
}
