package com.inhartxu.dpe.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class ItemAction { Options, Rename, Delete }

// Acción del menú ⋮ de los temas: se aplica sobre los temas que se elijan.
enum class TopicAction { Rename, Clear, Delete }

// Ventana para renombrar o eliminar una asignatura o un tema.
@Composable
fun ItemActionsDialog(
    name: String,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    startWith: ItemAction = ItemAction.Options,
) {
    var mode by remember { mutableStateOf(startWith) }
    var newName by remember { mutableStateOf(name) }

    when (mode) {
        ItemAction.Options -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(name) },
            text = { Text("¿Qué quieres hacer?") },
            confirmButton = {
                AppButton(onClick = {
                    newName = name
                    mode = ItemAction.Rename
                }) { Text("Renombrar") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { mode = ItemAction.Delete }) { Text("Eliminar") }
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                }
            },
        )

        ItemAction.Rename -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Renombrar") },
            text = {
                TextField(value = newName, onValueChange = { newName = it })
            },
            confirmButton = {
                AppButton(
                    enabled = newName.isNotBlank(),
                    onClick = { onRename(newName.trim()) },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            },
        )

        ItemAction.Delete -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("¿Eliminar \"$name\"?") },
            text = { Text("Se borrará y no se puede deshacer.") },
            confirmButton = {
                AppButton(onClick = onDelete) { Text("Sí, eliminar") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("No") }
            },
        )
    }
}
