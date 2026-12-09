package com.rboard.ime.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.rboardDataStore by preferencesDataStore(name = "rboard_prefs")

enum class TapAnimationMode(val title: String) {
    PARTICLE_BURST("Particle"),
    RADAR_WAVE("Radar"),
    CONSTELLATION_WEB("Constellation"),
    NONE("None")
}

enum class RBoardThemePreset(val title: String, val category: String) {
    RBOARD_PURPLE("RBoard Purple", "Special"),
    PURPLE_GLASS("Purple Glass", "Special"),
    ORBIT_CLASSIC("Orbit Matte", "Special"),
    BAMBOOSA("Bamboosa", "Special"),
    AMOLED_OBSIDIAN("AMOLED Dark", "Regular"),
    LIGHT_LILAC("Light Lilac", "Regular")
}

data class RBoardSettings(
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val showNumberRow: Boolean = false,
    val avroEnabled: Boolean = true,
    val jatiyoEnabled: Boolean = false,
    val probhatEnabled: Boolean = false,
    val incognitoMode: Boolean = false,
    val doubleSpacePeriod: Boolean = true,
    val tapAnimation: TapAnimationMode = TapAnimationMode.PARTICLE_BURST,
    val themePreset: RBoardThemePreset = RBoardThemePreset.PURPLE_GLASS,
    val keyAlpha: Float = 0.78f
)

object RBoardPrefs {
    private val KEY_SOUND = booleanPreferencesKey("sound_enabled")
    private val KEY_HAPTIC = booleanPreferencesKey("haptic_enabled")
    private val KEY_NUMBER_ROW = booleanPreferencesKey("number_row")
    private val KEY_AVRO = booleanPreferencesKey("avro_enabled")
    private val KEY_JATIYO = booleanPreferencesKey("jatiyo_enabled")
    private val KEY_PROBHAT = booleanPreferencesKey("probhat_enabled")
    private val KEY_INCOGNITO = booleanPreferencesKey("incognito_mode")
    private val KEY_DOUBLE_SPACE = booleanPreferencesKey("double_space_period")
    private val KEY_TAP_ANIM = stringPreferencesKey("tap_animation")
    private val KEY_THEME = stringPreferencesKey("theme_preset")
    private val KEY_ALPHA = floatPreferencesKey("key_alpha")

    fun observe(context: Context): Flow<RBoardSettings> = context.rboardDataStore.data.map { p ->
        RBoardSettings(
            soundEnabled = p[KEY_SOUND] ?: true,
            hapticEnabled = p[KEY_HAPTIC] ?: true,
            showNumberRow = p[KEY_NUMBER_ROW] ?: false,
            avroEnabled = p[KEY_AVRO] ?: true,
            jatiyoEnabled = p[KEY_JATIYO] ?: false,
            probhatEnabled = p[KEY_PROBHAT] ?: false,
            incognitoMode = p[KEY_INCOGNITO] ?: false,
            doubleSpacePeriod = p[KEY_DOUBLE_SPACE] ?: true,
            tapAnimation = runCatching { TapAnimationMode.valueOf(p[KEY_TAP_ANIM] ?: TapAnimationMode.PARTICLE_BURST.name) }.getOrDefault(TapAnimationMode.PARTICLE_BURST),
            themePreset = runCatching { RBoardThemePreset.valueOf(p[KEY_THEME] ?: RBoardThemePreset.PURPLE_GLASS.name) }.getOrDefault(RBoardThemePreset.PURPLE_GLASS),
            keyAlpha = p[KEY_ALPHA] ?: 0.78f
        )
    }

    suspend fun updateBoolean(context: Context, keyName: String, value: Boolean) {
        context.rboardDataStore.edit { it[booleanPreferencesKey(keyName)] = value }
    }
    suspend fun setTapAnimation(context: Context, mode: TapAnimationMode) {
        context.rboardDataStore.edit { it[KEY_TAP_ANIM] = mode.name }
    }
    suspend fun setTheme(context: Context, preset: RBoardThemePreset) {
        context.rboardDataStore.edit { it[KEY_THEME] = preset.name }
    }
    suspend fun setKeyAlpha(context: Context, alpha: Float) {
        context.rboardDataStore.edit { it[KEY_ALPHA] = alpha.coerceIn(0.35f, 1.0f) }
    }
}
