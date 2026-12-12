package com.inhartxu.dpe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.inhartxu.dpe.data.AppDatabase
import com.inhartxu.dpe.data.StudyDao
import com.inhartxu.dpe.settings.ApiKeyStore
import com.inhartxu.dpe.ui.SettingsScreen
import com.inhartxu.dpe.ui.SubjectScreen
import com.inhartxu.dpe.ui.SubjectsScreen
import com.inhartxu.dpe.ui.TopicScreen
import com.inhartxu.dpe.update.UpdateCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = AppDatabase.get(this).studyDao()
        val keys = ApiKeyStore(this)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    DpeApp(dao = dao, keys = keys)
                }
            }
        }
    }
}

// Pantallas de la app. Sin librería de navegación para mantener el proyecto simple.
sealed interface Screen {
    data object Subjects : Screen
    data class Subject(val subjectId: Long) : Screen
    data class Topic(val subjectId: Long, val topicId: Long) : Screen
    data object Settings : Screen
}

@Composable
fun DpeApp(dao: StudyDao, keys: ApiKeyStore) {
    var screen by remember { mutableStateOf<Screen>(Screen.Subjects) }

    // Al abrir la app, busca una versión nueva en GitHub.
    UpdateCheck()

    when (val s = screen) {
        Screen.Subjects -> SubjectsScreen(
            dao = dao,
            onOpenSubject = { screen = Screen.Subject(it) },
            onSettings = { screen = Screen.Settings },
        )
        is Screen.Subject -> SubjectScreen(
            dao = dao,
            subjectId = s.subjectId,
            onOpenTopic = { screen = Screen.Topic(s.subjectId, it) },
            onBack = { screen = Screen.Subjects },
        )
        is Screen.Topic -> TopicScreen(
            dao = dao,
            keys = keys,
            topicId = s.topicId,
            onBack = { screen = Screen.Subject(s.subjectId) },
        )
        Screen.Settings -> SettingsScreen(
            keys = keys,
            onBack = { screen = Screen.Subjects },
        )
    }
}
