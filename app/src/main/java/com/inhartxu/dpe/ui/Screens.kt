package com.inhartxu.dpe.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.ai.GeminiClient
import com.inhartxu.dpe.data.StudyDao
import com.inhartxu.dpe.data.Subject
import com.inhartxu.dpe.data.Topic
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.ocr.TextScanner
import com.inhartxu.dpe.settings.ApiKeyStore
import com.inhartxu.dpe.settings.ThemeSettings
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SubjectsScreen(
    dao: StudyDao,
    onOpenSubject: (Long) -> Unit,
    onSettings: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val subjects by dao.subjects().collectAsState(initial = emptyList())
    var newName by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Asignaturas", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onSettings) { Text("⚙", style = MaterialTheme.typography.headlineSmall) }
        }

        TextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Nueva asignatura") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                if (newName.isNotBlank()) {
                    val name = newName.trim()
                    newName = ""
                    scope.launch { dao.insertSubject(Subject(name = name)) }
                }
            },
            modifier = Modifier.padding(vertical = 8.dp),
        ) { Text("Crear asignatura") }

        LazyColumn {
            items(subjects) { subject ->
                Text(
                    subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSubject(subject.id) }
                        .padding(vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
fun SubjectScreen(
    dao: StudyDao,
    subjectId: Long,
    onOpenTopic: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val topics by dao.topicsOf(subjectId).collectAsState(initial = emptyList())
    var newTitle by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Asignaturas") }
        Text("Temas", style = MaterialTheme.typography.headlineMedium)

        TextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            label = { Text("Nuevo tema") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                if (newTitle.isNotBlank()) {
                    val title = newTitle.trim()
                    newTitle = ""
                    scope.launch { dao.insertTopic(Topic(subjectId = subjectId, title = title)) }
                }
            },
            modifier = Modifier.padding(vertical = 8.dp),
        ) { Text("Crear tema") }

        LazyColumn {
            items(topics) { topic ->
                Text(
                    topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTopic(topic.id) }
                        .padding(vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
fun TopicScreen(
    dao: StudyDao,
    keys: ApiKeyStore,
    topicId: Long,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val topicState by dao.topic(topicId).collectAsState(initial = null)
    val topic = topicState

    var scanning by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<String?>(null) }

    if (topic == null) {
        CircularProgressIndicator()
        return
    }

    if (scanning) {
        CameraScreen(
            onPhotoTaken = { photo: File ->
                scanning = false
                busy = true
                scope.launch {
                    try {
                        val text = TextScanner.extractText(
                            context = context,
                            photo = photo,
                        )
                        dao.updateTopic(topic.copy(scannedText = listOf(topic.scannedText, text).filter { it.isNotBlank() }.joinToString("\n\n")))
                        message = "Texto guardado."
                    } catch (e: Exception) {
                        AppLog.e("OCR", "No se pudo leer la foto: ${e.message}", e)
                        message = "No se pudo leer la foto: ${e.message}"
                    } finally {
                        busy = false
                    }
                }
            },
            onCancel = { scanning = false },
        )
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Temas") }
        Text(topic.title, style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { scanning = true }) { Text("Escanear") }
            Button(
                enabled = !busy && topic.scannedText.isNotBlank(),
                onClick = {
                    val key = keys.geminiKey
                    if (key.isNullOrBlank()) {
                        message = "Añade tu clave de Gemini en Ajustes."
                        return@Button
                    }
                    busy = true
                    scope.launch {
                        try {
                            val summary = GeminiClient.summarize(key, topic.scannedText)
                            dao.updateTopic(topic.copy(summary = summary))
                            message = null
                        } catch (e: Exception) {
                            AppLog.e("GEMINI", "Fallo al resumir: ${e.message}", e)
                            message = e.message
                        } finally {
                            busy = false
                        }
                    }
                },
            ) { Text("Resumir") }
        }

        if (busy) CircularProgressIndicator(Modifier.padding(top = 12.dp))
        message?.let { Text(it, Modifier.padding(top = 8.dp)) }

        Text("Resumen", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        Text(topic.summary.ifBlank { "Aún no hay resumen." })

        Text("Texto escaneado", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        Text(topic.scannedText.ifBlank { "Todavía no has escaneado nada." })

        Text("Dudas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        TextField(
            value = question,
            onValueChange = { question = it },
            label = { Text("Escribe tu duda") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            enabled = !busy && question.isNotBlank(),
            onClick = {
                val key = keys.geminiKey
                if (key.isNullOrBlank()) {
                    message = "Añade tu clave de Gemini en Ajustes."
                    return@Button
                }
                val q = question
                busy = true
                scope.launch {
                    try {
                        answer = GeminiClient.ask(key, topic.scannedText, topic.summary, q)
                    } catch (e: Exception) {
                        AppLog.e("GEMINI", "Fallo al preguntar: ${e.message}", e)
                        answer = "Error: ${e.message}"
                    } finally {
                        busy = false
                    }
                }
            },
            modifier = Modifier.padding(vertical = 8.dp),
        ) { Text("Preguntar") }
        answer?.let { Text(it) }
    }
}

@Composable
fun SettingsScreen(
    keys: ApiKeyStore,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
    onBack: () -> Unit,
    onLogs: () -> Unit,
) {
    var key by remember { mutableStateOf(keys.geminiKey.orEmpty()) }
    var saved by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var connectionStatus by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Volver") }
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium)
        Text("Clave de API de Gemini. Se guarda cifrada en este móvil.", Modifier.padding(vertical = 8.dp))
        TextField(
            value = key,
            onValueChange = {
                key = it
                saved = false
            },
            label = { Text("Clave de Gemini") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                keys.geminiKey = key.trim()
                saved = true
            },
            modifier = Modifier.padding(vertical = 8.dp),
        ) { Text("Guardar") }
        if (saved) Text("Clave guardada.")

        Button(
            enabled = !checking && key.isNotBlank(),
            onClick = {
                checking = true
                connectionStatus = "Comprobando..."
                scope.launch {
                    connectionStatus = try {
                        val reply = GeminiClient.ping(key.trim())
                        AppLog.i("GEMINI", "Comprobación correcta: ${reply.take(50)}")
                        "Conexión correcta. Gemini respondió: ${reply.trim()}"
                    } catch (e: Exception) {
                        AppLog.e("GEMINI", "Comprobación fallida: ${e.message}", e)
                        "Error de conexión: ${e.message}"
                    } finally {
                        checking = false
                    }
                }
            },
            modifier = Modifier.padding(top = 8.dp),
        ) { Text("Comprobar conexión") }
        connectionStatus?.let { Text(it, Modifier.padding(top = 8.dp)) }

        ThemeSection(
            theme = theme,
            onChange = onThemeChange,
            onReset = { onThemeChange(ThemeSettings()) },
        )

        Button(onClick = onLogs, modifier = Modifier.padding(top = 24.dp)) { Text("Logs") }
    }
}
