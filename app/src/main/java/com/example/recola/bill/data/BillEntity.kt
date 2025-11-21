package com.example.recola.bill.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import java.util.Date

@Entity(BillEntity.TABLE_NAME, foreignKeys = [
    ForeignKey(
        entity = PropertyEntity::class,
        parentColumns = ["propertyId"],
        childColumns = ["propertyId"],
        onDelete = ForeignKey.Companion.CASCADE
    ),
    ForeignKey(
        entity = SupplierEntity::class,
        parentColumns = ["supplierId"],
        childColumns = ["supplierId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
])
data class BillEntity(
    @PrimaryKey(true) val billId: Int,
    val propertyId: Int,
    val supplierId: Int,
    val utility: Utility,
    val amount: Double,
    // Will need to be converted from some data format, Room provides no direct way of storing dates
    val reminderDate: String,
    val imagePath: String?,
    val notes: String?
) {
    companion object {
        const val TABLE_NAME = "Bill"
    }
}
