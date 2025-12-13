package com.example.recola.bill.data

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.SupplierEntity

data class BillWithPropertyAndSupplier(
    @Embedded val bill: BillEntity,

    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    ) val property: PropertyEntity,

    @Relation(
        parentColumn = "supplierId",
        entityColumn = "supplierId"
    ) val supplier: SupplierEntity
)
