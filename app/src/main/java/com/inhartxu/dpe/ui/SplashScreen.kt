package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Una coma de la marca: cabeza redonda con su cola, y la letra que va dentro.
// Las coordenadas están en el mismo sistema que el icono (108 unidades).
private data class Comma(
    val headX: Double,
    val headY: Double,
    val tipX: Double,
    val tipY: Double,
    val base1X: Double,
    val base1Y: Double,
    val base2X: Double,
    val base2Y: Double,
    val letter: String,
)

private val commas = listOf(
    Comma(54.0, 36.0, 76.0, 36.0, 48.21, 42.89, 48.21, 29.11, "D"),
    Comma(69.59, 63.0, 58.59, 82.05, 78.45, 61.44, 66.51, 54.54, "P"),
    Comma(38.41, 63.0, 27.41, 43.95, 35.33, 71.46, 47.27, 64.56, "E"),
)

// Pantalla de inicio: la marca de sello con las tres comas negras, con las letras D, P y E dentro,
// y alrededor el anillo de picos. Se ve un momento antes de entrar en la app.
@Composable
fun SplashScreen() {
    val ink = Color(0xFFD32F2F) // rojo
    val paper = Color.White
    val sealSize = 240.dp
    val dpPerUnit = 240.0 / 108.0 // tamaño de una unidad de la marca, en dp

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(sealSize), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(sealSize)) {
                val u = size.minDimension / 108f
                fun pt(x: Double, y: Double) = Offset((x * u).toFloat(), (y * u).toFloat())

                // Anillo de picos alrededor de la marca.
                val spikes = 36
                for (i in 0 until spikes) {
                    val a0 = 2 * PI * i / spikes
                    val a1 = 2 * PI * (i + 0.5) / spikes
                    val a2 = 2 * PI * (i + 1) / spikes
                    val p0 = pt(54 + 40 * cos(a0), 54 + 40 * sin(a0))
                    val tip = pt(54 + 52 * cos(a1), 54 + 52 * sin(a1))
                    val p2 = pt(54 + 40 * cos(a2), 54 + 40 * sin(a2))
                    val spike = Path().apply {
                        moveTo(p0.x, p0.y)
                        lineTo(tip.x, tip.y)
                        lineTo(p2.x, p2.y)
                        close()
                    }
                    drawPath(spike, ink)
                }

                // Las tres comas negras: cabeza redonda y cola.
                commas.forEach { c ->
                    drawCircle(color = ink, radius = 9f * u, center = pt(c.headX, c.headY))
                    val tail = Path().apply {
                        val tip = pt(c.tipX, c.tipY)
                        val b1 = pt(c.base1X, c.base1Y)
                        val b2 = pt(c.base2X, c.base2Y)
                        moveTo(tip.x, tip.y)
                        lineTo(b1.x, b1.y)
                        lineTo(b2.x, b2.y)
                        close()
                    }
                    drawPath(tail, ink)
                }
            }

            // Las letras dentro de cada coma, en el color de fondo para que se lean sobre lo negro.
            commas.forEach { c ->
                Text(
                    c.letter,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = paper,
                    modifier = Modifier.offset(
                        x = ((c.headX - 54.0) * dpPerUnit).toFloat().dp,
                        y = ((c.headY - 54.0) * dpPerUnit).toFloat().dp,
                    ),
                )
            }
        }
    }
}
