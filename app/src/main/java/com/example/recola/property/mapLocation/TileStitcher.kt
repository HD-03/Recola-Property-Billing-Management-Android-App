package com.example.recola.property.mapLocation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.core.graphics.createBitmap


fun loadTile(context: Context, zoom: Int, x: Int, y: Int): Bitmap? {
    val path = "xyz_tiles/$zoom/$x/$y.png"
    return try {
        context.assets.open(path).use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        println("Tile not found: $path")
        null
    }
}

object TileStitcher {
    fun stitch(context: Context, zoom: Int, centerX: Int, centerY: Int): Bitmap {
        val tileSize = 256
        val output = createBitmap(768, 768)
        val canvas = Canvas(output)

        for (dx in -1..1) {
            for (dy in -1..1) {
                val tile = loadTile(context, zoom, centerX + dx, centerY + dy)
                if (tile != null) {
                    val px = (dx + 1) * tileSize
                    val py = (dy + 1) * tileSize
                    canvas.drawBitmap(tile, px.toFloat(), py.toFloat(), null)
                }
            }
        }

        return output
    }
}
