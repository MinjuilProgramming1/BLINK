package com.example.blink

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper

object SoundManager {
    private var toneGen: ToneGenerator? = null
    private val handler = Handler(Looper.getMainLooper())

    fun init() {
        if (toneGen == null) {
            // STREAM_ALARM ensures it plays at full volume even in silent mode
            toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        }
    }

    // 1. Digital LED Tick: A short, high-pitched "Pip" (Electronic/Digital feel)
    fun playTick() {
        handler.post {
            try {
                // TONE_SUP_RADIO_ACK is a sharp, short "chirp" sounding like a digital timer
                toneGen?.startTone(ToneGenerator.TONE_SUP_RADIO_ACK, 80)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 2. Intense Urgent Tick: Rapid, oscillating alert (For last 10 seconds)
    fun playUrgentTick() {
        handler.post {
            try {
                // TONE_CDMA_ALERT_CALL_GUARD is a rapid, dual-tone alert that sounds urgent
                toneGen?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 3. Pass Sound: Double Chime for success
    fun playPassSound() {
        handler.post {
            try {
                // First Chime
                toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 200)

                // Schedule Second Chime after a short delay
                handler.postDelayed({
                    toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                }, 250)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 4. Fail Sound: Descending Buzz
    fun playFailSound() {
        handler.post {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 500)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun release() {
        toneGen?.release()
        toneGen = null
    }
}