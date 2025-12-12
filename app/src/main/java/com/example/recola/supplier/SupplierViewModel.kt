package com.example.recola.supplier

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.supplier.data.SupplierDAO
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.supplier.data.relations.SupplierWithUtility
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SupplierViewModel(app: Application) : AndroidViewModel(app) {

    private val dao: SupplierDAO = ReColaDatabase.getDB(app).SupplierDAO()

    private val _suppliers = MutableStateFlow<List<SupplierWithUtility>>(emptyList())
    val suppliers: StateFlow<List<SupplierWithUtility>> get() = _suppliers

    private val _currentFilter = MutableStateFlow<Utility?>(null)
    val currentFilter: StateFlow<Utility?> get() = _currentFilter

    init {
        loadAllSuppliers()
    }

    private fun loadAllSuppliers() {
        viewModelScope.launch {
            dao.getAllSuppliers().collect { list ->
                _suppliers.value = list
            }
        }
    }

    fun setFilter(utility: Utility?) {
        _currentFilter.value = utility

        viewModelScope.launch {
            if (utility == null) {
                dao.getAllSuppliers().collect { list ->
                    _suppliers.value = list
                }
            } else {
                dao.getSuppliersByUtility(utility).collect { list ->
                    _suppliers.value = list
                }
            }
        }
    }

    fun addSupplier(name: String, notes: String, contactEmail: String, utilities: List<Utility>) {
        if (utilities.isEmpty()) return

        viewModelScope.launch {
            val newId = dao.insertSupplier(
                SupplierEntity(
                    supplierId = 0,
                    name = name,
                    notes = notes,
                    contactEmail = contactEmail
                )
            ).toInt()

            utilities.forEach { utility ->
                dao.insertUtilityLink(
                    UtilitySupplierEntity(
                        utilitySupplierId = 0,
                        utility = utility,
                        supplierId = newId
                    )
                )
            }
        }
    }

    fun deleteSupplier(id: Int) {
        viewModelScope.launch {
            dao.deleteSupplier(id)
        }
    }

    fun updateSupplierDetails(id: Int, notes: String, contactEmail: String, utilities: List<Utility>) {
        viewModelScope.launch {
            dao.updateSupplierDetails(id, notes, contactEmail)
            dao.deleteUtilityLinksForSupplier(id)
            utilities.forEach { utility ->
                dao.insertUtilityLink(
                    UtilitySupplierEntity(
                        utilitySupplierId = 0,
                        utility = utility,
                        supplierId = id
                    )
                )
            }
        }
    }
}
