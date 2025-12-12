package com.example.recola.property.mapLocation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.recola.property.PropertyViewModel
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point

@Composable
fun MapSelectionScreen(
    viewModel: PropertyViewModel,
    onConfirm: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        MapLibre.getInstance(context)
    }

    val selectedLat by viewModel.selectedLat.collectAsState()
    val selectedLng by viewModel.selectedLng.collectAsState()

    val mapView = remember {
        MapView(context).apply {
            getMapAsync { map ->
                map.setStyle(
                    Style.Builder().fromUri("asset://offline_style.json")
                ) { style ->

                    val lat = selectedLat ?: 53.38
                    val lng = selectedLng ?: -1.47

                    style.addImage(
                        "marker-icon",
                        android.graphics.BitmapFactory.decodeResource(
                            context.resources,
                            android.R.drawable.ic_menu_mylocation
                        )
                    )


                    val markerSource = org.maplibre.android.style.sources.GeoJsonSource(
                        "marker-source",
                        org.maplibre.geojson.FeatureCollection.fromFeatures(emptyArray())
                    )
                    style.addSource(markerSource)


                    style.addLayer(
                        org.maplibre.android.style.layers.SymbolLayer("marker-layer", "marker-source").apply {
                            withProperties(
                                org.maplibre.android.style.layers.PropertyFactory.iconImage("marker-icon"),
                                org.maplibre.android.style.layers.PropertyFactory.iconSize(1.0f),
                                org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap(true)
                            )
                        }
                    )

                    map.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(lat, lng), 15.0
                        )
                    )
                    map.addOnMapClickListener { point ->
                        val lat = point.latitude
                        val lng = point.longitude

                        markerSource.setGeoJson(
                            Feature.fromGeometry(
                                Point.fromLngLat(lng, lat)
                            )
                        )
                        viewModel.updateSelectedCoords(lat, lng)
                        viewModel.reverseGeocode(lat, lng) { line1, postcode ->
                            android.util.Log.d("ReverseGeo", "Line1=$line1, Postcode=$postcode")
                            viewModel.setIncomingAddress(line1, postcode)
                        }

                        true
                    }
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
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