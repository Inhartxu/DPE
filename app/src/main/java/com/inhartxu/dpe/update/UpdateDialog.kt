package com.inhartxu.dpe.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.inhartxu.dpe.log.AppLog
import kotlinx.coroutines.launch

// Comprueba al abrir la app si hay una versión nueva y, si la hay, la muestra con sus cambios.
@Composable
fun UpdateCheck() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    // Progreso de la descarga: de 0 a 1, o -1 si aún no se sabe.
    var progress by remember { mutableStateOf(-1f) }

    // Si no hay conexión o GitHub no responde, simplemente no mostramos nada.
    LaunchedEffect(Unit) {
        release = try {
            Updater.checkForUpdate()
        } catch (e: Exception) {
            AppLog.e("UPDATE", "No se pudo comprobar actualizaciones: ${e.message}", e)
            null
        }
    }

    release?.let { info ->
        AlertDialog(
            onDismissRequest = { if (!busy) release = null },
            title = { Text("Nueva versión ${info.version}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Qué cambia:", style = MaterialTheme.typography.titleSmall)
                    Text(info.notes, modifier = Modifier.padding(top = 4.dp))
                    error?.let { Text("Error: $it", Modifier) }
                    if (busy) {
                        if (progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        error = null
                        progress = -1f
                        scope.launch {
                            try {
                                Updater.downloadAndInstall(context, info) { p ->
                                    scope.launch { progress = p }
                                }
                                release = null
                            } catch (e: Exception) {
                                AppLog.e("UPDATE", "Fallo al actualizar: ${e.message}", e)
                                error = e.message ?: "Fallo desconocido"
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text("Instalar") }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { release = null }) { Text("Más tarde") }
            },
        )
    }
}
