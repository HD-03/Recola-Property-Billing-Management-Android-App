package com.example.recola.bill.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = InvoiceEntity.TABLE_NAME, foreignKeys = [ForeignKey(
    entity = BillEntity::class,
    parentColumns = ["billId"],
    childColumns = ["billId"],
    onDelete = ForeignKey.CASCADE),
ForeignKey(
        entity = com.example.recola.tenant.data.TenantEntity::class,
        parentColumns = ["tenantId"],
        childColumns = ["tenantId"],
        onDelete = ForeignKey.CASCADE
    )])
data class InvoiceEntity(
    @PrimaryKey(true) val invoiceId: Int,
    val billId: Int,
    val tenantId: Int,
    val amount: Double,
    val isPaid: Boolean,
    val dueDate: LocalDate,
    val notes: String?
) {
    companion object {
        const val TABLE_NAME = "Invoice"
    }
}
