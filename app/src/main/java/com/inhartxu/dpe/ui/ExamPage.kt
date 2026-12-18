package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.ai.AppScope
import com.inhartxu.dpe.album.Album
import com.inhartxu.dpe.album.AlbumStore
import com.inhartxu.dpe.ai.GeminiClient
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.ocr.TextScanner
import com.inhartxu.dpe.settings.ApiKeyStore
import java.io.File
import kotlinx.coroutines.launch

// Página "Mi examen": escribes tu nota, escaneas el examen y la IA te explica qué has fallado.
@Composable
fun ExamPage(keys: ApiKeyStore) {
    val context = LocalContext.current
    var grade by remember { mutableStateOf("") }
    var examText by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var analysis by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var albums by remember { mutableStateOf(AlbumStore.list(context)) }
    var openAlbum by remember { mutableStateOf<Album?>(null) }

    if (scanning) {
        CameraScreen(
            onPhotoTaken = { photo: File ->
                scanning = false
                busy = true
                AppScope.scope.launch {
                    try {
                        val text = TextScanner.extractText(context = context, photo = photo)
                        examText = listOf(examText, text).filter { it.isNotBlank() }.joinToString("\n\n")
                        message = "Examen escaneado."
                    } catch (e: Exception) {
                        AppLog.e("OCR", "No se pudo leer la foto: ${e.message}", e)
                        message = "No se pudo leer la foto: ${e.message}"
                    } finally {
                        busy = false
                    }
                }
            },
            onCancel = { scanning = false },
        )
        return
    }

    // Un álbum abierto ocupa toda la página, como un cuaderno.
    openAlbum?.let { album ->
        AlbumViewer(
            album = album,
            onBack = {
                openAlbum = null
                albums = AlbumStore.list(context)
            },
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Mi examen", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Escribe tu nota, escanea el examen y te explicamos qué has fallado.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp),
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                TextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Tu nota, por ejemplo 6,5 o 7/10") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                AppButton(
                    enabled = !busy,
                    onClick = { scanning = true },
                    modifier = Modifier.padding(top = 12.dp),
                ) { Text("Escanear examen") }
                Text(
                    if (examText.isBlank()) {
                        "Todavía no has escaneado ningún examen."
                    } else {
                        "Examen escaneado. Puedes escanear otra página para añadirla."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        Row(
            Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppButton(
                enabled = !busy && grade.isNotBlank() && examText.isNotBlank(),
                onClick = {
                    val key = keys.geminiKey
                    if (key.isNullOrBlank()) {
                        message = "Añade tu clave de Gemini en Ajustes."
                        return@AppButton
                    }
                    busy = true
                    analysis = null
                    AppScope.scope.launch {
                        try {
                            analysis = GeminiClient.analyzeExam(key, grade.trim(), examText)
                            message = null
                        } catch (e: Exception) {
                            AppLog.e("GEMINI", "Fallo al analizar el examen: ${e.message}", e)
                            message = e.message
                        } finally {
                            busy = false
                        }
                    }
                },
            ) { Text("Analizar examen") }
            AppButton(
                enabled = !busy,
                onClick = {
                    grade = ""
                    examText = ""
                    analysis = null
                    message = null
                },
            ) { Text("Empezar de nuevo") }
        }

        if (busy) {
            Text("Pensando…", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
        }
        message?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
        }

        analysis?.let { text ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Análisis de tu examen",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    SimpleMarkdown(text, Modifier.padding(top = 8.dp))
                }
            }
        }

        // Álbumes: cuadernos con anillas para guardar fotos de lo que tienes que aprender.
        AlbumsSection(
            albums = albums,
            onOpen = { openAlbum = it },
            onCreate = { name ->
                AlbumStore.create(context, name)
                albums = AlbumStore.list(context)
            },
        )
    }
}
