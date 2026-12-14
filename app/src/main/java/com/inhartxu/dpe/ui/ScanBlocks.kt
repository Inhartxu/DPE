package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Cada foto escaneada se guarda como un bloque separado por este carácter invisible.
const val SCAN_SEP = "\n\n\u001E\n\n"

fun scanBlocks(text: String): List<String> =
    text.split(SCAN_SEP).map { it.trim() }.filter { it.isNotBlank() }

// Texto normal para Gemini: los bloques se unen con líneas en blanco.
fun plainScan(text: String): String = scanBlocks(text).joinToString("\n\n")

// Cada escaneo con su número grande (1., 2., ...) y debajo el texto de esa foto.
@Composable
fun ScanBlocksView(text: String, modifier: Modifier = Modifier) {
    val blocks = scanBlocks(text)
    if (blocks.isEmpty()) {
        Text("Todavía no has escaneado nada.", style = MaterialTheme.typography.bodyLarge, modifier = modifier)
        return
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        blocks.forEachIndexed { index, block ->
            Column {
                Text(
                    "${index + 1}.",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    block,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 30.sp),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}
