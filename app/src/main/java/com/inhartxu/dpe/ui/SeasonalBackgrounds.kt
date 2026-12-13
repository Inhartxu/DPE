package com.inhartxu.dpe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Fondo de Navidad: tono verde muy suave con bolas de colores y copos de nieve.
@Composable
fun ChristmasBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFEEF7EF))
            .drawBehind {
                val rnd = Random(2024)
                // Bolas de adorno.
                repeat(34) {
                    val r = (8 + rnd.nextFloat() * 10).dp.toPx()
                    val colors = listOf(Color(0xFFC62828), Color(0xFF2E7D32), Color(0xFFF9A825))
                    drawCircle(
                        color = colors[rnd.nextInt(colors.size)].copy(alpha = 0.35f),
                        radius = r,
                        center = Offset(rnd.nextFloat() * size.width, rnd.nextFloat() * size.height),
                    )
                }
                // Copos de nieve: seis brazos cada uno.
                repeat(40) {
                    val cx = rnd.nextFloat() * size.width
                    val cy = rnd.nextFloat() * size.height
                    val arm = (5 + rnd.nextFloat() * 5).dp.toPx()
                    val stroke = 1.5.dp.toPx()
                    for (i in 0 until 6) {
                        val a = Math.toRadians(60.0 * i)
                        drawLine(
                            color = Color(0xFF78909C).copy(alpha = 0.4f),
                            start = Offset(cx, cy),
                            end = Offset(cx + arm * cos(a).toFloat(), cy + arm * sin(a).toFloat()),
                            strokeWidth = stroke,
                        )
                    }
                }
            },
    ) { content() }
}

// Fondo de Halloween: tono naranja muy suave con calabazas y murciélagos morados.
@Composable
fun HalloweenBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2)),
                ),
            )
            .drawBehind {
                val rnd = Random(31)
                // Calabazas: círculo naranja con tallo verde.
                repeat(20) {
                    val r = (12 + rnd.nextFloat() * 10).dp.toPx()
                    val cx = rnd.nextFloat() * size.width
                    val cy = rnd.nextFloat() * size.height
                    drawCircle(Color(0xFFE65100).copy(alpha = 0.3f), radius = r, center = Offset(cx, cy))
                    drawRect(
                        color = Color(0xFF558B2F).copy(alpha = 0.4f),
                        topLeft = Offset(cx - 2.dp.toPx(), cy - r - 4.dp.toPx()),
                        size = Size(4.dp.toPx(), 6.dp.toPx()),
                    )
                }
                // Murciélagos: cuerpo pequeño con dos alas.
                repeat(18) {
                    val s = (8 + rnd.nextFloat() * 8).dp.toPx()
                    val cx = rnd.nextFloat() * size.width
                    val cy = rnd.nextFloat() * size.height
                    val wing = Color(0xFF4A148C).copy(alpha = 0.3f)
                    val path = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx - s * 1.6f, cy - s * 0.6f)
                        lineTo(cx - s * 1.2f, cy + s * 0.4f)
                        lineTo(cx, cy + s * 0.1f)
                        lineTo(cx + s * 1.2f, cy + s * 0.4f)
                        lineTo(cx + s * 1.6f, cy - s * 0.6f)
                        close()
                    }
                    drawPath(path, wing)
                    drawCircle(wing, radius = s * 0.35f, center = Offset(cx, cy))
                }
            },
    ) { content() }
}
