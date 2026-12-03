package com.visionpath.ai.app

import android.Manifest
import android.view.View
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.lifecycle.lifecycleScope
import com.visionpath.ai.R
import com.visionpath.ai.ai_detection.HazardMonitor
import com.visionpath.ai.ar_navigation.ArSupport
import com.visionpath.ai.ar_navigation.DirectionArrowView
import com.visionpath.ai.camera.CameraController
import com.visionpath.ai.navigation.GpsNavigator
import com.visionpath.ai.navigation.IndoorMap
import com.visionpath.ai.navigation.IndoorStep
import com.visionpath.ai.navigation.LatLng
import com.visionpath.ai.navigation.StepTracker
import com.visionpath.ai.navigation.StraightLineRouteProvider
import com.visionpath.ai.navigation.Turn
import com.visionpath.ai.voice_assistant.VoiceCommand
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Screen 4: navigation. Outdoor = GPS + compass. Indoor = mapped rooms/corridors + step counting.
 * Obstacle detection and the AR arrow overlay run alongside, and everything is also spoken/vibrated.
 */
class NavigationActivity : BaseAssistActivity() {
    private class Place(val id: Int, val name: String, val indoor: Boolean, val lat: Double?, val lng: Double?, val map: JSONObject?) {
        override fun toString() = "$name (${if (indoor) "indoor" else "outdoor"})"
    }

    private lateinit var instruction: TextView
    private lateinit var arrow: DirectionArrowView
    private lateinit var arFrame: View
    private lateinit var spLocation: Spinner
    private lateinit var spPoint: Spinner
    private lateinit var btnNext: Button
    private lateinit var gps: GpsNavigator
    private lateinit var steps: StepTracker
    private lateinit var monitor: HazardMonitor
    private lateinit var camera: CameraController

    private val places = ArrayList<Place>()
    private var sessionId: Int? = null
    private var indoorSteps: List<IndoorStep> = emptyList()
    private var indoorIndex = 0
    private var remainingM = 0.0
    private var navigating = false

    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { startNavigation() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigation)
        instruction = findViewById(R.id.tvInstruction)
        arrow = findViewById(R.id.arrow)
        arFrame = findViewById(R.id.arFrame)
        spLocation = findViewById(R.id.spLocation)
        spPoint = findViewById(R.id.spPoint)
        btnNext = findViewById(R.id.btnNextPoint)
        findViewById<TextView>(R.id.tvArStatus).text = ArSupport.describe(this)

        gps = GpsNavigator(this, speech, haptics)
        steps = StepTracker(this)
        monitor = HazardMonitor(this, speech, haptics)
        camera = CameraController(this, findViewById<PreviewView>(R.id.previewView))

        gps.onGuidance = { rel, dist, text ->
            arrow.bearingDegrees = rel
            arrow.arrived = dist == 0f
            instruction.text = text
            if (dist == 0f) endSession("completed")
        }
        steps.onStep = { meters -> onStep(meters) }

        findViewById<CheckBox>(R.id.cbAr).setOnCheckedChangeListener { _, on ->
            arFrame.visibility = if (on) View.VISIBLE else View.GONE
        }
        findViewById<Button>(R.id.btnStart).setOnClickListener { requestPermissionsThenStart() }
        findViewById<Button>(R.id.btnStop).setOnClickListener { stopNavigation("aborted") }
        findViewById<Button>(R.id.btnRepeat).setOnClickListener { repeatInstruction() }
        btnNext.setOnClickListener { advanceIndoor() }
        wireEmergencyButton(findViewById(R.id.btnEmergency))

