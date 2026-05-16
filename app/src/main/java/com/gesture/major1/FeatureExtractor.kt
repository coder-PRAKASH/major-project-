package com.gesture.major1.ml

import kotlin.math.abs

object FeatureExtractor {

    fun extract(landmarks: List<Pair<Float, Float>>): FloatArray {
        if (landmarks.size < 21) return FloatArray(42)

        val wristX = landmarks[0].first
        val wristY = landmarks[0].second

        val adjusted = landmarks.map {
            Pair(it.first - wristX, it.second - wristY)
        }

        val maxVal = adjusted
            .flatMap { listOf(abs(it.first), abs(it.second)) }
            .maxOrNull() ?: 1f

        val features = FloatArray(42)
        for (i in adjusted.indices) {
            features[i * 2] = if (maxVal != 0f) adjusted[i].first / maxVal else 0f
            features[i * 2 + 1] = if (maxVal != 0f) adjusted[i].second / maxVal else 0f
        }

        return features
    }
}