package com.example.recola.tenant

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.data.relations.TenantWithProperty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDAO = ReColaDatabase.Companion.getDB(app).TenantDao()
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()

    fun getTenantsForProperty(propertyId: Int): Flow<List<TenantEntity>> {
        return tenantDAO.getTenantsForProperty(propertyId)
    }

    val allProperties = propertyDAO.getAll()

    val allTenants: Flow<List<TenantWithProperty>> =
        tenantDAO.getAllWithProperty()

    fun deleteTenant(entity: TenantEntity) {
        viewModelScope.launch {
            tenantDAO.delete(entity)
        }
    }

    fun updateTenant(entity: TenantEntity) {
        viewModelScope.launch {
            tenantDAO.update(entity)
        }
    }


    fun addTenant(
        propertyId: Int?,
        forename: String,
        surname: String,
        email: String,
        notes: String?
    ) {
        viewModelScope.launch {
            val tenant = TenantEntity(
                tenantId = 0,
                propertyId = propertyId ?: 0,
                forename = forename,
                surname = surname,
                email = email,
                notes = notes
            )
            tenantDAO.insert(tenant)
        }
    }
}