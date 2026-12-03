package com.visionpath.ai.voice_assistant

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Vibration patterns so essential information never depends on sound or vision alone. */
class HapticManager(context: Context) {
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private fun pattern(vararg ms: Long) {
        if (vibrator.hasVibrator()) vibrator.vibrate(VibrationEffect.createWaveform(ms, -1))
    }

    fun caution() = pattern(0, 120, 100, 120)               // two short pulses
    fun danger() = pattern(0, 600)                          // one long pulse
    fun turnLeft() = pattern(0, 150)                        // one short pulse
    fun turnRight() = pattern(0, 150, 120, 150, 120, 150)   // three short pulses
    fun arrived() = pattern(0, 200, 100, 200, 100, 500)
    fun confirm() = pattern(0, 60)
}
