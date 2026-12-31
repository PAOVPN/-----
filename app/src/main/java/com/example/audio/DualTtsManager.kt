package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class SpeechLanguage(val code: String) {
    THAI("TH"),
    ENGLISH("EN"),
}

sealed class TtsEvent {
    data object ThaiVoiceMissing : TtsEvent()
    data object EnglishVoiceMissing : TtsEvent()
    data object Initializing : TtsEvent()
}

class DualTtsManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var isReady = false

    private val thaiLocale: Locale = Locale.Builder()
        .setLanguage("th")
        .setRegion("TH")
        .build()

    private val englishLocale: Locale = Locale.US

    private val _activeKey = MutableStateFlow<String?>(null)
    val activeKey: StateFlow<String?> = _activeKey.asStateFlow()

    private val _events = MutableSharedFlow<TtsEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<TtsEvent> = _events.asSharedFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _activeKey.value = utteranceId
                }

                override fun onDone(utteranceId: String?) {
                    if (_activeKey.value == utteranceId) {
                        _activeKey.value = null
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (_activeKey.value == utteranceId) {
                        _activeKey.value = null
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (_activeKey.value == utteranceId) {
                        _activeKey.value = null
                    }
                }
            })
        } else {
            isReady = false
        }
    }

    fun speak(
        phraseId: String,
        text: String,
        language: SpeechLanguage,
        slowSpeed: Boolean,
    ) {
        val engine = tts
        if (!isReady || engine == null) {
            _events.tryEmit(TtsEvent.Initializing)
            return
        }

        val targetLocale = when (language) {
            SpeechLanguage.THAI -> thaiLocale
            SpeechLanguage.ENGLISH -> englishLocale
        }

        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            _events.tryEmit(
                when (language) {
                    SpeechLanguage.THAI -> TtsEvent.ThaiVoiceMissing
                    SpeechLanguage.ENGLISH -> TtsEvent.EnglishVoiceMissing
                },
            )
            return
        }

        val cleanedText = cleanForSpeech(text, language)
        val utteranceKey = "${phraseId}_${language.code}"
        val rate = if (slowSpeed) SLOW_SPEECH_RATE else NORMAL_SPEECH_RATE

        engine.setSpeechRate(rate)
        engine.setPitch(1.0f)
        _activeKey.value = utteranceKey
        engine.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, null, utteranceKey)
    }

    fun stop() {
        tts?.stop()
        _activeKey.value = null
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _activeKey.value = null
    }

    /**
     * Converts display variants like "ครับ / ค่ะ" or "ผม / ฉัน" into natural spoken Thai
     * so TTS does not pronounce slashes or repeat alternative pronouns awkwardly.
     */
    private fun cleanForSpeech(raw: String, language: SpeechLanguage): String {
        return when (language) {
            SpeechLanguage.THAI -> raw
                .replace("ครับ / ค่ะ", "ครับ")
                .replace("ครับ / คะ", "ครับ")
                .replace("ผม / ฉัน", "ผม")
                .replace("กระเป๋าเงิน / โทรศัพท์", "กระเป๋าเงิน หรือ โทรศัพท์")
                .replace("ใหญ่กว่า / เล็กกว่า", "ใหญ่กว่า หรือ เล็กกว่า")
                .replace("...", "")
                .replace(Regex("""\s+"""), " ")
                .trim()

            SpeechLanguage.ENGLISH -> raw
                .replace(" / ", ", or ")
                .replace("...", "")
                .replace(Regex("""\s+"""), " ")
                .trim()
        }
    }

    companion object {
        const val NORMAL_SPEECH_RATE = 1.0f
        const val SLOW_SPEECH_RATE = 0.65f
    }
}
