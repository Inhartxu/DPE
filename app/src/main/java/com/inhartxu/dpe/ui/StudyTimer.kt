package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// Temporizador de estudio en forma de círculo. Empieza en 0; se suma o se resta tiempo con los botones.
// El círculo se vacía a medida que pasa el tiempo.
@Composable
fun StudyTimer(modifier: Modifier = Modifier) {
    // Tiempo que queda, y el total con el que se empezó (para calcular cuánto círculo queda).
    var remaining by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    // Cuenta hacia atrás cada segundo mientras esté en marcha.
    LaunchedEffect(running) {
        while (running) {
            delay(1000L)
            if (!running) break
            if (remaining > 0) remaining -= 1
            if (remaining == 0) {
                running = false
                finished = true
            }
        }
    }

    // Suma o resta tiempo. Sin estar en marcha, el total sigue al tiempo elegido.
    fun adjust(seconds: Int) {
        remaining = (remaining + seconds).coerceIn(0, 99 * 3600)
        total = if (running) maxOf(total, remaining) else remaining
        finished = false
    }

    val track = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary
    val progress = if (total > 0) remaining.toFloat() / total.toFloat() else 0f

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(170.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(170.dp)) {
                val stroke = 14.dp.toPx()
                drawArc(
                    color = track,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                formatTime(remaining),
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        if (finished) {
            Text("¡Tiempo terminado!", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
        }

        // Sumar tiempo.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { adjust(60) }) { Text("+1 min") }
            TextButton(onClick = { adjust(10 * 60) }) { Text("+10 min") }
            TextButton(onClick = { adjust(3600) }) { Text("+1 h") }
        }
        // Restar tiempo.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { adjust(-60) }) { Text("−1 min") }
            TextButton(onClick = { adjust(-10 * 60) }) { Text("−10 min") }
            TextButton(onClick = { adjust(-3600) }) { Text("−1 h") }
        }

        // Empezar o pausar, y reiniciar a 0.
        Row(
            Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                enabled = remaining > 0,
                onClick = {
                    finished = false
                    running = !running
                },
            ) { Text(if (running) "Pausar" else "Empezar") }
            TextButton(onClick = {
                running = false
                remaining = 0
                total = 0
                finished = false
            }) { Text("Reiniciar") }
        }
    }
}

// Muestra el tiempo como mm:ss, o h:mm:ss si pasa de una hora.
private fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
