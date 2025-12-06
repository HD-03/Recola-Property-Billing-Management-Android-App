package com.example.recola.supplier.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(SupplierEntity.TABLE_NAME)
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val supplierId: Int,
    val name: String,
    val notes: String,
    val contactEmail: String
) {
    companion object {
        const val TABLE_NAME = "Supplier"
    }
}
