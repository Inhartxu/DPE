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
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

// Copos de nieve que caen despacio por detrás de la app. Cada ciclo dura un minuto,
// y cada copo baja a su propio ritmo con un ligero vaivén.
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
        repeat(45) { i ->
            val x0 = rnd.nextFloat()
            val y0 = rnd.nextFloat()
            val radius = (2f + rnd.nextFloat() * 3f).dp.toPx()
            val speed = 1 + rnd.nextInt(2) // vueltas por minuto
            val sway = 0.012f + rnd.nextFloat() * 0.02f
            val y = ((y0 + t * speed) % 1f) * size.height
            val x = ((x0 + sway * sin(2.0 * PI * t + i)).toFloat() % 1f + 1f) % 1f * size.width
            drawCircle(Color.White.copy(alpha = 0.85f), radius = radius, center = Offset(x, y))
        }
    }
}
