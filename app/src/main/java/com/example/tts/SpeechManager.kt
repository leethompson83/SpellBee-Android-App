package com.example.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class SpeechManager(context: Context) {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isUnavailable = MutableStateFlow(false)
    val isUnavailable: StateFlow<Boolean> = _isUnavailable.asStateFlow()

    private var tts: TextToSpeech? = null
    private var pendingText: String? = null
    private var pendingRate: Float = NORMAL_SPEECH_RATE

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val localeResult = engine.setLanguage(Locale.US)
                if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                    localeResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setLanguage(Locale.getDefault())
                }
                engine.setPitch(1.05f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                _isReady.value = true
                _isUnavailable.value = false

                pendingText?.let { queued ->
                    val rate = pendingRate
                    pendingText = null
                    speakInternal(queued, rate)
                }
            } else {
                _isReady.value = false
                _isUnavailable.value = true
            }
        }
    }

    fun speakWord(word: String, slow: Boolean = false) {
        val cleaned = word.trim()
        if (cleaned.isEmpty()) return
        val rate = if (slow) SLOW_SPEECH_RATE else NORMAL_SPEECH_RATE
        speakText(cleaned, rate)
    }

    fun speakInSentence(word: String, exampleSentence: String, slow: Boolean = false) {
        val sentence = exampleSentence.trim()
        val spoken = if (sentence.isNotEmpty()) {
            sentence
        } else {
            "Can you spell the word, ${word.trim()}?"
        }
        val rate = if (slow) SLOW_SPEECH_RATE else NORMAL_SPEECH_RATE
        speakText(spoken, rate)
    }

    fun speakEncouragement(message: String) {
        speakText(message, NORMAL_SPEECH_RATE)
    }

    private fun speakText(text: String, rate: Float) {
        if (!_isReady.value) {
            pendingText = text
            pendingRate = rate
            return
        }
        speakInternal(text, rate)
    }

    private fun speakInternal(text: String, rate: Float) {
        val engine = tts ?: return
        engine.setSpeechRate(rate)
        val utteranceId = UUID.randomUUID().toString()
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        pendingText = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
        _isSpeaking.value = false
    }

    companion object {
        const val NORMAL_SPEECH_RATE = 0.88f
        const val SLOW_SPEECH_RATE = 0.62f
    }
}
