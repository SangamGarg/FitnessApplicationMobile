package com.muscleplay.app.feature.diet.vision

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector

class AndroidFoodDetector(
    context: Context,
    scoreThreshold: Float = 0.45f,
    maxResults: Int = 10
) : AutoCloseable {

    private val detector: ObjectDetector

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(MODEL_ASSET)
            .build()

        val options = ObjectDetector.ObjectDetectorOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.IMAGE)
            .setScoreThreshold(scoreThreshold)
            .setMaxResults(maxResults)
            .build()

        detector = ObjectDetector.createFromOptions(
            context.applicationContext,
            options
        )
    }

    /**
     * Detect food from a CameraX frame.
     */
    fun detect(imageProxy: ImageProxy): List<FoodDetection> {

        val bitmap = imageProxy.toBitmap()

        return try {
            detect(
                bitmap = bitmap,
                rotationDegrees = imageProxy.imageInfo.rotationDegrees
            )
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * Detect food from a static bitmap.
     * The caller owns the bitmap and must release it.
     */
    @Synchronized
    fun detect(
        bitmap: Bitmap,
        rotationDegrees: Int = 0
    ): List<FoodDetection> {

        val mpImage = BitmapImageBuilder(bitmap).build()

        return try {

            val processingOptions =
                ImageProcessingOptions.builder()
                    .setRotationDegrees(rotationDegrees)
                    .build()

            val result = detector.detect(
                mpImage,
                processingOptions
            )

            result.detections().mapNotNull { detection ->

                val category = detection.categories()
                    .firstOrNull()
                    ?: return@mapNotNull null

                val box = detection.boundingBox()

                FoodDetection(
                    label = category.categoryName().orEmpty(),
                    confidence = category.score(),
                    left = box.left,
                    top = box.top,
                    right = box.right,
                    bottom = box.bottom,
                    frameWidth = bitmap.width,
                    frameHeight = bitmap.height
                )
            }

        } finally {
            mpImage.close()
        }
    }

    @Synchronized
    override fun close() {
        detector.close()
    }

    private companion object {
        const val MODEL_ASSET = "food_detector.tflite"
    }
}