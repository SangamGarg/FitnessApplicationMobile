package com.muscleplay.app.feature.diet.vision

import kotlin.math.max
import kotlin.math.min

/** Single-executor, class-aware spatial association; not a full object tracker. */
internal class FoodDetectionStabilizer {
    private data class Track(var detection: FoodDetection, var seen: Long, var hits: Int = 1)
    private val tracks = mutableListOf<Track>()
    fun clear() = tracks.clear()

    fun update(detections: List<FoodDetection>, now: Long): List<FoodDetection> {
        tracks.removeAll { now - it.seen > 500L }
        val available = tracks.toMutableList()
        for (d in detections.sortedByDescending { it.confidence }) {
            if (d.label.isBlank() || d.confidence < 0.45f || d.right <= d.left || d.bottom <= d.top) continue
            val match = available.filter {
                it.detection.label == d.label && it.detection.frameWidth == d.frameWidth &&
                    it.detection.frameHeight == d.frameHeight
            }.maxByOrNull { iou(it.detection, d) }
            if (match != null && iou(match.detection, d) >= 0.25f) {
                available.remove(match)
                val old = match.detection
                match.detection = d.copy(left = blend(old.left, d.left), top = blend(old.top, d.top),
                    right = blend(old.right, d.right), bottom = blend(old.bottom, d.bottom),
                    confidence = blend(old.confidence, d.confidence))
                match.seen = now
                match.hits = min(2, match.hits + 1)
            } else tracks.add(Track(d, now))
        }
        return tracks.filter { it.hits >= 2 }.map { it.detection }
            .sortedByDescending { it.confidence }.take(10)
    }
    private fun blend(old: Float, fresh: Float) = old + 0.4f * (fresh - old)
    private fun iou(a: FoodDetection, b: FoodDetection): Float {
        val intersection = max(0f, min(a.right,b.right)-max(a.left,b.left)) *
            max(0f, min(a.bottom,b.bottom)-max(a.top,b.top))
        val union = (a.right-a.left)*(a.bottom-a.top) + (b.right-b.left)*(b.bottom-b.top) - intersection
        return if (union > 0f) intersection / union else 0f
    }
}
