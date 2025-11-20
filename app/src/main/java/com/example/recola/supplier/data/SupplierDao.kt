package com.example.recola.supplier.data

import androidx.room.*
import com.example.recola.supplier.data.relations.SupplierWithUtility
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDAO {

    //getting all suppliers with the utility
    @Transaction
    @Query("SELECT * FROM Supplier")
    fun getAllSuppliers(): Flow<List<SupplierWithUtility>>

    //filtering by utility
    @Transaction
    @Query("""
        SELECT * FROM Supplier 
        INNER JOIN UtilitySupplier 
        ON Supplier.supplierId = UtilitySupplier.supplierId
        WHERE UtilitySupplier.utility = :utility
    """)
    fun getSuppliersByUtility(utility: Utility): Flow<List<SupplierWithUtility>>

    // adding supplier
    @Insert
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Query("DELETE FROM Supplier WHERE supplierId = :id")
    suspend fun deleteSupplier(id: Int)


    // add supplier and the utility link
    @Insert
    suspend fun insertUtilityLink(link: UtilitySupplierEntity)

    // updating the description and contact email
    @Query("""
        UPDATE Supplier 
        SET notes = :notes, contactEmail = :contact
        WHERE supplierId = :id
    """)
    suspend fun updateSupplierDetails(id: Int, notes: String, contact: String)
}
