package com.example.hopestep

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechRecognitionManager(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null
    
    private val _recognitionState = MutableStateFlow<RecognitionState>(RecognitionState.Idle)
    val recognitionState: StateFlow<RecognitionState> = _recognitionState.asStateFlow()
    
    private val _recognizedText = MutableStateFlow<String?>(null)
    val recognizedText: StateFlow<String?> = _recognizedText.asStateFlow()
    
    sealed class RecognitionState {
        object Idle : RecognitionState()
        object Listening : RecognitionState()
        object Processing : RecognitionState()
        data class Error(val message: String) : RecognitionState()
        data class Success(val text: String) : RecognitionState()
    }
    
    init {
        initializeSpeechRecognizer()
    }
    
    private fun initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            setupRecognitionListener()
        }
    }
    
    private fun setupRecognitionListener() {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _recognitionState.value = RecognitionState.Listening
            }
            
            override fun onBeginningOfSpeech() {
                // Пользователь начал говорить
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Изменение громкости - можно использовать для анимации
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                // Получены данные буфера
            }
            
            override fun onEndOfSpeech() {
                _recognitionState.value = RecognitionState.Processing
            }
            
            override fun onError(error: Int) {
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Ошибка аудио"
                    SpeechRecognizer.ERROR_CLIENT -> "Ошибка клиента"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Нет разрешения на микрофон"
                    SpeechRecognizer.ERROR_NETWORK -> "Ошибка сети"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Таймаут сети"
                    SpeechRecognizer.ERROR_NO_MATCH -> "Не удалось распознать"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Распознаватель занят"
                    SpeechRecognizer.ERROR_SERVER -> "Ошибка сервера"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Таймаут речи"
                    else -> "Неизвестная ошибка"
                }
                _recognitionState.value = RecognitionState.Error(errorMessage)
            }
            
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val recognizedText = matches[0]
                    _recognizedText.value = recognizedText
                    _recognitionState.value = RecognitionState.Success(recognizedText)
                }
            }
            
            override fun onPartialResults(partialResults: Bundle?) {
                // Частичные результаты
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                // События
            }
        })
    }
    
    fun startListening(languageCode: String = "en-US") {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        
        _recognitionState.value = RecognitionState.Listening
        speechRecognizer?.startListening(intent)
    }
    
    fun stopListening() {
        speechRecognizer?.stopListening()
        _recognitionState.value = RecognitionState.Idle
    }
    
    fun reset() {
        _recognitionState.value = RecognitionState.Idle
        _recognizedText.value = null
    }
    
    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
    
    companion object {
        // Коды языков для распознавания
        fun getLanguageCode(languageName: String): String {
            return when (languageName) {
                "Английский" -> "en-US"
                "Испанский" -> "es-ES"
                "Французский" -> "fr-FR"
                "Немецкий" -> "de-DE"
                "Японский" -> "ja-JP"
                "Корейский" -> "ko-KR"
                "Китайский" -> "zh-CN"
                "Итальянский" -> "it-IT"
                "Португальский" -> "pt-PT"
                else -> "en-US"
            }
        }
        
        fun isRecognitionAvailable(context: Context): Boolean {
            return SpeechRecognizer.isRecognitionAvailable(context)
        }
    }
}

