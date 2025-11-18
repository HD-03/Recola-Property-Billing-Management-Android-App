package com.example.recola.supplier.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
    @Insert
    suspend fun insertSupplier(supplier: SupplierEntity)

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Query("SELECT * FROM " + SupplierEntity.TABLE_NAME)
    fun getAll(): Flow<List<SupplierEntity>>

    @Insert
    suspend fun insertUtilitySupplier(utilitySupplier: UtilitySupplierEntity)

    @Transaction
    @Query("SELECT * FROM " + UtilitySupplierEntity.TABLE_NAME + " WHERE utility = :utility")
    fun getSuppliersByUtility(utility: Utility): Flow<List<UtilitySupplierEntity>>

    @Transaction
    @Query("SELECT * FROM " + UtilitySupplierEntity.TABLE_NAME + " WHERE supplierId = :supplierId")
    fun getUtilitiesBySupplier(supplierId: Int): Flow<List<UtilitySupplierEntity>>
}