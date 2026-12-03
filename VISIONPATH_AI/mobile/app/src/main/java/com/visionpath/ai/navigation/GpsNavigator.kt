package com.visionpath.ai.navigation

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Looper
import android.os.SystemClock
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.visionpath.ai.voice_assistant.HapticManager
import com.visionpath.ai.voice_assistant.SpeechManager
import kotlin.math.abs

data class LatLng(val lat: Double, val lng: Double)

/**
 * Where the list of waypoints comes from. The default goes straight to the destination.
 * Replace with a class that calls the Google Directions API (walking mode) or an OSRM/OpenRouteService
 * server to get street-following routes.
 */
interface RouteProvider {
    suspend fun route(from: LatLng, to: LatLng): List<LatLng>
}

class StraightLineRouteProvider : RouteProvider {
    override suspend fun route(from: LatLng, to: LatLng): List<LatLng> = listOf(to)
}

/**
 * Outdoor guidance: compares the bearing to the next waypoint with the compass heading and speaks
 * "continue straight / turn left / turn right", with matching vibration.
 * The phone should be held upright, camera facing forward.
 */
class GpsNavigator(
    private val context: Context,
    private val speech: SpeechManager,
    private val haptics: HapticManager
) : SensorEventListener {

    /** relativeBearing: 0 = straight ahead, negative = left, positive = right. */
    var onGuidance: ((relativeBearing: Float, distanceM: Float, text: String) -> Unit)? = null

    private val fused = LocationServices.getFusedLocationProviderClient(context)
    private val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var heading = 0f
    private var declination = 0f
    private var waypoints: List<LatLng> = emptyList()
    private var index = 0
    private var arrived = false
    private var lastText = ""
    private var lastInstruction = ""
    private var lastSpokenAt = 0L
    private var lastAnnouncedDistance = Float.MAX_VALUE

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { onLocation(it) }
        }
    }

    @SuppressLint("MissingPermission")
    fun start(route: List<LatLng>) {
        waypoints = route
        index = 0
        arrived = false
        lastText = ""
        lastInstruction = ""
        lastAnnouncedDistance = Float.MAX_VALUE
        fused.requestLocationUpdates(
            LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000).build(),
            callback, Looper.getMainLooper()
        )
        sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        fused.removeLocationUpdates(callback)
        sensors.unregisterListener(this)
    }

    fun repeat() {
        if (lastText.isNotEmpty()) speech.speak(lastText, urgent = true)
    }

    private fun onLocation(loc: Location) {
        if (arrived || waypoints.isEmpty()) return
        declination = GeomagneticField(
            loc.latitude.toFloat(), loc.longitude.toFloat(), loc.altitude.toFloat(), System.currentTimeMillis()
        ).declination

        val target = waypoints[index]
        val out = FloatArray(2)
        Location.distanceBetween(loc.latitude, loc.longitude, target.lat, target.lng, out)
        val distance = out[0]

        if (distance < 10f) {
            if (index == waypoints.lastIndex) {
                arrived = true
                lastText = "You have arrived at your destination."
                speech.speak(lastText, urgent = true)
                haptics.arrived()
                onGuidance?.invoke(0f, 0f, lastText)
            } else index++
            return
        }

        val rel = normalize(out[1] - (heading + declination))
        val instruction = describe(rel)
        val text = "$instruction. ${distance.toInt()} meters to go."
        val directionChanged = instruction != lastInstruction
        lastInstruction = instruction
        lastText = text
        onGuidance?.invoke(rel, distance, text)

        val now = SystemClock.elapsedRealtime()
        val far = lastAnnouncedDistance - distance >= 20f
        if (now - lastSpokenAt > 8000 || far || directionChanged) {
            speech.speak(text, urgent = abs(rel) > 60f)
            when {
                rel < -20f -> haptics.turnLeft()
                rel > 20f -> haptics.turnRight()
            }
            lastSpokenAt = now
            if (far) lastAnnouncedDistance = distance
        }
    }

    private fun describe(rel: Float): String = when {
        abs(rel) < 20f -> "Continue straight"
        rel in -60f..-20f -> "Bear slightly left"
        rel in 20f..60f -> "Bear slightly right"
        rel < 0f && rel >= -135f -> "Turn left"
        rel > 0f && rel <= 135f -> "Turn right"
        else -> "Turn around"
    }

    private fun normalize(deg: Float): Float {
        var d = deg % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        return d
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotation = FloatArray(9)
        val remapped = FloatArray(9)
        val orientation = FloatArray(3)
        SensorManager.getRotationMatrixFromVector(rotation, event.values)
        // Phone held upright: the camera looks along -Z, so remap before reading azimuth.
        SensorManager.remapCoordinateSystem(rotation, SensorManager.AXIS_X, SensorManager.AXIS_Z, remapped)
        SensorManager.getOrientation(remapped, orientation)
        heading = Math.toDegrees(orientation[0].toDouble()).toFloat()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
