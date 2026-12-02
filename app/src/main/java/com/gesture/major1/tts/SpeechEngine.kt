package com.gesture.major1.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.gesture.major1.LanguageManager
import java.util.Locale

class SpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext: Context = context.applicationContext
    private var tts: TextToSpeech = TextToSpeech(appContext, this)
    private var isReady = false
    private var pendingText: String? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val locale = LanguageManager.localeFor(appContext)
            val result = tts.setLanguage(locale)

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                Log.e("SpeechEngine", "Selected TTS language is not supported: $locale")
            }

            isReady = true
            pendingText?.let { text -> speak(text) }
            pendingText = null
        } else {
            Log.e("SpeechEngine", "TTS initialization failed")
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return

        if (isReady) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "utt_${System.currentTimeMillis()}"
            )
        } else {
            pendingText = text
        }
    }

    fun setLanguage(locale: Locale) {
        if (isReady) tts.setLanguage(locale)
    }

    fun setSpeechRate(rate: Float) {
        if (isReady) tts.setSpeechRate(rate)
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
        isReady = false
    }
}
