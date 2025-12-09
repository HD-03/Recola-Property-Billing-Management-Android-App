package com.example.recola.setting

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "app_settings")

class SettingsManager(private val context: Context) {

    private val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    private val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    private val VOLUME_LEVEL = floatPreferencesKey("volume_level")
    private val DARK_MODE = booleanPreferencesKey("dark_mode")
    private val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
    private val TEXT_SCALE = floatPreferencesKey("text_scale")

    val soundEnabledFlow: Flow<Boolean> = context.dataStore.data
        .map { it[SOUND_ENABLED] ?: true }

    val vibrationEnabledFlow: Flow<Boolean> = context.dataStore.data
        .map { it[VIBRATION_ENABLED] ?: false }

    val volumeLevelFlow: Flow<Float> = context.dataStore.data
        .map { it[VOLUME_LEVEL] ?: 0.7f }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { it[DARK_MODE] ?: false }

    val highContrastFlow: Flow<Boolean> = context.dataStore.data
        .map { it[HIGH_CONTRAST] ?: false }

    val textScaleFlow: Flow<Float> = context.dataStore.data
        .map { it[TEXT_SCALE] ?: 1f }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[VIBRATION_ENABLED] = enabled }
    }

    suspend fun setVolumeLevel(level: Float) {
        context.dataStore.edit { it[VOLUME_LEVEL] = level }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[HIGH_CONTRAST] = enabled }
    }

    suspend fun setTextScale(scale: Float) {
        context.dataStore.edit { it[TEXT_SCALE] = scale }
    }
}
