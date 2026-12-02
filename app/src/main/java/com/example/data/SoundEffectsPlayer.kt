package com.example.data

import android.media.AudioManager
import android.media.ToneGenerator

class SoundEffectsPlayer {

    @Volatile
    var enabled: Boolean = true

    private val toneGen: ToneGenerator? by lazy {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
            null
        }
    }

    fun playCorrect() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
        } catch (_: Exception) {
        }
    }

    fun playWrong() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 180)
        } catch (_: Exception) {
        }
    }

    fun playComplete() {
        if (!enabled) return
        try {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            toneGen?.release()
        } catch (_: Exception) {
        }
    }
}
