package com.example.recola.property.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.bill.data.BillEntity
import com.example.recola.property.data.PropertyEntity

data class PropertyWithBills(
    @Embedded val property: PropertyEntity,

    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    )
    val bills: List<BillEntity>
)
