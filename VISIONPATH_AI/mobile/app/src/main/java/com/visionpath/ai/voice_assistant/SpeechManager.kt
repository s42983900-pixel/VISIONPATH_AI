package com.visionpath.ai.voice_assistant

import android.content.Context
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Text-to-speech with de-duplication so the same warning is not repeated every frame. */
class SpeechManager(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private val lastSpoken = HashMap<String, Long>()
    private val pending = ArrayList<Pair<String, Boolean>>()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.getDefault()
            ready = true
            pending.forEach { (t, u) -> speak(t, u) }
            pending.clear()
        }
    }

    @Synchronized
    fun speak(text: String, urgent: Boolean = false) {
        if (!ready) { pending.add(text to urgent); return }
        val now = SystemClock.elapsedRealtime()
        if (!urgent && now - (lastSpoken[text] ?: 0L) < 4000) return
        lastSpoken[text] = now
        val mode = if (urgent) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts.speak(text, mode, null, text.hashCode().toString())
    }

    fun stop() { tts.stop() }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
