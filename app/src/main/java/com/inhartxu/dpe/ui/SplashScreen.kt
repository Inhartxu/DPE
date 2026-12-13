package com.inhartxu.dpe.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inhartxu.dpe.BuildConfig
import kotlin.math.PI
import kotlin.math.sin

// Cuánto dura la pantalla de carga antes de entrar en la app (incluye el acercamiento final).
const val SPLASH_DURATION_MS = 5000
// Último tramo: la bola se acerca a la pantalla y se desvanece para entrar en la app.
private const val SPLASH_ZOOM_MS = 900

// Una coma de nuestro logo: cabeza redonda con su cola, y la letra que va dentro.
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

// Pantalla de inicio: una bola de Navidad con nuestro logo dentro se mueve de un lado a otro
// sobre el fondo elegido. Al final, la bola se acerca a la pantalla y se desvanece para entrar en la app.
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val ink = Color(0xFF111111) // negro

    // Recorrido de la bola: de izquierda a derecha y vuelta, despacio.
    val swing by rememberInfiniteTransition(label = "swing").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "swing",
    )

    // Barra de carga: se llena durante la carga. Después, la bola se acerca y se desvanece.
    val progress = remember { Animatable(0f) }
    val zoom = remember { Animatable(0f) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(SPLASH_DURATION_MS - SPLASH_ZOOM_MS, easing = LinearOutSlowInEasing))
        zoom.animateTo(1f, tween(SPLASH_ZOOM_MS, easing = FastOutLinearInEasing))
        onFinished()
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f + zoom.value * 6f
                    scaleX = s
                    scaleY = s
                    alpha = 1f - zoom.value
                },
        ) {
            val r = minOf(size.width, size.height) * 0.11f
            val cx = r * 1.4f + (size.width - r * 2.8f) * swing
            val cy = size.height * 0.42f - r * 0.5f * sin(swing * PI).toFloat()
            rotate(degrees = (swing * 2f - 1f) * 12f, pivot = Offset(cx, cy)) {
                drawChristmasBall(cx, cy, r, measurer)
            }
        }

        // Arriba: nombre a la izquierda y versión a la derecha.
        Row(
            Modifier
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

// Bola de Navidad roja y brillante, con tapa dorada y lazo, y nuestro logo en blanco dentro.
private fun DrawScope.drawChristmasBall(cx: Float, cy: Float, r: Float, measurer: TextMeasurer) {
    val gold = Color(0xFFD4AF37)
    val red = Color(0xFFD32F2F)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B6B), red, Color(0xFF7F0000)),
            center = Offset(cx - r * 0.35f, cy - r * 0.4f),
            radius = r * 1.8f,
        ),
        radius = r,
        center = Offset(cx, cy),
    )

    // Lazo dorado de arriba y tapa dorada sobre la bola.
    drawArc(
        color = gold,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.2f, cy - r * 1.22f),
        size = Size(r * 0.4f, r * 0.4f),
        style = Stroke(width = r * 0.08f),
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(cx - r * 0.4f, cy - r * 1.02f),
        size = Size(r * 0.8f, r * 0.3f),
        cornerRadius = CornerRadius(r * 0.08f),
    )

    // Nuestro logo dentro de la bola: las tres comas en blanco, con las letras en rojo.
    val u = r / 51f
    commas.forEach { c -> drawComma(c, cx, cy, u, Color.White) }
    commas.forEach { c ->
        val style = TextStyle(
            color = red,
            fontWeight = FontWeight.Bold,
            fontSize = (9f * u * 1.3f / density).sp,
        )
        val layout = measurer.measure(c.letter, style)
        val head = Offset(cx + ((c.headX - 54.0) * u).toFloat(), cy + ((c.headY - 54.0) * u).toFloat())
        drawText(
            layout,
            topLeft = Offset(head.x - layout.size.width / 2f, head.y - layout.size.height / 2f),
        )
    }
}

// Una coma del logo: cabeza redonda y cola que se curva un poco y acaba redondeada.
private fun DrawScope.drawComma(c: Comma, cx: Float, cy: Float, u: Float, color: Color) {
    fun pt(x: Double, y: Double) = Offset(cx + ((x - 54.0) * u).toFloat(), cy + ((y - 54.0) * u).toFloat())

    drawCircle(color, radius = 9f * u, center = pt(c.headX, c.headY))

    val tip = pt(c.tipX, c.tipY)
    val b1 = pt(c.base1X, c.base1Y)
    val b2 = pt(c.base2X, c.base2Y)
    val g = Offset((tip.x + b1.x + b2.x) / 3f, (tip.y + b1.y + b2.y) / 3f)
    // La punta se retira un poco hacia dentro y se remata con un círculo: así queda redondeada.
    val tipIn = Offset(tip.x + (g.x - tip.x) * 0.15f, tip.y + (g.y - tip.y) * 0.15f)

    // Los lados de la cola se curvan un poco hacia fuera.
    fun bow(a: Offset, b: Offset): Offset {
        val mx = (a.x + b.x) / 2f
        val my = (a.y + b.y) / 2f
        return Offset(mx + (mx - g.x) * 0.35f, my + (my - g.y) * 0.35f)
    }
    val c1 = bow(tipIn, b1)
    val c2 = bow(b2, tipIn)
    val tail = Path().apply {
        moveTo(tipIn.x, tipIn.y)
        quadraticBezierTo(c1.x, c1.y, b1.x, b1.y)
        lineTo(b2.x, b2.y)
        quadraticBezierTo(c2.x, c2.y, tipIn.x, tipIn.y)
        close()
    }
    drawPath(tail, color)
    drawCircle(color, radius = 3.2f * u, center = tipIn)
}
