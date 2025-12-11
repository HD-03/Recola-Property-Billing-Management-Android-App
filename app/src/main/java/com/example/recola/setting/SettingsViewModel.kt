package com.example.recola.setting

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val manager = SettingsManager(app)

    val soundEnabled: StateFlow<Boolean> = manager.soundEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val vibrationEnabled: StateFlow<Boolean> = manager.vibrationEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val volumeLevel: StateFlow<Float> = manager.volumeLevelFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.7f)

    val darkMode: StateFlow<Boolean> = manager.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val highContrast: StateFlow<Boolean> = manager.highContrastFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val textScale: StateFlow<Float> = manager.textScaleFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 1f)

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { manager.setSoundEnabled(enabled) }
    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch { manager.setVibrationEnabled(enabled) }
    fun setVolumeLevel(level: Float) = viewModelScope.launch { manager.setVolumeLevel(level) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { manager.setDarkMode(enabled) }
    fun setHighContrast(enabled: Boolean) = viewModelScope.launch { manager.setHighContrast(enabled) }
    fun setTextScale(scale: Float) = viewModelScope.launch { manager.setTextScale(scale) }
}
