package com.inhartxu.dpe.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.BuildConfig

// Cuánto dura la pantalla de carga antes de entrar en la app (incluye el acercamiento final).
const val SPLASH_DURATION_MS = 5000
// Último tramo: el sello se acerca a la pantalla y se desvanece para entrar en la app.
private const val SPLASH_ZOOM_MS = 900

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

// Pantalla de inicio: la marca de sello con las tres comas negras, con las letras D, P y E dentro.
// El sello gira en círculo y, abajo, una barra muestra cuánto falta para entrar.
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val ink = Color(0xFF111111) // negro
    val paper = Color.White
    val sealSize = 240.dp
    val dpPerUnit = 240.0 / 108.0 // tamaño de una unidad de la marca, en dp

    // Giro continuo del sello: una vuelta completa cada 2,5 segundos.
    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
        label = "spin",
    )

    // Barra de carga: se llena durante la carga. Después, el sello se acerca y se desvanece.
    val progress = remember { Animatable(0f) }
    val zoom = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(SPLASH_DURATION_MS - SPLASH_ZOOM_MS, easing = LinearOutSlowInEasing))
        zoom.animateTo(1f, tween(SPLASH_ZOOM_MS, easing = FastOutLinearInEasing))
        onFinished()
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(sealSize)
                .graphicsLayer {
                    rotationZ = spin
                    // Se acerca a la pantalla y se desvanece hasta entrar en la app.
                    val s = 1f + zoom.value * 7f
                    scaleX = s
                    scaleY = s
                    alpha = 1f - zoom.value
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(sealSize)) {
                val u = size.minDimension / 108f
                fun pt(x: Double, y: Double) = Offset((x * u).toFloat(), (y * u).toFloat())

                // Las tres comas negras: cabeza redonda y cola.
                commas.forEach { c ->
                    drawCircle(color = ink, radius = 9f * u, center = pt(c.headX, c.headY))
                    val tail = Path().apply {
                        val tip = pt(c.tipX, c.tipY)
                        val b1 = pt(c.base1X, c.base1Y)
                        val b2 = pt(c.base2X, c.base2Y)
                        // Los lados de la cola se curvan un poco hacia fuera, como una coma.
                        val g = Offset((tip.x + b1.x + b2.x) / 3f, (tip.y + b1.y + b2.y) / 3f)
                        fun bow(a: Offset, b: Offset): Offset {
                            val mx = (a.x + b.x) / 2f
                            val my = (a.y + b.y) / 2f
                            return Offset(mx + (mx - g.x) * 0.35f, my + (my - g.y) * 0.35f)
                        }
                        val c1 = bow(tip, b1)
                        val c2 = bow(b2, tip)
                        moveTo(tip.x, tip.y)
                        quadraticBezierTo(c1.x, c1.y, b1.x, b1.y)
                        lineTo(b2.x, b2.y)
                        quadraticBezierTo(c2.x, c2.y, tip.x, tip.y)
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

        // Arriba: nombre a la izquierda y versión a la derecha.
        Row(
            Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .fillMaxWidth()
                .graphicsLayer { alpha = 1f - zoom.value }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("inhartxu", style = MaterialTheme.typography.titleSmall, color = ink)
            Spacer(Modifier.weight(1f))
            Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall, color = ink)
        }

        // Barra de carga abajo del todo.
        LinearProgressIndicator(
            progress = { progress.value },
            color = ink,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.6f)
                .graphicsLayer { alpha = 1f - zoom.value }
                .padding(bottom = 48.dp),
        )
    }
}

