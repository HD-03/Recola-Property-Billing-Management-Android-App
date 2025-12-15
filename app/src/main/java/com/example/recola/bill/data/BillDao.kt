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

    @Query("SELECT * FROM ${BillEntity.TABLE_NAME} ORDER BY dueDate ASC")
    fun getAll(): Flow<List<BillEntity>>

    @Transaction
    @Query("SELECT * FROM ${BillEntity.TABLE_NAME} ORDER BY dueDate ASC")
    fun getBillsWithPropertiesAndSuppliers(): Flow<List<BillWithPropertyAndTenantsAndSupplier>>

    @Transaction
    @Query("SELECT * FROM " + BillEntity.TABLE_NAME + " WHERE billId = :billId")
    fun getBillWithPropertyAndSupplier(billId: Int): Flow<BillWithPropertyAndTenantsAndSupplier?>

    @Query("SELECT * FROM ${InvoiceEntity.TABLE_NAME} ORDER BY dueDate ASC")
    fun getInvoicesWithTenant(): Flow<List<InvoiceWithTenantAndBillAndProperty>>

    @Insert
    suspend fun insertInvoice(invoiceEntity: InvoiceEntity)

    @Update
    suspend fun updateInvoice(invoiceEntity: InvoiceEntity)
}