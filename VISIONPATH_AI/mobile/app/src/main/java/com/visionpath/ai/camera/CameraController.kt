package com.visionpath.ai.camera

import android.graphics.Bitmap
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Shows the live camera feed and hands each frame (as an upright-ready Bitmap + rotation) to the AI. */
class CameraController(
    private val activity: AppCompatActivity,
    private val previewView: PreviewView
) {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    fun start(analyzer: (bitmap: Bitmap, rotationDegrees: Int) -> Unit) {
        val providerFuture = ProcessCameraProvider.getInstance(activity)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
            analysis.setAnalyzer(executor) { proxy ->
                try {
                    analyzer(proxy.toBitmap(), proxy.imageInfo.rotationDegrees)
                } finally {
                    proxy.close()
                }
            }
            provider.unbindAll()
            provider.bindToLifecycle(activity, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
        }, ContextCompat.getMainExecutor(activity))
    }

    fun stop() {
        executor.shutdown()
    }
}
