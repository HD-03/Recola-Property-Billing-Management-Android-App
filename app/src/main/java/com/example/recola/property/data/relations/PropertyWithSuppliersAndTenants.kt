package com.example.recola.property.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantEntity

data class PropertyWithSuppliersAndTenants(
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
    val suppliers: List<UtilitySupplierEntity>,

    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    )
    val tenants: List<TenantEntity>
)
