package com.inhartxu.dpe

import com.inhartxu.dpe.ui.HelpScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.inhartxu.dpe.settings.ThemePrefs
import com.inhartxu.dpe.settings.ThemeSettings
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import com.inhartxu.dpe.data.AppDatabase
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.data.StudyDao
import com.inhartxu.dpe.settings.ApiKeyStore
import com.inhartxu.dpe.settings.PATTERN_GALLERY
import com.inhartxu.dpe.settings.SplashPrefs
import com.inhartxu.dpe.ui.AboutScreen
import com.inhartxu.dpe.ui.ChessBackground
import com.inhartxu.dpe.ui.ChristmasBackground
import com.inhartxu.dpe.ui.GalleryBackdrop
import com.inhartxu.dpe.ui.GalleryBackground
import com.inhartxu.dpe.ui.HalloweenBackground
import com.inhartxu.dpe.ui.HoneycombBackground
import com.inhartxu.dpe.ui.LocalBoxedButtons
import com.inhartxu.dpe.ui.LocalButtonColor
import com.inhartxu.dpe.ui.ApiKeyScreen
import com.inhartxu.dpe.ui.LogsScreen
import com.inhartxu.dpe.ui.SettingsScreen
import com.inhartxu.dpe.ui.SplashScreen
import com.inhartxu.dpe.ui.Snowflakes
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
    data object Logs : Screen
    data object About : Screen
    data object Help : Screen
    data object ApiKey : Screen
}

// Aplica el aspecto elegido en Ajustes (colores y tamaño de letra) a toda la app.
@Composable
fun DpeApp(dao: StudyDao, keys: ApiKeyStore) {
    val context = LocalContext.current
    val themePrefs = remember { ThemePrefs(context) }
    var theme by remember { mutableStateOf(themePrefs.load()) }
    val baseDensity = LocalDensity.current

    // Pantalla de inicio con el sello; dura un momento y luego se entra en la app.
    var showSplash by remember { mutableStateOf(true) }

    // Los botones usan el color elegido; el texto encima se pone blanco o negro según lo claro que sea.
    val buttonColor = Color(theme.buttonColor)
    val onButton = if (buttonColor.luminance() > 0.5f) Color.Black else Color.White
    val scheme = lightColorScheme(
        background = Color(theme.background),
        surface = Color(theme.background),
        onBackground = Color(theme.text),
        onSurface = Color(theme.text),
        // Con cuadraditos, el botón lleva el color elegido. Sin ellos, el fondo es transparente y el texto, el color de letra.
        // Sin cuadraditos, el color principal es el de letra, así los botones de texto siguen leyéndose.
        primary = if (theme.boxedButtons) buttonColor else Color(theme.text),
        onPrimary = if (theme.boxedButtons) onButton else Color(theme.background),
        primaryContainer = if (theme.boxedButtons) buttonColor else Color.Transparent,
        onPrimaryContainer = if (theme.boxedButtons) onButton else Color(theme.text),
        // Sin cuadraditos, los bordes de los botones con contorno (como Reiniciar) toman el color de letra.
        outline = if (theme.boxedButtons) Color(0xFF79747E) else Color(theme.text),
    )

    // La foto de la galería solo se usa si existe; si no, se ve el fondo sólido.
    val photoVersion = GalleryBackdrop.version
    val hasPhoto = remember(photoVersion) { GalleryBackdrop.exists(context) }
    val pattern = when {
        theme.pattern == PATTERN_GALLERY && !hasPhoto -> 0
        else -> theme.pattern
    }

    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(
            LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * theme.fontScale),
            LocalBoxedButtons provides theme.boxedButtons,
            LocalButtonColor provides Color(theme.buttonColor),
        ) {
            Surface(
                Modifier.fillMaxSize(),
                color = if (pattern != 0) Color.Transparent else Color(theme.background),
                contentColor = Color(theme.text),
            ) {
                val screens: @Composable () -> Unit = {
                    if (showSplash) {
                        SplashScreen(style = SplashPrefs.load(context), onFinished = { showSplash = false })
                    } else {
                        AppScreens(
                            dao = dao,
                            keys = keys,
                            theme = theme,
                            onThemeChange = { newTheme ->
                                theme = newTheme
                                themePrefs.save(newTheme)
                            },
                        )
                    }
                }
                // Fondo (dibujo, foto o color), copos de nieve si están activados y, encima, la app.
                Box(Modifier.fillMaxSize()) {
                    when (pattern) {
                        1 -> ChessBackground(
                            light = Color(theme.chessLight),
                            dark = Color(theme.chessDark),
                        ) {}
                        2 -> HoneycombBackground(
                            fill = Color(theme.chessLight),
                            line = Color(theme.chessDark),
                        ) {}
                        3 -> ChristmasBackground {}
                        4 -> HalloweenBackground {}
                        PATTERN_GALLERY -> GalleryBackground(sharp = theme.sharpBackground) {}
                        else -> {}
                    }
                    if (theme.snowflakes) Snowflakes()
                    screens()
                }
            }
        }
    }
}

@Composable
private fun AppScreens(
    dao: StudyDao,
    keys: ApiKeyStore,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
) {
    var screen by remember { mutableStateOf<Screen>(Screen.Subjects) }

    // Botón de atrás del móvil: desde cualquier pantalla (Ajustes, Temas, etc.) vuelve al inicio, sin cerrar la app.
    BackHandler(enabled = screen != Screen.Subjects) {
        screen = Screen.Subjects
    }

    // Registra cada cambio de pantalla, para saber qué estaba haciendo el usuario al fallar algo.
    LaunchedEffect(screen) {
        AppLog.i("NAV", "Pantalla: ${screen::class.simpleName}")
    }

    // Al abrir la app, busca una versión nueva en GitHub.
    UpdateCheck()

    // Queda constancia en el registro de que la pantalla principal ha cargado.
    LaunchedEffect(Unit) { AppLog.i("APP", "Pantalla principal cargada") }

    when (val s = screen) {
        Screen.Subjects -> SubjectsScreen(
            dao = dao,
            keys = keys,
            onOpenSubject = { screen = Screen.Subject(it) },
            onSettings = { screen = Screen.Settings },
        )
        is Screen.Subject -> SubjectScreen(
            dao = dao,
            keys = keys,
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
            theme = theme,
            onThemeChange = onThemeChange,
            onBack = { screen = Screen.Subjects },
            onLogs = { screen = Screen.Logs },
            onAbout = { screen = Screen.About },
            onHelp = { screen = Screen.Help },
            onApiKey = { screen = Screen.ApiKey },
        )
        Screen.Logs -> LogsScreen(onBack = { screen = Screen.Settings })
        Screen.About -> AboutScreen(onBack = { screen = Screen.Settings })
        Screen.Help -> HelpScreen(onBack = { screen = Screen.Settings })
        Screen.ApiKey -> ApiKeyScreen(keys = keys, onBack = { screen = Screen.Settings })
    }
}
