package com.example.recola.landlord.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(LandlordEntity.TABLE_NAME)
data class LandlordEntity(
    @PrimaryKey(true) val landlordId: Int = 0,
    val forename: String,
    val surname: String?,
    val emailAddress: String,
    val phoneNumber: String?,
) {
    companion object {
        const val TABLE_NAME = "Landlord"
    }
}