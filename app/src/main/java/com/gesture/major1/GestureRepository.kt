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

        // 1. Load ISL default gestures from assets
        val islGestures = loadFromAssets("isl_default_gestures.json")
        allGestures.addAll(islGestures)

        // 2. Load personal gestures — override ISL if same label
        val personalGestures = loadFromFile(personalFile)
        personalGestures.forEach { personal ->
            allGestures.removeIf {
                it.label.equals(personal.label, ignoreCase = true)
            }
            allGestures.add(personal)
        }
    }

    private fun loadFromAssets(fileName: String): List<GestureSample> {
        return try {
            val json = context.assets.open(fileName)
                .bufferedReader()
                .use { it.readText() }
            val type = object : TypeToken<List<GestureSample>>() {}.type
            gson.fromJson<List<GestureSample>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun loadFromFile(file: File): List<GestureSample> {
        if (!file.exists()) return emptyList()
        return try {
            val type = object : TypeToken<List<GestureSample>>() {}.type
            gson.fromJson<List<GestureSample>>(
                file.readText(), type
            ) ?: emptyList()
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
        existing.removeIf {
            it.label.equals(label, ignoreCase = true)
        }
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
    fun clearHistory() {
        if (historyFile.exists()) {
            historyFile.delete()
        }
    }

    fun loadHistory(): List<HistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            gson.fromJson<List<HistoryEntry>>(
                historyFile.readText(), type
            ) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAllGestures() = allGestures.toList()
    fun getISLGestures() = allGestures.filter { it.source == "isl_default" }
    fun getPersonalGestures() = allGestures.filter { it.source == "personal" }
    fun getGestureCount() = allGestures.size
    fun getISLCount() = allGestures.count { it.source == "isl_default" }
    fun getPersonalCount() = allGestures.count { it.source == "personal" }

    fun deleteGesture(label: String) {
        val existing = loadFromFile(personalFile).toMutableList()
        existing.removeIf {
            it.label.equals(label, ignoreCase = true)
        }
        personalFile.writeText(gson.toJson(existing))
        loadAllGestures()
    }
}