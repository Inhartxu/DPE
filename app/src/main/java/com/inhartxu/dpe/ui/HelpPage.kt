package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Versión a la que corresponden las novedades. Se cambia en cada versión nueva.
private const val NOVEDADES_VERSION = "3.28"
private val NOVEDADES = listOf(
    "Pantalla de carga nueva: tres cartas que se abren en abanico y luego aparece el logo. Tarda más, y puedes saltarla.",
    "La ventana de actualizar muestra qué cambia y una barra de progreso mientras se descarga.",
    "Se guarda un registro en la carpeta Descargas (DPE_log.txt), que se borra cada semana.",
    "Botón de Ayuda en Ajustes.",
)

// Explica cómo funciona la app y para qué sirve cada botón.
@Composable
fun HelpScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Ajustes") }
        Text("Ayuda", style = MaterialTheme.typography.headlineMedium)

        Section("Novedades (versión $NOVEDADES_VERSION)")
        NOVEDADES.forEach { Text("• $it", Modifier.padding(top = 6.dp)) }

        Section("Inicio")
        Text(
            "Aquí están tus asignaturas. Pulsa + para añadir una y entra en ella para ver sus temas. " +
                "El reloj es el temporizador de estudio. Desliza a los lados para ir a Apuntes, Calendario, QR y Examen.",
        )

        Section("Apuntes")
        Text(
            "Recordatorios: pulsa + Añadir para crear uno y ✕ para quitarlo. " +
                "Fotos: Tomar foto guarda una foto dentro de la app.",
        )

        Section("Calendario")
        Text("Pulsa un día para verlo. El botón de ajustes abre los colores del calendario.")

        Section("QR")
        Text(
            "Muestra el código QR para instalar la app en otro móvil. " +
                "Abajo puedes grabar audios con Grabar audio, y en Mis audios reproducirlos, " +
                "hacer uno nuevo o borrarlos con los tres puntos.",
        )

        Section("Examen")
        Text(
            "Escribe tu nota y escanea el examen para que te expliquemos qué has fallado, " +
                "por qué y qué tienes que mejorar. Analizar examen hace ese análisis.",
        )
        Text(
            "Álbumes: son cuadernos de fotos. Pulsa + Crear álbum, ponle nombre, entra en él y usa + Foto " +
                "para hacer una hoja nueva. Desliza el dedo para pasar las hojas.",
            Modifier.padding(top = 6.dp),
        )

        Section("Dentro de un tema")
        Text(
            "Escanear: fotografía un texto y se guarda. " +
                "Texto escaneado: pulsa la fila para desplegarlo o plegarlo. " +
                "Resumen completo: explica cómo se hace lo que trata el texto, con lo básico, los pasos y los fallos comunes. " +
                "Español, Inglés y Euskera: traducen el texto. " +
                "Dudas: escribe una pregunta y el profesor responde.",
        )

        Section("Botones y colores")
        Text(
            "Los botones llevan su cuadradito. Si no los quieres, quítalos en Ajustes con " +
                "\"Quitar cuadraditos de los botones\". El color de los cuadritos, de las letras y de los tres puntitos (⋮) " +
                "se cambia en Ajustes.",
        )
        Text("El botón de atrás del móvil te lleva al inicio desde cualquier pantalla.", Modifier.padding(top = 6.dp))

        Section("Actualizaciones")
        Text(
            "Al abrir la app se busca una versión nueva. Si hay una, aparece \"Nueva versión\" con lo que cambia. " +
                "Pulsa Instalar para descargarla; verás la barra de progreso mientras se baja.",
        )

        Section("Si la app no carga")
        Text(
            "En la carpeta Descargas se guarda DPE_log.txt, con lo que pasa al abrir la app y los errores. " +
                "Se borra cada semana.",
        )
    }
}

@Composable
private fun Section(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 20.dp))
}
