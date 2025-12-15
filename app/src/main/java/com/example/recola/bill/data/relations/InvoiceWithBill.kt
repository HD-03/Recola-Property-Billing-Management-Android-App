package com.example.recola.bill.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.InvoiceEntity

data class InvoiceWithBill(
    @Embedded val invoice: InvoiceEntity,

    @Relation(
        parentColumn = "billId",
        entityColumn = "billId"
    )
    val bill: BillEntity
)
