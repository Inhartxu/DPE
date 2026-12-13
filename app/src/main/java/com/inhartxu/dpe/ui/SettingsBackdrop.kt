package com.inhartxu.dpe.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.inhartxu.dpe.log.AppLog
import java.io.File

// Foto de fondo de las pantallas de ajustes. La foto elegida se copia a la memoria de la app,
// así sigue disponible aunque la galería cambie o se borre la foto original.
object SettingsBackdropState {
    private const val FILE_NAME = "settings_background.jpg"

    // Sube cada vez que cambia la foto, para que las pantallas se vuelvan a dibujar.
    var version by mutableIntStateOf(0)
        private set

    fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun save(context: Context, uri: Uri) {
        context.contentResolver.openInputStream(uri)?.use { input ->
            file(context).outputStream().use { output -> input.copyTo(output) }
        } ?: error("No se pudo abrir la foto.")
        version++
    }

    fun remove(context: Context) {
        file(context).delete()
        version++
    }
}

// Dibuja la foto de fondo detrás del contenido de una pantalla de ajustes.
// Sin foto, la pantalla se ve igual que antes.
@Composable
fun SettingsBackdrop(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val version = SettingsBackdropState.version
    val image = remember(version) { loadImage(context) }

    Box(Modifier.fillMaxSize()) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Capa suave del color de fondo para que los textos se lean bien encima de la foto.
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f)),
            )
        }
        content()
    }
}

private fun loadImage(context: Context): ImageBitmap? = try {
    val file = SettingsBackdropState.file(context)
    if (!file.exists()) {
        null
    } else {
        // Reduce la resolución para no gastar demasiada memoria con fotos grandes.
        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
    }
} catch (e: Exception) {
    AppLog.e("UI", "No se pudo cargar la foto de fondo: ${e.message}", e)
    null
}
