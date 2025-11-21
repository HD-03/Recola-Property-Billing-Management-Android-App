package com.example.recola.location

import android.location.Location
import android.location.LocationListener

class GeoLocationListener : LocationListener {
    var locationViewModel : LocationViewModel? = null

    override fun onLocationChanged(location: Location) {
        locationViewModel?.setLatlon(location.latitude, location.longitude)
    }
}

private fun LocationViewModel?.setLatlon(latitude: Double, longitude: Double) {}

