package com.example.recola.property

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertyWithTenants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PropertyViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()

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

    fun insertProperty(property: PropertyEntity) {
        viewModelScope.launch {
            propertyDAO.insert(property)
        }
        propertiesList = propertyDAO.getAll()
    }

    fun getPropertyWithTenants(propertyId: Int): Flow<PropertyWithTenants?> {
        return propertyDAO.getPropertyWithTenants(propertyId)
    }
}