package com.daytoday.cartmuse

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.util.UUID

private const val MAX_SIDE = 1080

fun photoFile(context: Context, name: String) = File(File(context.filesDir, "photos"), name)

fun deletePhoto(context: Context, name: String?) {
    if (name != null) photoFile(context, name).delete()
}

/** Copies a picked image as an upright, downscaled JPEG. Returns its file name, or null on failure. */
fun importPhoto(context: Context, uri: Uri): String? = try {
    fun open() = context.contentResolver.openInputStream(uri)!!
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE) sample *= 2
    val bitmap = open().use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }!!
    val turn = open().use {
        when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }
    val upright = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(turn) }, true)
    val name = "${UUID.randomUUID()}.jpg"
    val file = photoFile(context, name).apply { parentFile?.mkdirs() }
    try {
        file.outputStream().use { check(upright.compress(Bitmap.CompressFormat.JPEG, 85, it)) }
    } catch (e: Exception) {
        file.delete()
        throw e
    }
    name
} catch (e: Exception) {
    null
}
