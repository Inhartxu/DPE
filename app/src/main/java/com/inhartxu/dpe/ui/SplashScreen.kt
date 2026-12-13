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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.BuildConfig

// Cuánto dura la pantalla de carga antes de entrar en la app (incluye el acercamiento final).
const val SPLASH_DURATION_MS = 5000
// Nubes rosas que pasan despacito por detrás del sello. Cada una tiene su altura, tamaño y punto de partida.
private data class Cloud(val y: Float, val scale: Float, val offset: Float)

private val clouds = listOf(
    Cloud(y = 0.12f, scale = 1.0f, offset = 0.00f),
    Cloud(y = 0.30f, scale = 0.7f, offset = 0.45f),
    Cloud(y = 0.66f, scale = 1.2f, offset = 0.20f),
    Cloud(y = 0.84f, scale = 0.8f, offset = 0.70f),
)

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

    // Las nubes avanzan despacio, de izquierda a derecha, y vuelven a empezar.
    val drift by rememberInfiniteTransition(label = "clouds").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "clouds",
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - zoom.value }) {
            clouds.forEach { c ->
                val r = 16.dp.toPx() * c.scale
                val span = size.width + r * 8f
                val x = ((drift + c.offset) % 1f) * span - r * 4f
                drawCloud(x = x, y = size.height * c.y, r = r)
            }
        }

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

// Una nube rosa: cuerpo redondeado con tres bultos y un brillo claro arriba.
private fun DrawScope.drawCloud(x: Float, y: Float, r: Float) {
    val body = Color(0xFFF48FB1).copy(alpha = 0.75f)
    val highlight = Color(0xFFFCE4EC).copy(alpha = 0.9f)
    drawRoundRect(
        color = body,
        topLeft = Offset(x - r * 2.2f, y - r * 0.1f),
        size = Size(r * 4.4f, r * 1.2f),
        cornerRadius = CornerRadius(r * 0.6f),
    )
    drawCircle(body, radius = r, center = Offset(x - r * 0.9f, y))
    drawCircle(body, radius = r * 1.3f, center = Offset(x, y - r * 0.5f))
    drawCircle(body, radius = r * 0.9f, center = Offset(x + r * 1.0f, y))
    drawCircle(highlight, radius = r * 0.45f, center = Offset(x - r * 0.1f, y - r * 1.0f))
}
