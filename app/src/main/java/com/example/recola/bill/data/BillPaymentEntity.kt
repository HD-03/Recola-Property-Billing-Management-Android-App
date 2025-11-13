package com.example.recola.bill.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.recola.tenant.data.TenantEntity
import java.util.Date

@Entity(BillPaymentEntity.TABLE_NAME, foreignKeys =
    [ForeignKey(
        entity = BillEntity::class,
        parentColumns = ["billId"],
        childColumns = ["billId"],
        onDelete = ForeignKey.Companion.CASCADE
    ),
    ForeignKey(
        entity = TenantEntity::class,
        parentColumns = ["tenantId"],
        childColumns = ["tenantId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
],
    primaryKeys = ["billId", "tenantId"])
data class BillPaymentEntity(
    val billId: Int,
    val tenantId: Int,
    val paid: Boolean,
    // Will need to be converted from some date format, Room provides no direct way of storing dates
    val paymentDate: String,
    val notes: String
    ) {
    companion object {
        const val TABLE_NAME = "BillPayment"
    }
}