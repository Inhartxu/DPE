package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import com.inhartxu.dpe.settings.ElementColors
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.settings.NotesPhotos
import com.inhartxu.dpe.settings.NotesPrefs
import com.inhartxu.dpe.settings.Reminder
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Página de notas: a la izquierda los recordatorios y tareas; a la derecha las fotos.
@Composable
fun NotesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    // Color de las tarjetas (Recordatorios y Fotos), elegido en Ajustes.
    val notesCardColor = LocalButtonColor.current
    // Texto dentro de las tarjetas: negro o blanco según el color elegido, para que se lea.
    val notesContentColor = MaterialTheme.colorScheme.onSurface
    var reminders by remember { mutableStateOf(NotesPrefs.load(context)) }
    var photos by remember { mutableStateOf(NotesPhotos.list(context)) }
    var showAdd by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var photoToDelete by remember { mutableStateOf<File?>(null) }
    // Vistas a pantalla completa: los recordatorios o una foto.
    var openNotes by remember { mutableStateOf(false) }
    var openPhoto by remember { mutableStateOf<File?>(null) }

    // Abre la cámara; la foto se guarda en el archivo preparado para ella.
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = pendingFile
        if (file != null) {
            if (ok && file.length() > 0) {
                photos = NotesPhotos.list(context)
            } else {
                file.delete()
            }
        }
        pendingFile = null
    }

    fun takePhoto() {
        try {
            val file = NotesPhotos.newFile(context)
            file.createNewFile()
            pendingFile = file
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            takePicture.launch(uri)
        } catch (e: Exception) {
            AppLog.e("NOTES", "No se pudo abrir la cámara: ${e.message}", e)
        }
    }

    // Ventana para escribir un recordatorio nuevo.
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nuevo recordatorio") },
            text = {
                TextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Qué tienes que recordar o hacer") },
                )
            },
            confirmButton = {
                AppButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        reminders = reminders + Reminder(System.currentTimeMillis(), draft.trim(), false)
                        NotesPrefs.save(context, reminders)
                        showAdd = false
                    },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancelar") }
            },
        )
    }

    // Confirmación antes de borrar una foto.
    photoToDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { photoToDelete = null },
            title = { Text("¿Borrar esta foto?") },
            confirmButton = {
                AppButton(onClick = {
                    file.delete()
                    photos = NotesPhotos.list(context)
                    photoToDelete = null
                    openPhoto = null
                }) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { photoToDelete = null }) { Text("Cancelar") }
            },
        )
    }

    // Foto a pantalla completa.
    val photo = openPhoto
    if (photo != null) {
        PhotoViewer(
            file = photo,
            onBack = { openPhoto = null },
            onDelete = { photoToDelete = photo },
        )
        return
    }

    // Recordatorios a pantalla completa.
    if (openNotes) {
        NotesFullView(
            reminders = reminders,
            onBack = { openNotes = false },
            onAdd = {
                draft = ""
                showAdd = true
            },
            onToggle = { r ->
                reminders = reminders.map { if (it.id == r.id) it.copy(done = !it.done) else it }
                NotesPrefs.save(context, reminders)
            },
            onDelete = { r ->
                reminders = reminders.filterNot { it.id == r.id }
                NotesPrefs.save(context, reminders)
            },
        )
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Volver") }
        Text(
            "Notas",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )

        // Arriba los recordatorios y abajo las fotos, cada uno a todo el ancho.
        Column(
            Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Izquierda: recordatorios y tareas. Al pulsar el cuadro se abren a pantalla completa.
            Surface(
                onClick = { openNotes = true },
                shape = RoundedCornerShape(24.dp),
                color = notesCardColor,
                contentColor = notesContentColor,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
                    Text("Recordatorios", style = MaterialTheme.typography.titleMedium)
                    AppButton(
                        onClick = {
                            draft = ""
                            showAdd = true
                        },
                        modifier = Modifier.padding(top = 8.dp),
                    ) { Text("+ Añadir") }

                    reminders.forEach { r ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = r.done,
                                onCheckedChange = {
                                    reminders = reminders.map { if (it.id == r.id) it.copy(done = !it.done) else it }
                                    NotesPrefs.save(context, reminders)
                                },
                            )
                            Text(
                                r.text,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (r.done) TextDecoration.LineThrough else null,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = {
                                reminders = reminders.filterNot { it.id == r.id }
                                NotesPrefs.save(context, reminders)
                            }) { Text("✕") }
                        }
                    }

                    if (reminders.isEmpty()) {
                        Text(
                            "Nada por ahora.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            // Abajo: fotos guardadas dentro de la app, en cuadrícula de tres por fila.
            // Sin fondo: solo se ve la cámara.
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                contentColor = notesContentColor,
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                // Fondo: una cámara de fotos dibujada detrás de las fotos.
                Column(
                    Modifier
                        .fillMaxSize()
                        .drawBehind { drawCameraBackground() }
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Cabecera de Fotos: una hoja de papel con renglones y un lápiz.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFFCF5))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Canvas(Modifier.matchParentSize()) {
                            val step = 22.dp.toPx()
                            var y = step
                            while (y < size.height) {
                                drawLine(
                                    color = Color(0xFF9FC5E8),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx(),
                                )
                                y += step
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Fotos",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Black,
                                modifier = Modifier.weight(1f),
                            )
                            Canvas(Modifier.size(30.dp)) {
                                val w = size.width
                                val h = size.height
                                // Cuerpo del lápiz (amarillo), punta de madera y mina.
                                drawLine(
                                    color = Color(0xFFFFC107),
                                    start = Offset(w * 0.22f, h * 0.78f),
                                    end = Offset(w * 0.80f, h * 0.20f),
                                    strokeWidth = w * 0.26f,
                                    cap = StrokeCap.Butt,
                                )
                                drawLine(
                                    color = Color(0xFFF5DEB3),
                                    start = Offset(w * 0.22f, h * 0.78f),
                                    end = Offset(w * 0.10f, h * 0.90f),
                                    strokeWidth = w * 0.26f,
                                    cap = StrokeCap.Butt,
                                )
                                drawLine(
                                    color = Color(0xFF333333),
                                    start = Offset(w * 0.10f, h * 0.90f),
                                    end = Offset(w * 0.04f, h * 0.96f),
                                    strokeWidth = w * 0.10f,
                                    cap = StrokeCap.Butt,
                                )
                            }
                        }
                    }
                    AppButton(
                        onClick = { takePhoto() },
                        modifier = Modifier.padding(top = 8.dp),
                    ) { Text("📷 Tomar foto") }

                    photos.chunked(3).forEach { pair ->
                        Row(
                            Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { file ->
                                PhotoThumb(
                                    file = file,
                                    modifier = Modifier.weight(1f),
                                    onClick = { openPhoto = file },
                                )
                            }
                            repeat(3 - pair.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }

                    if (photos.isEmpty()) {
                        Text(
                            "Aún no hay fotos.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

// Miniatura de una foto. Al pulsarla se puede borrar.
@Composable
private fun PhotoThumb(file: File, modifier: Modifier, onClick: () -> Unit) {
    val bitmap = remember(file.path, file.lastModified()) { decodeThumb(file) }
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text("Sin imagen", style = MaterialTheme.typography.bodySmall)
            }
        }
        // Día, año y hora en que se tomó la foto.
        Text(
            photoDate(file),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

// Foto a pantalla completa, con volver y borrar.
@Composable
private fun PhotoViewer(file: File, onBack: () -> Unit, onDelete: () -> Unit) {
    val bitmap = remember(file.path, file.lastModified()) { decodeFull(file) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDelete) { Text("Borrar") }
        }
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text("No se pudo abrir la foto.")
            }
        }
        // Día, año y hora en que se tomó la foto.
        Text(
            photoDate(file),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

// Lista completa de recordatorios, a pantalla completa.
@Composable
private fun NotesFullView(
    reminders: List<Reminder>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onToggle: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
) {
    // Cuadradito del color de los cuadritos detrás de la lista, para que se lea bien.
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = LocalButtonColor.current,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxSize().padding(16.dp),
    ) {
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← Volver") }
        Text(
            "Recordatorios",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
        AppButton(onClick = onAdd, modifier = Modifier.padding(top = 12.dp)) { Text("+ Añadir") }

        if (reminders.isEmpty()) {
            Text(
                "Nada por ahora.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
        }

        reminders.forEach { r ->
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = r.done, onCheckedChange = { onToggle(r) })
                Text(
                    r.text,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (r.done) TextDecoration.LineThrough else null,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { onDelete(r) }) { Text("✕") }
            }
        }
    }
    }
}

// Fecha y hora en que se tomó la foto, sacadas del nombre del archivo (foto_<milisegundos>.jpg).
private fun photoDate(file: File): String {
    val millis = file.nameWithoutExtension.removePrefix("foto_").toLongOrNull() ?: return ""
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("d 'de' MMMM yyyy, HH:mm", Locale("es", "ES")))
}

// Carga la foto a un tamaño razonable para verla en pantalla completa.
private fun decodeFull(file: File): ImageBitmap? = try {
    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
    BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
} catch (e: Exception) {
    AppLog.e("NOTES", "No se pudo abrir la foto: ${e.message}", e)
    null
}

// Carga la foto reducida para que las miniaturas no gasten mucha memoria.
private fun decodeThumb(file: File): ImageBitmap? = try {
    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
    BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
} catch (e: Exception) {
    AppLog.e("NOTES", "No se pudo cargar una foto: ${e.message}", e)
    null
}

// Dibuja una cámara de fotos: cuerpo oscuro, visor arriba, flash, botón rojo y objetivo con sus aros.
private fun DrawScope.drawCameraBackground() {
    val w = size.width
    val h = size.height
    val body = Color(0xFF2E2E2E)
    val trim = Color(0xFF555555)
    // Cuerpo de la cámara.
    drawRoundRect(
        color = body,
        topLeft = Offset(0f, h * 0.14f),
        size = Size(w, h * 0.86f),
        cornerRadius = CornerRadius(28.dp.toPx()),
    )
    // Joroba del visor, arriba.
    drawRoundRect(
        color = body,
        topLeft = Offset(w * 0.24f, h * 0.02f),
        size = Size(w * 0.30f, h * 0.16f),
        cornerRadius = CornerRadius(10.dp.toPx()),
    )
    // Botón de disparo.
    drawCircle(color = Color(0xFFE53935), radius = 9.dp.toPx(), center = Offset(w * 0.84f, h * 0.22f))
    // Flash.
    drawRoundRect(
        color = trim,
        topLeft = Offset(w * 0.10f, h * 0.22f),
        size = Size(w * 0.12f, h * 0.06f),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )
    // Objetivo: aros concéntricos y un reflejo.
    val lens = Offset(w * 0.5f, h * 0.66f)
    val r = minOf(w, h) * 0.24f
    drawCircle(color = trim, radius = r, center = lens)
    drawCircle(color = Color(0xFF1B1B1B), radius = r * 0.78f, center = lens)
    drawCircle(color = Color(0xFF3D5A80), radius = r * 0.5f, center = lens)
    drawCircle(color = Color(0x66FFFFFF), radius = r * 0.14f, center = Offset(lens.x - r * 0.18f, lens.y - r * 0.18f))
}
