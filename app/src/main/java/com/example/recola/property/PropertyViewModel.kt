package com.example.recola.property

import android.app.Application
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Address
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recola.data.ReColaDatabase
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.relations.PropertyWithTenants
import com.example.recola.property.mapLocation.LocalXYZMapRenderer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.example.recola.property.data.PropertyDAO
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.data.PropertyWithComputedBills
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.firstOrNull
import com.example.recola.tenant.data.TenantDao
import com.example.recola.tenant.data.TenantEntity

class PropertiesViewModel(app: Application) : AndroidViewModel(app) {
    private val propertyDAO = ReColaDatabase.getDB(app).propertyDAO()

    private val tenantDAO = ReColaDatabase.getDB(app).tenantDao()


    // Flow<List<PropertyEntity>> – used by list / map screens
    val propertiesList = propertyDAO.getAll()
    val staticMap = MutableStateFlow<Bitmap?>(null)
    val zoom = 15

    fun getFilteredProperties(searchQuery: String?, selectedFilter: String): Flow<List<PropertyWithComputedBills>> {
        return propertyDAO.getPropertiesWithComputedBills(searchQuery)
            .map { list ->
                when (selectedFilter) {
                    "Has Outstanding Bills" -> list.filter { it.hasOutstandingBills }
                    "Fully Paid" -> list.filter { !it.hasOutstandingBills }
                    else -> list
                }
            }
    /**
     * add property with null latitude/longitude,
     * then geocode  and then update coordinates.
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
     * Uses geocoder API and updates DB with lat and longitude.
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

    suspend fun getOccupiedProperties(properties: List<PropertyWithComputedBills>) =
        properties.filter { property ->
            tenantDAO.getTenantWithProperty(property.propertyId).firstOrNull() != null
        }

    suspend fun getVacantProperties(properties: List<PropertyWithComputedBills>) =
        properties.filter { property ->
            tenantDAO.getTenantWithProperty(property.propertyId).firstOrNull() == null
        }

}