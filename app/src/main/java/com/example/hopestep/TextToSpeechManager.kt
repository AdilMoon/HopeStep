package com.example.hopestep

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TextToSpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private val tts: TextToSpeech = TextToSpeech(context, this)

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d("TTS", "TextToSpeech engine initialized.")
        } else {
            Log.e("TTS", "Failed to initialize TextToSpeech engine.")
        }
    }

    fun speak(text: String, locale: Locale) {
        if (tts.isLanguageAvailable(locale) == TextToSpeech.LANG_AVAILABLE) {
            tts.language = locale
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            Log.w("TTS", "Language '$locale' not supported.")
            // Можно попробовать озвучить системным языком, если основной не поддерживается
            tts.language = Locale.getDefault()
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun shutdown() {
        if (tts.isSpeaking) {
            tts.stop()
        }
        tts.shutdown()
    }
}
