package com.example.recola.property.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(PropertyEntity.TABLE_NAME)
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val propertyId: Int,

    val addressLine1: String,
    val addressLine2: String?,
    val postcode: String,
    val imagePath: String?,
    val notes: String?,

    // These start as null; we fill them after geocoding
    val latitude: Double?,
    val longitude: Double?
) {
    companion object {
        const val TABLE_NAME = "Property"
    }
}