        spLocation.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) = showPointsFor(places.getOrNull(pos))
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }
        loadPlaces()
    }

    private fun loadPlaces() {
        lifecycleScope.launch {
            try {
                val arr = ApiClient.request(this@NavigationActivity, "GET", "/locations").getJSONArray("locations")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    places.add(Place(o.getInt("id"), o.getString("name"), o.getString("type") == "indoor",
                        if (o.isNull("latitude")) null else o.getDouble("latitude"),
                        if (o.isNull("longitude")) null else o.getDouble("longitude"),
                        o.optJSONObject("map")))
                }
            } catch (_: Exception) {
                // Offline: fall back to the sample indoor map bundled with the app.
                val json = JSONObject(assets.open("indoor_map_sample.json").bufferedReader().use { it.readText() })
                places.add(Place(0, json.getString("name"), true, null, null, json))
                speech.speak("The server is not reachable. Using the built in sample map.")
            }
            spLocation.adapter = ArrayAdapter(this@NavigationActivity, android.R.layout.simple_spinner_dropdown_item, places)
            if (places.isEmpty()) instruction.text = "No saved places yet. Ask an administrator to add some."
            else speech.speak("${places.size} places available. Choose a destination, then press start.")
        }
    }

    private fun showPointsFor(place: Place?) {
        if (place == null || !place.indoor || place.map == null) { spPoint.visibility = View.GONE; return }
        val nodes = place.map.getJSONArray("nodes")
        val names = (1 until nodes.length()).map { nodes.getJSONObject(it).getString("id") }   // node 0 = entrance/start
        spPoint.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        spPoint.visibility = View.VISIBLE
    }

    private fun requestPermissionsThenStart() {
        val needed = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CAMERA, Manifest.permission.ACTIVITY_RECOGNITION)
        if (needed.all { has(it) }) startNavigation() else permissions.launch(needed)
    }

    private fun startNavigation() {
        val place = places.getOrNull(spLocation.selectedItemPosition) ?: return
        stopNavigation(null)
        navigating = true
        if (has(Manifest.permission.CAMERA) && monitor.isReady) {
            camera.start { bitmap, rotation -> monitor.process(bitmap, rotation) }
        }
        val mode = if (place.indoor) "indoor" else "outdoor"
        lifecycleScope.launch {
            try {
                val res = ApiClient.request(this@NavigationActivity, "POST", "/activity/sessions",
                    JSONObject().put("mode", mode).put("destination", place.name).put("location_id", place.id.takeIf { it > 0 }))
                sessionId = res.getJSONObject("session").getInt("id")
            } catch (_: Exception) { }
        }
        if (place.indoor) startIndoor(place) else startOutdoor(place)
    }

    private fun startOutdoor(place: Place) {
        if (place.lat == null || place.lng == null || !has(Manifest.permission.ACCESS_FINE_LOCATION)) {
            speech.speak("I need location permission and a place with GPS coordinates.", true); navigating = false; return
        }
        speech.speak("Starting navigation to ${place.name}.", true)
        lifecycleScope.launch {
            // Replace StraightLineRouteProvider with a street-following provider for real routes.
            gps.start(StraightLineRouteProvider().route(LatLng(0.0, 0.0), LatLng(place.lat, place.lng)))
        }
    }

    private fun startIndoor(place: Place) {
        val map = IndoorMap.fromJson(place.map ?: return)
        val startId = map.nodes.keys.first()
        val goalId = spPoint.selectedItem?.toString() ?: return
        val path = map.shortestPath(startId, goalId)
        if (path == null) { speech.speak("I could not find a route inside the building.", true); navigating = false; return }
        indoorSteps = IndoorMap.instructions(path)
        indoorIndex = -1
        btnNext.visibility = View.VISIBLE
        speech.speak("Indoor navigation to $goalId. Stand at ${path.first().id}, facing along the first corridor.", true)
        if (steps.isAvailable) steps.start()
        advanceIndoor()
    }

    private fun advanceIndoor() {
        indoorIndex++
        if (indoorIndex >= indoorSteps.size) {
            instruction.text = "You have arrived."
            arrow.arrived = true
            speech.speak("You have arrived at your destination.", true)
            haptics.arrived()
            endSession("completed")
            return
        }
        val step = indoorSteps[indoorIndex]
        remainingM = step.distanceM
        instruction.text = step.text
        arrow.arrived = false
        arrow.bearingDegrees = when (step.turn) { Turn.LEFT -> -90f; Turn.RIGHT -> 90f; Turn.AROUND -> 180f; else -> 0f }
        speech.speak(step.text, true)
        when (step.turn) { Turn.LEFT -> haptics.turnLeft(); Turn.RIGHT -> haptics.turnRight(); else -> haptics.confirm() }
    }

    private fun onStep(meters: Double) {
        if (!navigating || indoorSteps.isEmpty() || indoorIndex !in indoorSteps.indices) return
        remainingM -= meters
        if (remainingM <= 0.5) runOnUiThread { advanceIndoor() }
    }

    private fun repeatInstruction() {
        val place = places.getOrNull(spLocation.selectedItemPosition)
        if (place?.indoor == true && indoorIndex in indoorSteps.indices) speech.speak(indoorSteps[indoorIndex].text, true)
        else gps.repeat()
    }

    private fun stopNavigation(status: String?) {
        if (navigating && status != null) { speech.speak("Navigation stopped.", true); endSession(status) }
        navigating = false
        gps.stop()
        steps.stop()
        btnNext.visibility = View.GONE
    }

    private fun endSession(status: String) {
        sessionId?.let { ApiClient.fireAndForget(this, "PATCH", "/activity/sessions/$it", JSONObject().put("status", status)) }
        sessionId = null
    }

    override fun onVoiceCommand(command: VoiceCommand) {
        when (command) {
            VoiceCommand.Repeat -> repeatInstruction()
            VoiceCommand.Stop -> stopNavigation("aborted")
            else -> super.onVoiceCommand(command)
        }
    }

    override fun onDestroy() {
        stopNavigation("aborted")
        camera.stop()
        monitor.close()
        super.onDestroy()
    }
}
