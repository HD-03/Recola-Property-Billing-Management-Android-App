package com.example.recola.tenant.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.recola.property.data.PropertyEntity

@Entity(TenantEntity.TABLE_NAME, foreignKeys = [
    ForeignKey(
        entity = PropertyEntity::class,
        parentColumns = ["propertyId"],
        childColumns = ["propertyId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
])
data class TenantEntity(
    @PrimaryKey(autoGenerate = true) val tenantId: Int,
    val propertyId: Int?,
    val forename: String,
    val surname: String,
    val email: String,
    val notes: String?,
    var active: Boolean
) {
    companion object {
        const val TABLE_NAME = "Tenant"
    }
}