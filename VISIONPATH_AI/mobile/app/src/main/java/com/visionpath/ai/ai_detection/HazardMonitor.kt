package com.visionpath.ai.ai_detection

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.visionpath.ai.voice_assistant.HapticManager
import com.visionpath.ai.voice_assistant.SpeechManager
import java.io.Closeable

/** Detect -> assess risk -> speak and vibrate. Used by the scan screen and during navigation. */
class HazardMonitor(
    context: Context,
    private val speech: SpeechManager,
    private val haptics: HapticManager
) : Closeable {

    private val engine = ObjectDetectorEngine(context)
    private var lastRun = 0L

    /** Called (on the analysis thread) with every hazard found, highest risk first. */
    var onHazards: ((List<Hazard>) -> Unit)? = null

    val isReady: Boolean get() = engine.isReady

    fun process(bitmap: Bitmap, rotationDegrees: Int) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastRun < 600) return          // about 1-2 analyses per second saves battery
        lastRun = now

        val hazards = engine.detect(bitmap, rotationDegrees)
            .mapNotNull { RiskAssessor.assess(it) }
            .sortedByDescending { it.risk }
        onHazards?.invoke(hazards)

        val top = hazards.firstOrNull { it.risk >= RiskAssessor.CAUTION } ?: return
        if (top.risk >= RiskAssessor.DANGER) {
            haptics.danger()
            speech.speak("Stop. ${top.spoken()}", urgent = true)
        } else {
            haptics.caution()
            speech.speak(top.spoken())
        }
    }

    override fun close() = engine.close()
}
