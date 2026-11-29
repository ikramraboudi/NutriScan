package com.example.nutriscan.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Utilitaires de redimensionnement et compression d'image avant encodage Base64 pour l'API Gemini.
 * Préserve le format PNG si l'image source est un PNG, sinon compresse efficacement en JPEG.
 */
fun compressMealImageUri(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int = 1280,
    jpegQuality: Int = 82
): ByteArray? {
    val resolver = context.contentResolver
    val sourceMime = resolver.getType(uri)?.lowercase() ?: ""
    val isPng = sourceMime.contains("png") || uri.toString().endsWith(".png", ignoreCase = true)

    val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOptions)
    }
    if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
        return resolver.openInputStream(uri)?.use { it.readBytes() }
    }

    val targetMax = if (isPng) 1024 else maxDimensionPx
    var sampleSize = 1
    var w = boundsOptions.outWidth
    var h = boundsOptions.outHeight
    while (w / 2 >= targetMax || h / 2 >= targetMax) {
        sampleSize *= 2
        w /= 2
        h /= 2
    }

    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
    } ?: return null

    val rotationDegrees = if (!isPng) {
        try {
            resolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }
    } else 0f

    val rotated = if (rotationDegrees != 0f) {
        val matrix = Matrix().apply { postRotate(rotationDegrees) }
        val r = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (r != decoded) decoded.recycle()
        r
    } else decoded

    val maxSide = max(rotated.width, rotated.height)
    val finalBitmap = if (maxSide > targetMax) {
        val ratio = targetMax.toFloat() / maxSide.toFloat()
        val newW = (rotated.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (rotated.height * ratio).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(rotated, newW, newH, true)
        if (scaled != rotated) rotated.recycle()
        scaled
    } else rotated

    val outputStream = ByteArrayOutputStream()
    if (isPng) {
        finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
    } else {
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality, outputStream)
    }
    finalBitmap.recycle()
    return outputStream.toByteArray()
}
