package com.example.recola.property.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.tenant.data.TenantEntity

data class PropertyWithTenants(
    @Embedded val property: PropertyEntity,
    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    )
    val tenants: List<TenantEntity>
)
