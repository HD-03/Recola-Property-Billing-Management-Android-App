package com.example.recola.property

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.tenant.data.TenantEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PropertyDetailsViewModel(app: Application, propertyId: Int) : AndroidViewModel(app) {

    val showAddTenantDialog = MutableStateFlow(false)
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()
    val propertyWithSuppliersAndTenants = propertyDAO.getPropertyWithSuppliersAndTenants(propertyId).stateIn(viewModelScope,
        WhileSubscribed(5000), null)


    fun addTenant(propertyId: Int, forename: String, surname: String, email: String, notes: String?) {
        viewModelScope.launch {
            val tenant = TenantEntity(
                tenantId = 0,
                propertyId = propertyId,
                forename = forename,
                surname = surname,
                email = email,
                notes = notes
            )
            ReColaDatabase.getDB(getApplication()).TenantDAO().insert(tenant)
            showAddTenantDialog.value = false
        }
    }
}