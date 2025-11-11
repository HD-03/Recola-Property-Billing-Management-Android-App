package com.example.recola.property.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.property.PropertyEntity
import com.example.recola.tenant.TenantEntity

data class PropertyWithTenants(
    @Embedded val property: PropertyEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "propertyId"
    )
    val tenants: List<TenantEntity>
)
