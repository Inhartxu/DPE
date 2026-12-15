package com.inhartxu.dpe.ui

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.inhartxu.dpe.settings.ElementColors

// Color de los tres puntitos (⋮) elegido en Ajustes; por defecto, el del botón.
@Composable
fun dotsColor(): Color {
    val context = LocalContext.current
    return ElementColors.load(context, ElementColors.DOTS).let {
        if (it == 0L) Color.Unspecified else Color(it)
    }
}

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
        .background(boxColor(), RoundedCornerShape(12.dp))
        .padding(horizontal = 8.dp, vertical = 2.dp)

@Composable
fun highlightTextColor(): Color = boxContentColor()

// Fondo de los cuadritos: el color elegido; transparente si se han quitado los cuadraditos.
@Composable
fun boxColor(): Color = if (LocalBoxedButtons.current) LocalButtonColor.current else Color.Transparent

// Letra sobre un cuadradito: legible sobre el color elegido, o el color de la letra si no hay cuadradito.
@Composable
fun boxContentColor(): Color =
    if (LocalBoxedButtons.current) contrastOn(LocalButtonColor.current) else MaterialTheme.colorScheme.primary

// Botón con su cuadradito de color; sin cuadraditos sale transparente, con la letra del tema.
@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors? = null,
    elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    val resolved = colors ?: if (LocalBoxedButtons.current) {
        ButtonDefaults.buttonColors()
    } else {
        ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
        )
    }
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = resolved,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}
