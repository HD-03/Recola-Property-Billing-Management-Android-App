package com.example.recola.tenant.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.recola.supplier.data.Utility

@Entity(TenantPaysplitEntity.TABLE_NAME, foreignKeys = [
    ForeignKey(
        entity = TenantEntity::class,
        parentColumns = ["tenantId"],
        childColumns = ["tenantId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
])
data class TenantPaysplitEntity(
    @PrimaryKey val tenantId: Int,
    @PrimaryKey val utility: Utility,
    val proportion: Double
) {
    companion object {
        const val TABLE_NAME = "TenantPaysplit"
    }
}