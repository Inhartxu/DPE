package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

// Barra de abajo: lápiz (apuntes), libros (inicio), calendario y QR (instalar la app).
// page: 0 = apuntes, 1 = asignaturas (inicio), 2 = calendario.
@Composable
fun AppBottomBar(selectedPage: Int, onSelect: (Int) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedPage == 0,
            onClick = { onSelect(0) },
            icon = { PencilIcon() },
        )
        NavigationBarItem(
            selected = selectedPage == 1,
            onClick = { onSelect(1) },
            icon = { BooksIcon() },
        )
        NavigationBarItem(
            selected = selectedPage == 2,
            onClick = { onSelect(2) },
            icon = { CalendarIcon() },
        )
        NavigationBarItem(
            selected = selectedPage == 3,
            onClick = { onSelect(3) },
            icon = { QrIcon() },
        )
        NavigationBarItem(
            selected = selectedPage == 4,
            onClick = { onSelect(4) },
            icon = { ExamIcon() },
        )
    }
}

// Calendario: marco con cabecera, dos anillas y los días.
@Composable
private fun CalendarIcon() {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.18f),
            size = Size(w * 0.76f, h * 0.7f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = Stroke(stroke),
        )
        drawLine(tint, Offset(w * 0.12f, h * 0.4f), Offset(w * 0.88f, h * 0.4f), stroke)
        drawLine(tint, Offset(w * 0.35f, h * 0.08f), Offset(w * 0.35f, h * 0.26f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.65f, h * 0.08f), Offset(w * 0.65f, h * 0.26f), stroke, StrokeCap.Round)
        for (row in 0..1) {
            for (col in 0..2) {
                drawCircle(tint, radius = w * 0.06f, center = Offset(w * (0.3f + col * 0.2f), h * (0.56f + row * 0.2f)))
            }
        }
    }
}

// Tres libros de distinta altura, en fila.
@Composable
private fun BooksIcon() {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val bookWidth = w * 0.22f
        // Cada libro: x inicial y altura de la parte de arriba.
        val books = listOf(0.12f to 0.16f, 0.40f to 0.06f, 0.68f to 0.22f)
        books.forEach { (x, top) ->
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * x, h * top),
                size = Size(bookWidth, h * (0.92f - top)),
                cornerRadius = CornerRadius(bookWidth * 0.2f),
            )
        }
    }
}

// Lápiz inclinado: cuerpo y punta.
@Composable
private fun PencilIcon() {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        rotate(degrees = 45f, pivot = Offset(w / 2f, h / 2f)) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.42f, h * 0.06f),
                size = Size(w * 0.16f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
            val tip = Path().apply {
                moveTo(w * 0.42f, h * 0.68f)
                lineTo(w * 0.58f, h * 0.68f)
                lineTo(w * 0.5f, h * 0.92f)
                close()
            }
            drawPath(tip, tint)
        }
    }
}

// Icono de código QR: tres esquinas y unos cuadraditos.
@Composable
private fun QrIcon() {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.1f
        listOf(Offset(w * 0.1f, h * 0.1f), Offset(w * 0.62f, h * 0.1f), Offset(w * 0.1f, h * 0.62f)).forEach { o ->
            drawRect(tint, topLeft = o, size = Size(w * 0.28f, h * 0.28f), style = Stroke(stroke))
        }
        drawRect(tint, topLeft = Offset(w * 0.66f, h * 0.66f), size = Size(w * 0.22f, h * 0.22f))
    }
}

// Icono de examen: una hoja con líneas y una marca de acierto.
@Composable
private fun ExamIcon() {
    val tint = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.09f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.08f),
            size = Size(w * 0.64f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.1f),
            style = Stroke(stroke),
        )
        drawLine(tint, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.68f, h * 0.34f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.52f), Offset(w * 0.6f, h * 0.52f), stroke, StrokeCap.Round)
        val check = Path().apply {
            moveTo(w * 0.34f, h * 0.7f)
            lineTo(w * 0.44f, h * 0.8f)
            lineTo(w * 0.66f, h * 0.6f)
        }
        drawPath(check, tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}
