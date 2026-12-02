package com.gesture.major1

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.gesture.major1.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SharedPreferences

    companion object {
        const val PREFS_NAME = "silentspeak_prefs"
        const val KEY_EMERGENCY_NUMBER = "emergency_number"
        const val KEY_TTS_SPEED = "tts_speed"
        const val KEY_CONFIDENCE = "confidence_threshold"
        const val KEY_PERSONAL_ENABLED = "personal_enabled"
        const val KEY_ISL_ENABLED = "isl_enabled"
        const val KEY_LANGUAGE = "language"
        private val LANGUAGE_CODES = listOf(LanguageManager.ENGLISH, LanguageManager.HINDI, LanguageManager.KANNADA, LanguageManager.TELUGU)

        // Helper to get prefs from anywhere
        fun getPrefs(context: Context): SharedPreferences {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        LanguageManager.localizeTree(this, binding.root)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Language selector
        val languageDisplay = listOf("English", "हिन्दी", "ಕನ್ನಡ", "తెలుగు")
        val languageAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languageDisplay)
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerLanguage.adapter = languageAdapter

        // Load saved values
        loadSettings()

        // Back button
        binding.btnBack.setOnClickListener { finish() }

        // Save button
        binding.btnSave.setOnClickListener { saveSettings() }

        // TTS speed seekbar label update
        binding.seekTtsSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val speed = 0.5f + (progress / 100f) * 1.5f
                binding.tvTtsSpeedValue.text = String.format("%.1fx", speed)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Confidence seekbar label update
        binding.seekConfidence.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvConfidenceValue.text = "$progress%"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun loadSettings() {
        // Language
        val savedLanguage = prefs.getString(KEY_LANGUAGE, LanguageManager.ENGLISH) ?: LanguageManager.ENGLISH
        val languageIndex = listOf(LanguageManager.ENGLISH, LanguageManager.HINDI, LanguageManager.KANNADA, LanguageManager.TELUGU).indexOf(savedLanguage).coerceAtLeast(0)
        binding.spinnerLanguage.setSelection(languageIndex)

        // Emergency number
        binding.etEmergencyNumber.setText(
            prefs.getString(KEY_EMERGENCY_NUMBER, "")
        )

        // TTS speed (stored as 0-100, maps to 0.5x - 2.0x)
        val ttsProgress = prefs.getInt(KEY_TTS_SPEED, 33)
        binding.seekTtsSpeed.progress = ttsProgress
        val speed = 0.5f + (ttsProgress / 100f) * 1.5f
        binding.tvTtsSpeedValue.text = String.format("%.1fx", speed)

        // Confidence threshold
        val confidence = prefs.getInt(KEY_CONFIDENCE, 60)
        binding.seekConfidence.progress = confidence
        binding.tvConfidenceValue.text = "$confidence%"

        // Toggles
        binding.switchPersonal.isChecked = prefs.getBoolean(KEY_PERSONAL_ENABLED, true)
        binding.switchIsl.isChecked = prefs.getBoolean(KEY_ISL_ENABLED, true)
    }

    private fun saveSettings() {
        val number = binding.etEmergencyNumber.text.toString().trim()

        if (number.isNotEmpty() && number.length < 10) {
            Toast.makeText(this, LanguageManager.translated(this, "Please enter a valid phone number"), Toast.LENGTH_SHORT).show()
            return
        }

        prefs.edit().apply {
            putString(KEY_EMERGENCY_NUMBER, number)
            putString(KEY_LANGUAGE, LANGUAGE_CODES.getOrElse(binding.spinnerLanguage.selectedItemPosition) { LanguageManager.ENGLISH })
            putInt(KEY_TTS_SPEED, binding.seekTtsSpeed.progress)
            putInt(KEY_CONFIDENCE, binding.seekConfidence.progress)
            putBoolean(KEY_PERSONAL_ENABLED, binding.switchPersonal.isChecked)
            putBoolean(KEY_ISL_ENABLED, binding.switchIsl.isChecked)
            apply()
        }

        Toast.makeText(this, LanguageManager.translated(this, "Settings saved!"), Toast.LENGTH_SHORT).show()
        finish()
    }
}