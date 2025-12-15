package com.example.recola.bill.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertyWithTenants
import com.example.recola.supplier.data.SupplierEntity

data class BillWithPropertyAndTenantsAndSupplier(
    @Embedded val bill: BillEntity,

    @Relation(
        entity = PropertyEntity::class,
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    ) val property: PropertyWithTenants,

    @Relation(
        parentColumn = "supplierId",
        entityColumn = "supplierId"
    ) val supplier: SupplierEntity,

    @Relation(
        parentColumn = "billId",
        entityColumn = "billId"
    ) val invoices: List<InvoiceEntity>
)
