package com.inhartxu.dpe.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.withTimeoutOrNull

// Tiempo que hay que mantener pulsado un elemento para seleccionarlo.
const val HOLD_MS = 3000L

// Pulsación corta: onTap. Mantener pulsado HOLD_MS: onHold (al soltar no se dispara onTap).
fun Modifier.tapOrHold(onTap: () -> Unit, onHold: () -> Unit): Modifier =
    pointerInput(onTap, onHold) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            val releasedInTime = withTimeoutOrNull(HOLD_MS) { awaitRelease() }
            if (releasedInTime != null) {
                onTap()
            } else {
                onHold()
                awaitRelease()
            }
        }
    }

// Espera hasta que no quede ningún dedo sobre la pantalla.
private suspend fun AwaitPointerEventScope.awaitRelease() {
    do {
        val event = awaitPointerEvent()
    } while (event.changes.any { it.pressed })
}
