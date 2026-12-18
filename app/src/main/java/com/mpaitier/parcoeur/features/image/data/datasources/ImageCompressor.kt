package com.mpaitier.parcoeur.features.image.data.datasources

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Longest side of a sent image, enough to read a diagram on a phone or a computer
private const val MAX_SIDE_PX = 1600
private const val JPEG_QUALITY = 80

// Turns a picked file into a JPEG small enough to be sent (a few hundred kB).
// Coil reads it: it handles every format of the gallery and the rotation
// written by the camera (EXIF). An animated GIF keeps its first image.
class ImageCompressor(private val context: Context) {
    // null when the file cannot be read as an image
    suspend fun compress(uri: String): ByteArray? {
        val request = ImageRequest.Builder(context)
            .data(uri.toUri())
            .size(MAX_SIDE_PX, MAX_SIDE_PX)
            // Lets Coil read a smaller version of a large photo; scaled exactly below
            .precision(Precision.INEXACT)
            // A hardware bitmap cannot be compressed
            .allowHardware(false)
            .build()
        val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult ?: return null
        return withContext(Dispatchers.Default) {
            val bitmap = result.image.toBitmap().fitIn(MAX_SIDE_PX)
            ByteArrayOutputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
                output.toByteArray()
            }
        }
    }
}

private fun Bitmap.fitIn(maxSide: Int): Bitmap {
    val longest = max(width, height)
    if (longest <= maxSide) return this
    val ratio = maxSide.toFloat() / longest
    return scale((width * ratio).roundToInt(), (height * ratio).roundToInt())
}
