package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.settings.ThemeSettings
import com.inhartxu.dpe.settings.backgroundPresets
import com.inhartxu.dpe.settings.fontPresets
import com.inhartxu.dpe.settings.textPresets

// Opciones de aspecto: fondo, color de letra, tamaño de letra y restablecer.
@Composable
fun ThemeSection(
    theme: ThemeSettings,
    onChange: (ThemeSettings) -> Unit,
    onReset: () -> Unit,
) {
    Column(Modifier.padding(top = 16.dp)) {
        Text("Aspecto", style = MaterialTheme.typography.titleMedium)

        Text("Fondo", Modifier.padding(top = 8.dp))
        Row {
            backgroundPresets.forEach { (name, color) ->
                Button(
                    onClick = { onChange(theme.copy(background = color)) },
                    modifier = Modifier.padding(end = 4.dp),
                ) { Text(name) }
            }
        }

        Text("Color de letra", Modifier.padding(top = 8.dp))
        Row {
            textPresets.forEach { (name, color) ->
                Button(
                    onClick = { onChange(theme.copy(text = color)) },
                    modifier = Modifier.padding(end = 4.dp),
                ) { Text(name) }
            }
        }

        Text("Tamaño de letra", Modifier.padding(top = 8.dp))
        Row {
            fontPresets.forEach { (name, scale) ->
                Button(
                    onClick = { onChange(theme.copy(fontScale = scale)) },
                    modifier = Modifier.padding(end = 4.dp),
                ) { Text(name) }
            }
        }

        Button(onClick = onReset, modifier = Modifier.padding(top = 16.dp)) {
            Text("Restablecer colores y letra")
        }
    }
}
