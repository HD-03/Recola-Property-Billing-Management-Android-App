package com.example.recola.bill

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.bill.data.relations.BillWithPropertyAndTenantsAndSupplier
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AddInvoiceViewModel(app: Application, billId: Int) : AndroidViewModel(app) {
    private val billDAO = ReColaDatabase.getDB(app).BillDao()
    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()

    val bill = billDAO.getBillWithPropertyAndSupplier(billId).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    fun getRemainingInvoiceValue(billWithPropertyAndTenantsAndSupplier: BillWithPropertyAndTenantsAndSupplier): Double {
        var remainingAmount = billWithPropertyAndTenantsAndSupplier.bill.amount
        billWithPropertyAndTenantsAndSupplier.invoices.forEach { invoice ->
            remainingAmount -= invoice.amount
        }
        return remainingAmount
    }

    fun addInvoice(
        tenantId: Int,
        billId: Int,
        amount: Double,
        isPaid: Boolean,
        dueDate: LocalDate,
        notes: String?
    ) {
        val newInvoice = InvoiceEntity(
            invoiceId = 0,
            billId = billId,
            tenantId = tenantId,
            amount = amount,
            isPaid = isPaid,
            dueDate = dueDate,
            notes = notes
        )
        viewModelScope.launch {
            billDAO.insertInvoice(newInvoice)
        }
    }
}