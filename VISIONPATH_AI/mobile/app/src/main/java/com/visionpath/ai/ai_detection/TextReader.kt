package com.visionpath.ai.ai_detection

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.Closeable

/** OCR with Google ML Kit (on-device) for signboards and room numbers. */
class TextReader : Closeable {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun read(bitmap: Bitmap, rotationDegrees: Int, onResult: (String) -> Unit) {
        recognizer.process(InputImage.fromBitmap(bitmap, rotationDegrees))
            .addOnSuccessListener { onResult(summarize(it.text)) }
            .addOnFailureListener { onResult("I could not read any text.") }
    }

    companion object {
        private val roomPattern = Regex("""(?i)\b(room\s*)?\d{2,4}[A-Z]?\b""")

        fun summarize(raw: String): String {
            val text = raw.replace('\n', ' ').trim()
            if (text.isEmpty()) return "I could not find any text. Try moving closer and holding the phone steady."
            val rooms = roomPattern.findAll(text).map { it.value.trim() }.distinct().take(3).toList()
            val roomNote = if (rooms.isNotEmpty()) " Numbers found: ${rooms.joinToString(", ")}." else ""
            return "The text says: ${text.take(220)}.$roomNote"
        }
    }

    override fun close() = recognizer.close()
}
