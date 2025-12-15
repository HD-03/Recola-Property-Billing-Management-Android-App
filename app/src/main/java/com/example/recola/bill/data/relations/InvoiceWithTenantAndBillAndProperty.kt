package com.example.recola.bill.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.tenant.data.TenantEntity

data class InvoiceWithTenantAndBillAndProperty(
    @Embedded val invoice: InvoiceEntity,

    @Relation(
        parentColumn = "tenantId",
        entityColumn = "tenantId",
    )
    val tenant: TenantEntity,

    @Relation(
        parentColumn = "billId",
        entityColumn = "billId",
        entity = BillEntity::class
    )
    val billWithProperty: BillWithPropertyAndTenantsAndSupplier
)
