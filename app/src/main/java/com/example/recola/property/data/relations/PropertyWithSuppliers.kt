package com.example.recola.property.data.relations

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.UtilitySupplierEntity

data class PropertyWithSuppliers(
    @Embedded val property: PropertyEntity,
    @Relation(
        parentColumn = "propertyId",
        entityColumn = "utilitySupplierId",
        associateBy = androidx.room.Junction(
            value = PropertySupplierCrossRef::class,
            parentColumn = "propertyId",
            entityColumn = "utilitySupplierId"
        )
    )
    val suppliers: List<UtilitySupplierEntity>

)
