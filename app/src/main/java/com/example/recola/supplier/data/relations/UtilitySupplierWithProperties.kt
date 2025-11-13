package com.example.recola.supplier.data.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertySupplierCrossRef
import com.example.recola.supplier.data.UtilitySupplierEntity

data class UtilitySupplierWithProperties(
    @Embedded val utilitySuppler: UtilitySupplierEntity,
    @Relation(
        parentColumn = "utilitySupplierId",
        entityColumn = "propertyId",
        associateBy = Junction(PropertySupplierCrossRef::class)
    )
    val properties: List<PropertyEntity>
)
