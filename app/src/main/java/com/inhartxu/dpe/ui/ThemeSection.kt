package com.inhartxu.dpe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.settings.ThemeSettings
import com.inhartxu.dpe.settings.backgroundPresets
import com.inhartxu.dpe.settings.buttonPresets
import com.inhartxu.dpe.settings.fontPresets
import com.inhartxu.dpe.settings.patternPresets
import com.inhartxu.dpe.settings.textPresets

// Fondo tipo tablero de ajedrez, con los dos colores que elijas en Ajustes.
@Composable
fun ChessBackground(light: Color, dark: Color, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val cell = 48.dp.toPx()
                var row = 0
                var y = 0f
                while (y < size.height) {
                    var col = 0
                    var x = 0f
                    while (x < size.width) {
                        drawRect(
                            color = if ((row + col) % 2 == 0) light else dark,
                            topLeft = Offset(x, y),
                            size = Size(cell, cell),
                        )
                        x += cell
                        col++
                    }
                    y += cell
                    row++
                }
            },
    ) { content() }
}

// Fondo tipo panal de abeja, con hexágonos del color claro y el borde del color oscuro.
@Composable
fun HoneycombBackground(fill: Color, line: Color, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val r = 26.dp.toPx()
                val w = sqrt(3f) * r
                val h = 1.5f * r
                val stroke = 2.dp.toPx()
                var row = 0
                var cy = -r
                while (cy < size.height + r) {
                    var cx = if (row % 2 == 0) -w else -w / 2f
                    while (cx < size.width + w) {
                        val path = Path().apply {
                            for (i in 0 until 6) {
                                val angle = Math.toRadians(60.0 * i - 30.0)
                                val x = cx + r * cos(angle).toFloat()
                                val y = cy + r * sin(angle).toFloat()
                                if (i == 0) moveTo(x, y) else lineTo(x, y)
                            }
                            close()
                        }
                        drawPath(path, fill)
                        drawPath(path, line, style = Stroke(stroke))
                        cx += w
                    }
                    cy += h
                    row++
                }
            },
    ) { content() }
}

// Círculo que muestra un color.
@Composable
private fun ColorCircle(color: Long, diameter: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(diameter)
            .clip(CircleShape)
            .background(Color(color))
            .border(1.dp, Color.Gray, CircleShape),
    )
}

// Fila con el nombre del ajuste y un círculo con el color actual. Al pulsarlo se abre la lista.
@Composable
private fun ColorRow(label: String, color: Long, onOpen: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        ColorCircle(color, 32.dp, Modifier.clickable { onOpen() })
    }
}

// Ventana con todos los colores disponibles, cada uno con su círculo.
@Composable
private fun ColorDialog(
    title: String,
    colors: List<Pair<String, Long>>,
    selected: Long,
    onPick: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                colors.forEach { (name, value) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(value) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ColorCircle(value, 32.dp)
                        Text(
                            if (value == selected) "$name  ✓" else name,
                            Modifier.padding(start = 12.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
    )
}

// Opciones de aspecto: fondo o colores del ajedrez, tamaño de letra y restablecer.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeSection(
    theme: ThemeSettings,
    onChange: (ThemeSettings) -> Unit,
    onReset: () -> Unit,
) {
    var pickingBackground by remember { mutableStateOf(false) }
    var pickingText by remember { mutableStateOf(false) }
    var pickingLight by remember { mutableStateOf(false) }
    var pickingDark by remember { mutableStateOf(false) }
    var pickingButton by remember { mutableStateOf(false) }

    Column(Modifier.padding(top = 16.dp)) {
        Text("Aspecto", style = MaterialTheme.typography.titleMedium)

        Text("Dibujo de fondo", Modifier.padding(top = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            patternPresets.forEach { (name, value) ->
                AppButton(
                    onClick = { onChange(theme.copy(pattern = value)) },
                    modifier = Modifier.padding(end = 4.dp),
                ) { Text(if (theme.pattern == value) "$name ✓" else name) }
            }
        }

        // Ajedrez y panal usan dos colores; Navidad, Halloween y la galería tienen su propio aspecto.
        when (theme.pattern) {
            1, 2 -> {
                ColorRow(label = "Color claro del dibujo", color = theme.chessLight, onOpen = { pickingLight = true })
                ColorRow(label = "Color oscuro del dibujo", color = theme.chessDark, onOpen = { pickingDark = true })
            }
            0 -> ColorRow(label = "Fondo", color = theme.background, onOpen = { pickingBackground = true })
        }

        ColorRow(label = "Color de letra", color = theme.text, onOpen = { pickingText = true })
        ColorRow(label = "Color de los cuadritos", color = theme.buttonColor, onOpen = { pickingButton = true })
        AppButton(
            onClick = { onChange(theme.copy(boxedButtons = !theme.boxedButtons)) },
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text(if (theme.boxedButtons) "Quitar cuadraditos de los botones" else "Volver a poner los cuadraditos")
        }

        Text("Tamaño de letra", Modifier.padding(top = 12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            fontPresets.forEach { (name, scale) ->
                AppButton(
                    onClick = { onChange(theme.copy(fontScale = scale)) },
                    modifier = Modifier.padding(end = 4.dp),
                ) { Text(name) }
            }
        }

        AppButton(onClick = onReset, modifier = Modifier.padding(top = 16.dp)) {
            Text("Restablecer colores y letra")
        }
    }

    if (pickingBackground) {
        ColorDialog(
            title = "Fondo",
            colors = backgroundPresets,
            selected = theme.background,
            onPick = { color ->
                onChange(theme.copy(background = color))
                pickingBackground = false
            },
            onDismiss = { pickingBackground = false },
        )
    }

    if (pickingLight) {
        ColorDialog(
            title = "Cuadro claro",
            colors = backgroundPresets,
            selected = theme.chessLight,
            onPick = { color ->
                onChange(theme.copy(chessLight = color))
                pickingLight = false
            },
            onDismiss = { pickingLight = false },
        )
    }

    if (pickingDark) {
        ColorDialog(
            title = "Cuadro oscuro",
            colors = backgroundPresets,
            selected = theme.chessDark,
            onPick = { color ->
                onChange(theme.copy(chessDark = color))
                pickingDark = false
            },
            onDismiss = { pickingDark = false },
        )
    }

    if (pickingButton) {
        ColorDialog(
            title = "Color de los cuadritos",
            colors = buttonPresets,
            selected = theme.buttonColor,
            onPick = { color ->
                onChange(theme.copy(buttonColor = color))
                pickingButton = false
            },
            onDismiss = { pickingButton = false },
        )
    }
    if (pickingText) {
        ColorDialog(
            title = "Color de letra",
            colors = textPresets,
            selected = theme.text,
            onPick = { color ->
                onChange(theme.copy(text = color))
                pickingText = false
            },
            onDismiss = { pickingText = false },
        )
    }
}
