package com.rboard.ime.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.rboard.ime.R
import com.rboard.ime.engine.KeyType

class SoundHapticEngine(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val clickId = soundPool.load(context, R.raw.keypress_standard, 1)

    fun playKeyFeedback(type: KeyType, soundEnabled: Boolean, hapticEnabled: Boolean, view: View? = null) {
        if (soundEnabled) {
            val rate = when (type) {
                KeyType.SPACE -> 0.88f
                KeyType.BACKSPACE -> 0.93f
                KeyType.ENTER -> 0.96f
                else -> 1.02f
            }
            soundPool.play(clickId, 0.90f, 0.90f, 2, 0, rate)
        }
        if (hapticEnabled) {
            vibrate(if (type == KeyType.CHAR) 18L else 24L, view)
        }
    }

    private fun vibrate(ms: Long, view: View?) {
        @Suppress("DEPRECATION")
        view?.performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build()
            vibrator.vibrate(VibrationEffect.createOneShot(ms, 185), attrs)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, 185))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }

    fun release() { soundPool.release() }
}
