package com.rupeedukaan.app.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class VoiceShopManager(
    context: Context,
    private val onListeningStateChanged: (Boolean) -> Unit,
    private val onSpeakingStateChanged: (Boolean) -> Unit,
    private val onSpeechMatched: (String) -> Unit,
    private val onSpeechError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val hiLocale = Locale.forLanguageTag("hi-IN")
                val res = tts?.setLanguage(hiLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.forLanguageTag("en-IN"))
                }
                tts?.setSpeechRate(0.92f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = onSpeakingStateChanged(true)
                    override fun onDone(utteranceId: String?) = onSpeakingStateChanged(false)
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = onSpeakingStateChanged(false)
                })
                isTtsReady = true
            }
        }
    }

    fun speak(text: String, enabled: Boolean) {
        if (!enabled || !isTtsReady) {
            onSpeakingStateChanged(false)
            return
        }
        val params = Bundle()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "rupee_utterance")
    }

    fun startListening(targetKeywords: List<String>) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onSpeechError("Voice unavailable. Tap 'Ask Price' button!")
            return
        }
        stopListening()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = onListeningStateChanged(true)
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() = onListeningStateChanged(false)
                override fun onError(error: Int) {
                    onListeningStateChanged(false)
                    onSpeechError("Phir se bolein ya 'Ask Price' dabayein!")
                }
                override fun onResults(results: Bundle?) {
                    onListeningStateChanged(false)
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val combined = matches.joinToString(" ").lowercase(Locale.ROOT)
                    val defaultTriggers = listOf("kitne", "kitna", "price", "rupaye", "rupees", "kya", "rate")
                    val allTriggers = defaultTriggers + targetKeywords.map { it.lowercase(Locale.ROOT) }
                    if (allTriggers.any { combined.contains(it) } || combined.isNotBlank()) {
                        onSpeechMatched(matches.firstOrNull().orEmpty())
                    } else {
                        onSpeechError("Samajh nahi aaya, phir se poochein!")
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
        }
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        onListeningStateChanged(false)
    }

    fun release() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
