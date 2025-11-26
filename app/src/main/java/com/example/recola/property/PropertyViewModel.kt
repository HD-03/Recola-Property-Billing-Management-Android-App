package com.example.recola.property

import android.app.Application
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.launch
import com.example.recola.property.data.PropertyDAO
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.PropertyWithComputedBills
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PropertiesViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDAO = ReColaDatabase.getDB(app).propertyDAO()

    var propertiesList = propertyDAO.getAll()
        private set

    fun addProperty() {
        // Temporary hardcoded property for testing
        val newProperty = PropertyEntity(
            0,
            "22 Highfield Road",
            "Sheffield",
            "S11 7PT",
            null,
            null
        )
        viewModelScope.launch {
            propertyDAO.insert(newProperty)
        }
        propertiesList = propertyDAO.getAll()
    }

    fun getFilteredProperties(searchQuery: String?, selectedFilter: String): Flow<List<PropertyWithComputedBills>> {
        return propertyDAO.getPropertiesWithComputedBills(searchQuery)
            .map { list ->
                when (selectedFilter) {
                    "Has Outstanding Bills" -> list.filter { it.hasOutstandingBills }
                    "Fully Paid" -> list.filter { !it.hasOutstandingBills }
                    else -> list
                }
            }
    }
}