package com.gesture.major1.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class SpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech = TextToSpeech(context, this)
    private var isReady = false
    private var pendingText: String? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US)
            isReady = true
            pendingText?.let { speak(it) }
            pendingText = null
        } else {
            Log.e("SpeechEngine", "TTS init failed")
        }
    }

    fun speak(text: String) {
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
    fun setSpeechRate(rate: Float) {
        if (isReady) {
            tts.setSpeechRate(rate)
        }
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}