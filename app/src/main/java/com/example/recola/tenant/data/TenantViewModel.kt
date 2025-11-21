package com.example.recola.tenant.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.flow.Flow

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDAO = ReColaDatabase.getDB(app).TenantDao()

    fun getTenantsForProperty(propertyId: Int): Flow<List<TenantEntity>> {
        return tenantDAO.getTenantsForProperty(propertyId)
    }
}


