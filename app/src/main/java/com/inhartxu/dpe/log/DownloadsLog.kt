package com.inhartxu.dpe.log

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log

// Copia del registro en la carpeta Descargas del móvil (DPE_log.txt).
// Cuando el archivo tiene más de una semana, se borra y se empieza uno nuevo.
object DownloadsLog {
    private const val FILE_NAME = "DPE_log.txt"
    private const val MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000

    fun append(context: Context, line: String) {
        // Escribir en Descargas con MediaStore requiere Android 10 o más.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        try {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val projection = arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DATE_ADDED)
            val where = "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} LIKE ?"
            val args = arrayOf(FILE_NAME, "${Environment.DIRECTORY_DOWNLOADS}%")

            var existing: Uri? = null
            resolver.query(collection, projection, where, args, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val uri = ContentUris.withAppendedId(collection, cursor.getLong(0))
                    val addedMs = cursor.getLong(1) * 1000L
                    if (System.currentTimeMillis() - addedMs > MAX_AGE_MS) {
                        resolver.delete(uri, null, null)
                    } else {
                        existing = uri
                    }
                }
            }

            val uri = existing ?: resolver.insert(
                collection,
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                },
            ) ?: return

            resolver.openOutputStream(uri, "wa")?.use { it.write((line + "\n").toByteArray()) }
        } catch (e: Exception) {
            Log.w("DPE/LOG", "No se pudo escribir en Descargas: ${e.message}")
        }
    }
}
