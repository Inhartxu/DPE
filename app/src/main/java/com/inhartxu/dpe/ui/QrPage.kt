package com.inhartxu.dpe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

// Enlace directo al APK de la última versión: al abrirlo en el móvil se descarga e instala, sin pasar por GitHub.
const val INSTALL_URL = "https://github.com/Inhartxu/DPE/releases/latest/download/DPE.apk"

// Página del QR: arriba el código para instalar la app y abajo el botón "Pulsa aquí".
@Composable
fun QrPage() {
    var showAudios by remember { mutableStateOf(false) }
    if (showAudios) {
        AudioPage(onBack = { showAudios = false })
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Instala DPE",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            "Escanea el código con la cámara del móvil",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 2.dp,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            QrCode(INSTALL_URL, Modifier.padding(16.dp).size(220.dp))
        }
        Text(
            INSTALL_URL,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        TapCounter(Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp))

        // Barra de audios, abajo del todo: grabas aquí y tus audios se ven en otra página.
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = LocalButtonColor.current,
            contentColor = contrastOn(LocalButtonColor.current),
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                AudioRecorderControls(onSaved = {})
                TextButton(onClick = { showAudios = true }) { Text("Mis audios ›") }
            }
        }
    }
}

// Dibuja el código QR: cuadraditos negros sobre blanco.
@Composable
private fun QrCode(content: String, modifier: Modifier = Modifier) {
    val matrix = remember(content) { QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 256, 256) }
    Canvas(modifier) {
        val n = matrix.width
        val cell = size.width / n
        for (y in 0 until n) {
            for (x in 0 until n) {
                if (matrix.get(x, y)) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(x * cell, y * cell),
                        size = Size(cell + 0.5f, cell + 0.5f),
                    )
                }
            }
        }
    }
}
