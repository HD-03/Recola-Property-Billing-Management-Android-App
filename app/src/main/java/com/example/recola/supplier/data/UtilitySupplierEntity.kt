package com.example.recola.supplier.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(UtilitySupplierEntity.TABLE_NAME, foreignKeys = [
    ForeignKey(
        SupplierEntity::class,
        childColumns = ["supplierId"],
        parentColumns = ["supplierId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
    ],
    indices = [Index(value = ["utility", "supplierId"], unique = true)]
)
data class UtilitySupplierEntity(
    @PrimaryKey(true) val utilitySupplierId: Int,
    val utility: Utility,
    val supplierId: Int
) {
    companion object {
        const val TABLE_NAME = "UtilitySupplier"
    }
}
