package com.example.recola.property

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Address
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.mapLocation.LocalXYZMapRenderer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import android.util.Log
import com.example.recola.property.data.relations.PropertyWithBills
import com.google.android.gms.location.LocationServices
import kotlin.math.*


class PropertyViewModel(app: Application) : AndroidViewModel(app) {

    private val propertyDAO = ReColaDatabase.getDB(app).PropertyDAO()

    private val tenantDAO = ReColaDatabase.getDB(app).TenantDAO()

    // Flow<List<PropertyEntity>> – used by list / map screens
    val propertiesList = propertyDAO.getAll()
    val staticMap = MutableStateFlow<Bitmap?>(null)
    val zoom = 15

    val selectedLat = MutableStateFlow<Double?>(null)
    val selectedLng = MutableStateFlow<Double?>(null)

    val incomingAddress1 = MutableStateFlow<String?>(null)
    val incomingPostcode = MutableStateFlow<String?>(null)

    val deviceLat = MutableStateFlow<Double?>(null)

    val deviceLng = MutableStateFlow<Double?>(null)
    fun resetForNewProperty() {
        selectedLat.value = null
        selectedLng.value = null
        staticMap.value = null
    }

    /**
     * add property with null latitude/longitude,
     * then geocode  and then update coordinates.
     */
    fun insertProperty(property: PropertyEntity) {
        viewModelScope.launch {

            val lat = selectedLat.value
            val lng = selectedLng.value
            val propertyToInsert = if (lat != null && lng != null) {
                property.copy(latitude = lat, longitude = lng)
            } else {
                property
            }
            // get generated ID
            val newId = propertyDAO.insert(propertyToInsert)

            //  Build full address string
            val fullAddress = fullAddressString(
                property.addressLine1,
                property.addressLine2,
                property.postcode
            )

            //  geocoding + DB update
            if (lat == null || lng == null) {
                geocodeAndUpdateCoordinates(newId, fullAddress)
            }
        }
    }

    fun fullAddressString(address1: String, address2: String?, postcode: String): String {
        val parts = mutableListOf<String>()

        parts.add(address1)

        if (!address2.isNullOrBlank()) {
            parts.add(address2)
        }

        parts.add(postcode)

        return parts.joinToString(", ")
    }

    // uses Geocoder to get the latitude from the address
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

    fun updateSelectedCoords(lat: Double, lng: Double) {
        selectedLat.value = lat
        selectedLng.value = lng
    }

    fun setIncomingAddress(line1: String?, postcode: String?) {
        incomingAddress1.value = line1
        incomingPostcode.value = postcode
    }

    fun reverseGeocode(
        lat: Double, lng: Double, onResult: (String?, String?) -> Unit
    ) {
        val geocoder = Geocoder(getApplication())

        geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: MutableList<Address>) {
                if (addresses.isEmpty()) {
                    onResult(null, null)
                    return
                }

                val addr = addresses[0]

                val number = addr.subThoroughfare       // house number
                val street = addr.thoroughfare          // street name
                val postcode = addr.postalCode          // postcode

                // Combine into a clean line
                val addressLine1 = listOfNotNull(number, street).joinToString(" ")

                onResult(addressLine1, postcode)
            }

            override fun onError(errorMessage: String?) {
                onResult(null, null)
            }
        })
    }


    fun fetchDeviceLocation() {
        val client = LocationServices
            .getFusedLocationProviderClient(getApplication<Application>())

        try {
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    deviceLat.value = location.latitude
                    deviceLng.value = location.longitude

                    Log.d(
                        "DEVICE_LOC",
                        "LIVE lat=${location.latitude}, lng=${location.longitude}"
                    )
                } else {
                    Log.w("DEVICE_LOC", "Location is null")
                }
            }
        } catch (e: SecurityException) {
            Log.e("DEVICE_LOC", "Permission missing", e)
        }
    }


    fun euclideanDist(lat: Double, lng: Double, deviceLat: Double, deviceLng: Double): Double {
        return sqrt((lat - deviceLat).pow(2) + (lng - deviceLng).pow(2))
    }

    fun filterPropertyByDist(
        properties: List<PropertyWithBills>,
        deviceLat: Double?,
        deviceLng: Double?
    ): List<PropertyWithBills> {

        if (deviceLat == null || deviceLng == null) {
            Log.d("PROXIMITY", "Device location missing")
            return properties
        }

        return properties
            .filter { it.property.latitude != null && it.property.longitude != null }
            .sortedBy { item ->
                val distance = euclideanDist(
                    item.property.latitude!!,
                    item.property.longitude!!,
                    deviceLat,
                    deviceLng
                )

                Log.d(
                    "DISTANCE_CHECK",
                    "id=${item.property.propertyId} distance=$distance"
                )

                distance
            }
    }

    fun getPropertyById(id: Int): Flow<PropertyEntity?> {
        return propertyDAO.get(id)
    }

    fun deleteProperty(id: Int) {
        viewModelScope.launch {
            propertyDAO.deleteProperty(id)
        }
    }

    fun loadStaticMap(context: Context, lat: Double?, lng: Double?) {
        if (lat == null || lng == null) return

        viewModelScope.launch {
            val pin = BitmapFactory.decodeResource(
                context.resources,
                android.R.drawable.ic_menu_mylocation
            )
            staticMap.value = LocalXYZMapRenderer.render(context, lat, lng, zoom, pin)
        }
    }

    fun getFilteredProperties(
        searchQuery: String?,
        selectedFilter: String
    ): Flow<List<PropertyWithBills>> {
        return propertyDAO.searchPropertiesWithBills(searchQuery)
            .map { list ->
                when (selectedFilter) {
                    "Has Outstanding Bills" -> list.filter { (it.bills.filter { !it.isPaid }).isNotEmpty() }
                    "Fully Paid" -> list.filter { (it.bills.filter { !it.isPaid }).isEmpty() }
                    else -> list
                }
            }
    }

    suspend fun getOccupiedProperties(properties: List<PropertyWithBills>) =
        properties.filter { property ->
            tenantDAO.getTenantWithPropertyAndInvoices(property.property.propertyId).firstOrNull() != null
        }

    suspend fun getVacantProperties(properties: List<PropertyWithBills>) =
        properties.filter { property ->
            tenantDAO.getTenantWithPropertyAndInvoices(property.property.propertyId).firstOrNull() == null
        }
}