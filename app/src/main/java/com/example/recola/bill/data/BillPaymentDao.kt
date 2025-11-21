package com.example.recola.bill.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update

@Dao
interface BillPaymentDao {
    @Insert
    suspend fun insert(billPayment: BillPaymentEntity)

    @Update
    suspend fun update(billPayment: BillPaymentEntity)
}