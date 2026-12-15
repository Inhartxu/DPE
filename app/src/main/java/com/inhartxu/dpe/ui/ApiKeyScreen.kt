package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.ai.GeminiClient
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.settings.ApiKeyStore
import kotlinx.coroutines.launch

// Pantalla de la clave de Gemini. Para cambiarla hay que pulsar "Cambiar clave" y confirmarlo,
// así no se modifica por error.
@Composable
fun ApiKeyScreen(keys: ApiKeyStore, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var stored by remember { mutableStateOf(keys.geminiKey.orEmpty()) }
    var editing by remember { mutableStateOf(false) }
    var confirmChange by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Ajustes") }
        Text("Clave de API de Gemini", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Se guarda cifrada en este móvil y no se envía a nadie salvo a Google.",
            Modifier.padding(top = 8.dp),
        )
        Text(
            if (stored.isBlank()) "No hay ninguna clave guardada." else "Clave guardada: ${mask(stored)}",
            Modifier.padding(top = 8.dp),
        )

        if (!editing) {
            AppButton(onClick = { confirmChange = true }, modifier = Modifier.padding(top = 12.dp)) {
                Text("Cambiar clave")
            }
        } else {
            TextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Nueva clave") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
            AppButton(
                enabled = draft.isNotBlank(),
                onClick = {
                    keys.geminiKey = draft.trim()
                    stored = draft.trim()
                    AppLog.i("AJUSTES", "Clave de Gemini actualizada")
                    editing = false
                    draft = ""
                    status = "Clave guardada."
                },
                modifier = Modifier.padding(top = 8.dp),
            ) { Text("Guardar") }
            TextButton(onClick = { editing = false; draft = "" }) { Text("Cancelar") }
        }

        AppButton(
            enabled = !checking && (if (editing) draft.isNotBlank() else stored.isNotBlank()),
            onClick = {
                val active = if (editing) draft.trim() else stored
                checking = true
                status = "Comprobando..."
                scope.launch {
                    status = try {
                        val reply = GeminiClient.ping(active)
                        AppLog.i("GEMINI", "Comprobación correcta: ${reply.take(50)}")
                        "Conexión correcta. Gemini respondió: ${reply.trim()}"
                    } catch (e: Exception) {
                        AppLog.e("GEMINI", "Comprobación fallida: ${e.message}", e)
                        "Error de conexión: ${e.message}"
                    } finally {
                        checking = false
                    }
                }
            },
            modifier = Modifier.padding(top = 12.dp),
        ) { Text("Comprobar conexión") }

        if (stored.isNotBlank() && !editing) {
            AppButton(onClick = { confirmDelete = true }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Borrar clave")
            }
        }

        status?.let { Text(it, Modifier.padding(top = 12.dp)) }
    }

    if (confirmChange) {
        AlertDialog(
            onDismissRequest = { confirmChange = false },
            title = { Text("¿Cambiar la clave?") },
            text = { Text("Solo cambia la clave si sabes que la anterior ya no sirve.") },
            confirmButton = {
                AppButton(onClick = {
                    confirmChange = false
                    editing = true
                }) { Text("Sí, cambiar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmChange = false }) { Text("No") }
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Borrar la clave?") },
            text = { Text("La IA dejará de funcionar hasta que añadas otra clave.") },
            confirmButton = {
                AppButton(onClick = {
                    confirmDelete = false
                    keys.geminiKey = null
                    stored = ""
                    status = "Clave borrada."
                }) { Text("Sí, borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("No") }
            },
        )
    }
}

// Muestra solo el principio y el final de la clave.
private fun mask(key: String): String =
    if (key.length <= 8) "••••••••" else key.take(4) + "••••••••" + key.takeLast(4)
