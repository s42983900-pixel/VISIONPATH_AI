package com.visionpath.ai.ai_detection

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import android.util.Log
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.task.vision.detector.ObjectDetector
import java.io.Closeable

/** One object found by the model, in pixel coordinates of the upright image. */
data class RawDetection(
    val label: String,
    val score: Float,
    val box: RectF,
    val imageWidth: Int,
    val imageHeight: Int
)

/**
 * Runs a TensorFlow Lite object-detection model fully on the phone (works offline).
 * Expects a model with metadata, e.g. EfficientDet-Lite0, in app/src/main/assets.
 */
class ObjectDetectorEngine(context: Context, modelFile: String = "efficientdet_lite0.tflite") : Closeable {

    private val detector: ObjectDetector? = try {
        val options = ObjectDetector.ObjectDetectorOptions.builder()
            .setMaxResults(6)
            .setScoreThreshold(0.5f)
            .setNumThreads(2)
            .build()
        ObjectDetector.createFromFileAndOptions(context, modelFile, options)
    } catch (e: Exception) {
        Log.e("ObjectDetectorEngine", "Model not loaded: ${e.message}")
        null
    }

    val isReady: Boolean get() = detector != null

    fun detect(bitmap: Bitmap, rotationDegrees: Int): List<RawDetection> {
        val d = detector ?: return emptyList()
        val upright = if (rotationDegrees != 0) {
            val m = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
        } else bitmap

        val results = d.detect(TensorImage.fromBitmap(upright))
        return results.mapNotNull { r ->
            val category = r.categories.firstOrNull() ?: return@mapNotNull null
            RawDetection(category.label.lowercase(), category.score, r.boundingBox, upright.width, upright.height)
        }
    }

    override fun close() {
        detector?.close()
    }
}
