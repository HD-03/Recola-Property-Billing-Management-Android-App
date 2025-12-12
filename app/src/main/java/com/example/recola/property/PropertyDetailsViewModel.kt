package com.example.recola.property

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.example.recola.property.data.PropertyEntity
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.supplier.data.Utility
import com.example.recola.tenant.data.TenantEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.recola.property.data.relations.PropertySupplierCrossRef

class PropertyDetailsViewModel(app: Application, private val propertyId: Int) : AndroidViewModel(app) {

    val showAddTenantDialog = MutableStateFlow(false)
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()
    val propertyWithSuppliersAndTenants = propertyDAO.getPropertyWithSuppliersAndTenants(propertyId).map {
        pw -> pw?.copy(tenants = pw.tenants.filter { t -> t.active })  }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val allSuppliers = ReColaDatabase.getDB(app).SupplierDAO().getAllSuppliers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val utilitySelections = MutableStateFlow<Map<Utility, Int?>>(emptyMap())
    val showEditSuppliersDialog = MutableStateFlow(false)
    init {
        viewModelScope.launch {
            propertyWithSuppliersAndTenants.collect { propertyData ->
                if (propertyData != null) {
                    val currentSelections = propertyData.suppliers.associate {
                        it.utility to it.utilitySupplierId
                    }
                    val allUtilities = Utility.entries.associateWith { utility ->
                        currentSelections[utility]
                    }
                    utilitySelections.value = allUtilities
                }
            }
        }
    }

    fun addTenant(propertyId: Int, forename: String, surname: String, email: String, notes: String?) {
        viewModelScope.launch {
            val tenant = TenantEntity(
                tenantId = 0,
                propertyId = propertyId,
                forename = forename,
                surname = surname,
                email = email,
                notes = notes,
                active = true
            )
            ReColaDatabase.getDB(getApplication()).TenantDAO().insert(tenant)
            showAddTenantDialog.value = false
        }
    }
    fun updateUtilitySelection(utility: Utility, utilitySupplierId: Int?) {
        utilitySelections.value = utilitySelections.value.toMutableMap().apply {
            put(utility, utilitySupplierId)
        }
    }

    fun updatePropertyNotes(property: PropertyEntity, newNotes: String) {
        viewModelScope.launch {
            val updatedProperty = property.copy(notes = newNotes)
            propertyDAO.update(updatedProperty)
        }
    }
    fun saveUtilitySuppliers() {
        viewModelScope.launch {
            val db = ReColaDatabase.getDB(getApplication())

            propertyDAO.deletePropertySuppliers(propertyId)

            utilitySelections.value.forEach { (utility, utilitySupplierId) ->
                if (utilitySupplierId != null) {
                    propertyDAO.insertPropertySupplier(
                        PropertySupplierCrossRef(
                            utilitySupplierId = utilitySupplierId,
                            propertyId = propertyId
                        )
                    )
                }
            }
        }
    }
    fun removeTenant(tenant: TenantEntity) {
        viewModelScope.launch {
            tenant.active = false
            ReColaDatabase.getDB(getApplication()).TenantDAO().update(tenant)
        }
    }
}