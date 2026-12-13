package com.inhartxu.dpe.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// Temporizador de estudio en forma de círculo. Empieza en 0.
// Al pulsar el círculo se abren, debajo de Empezar y Reiniciar, los botones para elegir el tiempo.
// Al terminar suena un pitido.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyTimer(modifier: Modifier = Modifier) {
    // Tiempo que queda, y el total con el que se empezó (para calcular cuánto círculo queda).
    var remaining by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    // Panel de tiempo abierto debajo de los botones: el tiempo que se está eligiendo antes de confirmar.
    var showSettings by remember { mutableStateOf(false) }
    var draft by remember { mutableIntStateOf(0) }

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

    // Pitido al terminar: tres pitidos seguidos con el volumen de alarma.
    LaunchedEffect(finished) {
        if (finished) {
            val tone = try {
                ToneGenerator(AudioManager.STREAM_ALARM, 100)
            } catch (e: Exception) {
                null
            }
            try {
                repeat(3) {
                    tone?.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
                    delay(600L)
                }
            } finally {
                tone?.release()
            }
        }
    }

    val track = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary
    val progress = if (total > 0) remaining.toFloat() / total.toFloat() else 0f

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // Pulsar el círculo abre o cierra el panel de tiempo.
        Box(
            Modifier
                .size(170.dp)
                .clickable {
                    if (showSettings) {
                        showSettings = false
                    } else {
                        draft = remaining
                        showSettings = true
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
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
            // Gorro de Navidad encima del temporizador.
            ChristmasHat(Modifier.align(Alignment.TopCenter).offset(y = (-52).dp))
        }

        if (finished) {
            Text("¡Tiempo terminado!", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
        } else if (remaining == 0) {
            Text(
                "Toca el círculo para elegir el tiempo",
                style = MaterialTheme.typography.bodySmall,
                color = highlightTextColor(),
                modifier = Modifier.padding(top = 4.dp).highlightBox(),
            )
        }

        // Empezar o pausar, y reiniciar a 0.
        Row(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val btn = LocalButtonColor.current
            val onBtn = contrastOn(btn)
            Button(
                enabled = remaining > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = btn,
                    contentColor = onBtn,
                    disabledContainerColor = btn.copy(alpha = 0.4f),
                    disabledContentColor = onBtn.copy(alpha = 0.5f),
                ),
                onClick = {
                    finished = false
                    running = !running
                },
            ) { Text(if (running) "Pausar" else "Empezar") }
            OutlinedButton(
                onClick = {
                    running = false
                    remaining = 0
                    total = 0
                    finished = false
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = btn, contentColor = onBtn),
            ) { Text("Reiniciar") }
        }

        // Panel de tiempo: aparece debajo de Empezar y Reiniciar al pulsar el círculo.
        if (showSettings) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Column(
                    Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        formatTime(draft),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        TextButton(onClick = { draft = clampTime(draft + 60) }) { Text("+1 min") }
                        TextButton(onClick = { draft = clampTime(draft + 10 * 60) }) { Text("+10 min") }
                        TextButton(onClick = { draft = clampTime(draft + 3600) }) { Text("+1 h") }
                        TextButton(onClick = { draft = clampTime(draft + 2 * 3600) }) { Text("+2 h") }
                        TextButton(onClick = { draft = clampTime(draft - 60) }) { Text("−1 min") }
                        TextButton(onClick = { draft = clampTime(draft - 10 * 60) }) { Text("−10 min") }
                        TextButton(onClick = { draft = clampTime(draft - 3600) }) { Text("−1 h") }
                        TextButton(onClick = { draft = 0 }) { Text("Poner a 0") }
                    }
                    Row(
                        Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(onClick = {
                            remaining = draft
                            total = draft
                            finished = false
                            showSettings = false
                        }) { Text("Confirmar") }
                        TextButton(onClick = { showSettings = false }) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

// Mantiene el tiempo entre 0 y 99 horas.
private fun clampTime(seconds: Int): Int = seconds.coerceIn(0, 99 * 3600)

// Muestra el tiempo como mm:ss, o h:mm:ss si pasa de una hora.
private fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

// Gorro de Navidad rojo con pompón y ribete blanco, ladeado un poco.
@Composable
private fun ChristmasHat(modifier: Modifier = Modifier) {
    Canvas(modifier.size(110.dp, 80.dp)) {
        val w = size.width
        val h = size.height
        rotate(degrees = -12f, pivot = Offset(w / 2f, h / 2f)) {
            val cone = Path().apply {
                moveTo(w * 0.14f, h * 0.78f)
                quadraticBezierTo(w * 0.40f, h * 0.20f, w * 0.86f, h * 0.10f)
                quadraticBezierTo(w * 0.62f, h * 0.45f, w * 0.86f, h * 0.78f)
                close()
            }
            drawPath(cone, Color(0xFFC62828))
            drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.87f, h * 0.10f))
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.02f, h * 0.70f),
                size = Size(w * 0.96f, h * 0.28f),
                cornerRadius = CornerRadius(h * 0.14f),
            )
        }
    }
}
