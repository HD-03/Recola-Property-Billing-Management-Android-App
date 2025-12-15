package com.example.recola.tenant

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.data.relations.TenantWithPropertyAndInvoices
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import java.time.LocalDate


class TenantViewModel(app: Application) : AndroidViewModel(app) {
    private val tenantDAO = ReColaDatabase.Companion.getDB(app).TenantDAO()
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()


    private val searchQuery = MutableStateFlow("")
    private val propertyFilter = MutableStateFlow<Int?>(null)
    val currentPropertyFilter = propertyFilter.asStateFlow()

    var selectedInvoiceFilter = MutableStateFlow("All")

    private val allTenantsFlow = tenantDAO.getTenantsWithPropertyAndInvoices()

    val filteredTenants: Flow<List<TenantWithPropertyAndInvoices>> =
        combine(allTenantsFlow, searchQuery, propertyFilter, selectedInvoiceFilter) { tenants, query, filterId, invoiceFilter ->
            tenants.filter { t ->
                val matchesSearch =
                    query.isBlank() ||
                            t.tenant.forename.contains(query, true) ||
                            t.tenant.surname.contains(query, true) ||
                            t.tenant.email.contains(query, true)

                val matchesProperty =
                    filterId == null || t.tenant.propertyId == filterId

                val matchesInvoiceFilter = when (invoiceFilter) {
                    "All" -> true
                    "Outstanding" -> (t.invoices.any { !it.invoice.isPaid })
                    "Overdue" -> (t.invoices.any {
                        !it.invoice.isPaid && it.invoice.dueDate.isBefore(
                            LocalDate.now()
                        )
                    })
                    else -> true
                }
                matchesSearch && matchesProperty && matchesInvoiceFilter
            }
        }
    fun setSearchQuery(q: String) {
        searchQuery.value = q
    }
    fun setPropertyFilter(id: Int?) {
        propertyFilter.value = id
    }
    val allProperties = propertyDAO.getAll()

    val allTenants: Flow<List<TenantWithPropertyAndInvoices>> =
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
        notes: String?,

    ) {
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
            tenantDAO.insert(tenant)
        }
    }

    fun getTenantById(id: Int): Flow<TenantEntity?> {
        return tenantDAO.getTenantById(id)
    }
}