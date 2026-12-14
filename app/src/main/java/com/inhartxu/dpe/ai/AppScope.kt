package com.inhartxu.dpe.ai

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// Ámbito que no se cancela al cambiar de pantalla: así la respuesta de Gemini se guarda aunque salgas del tema.
object AppScope {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}
