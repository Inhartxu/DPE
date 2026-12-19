package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Cuaderno abierto: dos páginas con renglones, el lomo en el centro y sus anillas.
@Composable
fun NotebookSpread(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.clip(RoundedCornerShape(12.dp))) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(color = Color(0xFFFFFCF5))
            val step = 24.dp.toPx()
            var y = 40.dp.toPx()
            while (y < size.height) {
                drawLine(
                    color = Color(0xFF9FC5E8),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
                y += step
            }
            val mid = size.width / 2f
            drawLine(
                color = Color(0xFFBCAAA4),
                start = Offset(mid, 0f),
                end = Offset(mid, size.height),
                strokeWidth = 3.dp.toPx(),
            )
            var ry = 20.dp.toPx()
            while (ry < size.height) {
                drawCircle(
                    color = Color(0xFFBDBDBD),
                    radius = 6.dp.toPx(),
                    center = Offset(mid, ry),
                    style = Stroke(width = 2.dp.toPx()),
                )
                ry += 44.dp.toPx()
            }
            drawRect(color = Color(0x22000000), style = Stroke(width = 1.dp.toPx()))
        }
        CompositionLocalProvider(LocalContentColor provides Color.Black) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), content = content)
        }
    }
}

// Hoja de examen: cabecera con "EXAMEN" y nombre, renglones y margen rojo.
@Composable
fun ExamPaper(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.clip(RoundedCornerShape(12.dp))) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(color = Color(0xFFFFFCF5))
            val step = 28.dp.toPx()
            var y = 92.dp.toPx()
            while (y < size.height) {
                drawLine(
                    color = Color(0xFF9FC5E8),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
                y += step
            }
            drawLine(
                color = Color(0xFFE57373),
                start = Offset(32.dp.toPx(), 0f),
                end = Offset(32.dp.toPx(), size.height),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = Color(0xFF333333),
                start = Offset(0f, 62.dp.toPx()),
                end = Offset(size.width, 62.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
            )
        }
        CompositionLocalProvider(LocalContentColor provides Color.Black) {
            Column(Modifier.padding(start = 44.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)) {
                Text(
                    "EXAMEN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Nombre: ________________________   Fecha: ___________",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(30.dp))
                content()
            }
        }
    }
}
