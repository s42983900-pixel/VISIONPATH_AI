package com.visionpath.ai.app

import android.Manifest
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.lifecycle.lifecycleScope
import com.visionpath.ai.R
import com.visionpath.ai.ai_detection.Hazard
import com.visionpath.ai.ai_detection.HazardMonitor
import com.visionpath.ai.ai_detection.RiskAssessor
import com.visionpath.ai.ai_detection.TextReader
import com.visionpath.ai.camera.CameraController
import com.visionpath.ai.voice_assistant.VoiceCommand
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * Screen 3: AI detection. The first prototype flow:
 * open app -> camera on -> AI detects objects -> spoken description -> audio/vibration warning.
 */
class DetectionActivity : BaseAssistActivity() {
    private lateinit var monitor: HazardMonitor
    private lateinit var textReader: TextReader
    private lateinit var camera: CameraController
    private lateinit var status: TextView

    @Volatile private var scanning = true
    @Volatile private var readRequested = false
    private var sessionId: Int? = null
    private val events = JSONArray()

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) startCamera() else {
            status.text = "Camera permission denied"
            speech.speak("The camera permission is needed to scan your surroundings.", true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detection)
        status = findViewById(R.id.tvStatus)

        monitor = HazardMonitor(this, speech, haptics)
        textReader = TextReader()
        camera = CameraController(this, findViewById<PreviewView>(R.id.previewView))
        monitor.onHazards = ::onHazards

        findViewById<Button>(R.id.btnPause).setOnClickListener {
            scanning = !scanning
            speech.speak(if (scanning) "Scanning resumed" else "Scanning paused", true)
            status.text = if (scanning) "Scanning" else "Paused"
        }
        findViewById<Button>(R.id.btnReadNow).setOnClickListener { requestRead() }
        findViewById<Button>(R.id.btnVoice).setOnClickListener { listenForCommand() }
        wireEmergencyButton(findViewById(R.id.btnEmergency))

        if (!monitor.isReady) {
            status.text = "AI model missing"
            speech.speak("The detection model file is missing. Text reading and emergency still work.", true)
        } else {
            speech.speak("Scanning started. Hold the phone upright.", true)
        }
        if (intent.getBooleanExtra("read_text", false)) requestRead()

        if (has(Manifest.permission.CAMERA)) startCamera() else cameraPermission.launch(Manifest.permission.CAMERA)

        lifecycleScope.launch {
            try {
                val res = ApiClient.request(this@DetectionActivity, "POST", "/activity/sessions",
                    JSONObject().put("mode", "scan"))
                sessionId = res.getJSONObject("session").getInt("id")
            } catch (_: Exception) { /* offline: detection still works */ }
            while (isActive) { delay(5000); flushEvents() }
        }
    }

    private fun startCamera() {
        status.text = "Scanning"
        camera.start { bitmap: Bitmap, rotation: Int ->
            if (readRequested) {
                readRequested = false
                textReader.read(bitmap, rotation) { text -> runOnUiThread { status.text = text; speech.speak(text, true) } }
            } else if (scanning) {
                monitor.process(bitmap, rotation)
            }
        }
    }

    private fun requestRead() {
        readRequested = true
        speech.speak("Reading text. Hold the phone steady.", true)
    }

    private fun onHazards(hazards: List<Hazard>) {
        val important = hazards.filter { it.risk >= RiskAssessor.CAUTION }
        runOnUiThread {
            status.text = if (hazards.isEmpty()) "Nothing detected nearby"
            else hazards.take(3).joinToString("\n") { "${it.label}, ${it.side.name.lowercase()}, ${"%.1f".format(it.distanceM)} m" }
        }
        synchronized(events) {
            important.take(2).forEach {
                events.put(JSONObject().put("label", it.label).put("distance_m", it.distanceM)
                    .put("side", it.side.name).put("risk", it.risk).apply { sessionId?.let { id -> put("session_id", id) } })
            }
        }
    }

    private fun flushEvents() {
        val batch: JSONArray
        synchronized(events) {
            if (events.length() == 0) return
            batch = JSONArray(events.toString())
            while (events.length() > 0) events.remove(0)
        }
        ApiClient.fireAndForget(this, "POST", "/detections", JSONObject().put("events", batch))
    }

    override fun onVoiceCommand(command: VoiceCommand) {
        when (command) {
            VoiceCommand.ReadText -> requestRead()
            VoiceCommand.Scan -> { scanning = true; speech.speak("Scanning", true) }
            VoiceCommand.Stop -> { scanning = false; speech.speak("Paused", true) }
            else -> super.onVoiceCommand(command)
        }
    }

    override fun onDestroy() {
        flushEvents()
        sessionId?.let {
            ApiClient.fireAndForget(this, "PATCH", "/activity/sessions/$it", JSONObject().put("status", "completed"))
        }
        camera.stop()
        monitor.close()
        textReader.close()
        super.onDestroy()
    }
}
