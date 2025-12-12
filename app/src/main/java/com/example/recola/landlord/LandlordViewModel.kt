package com.example.recola.landlord

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.landlord.data.LandlordEntity
import com.example.recola.landlord.data.LandlordSetupManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LandlordViewModel(app: Application) : AndroidViewModel(app) {
    private val landlordDAO = ReColaDatabase.getDB(app).LandlordDAO()

    val landlord: Flow<LandlordEntity?> = landlordDAO.get()

    val landlordSetupManager = LandlordSetupManager(app)
    val getLandlordComplete = landlordSetupManager.getLandlordComplete()

    fun saveLandlordComplete() {
        viewModelScope.launch {
            landlordSetupManager.saveLandlordComplete()
        }
    }

    fun saveLandlord(
        forename: String,
        surname: String,
        email: String,
        phone: String,
        website: String,
        bankAccountNumber: String,
        bankSortCode: String
    ) {
        viewModelScope.launch {
            val existingLandlord = landlordDAO.getOnce()

            if (existingLandlord == null) {
                landlordDAO.insert(
                    LandlordEntity(
                        landlordId = 0,
                        forename = forename,
                        surname = surname,
                        emailAddress = email,
                        phoneNumber = phone,
                        website = website,
                        bankAccountNumber = bankAccountNumber,
                        bankSortCode = bankSortCode
                    )
                )
            } else {
                landlordDAO.update(
                    existingLandlord.copy(
                        forename = forename,
                        surname = surname,
                        emailAddress = email,
                        phoneNumber = phone,
                        website = website,
                        bankAccountNumber = bankAccountNumber,
                        bankSortCode = bankSortCode
                    )
                )
            }
        }
    }
}