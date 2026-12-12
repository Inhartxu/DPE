package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.BuildConfig

// Información del creador y aviso de copyright.
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Ajustes") }

        Text("DPE", style = MaterialTheme.typography.headlineMedium)
        Text("Versión ${BuildConfig.VERSION_NAME}", Modifier.padding(top = 4.dp))

        Text("Creador", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        Text("Inhartxu")
        Text("github.com/Inhartxu/DPE")

        Text("Copyright", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        Text("© 2026 Inhartxu. Todos los derechos reservados.")
        Text(
            "Esta aplicación no puede ser comercializada ni vendida. Tampoco puede cobrarse por ella " +
                "ni integrarse en productos de pago, aunque se preste o comparta de forma gratuita. " +
                "Cualquier uso comercial requiere autorización expresa de su creador.",
            Modifier.padding(top = 8.dp),
        )
    }
}
