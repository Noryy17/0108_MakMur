package com.makmur.app.data.admin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Precision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Foto dari galeri yang siap dikirim. preview adalah alamatnya di HP, dipakai untuk pratinjau.
class PickedPhoto(val preview: String, val jpeg: ByteArray)

private const val MAX_SIZE = 1024
private const val JPEG_QUALITY = 85

// Mengecilkan foto lalu mengubahnya menjadi JPG, supaya ringan dikirim dan dibuka.
// Coil ikut membetulkan arah foto kamera. Hasilnya null kalau filenya bukan gambar yang bisa dibaca.
internal suspend fun readPhoto(context: Context, uri: Uri): PickedPhoto? {
    val request = ImageRequest.Builder(context).data(uri).size(MAX_SIZE)
        .precision(Precision.INEXACT) // Foto yang sudah kecil tidak diperbesar.
        .allowHardware(false).build()
    val source = (context.imageLoader.execute(request).drawable as? BitmapDrawable)?.bitmap ?: return null
    return withContext(Dispatchers.Default) {
        // JPG tidak punya bagian transparan, jadi PNG transparan diberi latar putih.
        val flat = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        Canvas(flat).apply {
            drawColor(Color.WHITE)
            drawBitmap(source, 0f, 0f, null)
        }
        val output = ByteArrayOutputStream()
        flat.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        PickedPhoto(uri.toString(), output.toByteArray())
    }
}
