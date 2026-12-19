package com.inhartxu.dpe.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import kotlinx.coroutines.delay
import com.inhartxu.dpe.log.AppLog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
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
import kotlin.math.cos
import kotlin.math.sin

// Cuánto dura la pantalla de carga antes de entrar en la app.
const val SPLASH_DURATION_MS = 9000

// Tiempo de la animación de las cartas y el logo, antes de la barra de carga.
private const val INTRO_MS = 4600
// Último tramo: la pantalla se desvanece despacio para entrar en la app.
private const val SPLASH_FADE_MS = 500

// Animaciones de la pantalla de carga, elegibles en Ajustes.
const val SPLASH_NAVIDAD = 0      // bola de Navidad con nuestro logo, balanceándose
const val SPLASH_POR_DEFECTO = 1  // nuestro logo girando
const val SPLASH_CARTAS = 2        // tres cartas con las letras D, P, E, y después el logo

private val INK = Color(0xFF111111) // negro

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

// Pantalla de carga: la animación elegida, la barra de carga y, al final, un desvanecimiento hasta entrar en la app.
@Composable
fun SplashScreen(style: Int, onFinished: () -> Unit) {
    // Fase de la animación: una vuelta (o una oscilación) completa cada 2,4 segundos.
    val phase by rememberInfiniteTransition(label = "phase").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    // Barra de carga: se llena durante la carga; después la pantalla se desvanece.
    // Cartas: se abren en abanico, aparece el logo, y luego empieza la barra de carga.
    // Solo se ve la animación elegida: con Cartas se muestran las cartas; si no, la animación de siempre.
    val cardsMode = style == SPLASH_CARTAS
    val spread = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val introAlpha = remember { Animatable(if (cardsMode) 1f else 0f) }
    val canvasAlpha = remember { Animatable(if (cardsMode) 0f else 1f) }
    val progress = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val measurer = rememberTextMeasurer()
    LaunchedEffect(Unit) {
        AppLog.i("APP", "Pantalla de carga mostrada (animación $style)")
        if (cardsMode) {
            spread.animateTo(1f, tween(1600, easing = FastOutSlowInEasing))
            logoAlpha.animateTo(1f, tween(900))
            delay(1400)
            // Con Cartas no hay más animación: al acabar las cartas, solo queda la barra de carga.
            introAlpha.animateTo(0f, tween(700))
        }
        val introMs = if (cardsMode) INTRO_MS else 0
        progress.animateTo(1f, tween(SPLASH_DURATION_MS - SPLASH_FADE_MS - introMs, easing = LinearOutSlowInEasing))
        fade.animateTo(0f, tween(SPLASH_FADE_MS, easing = LinearEasing))
        onFinished()
    }

    Box(Modifier.fillMaxSize()) {
        // Tres cartas en abanico y el logo debajo.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = introAlpha.value * fade.value },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(260.dp, 300.dp), contentAlignment = Alignment.Center) {
                listOf(
                    Color(0xFFFFCDBF) to "D",
                    Color(0xFFD1C4E9) to "P",
                    Color(0xFFB2DFDB) to "E",
                ).forEachIndexed { i, (color, letter) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = color,
                        border = BorderStroke(2.dp, INK),
                        modifier = Modifier
                            .size(150.dp, 210.dp)
                            .graphicsLayer {
                                rotationZ = (i - 1) * 24f * spread.value
                                translationX = (i - 1) * 60.dp.toPx() * spread.value
                            },
                    ) {
                        // La letra del logo va escrita en cada carta.
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                letter,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Black,
                                color = INK,
                            )
                        }
                    }
                }
            }
            DpeLogo(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 180.dp)
                    .graphicsLayer { alpha = logoAlpha.value },
            )
        }

        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = fade.value * canvasAlpha.value }) {
            when (style) {
                SPLASH_POR_DEFECTO -> drawSpinningSeal(phase, measurer)
                else -> drawPendulumBall(progress.value, measurer)
            }
        }

        // Arriba: nombre a la izquierda y versión a la derecha.
        Row(
            Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .graphicsLayer { alpha = fade.value }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("inhartxu", style = MaterialTheme.typography.titleSmall, color = INK)
            Spacer(Modifier.weight(1f))
            Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall, color = INK)
        }

        // Botón para saltar la animación y entrar directamente en la app.
        // Con su cuadradito del color de los cuadritos, como el resto de botones.
        Surface(
            onClick = onFinished,
            shape = RoundedCornerShape(50),
            color = LocalButtonColor.current,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { alpha = fade.value }
                .padding(bottom = 96.dp),
        ) {
            Text(
                "Saltar animación",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }

        // Barra de carga abajo del todo.
        LinearProgressIndicator(
            progress = { progress.value },
            color = INK,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.6f)
                .graphicsLayer { alpha = fade.value }
                .padding(bottom = 48.dp),
        )
    }
}

