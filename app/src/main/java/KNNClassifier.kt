package com.gesture.major1.ml

import kotlin.math.sqrt

data class PredictionResult(
    val label: String,
    val confidence: Int
)

class KNNClassifier(private val k: Int = 5) {

    private val trainingData = mutableListOf<Pair<FloatArray, String>>()

    fun train(samples: List<Pair<FloatArray, String>>) {
        trainingData.clear()
        trainingData.addAll(samples)
    }

    fun predict(features: FloatArray): PredictionResult {
        if (trainingData.isEmpty()) {
            return PredictionResult("No gestures saved", 0)
        }

        val distances = trainingData.map { (sample, label) ->
            Pair(euclideanDistance(features, sample), label)
        }.sortedBy { it.first }

        val kNearest = distances.take(k)
        val votes = kNearest.groupingBy { it.second }.eachCount()
        val winner = votes.maxByOrNull { it.value }!!
        val confidence = ((winner.value.toFloat() / k) * 100).toInt()

        return PredictionResult(winner.key, confidence)
    }

    fun isEmpty() = trainingData.isEmpty()

    private fun euclideanDistance(a: FloatArray, b: FloatArray): Float {
        var sum = 0f
        for (i in a.indices) {
            val diff = a[i] - b[i]
            sum += diff * diff
        }
        return sqrt(sum)
    }
}