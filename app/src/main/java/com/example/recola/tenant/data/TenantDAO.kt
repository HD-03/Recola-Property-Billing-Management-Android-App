package com.example.recola.tenant.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.recola.tenant.data.relations.TenantWithPropertyAndInvoices
import kotlinx.coroutines.flow.Flow
@Dao
interface TenantDAO {
    @Insert
    suspend fun insert(tenant: TenantEntity)

    @Delete
    suspend fun delete(tenant: TenantEntity)


    @Update
    suspend fun update(tenant: TenantEntity)

    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME)
    fun getAll(): Flow<List<TenantEntity>>

    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getTenantsForProperty(propertyId: Int): Flow<List<TenantEntity>>

    @Transaction
    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME)
    fun getAllWithProperty(): Flow<List<TenantWithPropertyAndInvoices>>

    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME + " WHERE tenantId = :id")
    fun getTenantById(id: Int): Flow<TenantEntity?>

    @Transaction
    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME + " WHERE propertyId = :propertyId")
    fun getTenantWithPropertyAndInvoices(propertyId: Int): Flow<TenantWithPropertyAndInvoices?>

    @Transaction
    @Query("SELECT * FROM " + TenantEntity.TABLE_NAME)
    fun getTenantsWithPropertyAndInvoices(): Flow<List<TenantWithPropertyAndInvoices>>
}