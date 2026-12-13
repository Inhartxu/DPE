package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Contador sencillo: el número aparece encima del botón y sube cada vez que se pulsa.
// Se mantiene mientras la pantalla esté abierta.
@Composable
fun TapCounter(modifier: Modifier = Modifier) {
    var count by rememberSaveable { mutableStateOf(0) }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "$count",
            style = MaterialTheme.typography.headlineMedium,
        )
        Row(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val btn = LocalButtonColor.current
            val onBtn = contrastOn(btn)
            Button(
                onClick = { count += 1 },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = btn, contentColor = onBtn),
            ) { Text("Pulsa aquí") }
            TextButton(
                onClick = { count = 0 },
                colors = ButtonDefaults.textButtonColors(containerColor = btn, contentColor = onBtn),
            ) { Text("Poner a 0") }
        }
    }
}
