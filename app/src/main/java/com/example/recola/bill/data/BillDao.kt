package com.example.recola.bill.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.recola.bill.data.relations.BillWithPropertyAndTenantsAndSupplier
import com.example.recola.bill.data.relations.InvoiceWithTenantAndBillAndProperty
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Insert
    suspend fun insert(bill: BillEntity)

    @Update
    suspend fun update(bill: BillEntity)

    @Query("SELECT * FROM " + BillEntity.TABLE_NAME)
    fun getAll(): Flow<List<BillEntity>>

    @Transaction
    @Query("SELECT * FROM " + BillEntity.TABLE_NAME)
    fun getBillsWithPropertiesAndSuppliers(): Flow<List<BillWithPropertyAndTenantsAndSupplier>>

    @Transaction
    @Query("SELECT * FROM " + BillEntity.TABLE_NAME + " WHERE billId = :billId")
    fun getBillWithPropertyAndSupplier(billId: Int): Flow<BillWithPropertyAndTenantsAndSupplier?>

    @Query("""
    SELECT b.* FROM ${BillEntity.TABLE_NAME} AS b
    INNER JOIN ${BillPaymentEntity.TABLE_NAME} AS bp
        ON b.billId = bp.billId
    WHERE bp.tenantId = :tenantId
""")
    fun getBillsForTenant(tenantId: Int): Flow<List<BillEntity>>


    @Query("SELECT * FROM " + InvoiceEntity.TABLE_NAME)
    fun getInvoicesWithTenant(): Flow<List<InvoiceWithTenantAndBillAndProperty>>

    @Insert
    suspend fun insertInvoice(invoiceEntity: InvoiceEntity)

    @Update
    suspend fun updateInvoice(invoiceEntity: InvoiceEntity)
}