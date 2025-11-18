package com.example.recola.property

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.stateIn

class PropertyDetailsViewModel(app: Application, propertyId: Int) : AndroidViewModel(app) {
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()
    val propertyWithTenants = propertyDAO.getPropertyWithTenants(propertyId).stateIn(viewModelScope,
        WhileSubscribed(5000), null)
}