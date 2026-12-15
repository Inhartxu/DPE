package com.inhartxu.dpe.ui

import android.content.ClipData
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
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
            AppButton(onClick = { text = AppLog.read() }) { Text("Actualizar") }
            AppButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("DPE logs", text))
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Copiar") }
            AppButton(
                onClick = {
                    AppLog.clear()
                    text = AppLog.read()
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Borrar") }
        }

        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            AppButton(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, AppLog.read())
                    }
                    context.startActivity(Intent.createChooser(send, "Compartir logs"))
                },
            ) { Text("Compartir texto") }
            AppButton(
                onClick = {
                    val dir = File(context.cacheDir, "logs").apply { mkdirs() }
                    val csv = File(dir, "dpe-logs.csv").apply { writeText(AppLog.readCsv()) }
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csv)
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "Compartir CSV"))
                },
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Compartir CSV") }
        }

        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 12.dp)) {
            Text(
                text.ifBlank { "Todavía no hay registros." },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
