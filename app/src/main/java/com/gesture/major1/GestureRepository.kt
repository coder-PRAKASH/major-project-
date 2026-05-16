package com.gesture.major1.ml

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class GestureSample(
    val label: String,
    val source: String = "personal",
    val samples: List<List<Float>>,
    var usageCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class HistoryEntry(
    val label: String,
    val confidence: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class GestureRepository(private val context: Context) {

    private val gson = Gson()
    private val allGestures = mutableListOf<GestureSample>()

    private val personalFile get() =
        File(context.filesDir, "personal_gestures.json")

    private val historyFile get() =
        File(context.filesDir, "history.json")

    fun loadAllGestures() {
        allGestures.clear()
        allGestures.addAll(loadFromFile(personalFile))
    }

    private fun loadFromFile(file: File): List<GestureSample> {
        if (!file.exists()) return emptyList()
        return try {
            val type = object : TypeToken<List<GestureSample>>() {}.type
            gson.fromJson<List<GestureSample>>(file.readText(), type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllSamples(): List<Pair<FloatArray, String>> {
        return allGestures.flatMap { gesture ->
            gesture.samples.map { sample ->
                Pair(sample.toFloatArray(), gesture.label)
            }
        }
    }

    fun savePersonalGesture(label: String, samples: List<FloatArray>) {
        val existing = loadFromFile(personalFile).toMutableList()
        existing.removeIf { it.label.equals(label, ignoreCase = true) }
        existing.add(
            GestureSample(
                label = label.uppercase(),
                source = "personal",
                samples = samples.map { it.toList() }
            )
        )
        personalFile.writeText(gson.toJson(existing))
        loadAllGestures()
    }

    fun saveToHistory(label: String, confidence: Int) {
        val history = loadHistory().toMutableList()
        history.add(0, HistoryEntry(label, confidence))
        val trimmed = history.take(100)
        historyFile.writeText(gson.toJson(trimmed))
    }

    fun loadHistory(): List<HistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            gson.fromJson<List<HistoryEntry>>(historyFile.readText(), type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllGestures() = allGestures.toList()
    fun getGestureCount() = allGestures.size

    fun deleteGesture(label: String) {
        val existing = loadFromFile(personalFile).toMutableList()
        existing.removeIf { it.label.equals(label, ignoreCase = true) }
        personalFile.writeText(gson.toJson(existing))
        loadAllGestures()
    }
}