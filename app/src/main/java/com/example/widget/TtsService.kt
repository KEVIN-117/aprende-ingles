package com.example.widget

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsService : Service(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var textToSpeak: String? = null
    private var isInitialized = false

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        textToSpeak = intent?.getStringExtra("text")
        if (isInitialized && textToSpeak != null) {
            speakText()
        }
        return START_NOT_STICKY
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "ES")) // Speak Spanish translation
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                isInitialized = true
                if (textToSpeak != null) {
                    speakText()
                }
            } else {
                Log.e("TtsService", "Language is not supported or missing data.")
                stopSelf()
            }
        } else {
            Log.e("TtsService", "Initialization failed.")
            stopSelf()
        }
    }

    private fun speakText() {
        val text = textToSpeak ?: return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "GlanceTts")
        
        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                stopSelf()
            }
            override fun onError(utteranceId: String?) {
                stopSelf()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
