package com.example.recola.supplier.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.UtilitySupplierEntity

data class SupplierWithUtility(
    @Embedded val supplier: SupplierEntity,
    @Relation(
        parentColumn = "supplierId",
        entityColumn = "supplierId"
    )
    val utilities: List<UtilitySupplierEntity>
)