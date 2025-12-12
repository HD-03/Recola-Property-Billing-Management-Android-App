package com.example.recola.property.mapLocation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import kotlin.math.*

private const val cropWidth = 400
private const val cropHeight = 256
object LocalXYZMapRenderer {

    fun render(
        context: Context,
        lat: Double,
        lng: Double,
        zoom: Int,
        pin: Bitmap
    ): Bitmap {

        val cx = lngToTileX(lng, zoom)
        val cy = latToTileY(lat, zoom)


        val stitched = TileStitcher.stitch(context, zoom, cx, cy)

        val (globalX, globalY) = latLonToGlobalPixels(lat, lng, zoom)

        val stitchedLeft = (cx - 1) * 256
        val stitchedTop  = (cy - 1) * 256

        val localX = (globalX - stitchedLeft).toInt()
        val localY = (globalY - stitchedTop).toInt()

        val left = max(localX - cropWidth / 2, 0)
        val right = min(left + cropWidth, stitched.width)
        val top = max(localY - cropHeight / 2, 0)
        val bottom = min(top + cropHeight, stitched.height)

        val cropped = Bitmap.createBitmap(stitched, left, top,
            right-left, bottom-top)

        val canvas = Canvas(cropped)
        val pinX = localX - left
        val pinY = localY - top

        canvas.drawBitmap(
            pin,
            (pinX - pin.width / 2).toFloat(),
            (pinY - pin.height/ 2).toFloat(),
            null
        )

        return cropped
    }
}
