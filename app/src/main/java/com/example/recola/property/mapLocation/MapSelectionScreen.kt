package com.example.recola.property.mapLocation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.recola.property.PropertyViewModel
import com.mapbox.mapboxsdk.camera.CameraPosition
import com.mapbox.mapboxsdk.geometry.LatLng
import com.mapbox.mapboxsdk.maps.MapView
import com.mapbox.mapboxsdk.maps.Style

@Composable
fun MapSelectionScreen(
    viewModel: PropertyViewModel,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current
    val selectedLat by viewModel.selectedLat.collectAsState()
    val selectedLng by viewModel.selectedLng.collectAsState()

    // Create MapView
    val mapView = remember {
        MapView(context).apply {
            // your style with offline tiles
            getMapAsync { map ->
                map.setStyle(
                    Style.Builder().fromUri("asset://offline_style.json")
                ) {
                    // Try to center map if coords exist
                    val lat = selectedLat ?: 53.38
                    val lng = selectedLng ?: -1.47
                    map.setCameraPosition(
                        CameraPosition.Builder()
                            .target(LatLng(lat, lng))
                            .zoom(15.0)
                            .build()
                    )

                    // Listen for taps
                    map.addOnMapClickListener { point ->
                        viewModel.updateSelectedCoords(point.latitude, point.longitude)
                        true
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // The actual map view
        AndroidView(
            factory = { mapView },
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Confirm Location")
        }
    }
}