package com.inhartxu.dpe.ui

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.inhartxu.dpe.audio.AudioRecorder
import com.inhartxu.dpe.audio.AudioStore
import com.inhartxu.dpe.log.AppLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private fun formatSeconds(s: Int): String = "%d:%02d".format(s / 60, s % 60)

// Botón para grabar y parar, con el tiempo que llevas grabado.
@Composable
fun AudioRecorderControls(onSaved: () -> Unit) {
    val context = LocalContext.current
    val recorder = remember { AudioRecorder(context) }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recording) {
        seconds = 0
        while (recording) {
            delay(1000)
            seconds++
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            if (recording) recorder.stop()
        }
    }

    fun startRecording() {
        try {
            recorder.start()
            recording = true
            message = null
        } catch (e: Exception) {
            AppLog.e("AUDIO", "No se pudo grabar: ${e.message}", e)
            message = "No se pudo grabar: ${e.message}"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) startRecording() else message = "Necesito permiso para usar el micrófono."
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        AppButton(
            onClick = {
                if (recording) {
                    val file = recorder.stop()
                    recording = false
                    if (file != null && file.length() > 0) {
                        onSaved()
                    } else {
                        message = "El audio era demasiado corto."
                    }
                } else {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) startRecording() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
        ) {
            Text(if (recording) "⏹ Parar  ${formatSeconds(seconds)}" else "🎙 Grabar audio")
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp)) }
    }
}

// Página de audios: la lista guardada, reproducir, hacer nuevo audio y borrar con selección.
@Composable
fun AudioPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember { mutableStateOf(AudioStore.list(context)) }
    var selectionMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var menuOpen by remember { mutableStateOf(false) }
    var showRecorder by remember { mutableStateOf(false) }
    var playingPath by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPlayer() {
        try {
            player?.stop()
        } catch (e: Exception) {
            // Ya estaba parado.
        }
        player?.release()
        player = null
        playingPath = null
    }

    fun togglePlay(file: File) {
        if (playingPath == file.absolutePath) {
            stopPlayer()
            return
        }
        stopPlayer()
        try {
            val p = MediaPlayer()
            p.setDataSource(file.absolutePath)
            p.prepare()
            p.setOnCompletionListener { stopPlayer() }
            p.start()
            player = p
            playingPath = file.absolutePath
        } catch (e: Exception) {
            AppLog.e("AUDIO", "No se pudo reproducir: ${e.message}", e)
        }
    }

    DisposableEffect(Unit) {
        onDispose { player?.release() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = {
                stopPlayer()
                onBack()
            }) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            Box {
                TextButton(onClick = { menuOpen = true }) { Text("⋮", color = dotsColor()) }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Hacer nuevo audio", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            selectionMode = false
                            showRecorder = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Borrar audios", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            selectionMode = true
                            selected = emptySet()
                        },
                    )
                }
            }
        }

        Text("Audios", style = MaterialTheme.typography.headlineMedium)

        if (showRecorder) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = LocalButtonColor.current,
                contentColor = contrastOn(LocalButtonColor.current),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    AudioRecorderControls(onSaved = {
                        files = AudioStore.list(context)
                        showRecorder = false
                    })
                    TextButton(onClick = { showRecorder = false }) { Text("Cerrar") }
                }
            }
        }

        if (files.isEmpty()) {
            Text(
                "Todavía no tienes audios. Usa los tres puntos y elige Hacer nuevo audio.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp),
            )
        }

        val dateFormat = SimpleDateFormat("d/M HH:mm", Locale("es", "ES"))
        files.forEach { file ->
            val path = file.absolutePath
            val isPlaying = playingPath == path
            Surface(
                onClick = {
                    if (selectionMode) {
                        selected = if (path in selected) selected - path else selected + path
                    }
                },
                shape = RoundedCornerShape(16.dp),
                color = LocalButtonColor.current,
                contentColor = contrastOn(LocalButtonColor.current),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (selectionMode) {
                        Checkbox(checked = path in selected, onCheckedChange = null)
                    } else {
                        TextButton(onClick = { togglePlay(file) }) {
                            Text(if (isPlaying) "⏸" else "▶")
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text(
                            "Audio ${dateFormat.format(Date(file.lastModified()))}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(AudioStore.durationText(file), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (selectionMode) {
            Row(
                Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppButton(
                    enabled = selected.isNotEmpty(),
                    onClick = {
                        val toDelete = files.filter { it.absolutePath in selected }
                        if (toDelete.any { it.absolutePath == playingPath }) stopPlayer()
                        AudioStore.delete(toDelete)
                        files = AudioStore.list(context)
                        selected = emptySet()
                        selectionMode = false
                    },
                ) { Text("Borrar (${selected.size})") }
                AppButton(onClick = {
                    selectionMode = false
                    selected = emptySet()
                }) { Text("Cancelar") }
            }
        }
    }
}
