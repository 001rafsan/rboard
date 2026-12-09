package com.rboard.ime.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.rboardDataStore by preferencesDataStore(name = "rboard_prefs")

enum class TapAnimationMode(val title: String) {
    CONSTELLATION_WEB("Constellation Web"),
    PARTICLE_BURST("Particle Burst"),
    RADAR_WAVE("Radar Wave"),
    NONE("None")
}

data class RBoardSettings(
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val showNumberRow: Boolean = false,
    val avroEnabled: Boolean = true,
    val jatiyoEnabled: Boolean = false,
    val probhatEnabled: Boolean = false,
    val incognitoMode: Boolean = false,
    val tapAnimation: TapAnimationMode = TapAnimationMode.PARTICLE_BURST
)

object RBoardPrefs {
    private val KEY_SOUND = booleanPreferencesKey("sound_enabled")
    private val KEY_HAPTIC = booleanPreferencesKey("haptic_enabled")
    private val KEY_NUMBER_ROW = booleanPreferencesKey("number_row")
    private val KEY_AVRO = booleanPreferencesKey("avro_enabled")
    private val KEY_JATIYO = booleanPreferencesKey("jatiyo_enabled")
    private val KEY_PROBHAT = booleanPreferencesKey("probhat_enabled")
    private val KEY_INCOGNITO = booleanPreferencesKey("incognito_mode")
    private val KEY_TAP_ANIM = stringPreferencesKey("tap_animation")

    fun observe(context: Context): Flow<RBoardSettings> = context.rboardDataStore.data.map { p ->
        RBoardSettings(
            soundEnabled = p[KEY_SOUND] ?: true,
            hapticEnabled = p[KEY_HAPTIC] ?: true,
            showNumberRow = p[KEY_NUMBER_ROW] ?: false,
            avroEnabled = p[KEY_AVRO] ?: true,
            jatiyoEnabled = p[KEY_JATIYO] ?: false,
            probhatEnabled = p[KEY_PROBHAT] ?: false,
            incognitoMode = p[KEY_INCOGNITO] ?: false,
            tapAnimation = runCatching {
                TapAnimationMode.valueOf(p[KEY_TAP_ANIM] ?: TapAnimationMode.PARTICLE_BURST.name)
            }.getOrDefault(TapAnimationMode.PARTICLE_BURST)
        )
    }

    suspend fun updateBoolean(context: Context, keyName: String, value: Boolean) {
        val key = booleanPreferencesKey(keyName)
        context.rboardDataStore.edit { it[key] = value }
    }

    suspend fun setTapAnimation(context: Context, mode: TapAnimationMode) {
        context.rboardDataStore.edit { it[KEY_TAP_ANIM] = mode.name }
    }
}
