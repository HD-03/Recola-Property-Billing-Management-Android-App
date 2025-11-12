package com.example.recola.tenant

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.recola.property.PropertyEntity

@Entity(TenantEntity.TABLE_NAME, foreignKeys = [
    ForeignKey(
        entity = PropertyEntity::class,
        parentColumns = ["id"],
        childColumns = ["propertyId"],
        onDelete = ForeignKey.CASCADE
    )
])
data class TenantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val propertyId: Int,
    val forename: String,
    val surname: String,
    val email: String,
    val notes: String?
) {
    companion object {
        const val TABLE_NAME = "Tenant"
    }
}