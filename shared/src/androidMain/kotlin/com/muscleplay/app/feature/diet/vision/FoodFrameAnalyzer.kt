package com.muscleplay.app.feature.diet.vision

import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.util.concurrent.atomic.AtomicBoolean

class FoodFrameAnalyzer(
    private val detector: AndroidFoodDetector,
    private val onDetections: (List<FoodDetection>) -> Unit,
    private val onError: (Throwable) -> Unit = {}
) : ImageAnalysis.Analyzer {
    private val analyzing = AtomicBoolean(false)
    private val stabilizer = FoodDetectionStabilizer()
    private var lastStart = -125L
    private var lastError = -2000L
    private var rotation: Int? = null

    override fun analyze(image: ImageProxy) {
        if (!analyzing.compareAndSet(false, true)) {
            image.close()
            return
        }
        try {
            val now = SystemClock.elapsedRealtime()
            if (now - lastStart < 125L) return
            lastStart = now
            if (rotation != image.imageInfo.rotationDegrees) {
                stabilizer.clear()
                rotation = image.imageInfo.rotationDegrees
            }
            val results = detector.detect(image)
            onDetections(stabilizer.update(results, SystemClock.elapsedRealtime()))
        } catch (e: Exception) {
            stabilizer.clear()
            val now = SystemClock.elapsedRealtime()
            if (now - lastError >= 2000L) {
                lastError = now
                onDetections(emptyList())
                onError(e)
            }
        } finally {
            try { image.close() } finally { analyzing.set(false) }
        }
    }
}
