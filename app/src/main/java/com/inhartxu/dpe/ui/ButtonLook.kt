package com.inhartxu.dpe.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

// true = los botones llevan su cuadradito de color; false = solo texto, con un borde fino.
val LocalBoxedButtons = compositionLocalOf { true }

// Sin cuadraditos, el botón se marca con un borde del color de letra para que se vea el sitio.
@Composable
fun Modifier.plainButtonBorder(shape: Shape = RoundedCornerShape(12.dp)): Modifier =
    if (LocalBoxedButtons.current) {
        this
    } else {
        this.border(1.dp, MaterialTheme.colorScheme.onBackground, shape)
    }
