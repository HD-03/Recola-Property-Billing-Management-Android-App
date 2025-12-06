package com.example.recola.property
import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices

class GeoLocationService (private val context: Context){
    @SuppressLint("MissingPermission")
    fun getCurrentLocation(callback: (Double?, Double?) -> Unit) {
        val client = LocationServices.getFusedLocationProviderClient(context)

        client.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                callback(location.latitude, location.longitude)
            } else {
                callback(null, null)
            }
        }.addOnFailureListener {
            callback(null, null)
        }
    }
}