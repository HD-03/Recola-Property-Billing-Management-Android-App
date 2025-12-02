package com.example.recola.property.mapLocation
import kotlin.math.*


fun lngToTileX(lng: Double, zoom: Int): Int{
    return((lng + 180.0) / 360.0*(1 shl zoom)).toInt()
}

fun latToTileY(lat: Double, zoom: Int): Int {
    val latRad = Math.toRadians(lat)
    return ((1 - ln(tan(latRad) + 1/cos(latRad)) / Math.PI) / 2 * (1 shl zoom)).toInt()
}

fun latLonToGlobalPixels(lat: Double, lng: Double, zoom: Int): Pair<Double,Double> {
    val tileSize = 256
    val scale = 1 shl zoom

    val x = (lng + 180.0) / 360.0 * tileSize * scale
    val latRad = Math.toRadians(lat)
    val y = (1 - ln(tan(latRad) + 1 / cos(latRad)) / Math.PI) / 2 * tileSize * scale

    return x to y
}



