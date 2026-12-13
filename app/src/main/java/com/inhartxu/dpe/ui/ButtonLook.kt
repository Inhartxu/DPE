package com.inhartxu.dpe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

// true = los botones llevan su cuadradito de color; false = sin cuadraditos.
val LocalBoxedButtons = compositionLocalOf { true }

// Color elegido para los botones (el amarillo de los botones y de las etiquetas destacadas).
val LocalButtonColor = compositionLocalOf { Color(0xFFE8DEF8) }

// Color de letra que se lee bien sobre un fondo: negro si es claro, blanco si es oscuro.
fun contrastOn(background: Color): Color = if (background.luminance() > 0.5f) Color.Black else Color.White

// Etiqueta destacada: fondo del color de los botones, con la letra legible encima.
@Composable
fun Modifier.highlightBox(): Modifier =
    this
        .background(LocalButtonColor.current, RoundedCornerShape(12.dp))
        .padding(horizontal = 8.dp, vertical = 2.dp)

@Composable
fun highlightTextColor(): Color = contrastOn(LocalButtonColor.current)
