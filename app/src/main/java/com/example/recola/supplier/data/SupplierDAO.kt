package com.example.recola.supplier.data

import androidx.room.*
import com.example.recola.supplier.data.relations.SupplierWithUtility
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDAO {

    // Return all suppliers with utility
    @Transaction
    @Query("SELECT * FROM ${SupplierEntity.TABLE_NAME}")
    fun getAllSuppliers(): Flow<List<SupplierWithUtility>>

    // Return suppliers filtered by utility
    @Transaction
    @Query("""
        SELECT * FROM ${SupplierEntity.TABLE_NAME}
        INNER JOIN ${UtilitySupplierEntity.TABLE_NAME}
        ON ${SupplierEntity.TABLE_NAME}.supplierId = ${UtilitySupplierEntity.TABLE_NAME}.supplierId
        WHERE ${UtilitySupplierEntity.TABLE_NAME}.utility = :utility
    """)
    fun getSuppliersByUtility(utility: Utility): Flow<List<SupplierWithUtility>>

    // Insert supplier
    @Insert
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    // Insert utility link
    @Insert
    suspend fun insertUtilityLink(link: UtilitySupplierEntity)

    // Delete supplier by ID
    @Query("DELETE FROM ${SupplierEntity.TABLE_NAME} WHERE supplierId = :id")
    suspend fun deleteSupplier(id: Int)

    // Delete all utility links for a supplier
    @Query("DELETE FROM ${UtilitySupplierEntity.TABLE_NAME} WHERE supplierId = :supplierId")
    suspend fun deleteUtilityLinksForSupplier(supplierId: Int)

    // Update supplier details
    @Query("""
        UPDATE ${SupplierEntity.TABLE_NAME}
        SET notes = :notes, contactEmail = :contact
        WHERE supplierId = :id
    """)
    suspend fun updateSupplierDetails(id: Int, notes: String, contact: String)

    // Get utilities for a supplier
    @Transaction
    @Query("SELECT * FROM ${UtilitySupplierEntity.TABLE_NAME} WHERE supplierId = :supplierId")
    fun getUtilitiesBySupplier(supplierId: Int): Flow<List<UtilitySupplierEntity>>
}
