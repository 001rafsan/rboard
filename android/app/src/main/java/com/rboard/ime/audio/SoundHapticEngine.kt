package com.rboard.ime.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.rboard.ime.R
import com.rboard.ime.engine.KeyType

class SoundHapticEngine(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val clickId = soundPool.load(context, R.raw.keypress_standard, 1)

    fun playKeyFeedback(type: KeyType, soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) {
            val rate = when (type) {
                KeyType.SPACE -> 0.88f
                KeyType.BACKSPACE -> 0.93f
                KeyType.ENTER -> 0.96f
                else -> 1.0f
            }
            soundPool.play(clickId, 0.85f, 0.85f, 2, 0, rate)
        }
        if (hapticEnabled) {
            vibrate(if (type == KeyType.CHAR) 10L else 15L)
        }
    }

    private fun vibrate(ms: Long) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }

    fun release() { soundPool.release() }
}
