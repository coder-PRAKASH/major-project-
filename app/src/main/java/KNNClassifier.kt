package com.gesture.major1.ml

import kotlin.math.pow

/**
 * Lightweight weighted KNN recognizer for on-device SilentSpeak inference.
 *
 * Compared with the original plain KNN, this version:
 * - uses more neighbours (K=9) for less frame-to-frame jitter
 * - weights closer samples more strongly
 * - reports confidence from weighted evidence rather than a simple vote count
 * - reports the gap between the best and second-best classes so ambiguous
 *   handshapes can be rejected by the camera layer
 */
data class PredictionResult(
    val label: String,
    val confidence: Int,
    val margin: Int = 0,
    val distance: Float = Float.MAX_VALUE
)

class KNNClassifier(private val k: Int = 9) {

    private val trainingData = mutableListOf<Pair<FloatArray, String>>()

    fun train(samples: List<Pair<FloatArray, String>>) {
        trainingData.clear()
        trainingData.addAll(samples.filter { it.first.size == 42 && it.second.isNotBlank() })
    }

    fun predict(features: FloatArray): PredictionResult {
        if (trainingData.isEmpty()) {
            return PredictionResult("No gestures saved", 0)
        }
        if (features.size != 42) {
            return PredictionResult("?", 0)
        }

        val neighbours = trainingData
            .asSequence()
            .map { (sample, label) ->
                val distance = euclideanDistance(features, sample)
                Triple(distance, label, 1.0 / ((distance + DISTANCE_EPSILON).toDouble().pow(DISTANCE_POWER)))
            }
            .sortedBy { it.first }
            .take(k.coerceAtMost(trainingData.size))
            .toList()

        if (neighbours.isEmpty()) return PredictionResult("?", 0)

        val classWeights = mutableMapOf<String, Double>()
        for ((_, label, weight) in neighbours) {
            classWeights[label] = (classWeights[label] ?: 0.0) + weight
        }

        val ranked = classWeights.entries.sortedByDescending { it.value }
        val winner = ranked.first()
        val secondWeight = ranked.getOrNull(1)?.value ?: 0.0
        val totalWeight = ranked.sumOf { it.value }.coerceAtLeast(1e-9)

        val confidence = ((winner.value / totalWeight) * 100.0)
            .toInt()
            .coerceIn(0, 100)
        val margin = (((winner.value - secondWeight) / totalWeight) * 100.0)
            .toInt()
            .coerceIn(0, 100)

        return PredictionResult(
            label = winner.key,
            confidence = confidence,
            margin = margin,
            distance = neighbours.first().first
        )
    }

    fun isEmpty() = trainingData.isEmpty()

    private fun euclideanDistance(a: FloatArray, b: FloatArray): Float {
        var sum = 0f
        val count = minOf(a.size, b.size)
        for (i in 0 until count) {
            val diff = a[i] - b[i]
            sum += diff * diff
        }
        return kotlin.math.sqrt(sum)
    }

    companion object {
        private const val DISTANCE_EPSILON = 0.015
        private const val DISTANCE_POWER = 2.0
    }
}
