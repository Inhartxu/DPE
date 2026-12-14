package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONObject

// Datos de un mapa mental: tema central, resumen y ramas (concepto + explicación).
data class MindBranch(val concept: String, val explanation: String)

data class MindMap(val title: String, val summary: String, val branches: List<MindBranch>)

object MindMapParser {
    // Lee el JSON que devuelve Gemini. Busca el primer "{" y el último "}" por si el modelo añade texto alrededor.
    fun parse(raw: String): MindMap {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        require(start >= 0 && end > start) { "La respuesta no contiene un mapa válido." }
        val obj = JSONObject(raw.substring(start, end + 1))
        val arr = obj.optJSONArray("ramas") ?: error("El mapa no tiene ramas.")
        val branches = (0 until arr.length()).map { i ->
            val b = arr.getJSONObject(i)
            MindBranch(b.optString("concepto"), b.optString("explicacion"))
        }
        require(branches.isNotEmpty()) { "El mapa no tiene ramas." }
        return MindMap(
            title = obj.optString("titulo"),
            summary = obj.optString("resumen"),
            branches = branches,
        )
    }
}

// Colores pastel de las nubes, como en el mapa de ejemplo.
private val bubbleColors = listOf(
    Color(0xFFB9A3D9), // lila
    Color(0xFFA8D8EA), // azul claro
    Color(0xFFB5D88A), // verde
    Color(0xFFA5D6B7), // menta
    Color(0xFFF2C79B), // melocotón
    Color(0xFFE59BC4), // rosa
)

@Composable
fun MindMapView(map: MindMap, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            // Cuadrícula suave de fondo, como en el mapa de ejemplo.
            .drawBehind {
                val step = 24.dp.toPx()
                val line = Color.Gray.copy(alpha = 0.18f)
                var x = 0f
                while (x < size.width) {
                    drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Volver al tema") }

        // Tema central.
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 2.dp,
            ) {
                Text(
                    map.title.ifBlank { "Mapa mental" },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                )
            }
        }

        // Resumen: título grande y el texto debajo, bien legible.
        if (map.summary.isNotBlank()) {
            Text(
                "Resumen",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            )
            Text(
                map.summary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }

        // Cada rama: la nube con el concepto a la izquierda y, a su lado, cómo se hace o qué incluye.
        map.branches.forEachIndexed { index, branch ->
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = bubbleColors[index % bubbleColors.size],
                    tonalElevation = 2.dp,
                    modifier = Modifier.width(140.dp),
                ) {
                    Text(
                        branch.concept,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 18.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                // Explicación en letra grande: cómo se hace o qué incluye.
                Text(
                    branch.explanation,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
