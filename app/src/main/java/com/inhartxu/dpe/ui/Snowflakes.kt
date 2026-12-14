package com.inhartxu.dpe.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Copos de nieve que caen despacio por detrás de la app. Cada copo tiene seis brazos con ramitas,
// y gira un poco mientras baja. Cada ciclo dura un minuto.
@Composable
fun Snowflakes() {
    val t by rememberInfiniteTransition(label = "snow").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(60000, easing = LinearEasing), RepeatMode.Restart),
        label = "snow",
    )

    Canvas(Modifier.fillMaxSize()) {
        val rnd = Random(77)
        val snow = Color.White.copy(alpha = 0.9f)
        repeat(40) { i ->
            val x0 = rnd.nextFloat()
            val y0 = rnd.nextFloat()
            val arm = (5f + rnd.nextFloat() * 4f).dp.toPx()
            val speed = 1 + rnd.nextInt(2) // vueltas por minuto
            val sway = 0.012f + rnd.nextFloat() * 0.02f
            val y = ((y0 + t * speed) % 1f) * size.height
            val x = (((x0 + sway * sin(2.0 * PI * t + i)).toFloat() % 1f) + 1f) % 1f * size.width
            val center = Offset(x, y)
            val stroke = arm * 0.22f

            rotate(degrees = i * 37f + t * 360f, pivot = center) {
                for (k in 0 until 6) {
                    val a = Math.toRadians(60.0 * k)
                    val ca = cos(a).toFloat()
                    val sa = sin(a).toFloat()
                    drawLine(
                        color = snow,
                        start = center,
                        end = Offset(center.x + arm * ca, center.y + arm * sa),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    // Dos ramitas en cada brazo, a ambos lados.
                    val bx = center.x + arm * 0.6f * ca
                    val by = center.y + arm * 0.6f * sa
                    for (sign in listOf(-1.0, 1.0)) {
                        val dir = a + sign * Math.toRadians(45.0)
                        drawLine(
                            color = snow,
                            start = Offset(bx, by),
                            end = Offset(bx + arm * 0.3f * cos(dir).toFloat(), by + arm * 0.3f * sin(dir).toFloat()),
                            strokeWidth = stroke * 0.8f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}
