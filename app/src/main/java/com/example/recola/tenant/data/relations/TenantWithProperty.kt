package com.example.recola.tenant.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.tenant.data.TenantEntity

data class TenantWithProperty(
    @Embedded val tenant: TenantEntity,
    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    )
    val property: PropertyEntity?
)