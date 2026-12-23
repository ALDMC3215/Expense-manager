package com.hesabketab.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ReceiptManager {
    private fun receiptsDir(context: Context): File {
        val dir = File(context.filesDir, "receipts")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createCameraOutputUri(context: Context): Pair<Uri, String> {
        val file = File(receiptsDir(context), "receipt_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file.absolutePath
    }

    suspend fun copyUriToInternalReceipt(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val destFile = File(receiptsDir(context), "receipt_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    val original = BitmapFactory.decodeStream(input)
                    if (original != null) {
                        val scaled = scaleBitmapIfNeeded(original, 1400)
                        FileOutputStream(destFile).use { out ->
                            scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        }
                        if (scaled !== original) scaled.recycle()
                        original.recycle()
                        return@withContext destFile.absolutePath
                    }
                }
                null
            } catch (_: Exception) {
                null
            }
        }

    suspend fun compressCapturedReceiptIfNeeded(path: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (!file.exists() || file.length() == 0L) return@withContext null
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, options)
                val maxDim = maxOf(options.outWidth, options.outHeight)
                if (maxDim > 1600) {
                    val sample = (maxDim / 1200).coerceAtLeast(1)
                    val loadOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val bmp = BitmapFactory.decodeFile(path, loadOpts) ?: return@withContext path
                    val scaled = scaleBitmapIfNeeded(bmp, 1400)
                    FileOutputStream(file).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
                    }
                    if (scaled !== bmp) scaled.recycle()
                    bmp.recycle()
                }
                path
            } catch (_: Exception) {
                null
            }
        }

    suspend fun loadReceiptBitmap(path: String, maxSize: Int = 800): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                if (!file.exists()) return@withContext null
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, opts)
                var sample = 1
                while (opts.outWidth / sample > maxSize || opts.outHeight / sample > maxSize) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(path, decodeOpts)
            } catch (_: Exception) {
                null
            }
        }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxEdge && h <= maxEdge) return bitmap
        val ratio = minOf(maxEdge.toFloat() / w, maxEdge.toFloat() / h)
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, nw, nh, true)
    }
}
