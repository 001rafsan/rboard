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
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val standardId = soundPool.load(context, R.raw.keypress_standard, 1)
    private val deleteId = soundPool.load(context, R.raw.keypress_delete, 1)
    private val returnId = soundPool.load(context, R.raw.keypress_return, 1)
    private val spaceId = soundPool.load(context, R.raw.keypress_spacebar, 1)

    fun playKeyFeedback(type: KeyType, soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled) {
            val sid = when (type) {
                KeyType.BACKSPACE -> deleteId
                KeyType.ENTER -> returnId
                KeyType.SPACE -> spaceId
                else -> standardId
            }
            soundPool.play(sid, 0.7f, 0.7f, 1, 0, 1.0f)
        }
        if (hapticEnabled) {
            vibrate(if (type == KeyType.CHAR) 12L else 18L)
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

    fun release() {
        soundPool.release()
    }
}
