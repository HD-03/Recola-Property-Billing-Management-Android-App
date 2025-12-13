package com.example.recola.property.data

data class PropertyWithComputedBills(
    val propertyId: Int,
    val addressLine1: String,
    val addressLine2: String?,
    val postcode: String?,
    val imagePath: String?,
    val notes: String?,
    val hasOutstandingBills: Boolean,
    val latitude: Double?,
    val longitude: Double?,
)