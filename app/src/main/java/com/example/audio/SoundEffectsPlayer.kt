package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

private const val TAG = "SoundEffectsPlayer"

class SoundEffectsPlayer {
    @Volatile
    var isEnabled: Boolean = false

    private var toneGenerator: ToneGenerator? = null

    private fun getOrCreateGenerator(): ToneGenerator? {
        if (toneGenerator == null) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_SYSTEM, 35)
            } catch (e: Exception) {
                Log.w(TAG, "ToneGenerator unavailable on this device", e)
            }
        }
        return toneGenerator
    }

    fun playTap() {
        if (!isEnabled) return
        try {
            getOrCreateGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 28)
        } catch (_: Exception) {
        }
    }

    fun playRouletteTick() {
        if (!isEnabled) return
        try {
            getOrCreateGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 24)
        } catch (_: Exception) {
        }
    }

    fun playSuccessChime() {
        if (!isEnabled) return
        try {
            getOrCreateGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 110)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        } finally {
            toneGenerator = null
        }
    }
}
