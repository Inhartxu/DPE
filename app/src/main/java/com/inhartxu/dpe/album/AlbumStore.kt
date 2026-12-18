package com.inhartxu.dpe.album

import android.content.Context
import java.io.File

// Un álbum es una carpeta dentro de la app con sus fotos. El nombre se guarda en nombre.txt.
data class Album(val dir: File) {
    val name: String
        get() = try {
            File(dir, "nombre.txt").readText().ifBlank { dir.name }
        } catch (e: Exception) {
            dir.name
        }
}

object AlbumStore {
    private fun root(context: Context): File = File(context.filesDir, "albumes").apply { mkdirs() }

    // Álbumes en orden de creación.
    fun list(context: Context): List<Album> =
        root(context).listFiles { f -> f.isDirectory }?.sortedBy { it.name }?.map { Album(it) } ?: emptyList()

    fun create(context: Context, name: String): Album {
        val dir = File(root(context), "album_${System.currentTimeMillis()}").apply { mkdirs() }
        File(dir, "nombre.txt").writeText(name.trim())
        return Album(dir)
    }

    // Fotos en orden de llegada: la primera es la primera hoja.
    fun photos(album: Album): List<File> =
        album.dir.listFiles { f -> f.extension == "jpg" }?.sortedBy { it.name } ?: emptyList()

    // Copia la foto dentro del álbum, para que siga ahí aunque se borre la foto temporal.
    fun addPhoto(album: Album, photo: File): File? = try {
        val target = File(album.dir, "foto_${System.currentTimeMillis()}.jpg")
        photo.copyTo(target, overwrite = true)
        target
    } catch (e: Exception) {
        null
    }

    fun deletePhoto(photo: File) {
        photo.delete()
    }
}
