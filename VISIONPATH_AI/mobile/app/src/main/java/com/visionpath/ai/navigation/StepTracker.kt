package com.visionpath.ai.navigation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Indoor distance estimate using the phone's step detector (about 0.7 m per step).
 * GPS does not work well indoors, so progress along each corridor is measured in steps.
 * The "I reached this point" button lets the user correct any drift.
 */
class StepTracker(context: Context, private val metersPerStep: Double = 0.7) : SensorEventListener {
    private val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    var onStep: ((metersWalked: Double) -> Unit)? = null

    val isAvailable: Boolean get() = sensors.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR) != null

    fun start() {
        sensors.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() = sensors.unregisterListener(this)

    override fun onSensorChanged(event: SensorEvent) { onStep?.invoke(metersPerStep) }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
