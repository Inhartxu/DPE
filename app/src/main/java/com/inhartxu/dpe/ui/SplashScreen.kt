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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// Pantalla de inicio: el sello con las letras D, P y E, que se ve antes de entrar en la app.
@Composable
fun SplashScreen() {
    val ink = MaterialTheme.colorScheme.onBackground
    val sealSize = 220.dp
    val letterRadius = 72.0 // distancia de cada letra al centro, en dp

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.size(sealSize), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(sealSize)) {
                val outer = this.size.minDimension / 2f
                // Anillo exterior grueso.
                drawCircle(
                    color = ink,
                    radius = outer - 5.dp.toPx(),
                    style = Stroke(width = 5.dp.toPx()),
                )
                // Anillo interior fino.
                drawCircle(
                    color = ink,
                    radius = outer * 0.3f,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            // Tres letras en círculo, cada una a 120 grados de la anterior, empezando arriba.
            listOf("D", "P", "E").forEachIndexed { index, letter ->
                val angle = Math.toRadians(-90.0 + index * 120.0)
                Text(
                    letter,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = ink,
                    modifier = Modifier.offset(
                        x = (cos(angle) * letterRadius).toFloat().dp,
                        y = (sin(angle) * letterRadius).toFloat().dp,
                    ),
                )
            }
        }
    }
}
