package com.inhartxu.dpe.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.log.AppLog

// Muestra los registros de la app. Se pueden copiar para enviarlos cuando haya un error.
@Composable
fun LogsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf(AppLog.read()) }

    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Ajustes") }
        Text("Logs", style = MaterialTheme.typography.headlineMedium)

        Row(Modifier.fillMaxWidth()) {
            Button(onClick = { text = AppLog.read() }) { Text("Actualizar") }
            Button(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("DPE logs", text))
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Copiar") }
            Button(
                onClick = {
                    AppLog.clear()
                    text = AppLog.read()
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Borrar") }
        }

        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 12.dp)) {
            Text(
                text.ifBlank { "Todavía no hay registros." },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
