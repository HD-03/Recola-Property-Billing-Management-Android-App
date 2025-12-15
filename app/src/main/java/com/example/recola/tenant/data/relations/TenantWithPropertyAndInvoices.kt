package com.example.recola.tenant.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.bill.data.relations.InvoiceWithBill
import com.example.recola.bill.data.relations.InvoiceWithTenantAndBillAndProperty
import com.example.recola.property.data.PropertyEntity
import com.example.recola.tenant.data.TenantEntity

data class TenantWithPropertyAndInvoices(
    @Embedded val tenant: TenantEntity,
    @Relation(
        parentColumn = "propertyId",
        entityColumn = "propertyId"
    )
    val property: PropertyEntity?,

    @Relation(
        parentColumn = "tenantId",
        entityColumn = "tenantId",
        entity = InvoiceEntity::class
    )
    val invoices: List<InvoiceWithBill>
)