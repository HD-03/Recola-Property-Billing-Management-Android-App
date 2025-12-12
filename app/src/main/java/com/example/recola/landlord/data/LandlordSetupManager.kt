package com.example.recola.landlord.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.landlordSetupDataStore : DataStore<Preferences> by preferencesDataStore(name="setup_prefs")

class LandlordSetupManager(context: Context) {
    private val dataStore = context.landlordSetupDataStore

    companion object {
        val landlordSetupCompleteKey = booleanPreferencesKey("landlord_setup_complete_key")
    }

    suspend fun saveLandlordComplete() {
        dataStore.edit { prefs ->
            prefs[landlordSetupCompleteKey] = true
        }
    }

    fun getLandlordComplete(): Flow<Boolean> {
        return dataStore.data.catch {
            exception ->
            if (exception is IOException)
                emit(emptyPreferences())
            else
                throw exception
        }.map { prefs ->
            val landlordSetupComplete = prefs[landlordSetupCompleteKey] ?: false
            landlordSetupComplete
        }
    }
}