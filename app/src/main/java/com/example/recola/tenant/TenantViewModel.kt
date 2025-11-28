package com.example.recola.tenant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.recola.data.ReColaDatabase
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.data.relations.TenantWithProperty
import kotlinx.coroutines.flow.Flow

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDAO = ReColaDatabase.Companion.getDB(app).TenantDao()

    fun getTenantsForProperty(propertyId: Int): Flow<List<TenantEntity>> {
        return tenantDAO.getTenantsForProperty(propertyId)
    }

    val allTenants: Flow<List<TenantWithProperty>> =
        tenantDAO.getAllWithProperty()
}