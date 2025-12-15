package com.example.recola.contact

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlin.collections.emptyList

class ContactViewModel(app: Application, tenantId: Int) : AndroidViewModel(app) {
    val tenantDao = ReColaDatabase.getDB(app).TenantDAO()
    val landlordDao = ReColaDatabase.getDB(app).LandlordDAO()

    val tenantWithInvoices = tenantDao.getTenantWithPropertyAndInvoices(tenantId).stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val landlord = landlordDao.get().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )
}