// Navidad: la bola roja con nuestro logo cuelga de un hilo y se balancea como un péndulo.
// El balanceo se apaga hasta quedarse quieta cuando termina la carga.
private fun DrawScope.drawPendulumBall(progress: Float, measurer: TextMeasurer) {
    val r = minOf(size.width, size.height) * 0.15f
    val len = size.height * 0.42f
    val pivot = Offset(size.width / 2f, 0f)
    // Ángulo: empieza con 24 grados y se va apagando hasta casi cero al final.
    val theta = Math.toRadians(swingDegrees(progress).toDouble()).toFloat()
    val cx = pivot.x + len * sin(theta)
    val cy = pivot.y + len * cos(theta)
    // El hilo va desde arriba hasta el lazo de la bola.
    drawLine(
        color = Color(0xFF9E9E9E),
        start = pivot,
        end = Offset(cx - sin(theta) * 1.22f * r, cy - cos(theta) * 1.22f * r),
        strokeWidth = 3f,
    )
    // La bola gira con el péndulo, para que el lazo siga apuntando al hilo.
    rotate(degrees = -Math.toDegrees(theta.toDouble()).toFloat(), pivot = Offset(cx, cy)) {
        drawChristmasBall(cx, cy, r, measurer)
    }
}

// Por defecto: nuestro logo girando en el centro de la pantalla.
// Un solo balanceo: sale rápido a la derecha, va a la izquierda, vuelve a la derecha un poco
// y se para en el centro. Entre cada punto se usa una curva suave (sin brusquedades).
private val swingKeys = listOf(
    0.00f to 0f,     // reposo en el centro
    0.18f to 32f,    // derecha, fuerte y rápido
    0.46f to -26f,   // izquierda, fuerte
    0.70f to 9f,     // derecha, más corto
    0.88f to -3f,    // izquierda, casi parado
    1.00f to 0f,     // parado en el centro
)

private fun swingDegrees(p: Float): Float {
    val t = p.coerceIn(0f, 1f)
    for (i in 0 until swingKeys.size - 1) {
        val (t0, a0) = swingKeys[i]
        val (t1, a1) = swingKeys[i + 1]
        if (t <= t1) {
            val f = (t - t0) / (t1 - t0)
            val ease = (1f - cos(PI.toFloat() * f)) / 2f
            return a0 + (a1 - a0) * ease
        }
    }
    return 0f
}

private fun DrawScope.drawSpinningSeal(phase: Float, measurer: TextMeasurer) {
    val cx = size.width / 2f
    val cy = size.height * 0.42f
    val u = minOf(size.width, size.height) * 0.5f / 108f
    rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
        commas.forEach { c -> drawComma(c, cx, cy, u, INK) }
        commas.forEach { c -> drawCommaLetter(c, cx, cy, u, measurer, Color.White) }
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
    commas.forEach { c -> drawCommaLetter(c, cx, cy, u, measurer, red) }
}

// Letra de una coma, centrada en su cabeza.
private fun DrawScope.drawCommaLetter(
    c: Comma,
    cx: Float,
    cy: Float,
    u: Float,
    measurer: TextMeasurer,
    color: Color,
) {
    val style = TextStyle(
        color = color,
        fontWeight = FontWeight.Bold,
        fontSize = (9f * u * 1.3f / density).sp,
    )
    val layout = measurer.measure(c.letter, style)
    val headX = cx + ((c.headX - 54.0) * u).toFloat()
    val headY = cy + ((c.headY - 54.0) * u).toFloat()
    drawText(
        layout,
        topLeft = Offset(headX - layout.size.width / 2f, headY - layout.size.height / 2f),
    )
}

// Una coma del logo: cabeza redonda y cola que se curva un poco y acaba en punta.
private fun DrawScope.drawComma(c: Comma, cx: Float, cy: Float, u: Float, color: Color) {
    fun pt(x: Double, y: Double) = Offset(cx + ((x - 54.0) * u).toFloat(), cy + ((y - 54.0) * u).toFloat())

    drawCircle(color, radius = 9f * u, center = pt(c.headX, c.headY))

    val tip = pt(c.tipX, c.tipY)
    val b1 = pt(c.base1X, c.base1Y)
    val b2 = pt(c.base2X, c.base2Y)
    val g = Offset((tip.x + b1.x + b2.x) / 3f, (tip.y + b1.y + b2.y) / 3f)

    // Los lados de la cola se curvan un poco hacia fuera.
    fun bow(a: Offset, b: Offset): Offset {
        val mx = (a.x + b.x) / 2f
        val my = (a.y + b.y) / 2f
        return Offset(mx + (mx - g.x) * 0.35f, my + (my - g.y) * 0.35f)
    }
    val c1 = bow(tip, b1)
    val c2 = bow(b2, tip)
    // La punta acaba en un vértice afilado, sin bolita.
    val tail = Path().apply {
        moveTo(tip.x, tip.y)
        quadraticBezierTo(c1.x, c1.y, b1.x, b1.y)
        lineTo(b2.x, b2.y)
        quadraticBezierTo(c2.x, c2.y, tip.x, tip.y)
        close()
    }
    drawPath(tail, color)
}
