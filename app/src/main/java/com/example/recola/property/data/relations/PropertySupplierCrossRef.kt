package com.example.recola.property.data.relations

import androidx.room.Entity

@Entity(PropertySupplierCrossRef.TABLE_NAME, primaryKeys = ["utilitySupplierId", "propertyId"])
data class PropertySupplierCrossRef(
    val utilitySupplierId: Int,
    val propertyId: Int
) {
    companion object {
        const val TABLE_NAME = "PropertySupplier"
    }
}
