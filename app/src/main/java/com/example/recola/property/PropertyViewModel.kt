package com.example.recola.property

import android.app.Application
import android.location.Address
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertyWithTenants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PropertyViewModel(app: Application) : AndroidViewModel(app) {

    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()

    // Flow<List<PropertyEntity>> – used by list / map screens
    val propertiesList = propertyDAO.getAll()

    /**
     * Insert property with NULL latitude/longitude,
     * then geocode + update coordinates.
     */
    fun insertProperty(property: PropertyEntity) {
        viewModelScope.launch {

            // get generated ID
            val newId = propertyDAO.insert(property)

            //  Build full address string
            val fullAddress = fullAddressString(
                property.addressLine1,
                property.addressLine2,
                property.postcode
            )

            //  geocoding + DB update
            geocodeAndUpdateCoordinates(newId, fullAddress)
        }
    }

    /**
     * Build clean, geocoder-safe full address string.
     */
    fun fullAddressString(address1: String, address2: String?, postcode: String): String {
        val parts = mutableListOf<String>()

        parts.add(address1)

        if (!address2.isNullOrBlank()) {
            parts.add(address2)
        }

        parts.add(postcode)

        return parts.joinToString(", ")
    }

    /**
     * Uses modern async Geocoder API and updates DB with coordinates.
     */
    fun geocodeAndUpdateCoordinates(propertyId: Long, fullAddress: String) {
        val app = getApplication<Application>()
        val geocoder = Geocoder(app)

        geocoder.getFromLocationName(fullAddress, 1, object : Geocoder.GeocodeListener {

            override fun onGeocode(addresses: MutableList<Address>) {
                if (addresses.isEmpty()) return  // No results

                val addr = addresses[0]
                val lat = addr.latitude
                val lng = addr.longitude

                // Update DB on coroutine
                viewModelScope.launch {
                    propertyDAO.updateCoordinates(propertyId, lat, lng)
                }
            }

            override fun onError(errorMessage: String?) {
            }
        })
    }

    fun getDeviceLocation(onResult: (Double?, Double?) -> Unit){
        val service = GeoLocationService(getApplication())
        service.getCurrentLocation(onResult)
    }

    fun getPropertyWithTenants(propertyId: Int): Flow<PropertyWithTenants?> {
        return propertyDAO.getPropertyWithTenants(propertyId)
    }

    fun getPropertyById(id: Int): Flow<PropertyEntity?> {
        return propertyDAO.get(id)
    }
}