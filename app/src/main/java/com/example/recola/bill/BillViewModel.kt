package com.example.recola.bill

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.SupplierEntity
import com.example.recola.supplier.data.Utility
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.data.relations.TenantWithPropertyAndInvoices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class BillViewModel(app: Application, tenantId: Int? = null) : AndroidViewModel(app) {
    private val billDAO = ReColaDatabase.Companion.getDB(app).BillDao()
    private val propertyDAO = ReColaDatabase.Companion.getDB(app).PropertyDAO()

    private val tenantDAO = ReColaDatabase.getDB(app).TenantDAO()


    val bills = billDAO.getBillsWithPropertiesAndSuppliers().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val allPropertiesWithSuppliers = propertyDAO.getPropertiesWithSuppliers().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val invoicesWithTenantAndBillAndProperty = billDAO.getInvoicesWithTenant().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val tenant = tenantDAO.getTenantWithPropertyAndInvoices(tenantId?: 0).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val tenants = tenantDAO.getAllWithProperty().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var selectedTenant = mutableStateOf<TenantWithPropertyAndInvoices?>(null)

    fun addBill(property: PropertyEntity, supplier: UtilitySupplierEntity, utility: Utility, amount: Double, dueDate: LocalDate, isPaid: Boolean, reminderDate: LocalDate, imagePath: String?, notes: String?) {
        val newBill = BillEntity(
            billId = 0,
            propertyId = property.propertyId,
            supplierId = supplier.supplierId,
            utility = utility,
            amount = amount,
            dueDate = dueDate,
            isPaid = isPaid,
            reminderDate = reminderDate,
            imagePath = imagePath,
            notes = notes
        )
        viewModelScope.launch {
            billDAO.insert(newBill)
        }
    }

    fun updateBill(bill: BillEntity) {
        viewModelScope.launch {
            billDAO.update(bill)
        }
    }

    fun updateInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            billDAO.updateInvoice(invoice)
        }
    }
}