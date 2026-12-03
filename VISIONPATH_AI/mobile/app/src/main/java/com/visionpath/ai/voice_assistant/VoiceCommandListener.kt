package com.visionpath.ai.voice_assistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

sealed class VoiceCommand {
    object Scan : VoiceCommand()
    object ReadText : VoiceCommand()
    object Navigate : VoiceCommand()
    object Emergency : VoiceCommand()
    object Stop : VoiceCommand()
    object Repeat : VoiceCommand()
    data class Unknown(val heard: String) : VoiceCommand()
}

/** Listens once for a spoken command. Create and use on the main thread. */
class VoiceCommandListener(
    private val context: Context,
    private val onCommand: (VoiceCommand) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null

    fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onCommand(VoiceCommand.Unknown(""))
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).also { r ->
            r.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle) {
                    val heard = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                    onCommand(parse(heard))
                }
                override fun onError(error: Int) { onCommand(VoiceCommand.Unknown("")) }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            })
        }
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
    }

    companion object {
        fun parse(heard: String): VoiceCommand {
            val t = heard.lowercase()
            return when {
                "emergency" in t || "help me" in t || t.trim() == "help" -> VoiceCommand.Emergency
                "read" in t || "text" in t || "sign" in t -> VoiceCommand.ReadText
                "navigate" in t || "go to" in t || "take me" in t || "direction" in t -> VoiceCommand.Navigate
                "scan" in t || "detect" in t || "around" in t || "what is" in t -> VoiceCommand.Scan
                "repeat" in t || "again" in t -> VoiceCommand.Repeat
                "stop" in t || "pause" in t -> VoiceCommand.Stop
                else -> VoiceCommand.Unknown(heard)
            }
        }
    }
}
