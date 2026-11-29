package com.muscleplay.app.feature.diet.vision

data class FoodDetection(
    val label: String,
    val confidence: Float,
    /** Detector coordinates in pixels in the rotated image coordinate space. */
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val frameWidth: Int,
    val frameHeight: Int
)
