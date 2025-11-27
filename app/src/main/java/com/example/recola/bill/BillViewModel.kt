package com.example.recola.bill

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.recola.bill.data.BillEntity
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.flow.Flow

class BillViewModel(app: Application) : AndroidViewModel(app) {
    private val billDAO = ReColaDatabase.Companion.getDB(app).BillDao()

    fun getBillsForTenant(tenantId: Int): Flow<List<BillEntity>> {
        return billDAO.getBillsForTenant(tenantId)
    }
}