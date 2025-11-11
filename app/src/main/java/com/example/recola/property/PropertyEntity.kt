package com.example.recola.property

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(PropertyEntity.TABLE_NAME)
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int,

    val addressLine1: String,
    val addressLine2: String?,
    val postcode: String,
    val imagePath: String?,
    val notes: String?
) {
    companion object {
        const val TABLE_NAME = "Property"
    }
}