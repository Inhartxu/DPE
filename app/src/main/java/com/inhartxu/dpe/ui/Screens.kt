package com.inhartxu.dpe.ui

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import com.inhartxu.dpe.ai.AppScope
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedButton
import com.inhartxu.dpe.settings.ElementColors
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.inhartxu.dpe.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.ai.GeminiClient
import com.inhartxu.dpe.data.ChatMessage
import com.inhartxu.dpe.data.StudyDao
import com.inhartxu.dpe.data.Subject
import com.inhartxu.dpe.data.Topic
import com.inhartxu.dpe.log.AppLog
import com.inhartxu.dpe.ocr.TextScanner
import com.inhartxu.dpe.settings.ApiKeyStore
import com.inhartxu.dpe.settings.CalendarEvent
import com.inhartxu.dpe.settings.CalendarEvents
import com.inhartxu.dpe.settings.CalendarPrefs
import com.inhartxu.dpe.settings.CoursePrefs
import com.inhartxu.dpe.settings.HomeTitlePrefs
import com.inhartxu.dpe.settings.PATTERN_GALLERY
import com.inhartxu.dpe.settings.SplashPrefs
import com.inhartxu.dpe.settings.SchoolPrefs
import com.inhartxu.dpe.settings.ThemeSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// Barra que aparece cuando hay elementos seleccionados.
@Composable
private fun SelectionBar(
    count: Int,
    onRename: (() -> Unit)?,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    extra: @Composable () -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$count seleccionado(s)", Modifier.padding(end = 8.dp))
        extra()
        if (onRename != null) TextButton(onClick = onRename) { Text("Renombrar") }
        TextButton(onClick = onDelete) { Text("Eliminar") }
        TextButton(onClick = onCancel) { Text("Cancelar") }
    }
}

// Pantalla de inicio: asignaturas en la primera página; deslizando a la izquierda aparece el calendario.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SubjectsScreen(
    dao: StudyDao,
    keys: ApiKeyStore,
    onOpenSubject: (Long) -> Unit,
    onSettings: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    // Páginas: 0 = notas (a la derecha), 1 = asignaturas (inicio), 2 = calendario (a la izquierda).
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 5 })

    // Botón de atrás del móvil: si estás en otra página deslizada, vuelve a la de asignaturas (inicio).
    BackHandler(enabled = pagerState.currentPage != 1) {
        scope.launch { pagerState.animateScrollToPage(1) }
    }

    Column(Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
            when (page) {
                0 -> NotesPage(onBack = { scope.launch { pagerState.animateScrollToPage(1) } })
                1 -> SubjectsPage(
                    dao = dao,
                    onOpenSubject = onOpenSubject,
                    onSettings = onSettings,
                    onCalendar = { scope.launch { pagerState.animateScrollToPage(2) } },
                )
                2 -> CalendarPage(onBack = { scope.launch { pagerState.animateScrollToPage(1) } })
                3 -> QrPage()
                else -> ExamPage(keys = keys)
            }
        }
        // Barra de abajo: calendario, libros (inicio) y lápiz (apuntes).
        AppBottomBar(
            selectedPage = pagerState.currentPage,
            onSelect = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
        )
    }
}

// Colores que se pueden elegir en los ajustes del calendario (cuadrado, números y recordatorios).
private val calendarColors = listOf(
    0xFFFFFFFF, // blanco
    0xFF000000, // negro
    0xFFFFF3E0, // crema
    0xFFE3F2FD, // azul claro
    0xFFE8F5E9, // verde claro
    0xFFF3E5F5, // lila claro
    0xFFFFEBEE, // rosa claro
    0xFFFFF9C4, // amarillo claro
    0xFF2E7D32, // verde
    0xFF1565C0, // azul
    0xFF460204, // rojo oscuro de Navidad (del fondo de las fotos)
    0xFF6A1B9A, // morado
    0xFFE65100, // naranja
    0xFF5D4037, // marrón
    0xFF616161, // gris
)

// Colores del círculo arcoíris de Ajustes.
private val rainbowColors = listOf(
    Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red,
)

// Fila de colores: círculos para elegir uno, y "Por defecto" para volver al color del tema.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarColorPicker(title: String, selected: Long, onPick: (Long) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp),
    ) {
        calendarColors.forEach { color ->
            Surface(
                onClick = { onPick(color) },
                shape = CircleShape,
                color = Color(color),
                border = if (selected == color) {
                    BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                } else {
                    BorderStroke(1.dp, Color.Gray)
                },
                modifier = Modifier.size(36.dp),
            ) {}
        }
    }
    TextButton(
        onClick = { onPick(0L) },
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) { Text("Por defecto") }
}

// Fila con el nombre del color y un círculo arcoíris; al tocarlo salen los colores para elegir.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarColorChoice(
    id: String,
    label: String,
    chosen: Long,
    openId: String?,
    onOpen: (String?) -> Unit,
    onPick: (Long) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(rainbowColors))
                .clickable { onOpen(if (openId == id) null else id) },
            contentAlignment = Alignment.Center,
        ) {
            if (chosen != 0L) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(Color(chosen)))
            }
        }
    }
    if (openId == id) {
        CalendarColorPicker(
            title = "Elige un color para $label",
            selected = chosen,
            onPick = { color ->
                onPick(color)
                onOpen(null)
            },
        )
    }
}

// Página de ajustes del calendario: colores del cuadrado, de los números y del cuadro de recordatorios.
@Composable
private fun CalendarSettingsPage(
    cardColor: Long,
    onCardColor: (Long) -> Unit,
    numberColor: Long,
    onNumberColor: (Long) -> Unit,
    eventsColor: Long,
    onEventsColor: (Long) -> Unit,
    onBack: () -> Unit,
) {
    var openId by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Volver al calendario") }
        Text("Ajustes del calendario", style = MaterialTheme.typography.headlineMedium)
        CalendarColorChoice("card", "Color del cuadrado del calendario", cardColor, openId, { openId = it }, onCardColor)
        CalendarColorChoice("number", "Color de los números", numberColor, openId, { openId = it }, onNumberColor)
        CalendarColorChoice("events", "Color del cuadro de recordatorios", eventsColor, openId, { openId = it }, onEventsColor)
    }
}

// Página del calendario: un mes de lunes a domingo dentro de un cuadrado redondeado, con la hora abajo.
// Al pulsar un día se marca y se le puede poner un nombre (por ejemplo, "Examen de Historia").
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun CalendarPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val locale = Locale("es", "ES")
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    var labels by remember { mutableStateOf(CalendarPrefs.load(context)) }
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(LocalTime.now()) }
    var showCalSettings by remember { mutableStateOf(false) }
    var cardColor by remember { mutableStateOf(CalendarPrefs.loadCardColor(context)) }
    var numberColor by remember { mutableStateOf(CalendarPrefs.loadNumberColor(context)) }
    var eventsColor by remember { mutableStateOf(CalendarPrefs.loadEventsColor(context)) }

    // Recordatorios con fecha: lo que se escribe, el día elegido y la lista guardada.
    var events by remember { mutableStateOf(CalendarEvents.load(context)) }
    var eventText by remember { mutableStateOf("") }
    var eventDate by remember { mutableStateOf(LocalDate.now()) }
    var showEventDatePicker by remember { mutableStateOf(false) }

    // La hora se actualiza cada 30 segundos.
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(30_000)
        }
    }

    val monthName = month.atDay(1)
        .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
        .replaceFirstChar { it.uppercase(locale) }

    // Huecos vacíos hasta el primer día del mes (la semana empieza en lunes).
    val offset = month.atDay(1).dayOfWeek.value - 1
    val cells: List<Int?> = List(offset) { null } + (1..month.lengthOfMonth()).toList()
    val weeks: List<List<Int?>> = cells.chunked(7).map { row ->
        row + List<Int?>(7 - row.size) { null }
    }

    val chosen = selected
    if (editing && chosen != null) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Nombre del día") },
            text = {
                TextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Ej: Examen de Historia") },
                    singleLine = true,
                )
            },
            confirmButton = {
                AppButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        labels = labels + (chosen.toString() to draft.trim())
                        CalendarPrefs.save(context, labels)
                        editing = false
                    },
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text("Cancelar") }
            },
        )
    }

    // Ajustes del calendario: se abren en su propia página, con un círculo arcoíris por cada color.
    if (showCalSettings) {
        CalendarSettingsPage(
            cardColor = cardColor,
            onCardColor = {
                cardColor = it
                CalendarPrefs.saveCardColor(context, it)
            },
            numberColor = numberColor,
            onNumberColor = {
                numberColor = it
                CalendarPrefs.saveNumberColor(context, it)
            },
            eventsColor = eventsColor,
            onEventsColor = {
                eventsColor = it
                CalendarPrefs.saveEventsColor(context, it)
            },
            onBack = { showCalSettings = false },
        )
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { showCalSettings = !showCalSettings }) { Text("⚙ Ajustes del calendario") }
        }

        // Cuadrado redondeado con el mes y, abajo, la hora.
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = if (cardColor != 0L) Color(cardColor) else MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { month = month.minusMonths(1) }) {
                        Text("‹", style = MaterialTheme.typography.headlineSmall)
                    }
                    Text(
                        monthName,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { month = month.plusMonths(1) }) {
                        Text("›", style = MaterialTheme.typography.headlineSmall)
                    }
                }

                TextButton(
                    onClick = { month = YearMonth.from(today) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text("Hoy") }

                // Cuadradito con el color de los cuadritos detrás de los días y de la hora.
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = boxColor(),
                    contentColor = boxContentColor(),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                ) {
                Column(Modifier.padding(8.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    listOf("L", "M", "X", "J", "V", "S", "D").forEach { name ->
                        Text(
                            name,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            color = if (numberColor != 0L) Color(numberColor) else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                weeks.forEach { week ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        week.forEach { day ->
                            Box(
                                Modifier.weight(1f).padding(2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (day != null) {
                                    val date = month.atDay(day)
                                    val isToday = date == today
                                    val isSelected = date == chosen
                                    val hasName = labels.containsKey(date.toString()) ||
                                        events.any { it.date == date.toString() }
                                    Surface(
                                        onClick = { selected = date },
                                        shape = CircleShape,
                                        color = when {
                                            isToday -> Color(0xFF1565C0)
                                            isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> Color.Transparent
                                        },
                                        border = if (isSelected && !isToday) {
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            null
                                        },
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Column(
                                            Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                "$day",
                                                color = when {
                                                    isToday -> Color.White
                                                    numberColor != 0L -> Color(numberColor)
                                                    else -> MaterialTheme.colorScheme.onBackground
                                                },
                                            )
                                            // Punto si ese día tiene nombre.
                                            if (hasName) {
                                                Box(
                                                    Modifier
                                                        .size(5.dp)
                                                        .background(
                                                            if (isToday) {
                                                                Color.White
                                                            } else {
                                                                MaterialTheme.colorScheme.tertiary
                                                            },
                                                            CircleShape,
                                                        ),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    now.format(DateTimeFormatter.ofPattern("HH:mm")),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = if (numberColor != 0L) Color(numberColor) else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
                }
                }
            }
        }

        // Recordatorio con fecha: se escribe el texto, se elige el día y se añade a la lista.
        if (showEventDatePicker) {
            val pickerState = rememberDatePickerState(
                initialSelectedDateMillis = eventDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            )
            DatePickerDialog(
                onDismissRequest = { showEventDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { ms ->
                            eventDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showEventDatePicker = false
                    }) { Text("Aceptar") }
                },
                dismissButton = {
                    TextButton(onClick = { showEventDatePicker = false }) { Text("Cancelar") }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (eventsColor != 0L) Color(eventsColor) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Añadir recordatorio con fecha", style = MaterialTheme.typography.titleMedium)
                TextField(
                    value = eventText,
                    onValueChange = { eventText = it },
                    label = { Text("Ej: Examen de matemáticas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { showEventDatePicker = true }) {
                        Text("📅 " + eventDate.format(DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", locale)))
                    }
                    Spacer(Modifier.weight(1f))
                    AppButton(
                        enabled = eventText.isNotBlank(),
                        onClick = {
                            events = events + CalendarEvent(
                                System.currentTimeMillis(),
                                eventDate.toString(),
                                eventText.trim(),
                            )
                            CalendarEvents.save(context, events)
                            eventText = ""
                        },
                    ) { Text("Añadir") }
                }

                events.sortedBy { it.date }.forEach { ev ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(ev.text, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                LocalDate.parse(ev.date)
                                    .format(DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", locale)),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        TextButton(onClick = {
                            events = events.filterNot { it.id == ev.id }
                            CalendarEvents.save(context, events)
                        }) { Text("✕") }
                    }
                }
            }
        }

        // Día elegido: su nombre y los botones para ponerlo, cambiarlo o quitarlo.
        chosen?.let { picked ->
            val label = labels[picked.toString()]
            Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Text(
                    picked.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", locale))
                        .replaceFirstChar { it.uppercase(locale) },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    label ?: "Sin nombre",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Row(
                    Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppButton(onClick = {
                        draft = label ?: ""
                        editing = true
                    }) { Text(if (label == null) "Poner nombre" else "Cambiar nombre") }
                    if (label != null) {
                        TextButton(onClick = {
                            labels = labels - picked.toString()
                            CalendarPrefs.save(context, labels)
                        }) { Text("Quitar") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SubjectsPage(
    dao: StudyDao,
    onOpenSubject: (Long) -> Unit,
    onSettings: () -> Unit,
    onCalendar: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val subjects by dao.subjects().collectAsState(initial = emptyList())
    var newName by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var school by remember { mutableStateOf(SchoolPrefs.load(context)) }
    var editingSchool by remember { mutableStateOf(false) }
    var schoolDraft by remember { mutableStateOf("") }
    var homeTitle by remember { mutableStateOf(HomeTitlePrefs.load(context)) }
    var editingTitle by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }
    var course by remember { mutableStateOf(CoursePrefs.load(context)) }
    var pickingCourse by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var renaming by remember { mutableStateOf<Subject?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    fun toggle(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }

    val selectionMode = selected.isNotEmpty()
    val chosen = subjects.filter { it.id in selected }
    val single = chosen.singleOrNull()

    renaming?.let { subject ->
        ItemActionsDialog(
            name = subject.name,
            onRename = { newText ->
                scope.launch { dao.updateSubject(subject.copy(name = newText)) }
                renaming = null
                selected = emptySet()
            },
            onDelete = {},
            onDismiss = { renaming = null },
            startWith = ItemAction.Rename,
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Eliminar ${chosen.size} asignatura(s)?") },
            text = { Text("Se borrarán también sus temas. No se puede deshacer.") },
            confirmButton = {
                AppButton(onClick = {
                    val toDelete = chosen
                    scope.launch { toDelete.forEach { dao.deleteSubject(it) } }
                    selected = emptySet()
                    confirmDelete = false
                }) { Text("Sí, eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("No") }
            },
        )
    }

    // Ventana para escribir el nombre de una asignatura nueva.
    if (showCreate) {
        AlertDialog(
            onDismissRequest = {
                showCreate = false
                newName = ""
            },
            title = { Text("Nueva asignatura") },
            text = {
                TextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nombre") },
                )
            },
            confirmButton = {
                AppButton(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        val name = newName.trim()
                        newName = ""
                        showCreate = false
                        scope.launch { dao.insertSubject(Subject(name = name)) }
                    },
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreate = false
                    newName = ""
                }) { Text("Cancelar") }
            },
        )
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Asignaturas", style = MaterialTheme.typography.headlineMedium)
            // Engranaje de Ajustes sobre un cuadrito amarillo para que se vea bien.
            Surface(
                onClick = onSettings,
                shape = RoundedCornerShape(12.dp),
                color = boxColor(),
            ) {
                Text(
                    "⚙",
                    style = MaterialTheme.typography.headlineSmall,
                    color = highlightTextColor(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }

        // Nombre de la escuela, justo encima del logo. Sin marco: se toca para escribirlo o cambiarlo.
        Text(
            text = school.ifBlank { "Toca para escribir el nombre de tu escuela" },
            style = MaterialTheme.typography.titleMedium,
            color = if (school.isBlank()) {
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.onBackground
            },
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    schoolDraft = school
                    editingSchool = true
                }
                .padding(vertical = 4.dp),
        )


        if (selectionMode) {
            SelectionBar(
                count = selected.size,
                onRename = if (single != null) ({ renaming = single }) else null,
                onDelete = { confirmDelete = true },
                onCancel = { selected = emptySet() },
            )
        }

        // Asignaturas en una línea horizontal, y al final el botón + para crear una nueva.
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(top = 28.dp),
        ) {
            items(subjects) { subject ->
                val isSelected = subject.id in selected
                Surface(
                    modifier = Modifier.tapOrHold(
                        onTap = {
                            if (selectionMode) toggle(subject.id) else onOpenSubject(subject.id)
                        },
                        onHold = { toggle(subject.id) },
                    ),
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    tonalElevation = 2.dp,
                ) {
                    Text(
                        subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    )
                }
            }
            item {
                Surface(
                    onClick = { showCreate = true },
                    shape = RoundedCornerShape(20.dp),
                    color = boxColor(),
                    contentColor = boxContentColor(),
                    tonalElevation = 2.dp,
                ) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Temporizador de estudio en el centro de la pantalla.
        StudyTimer(Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.weight(1f))

        // Fila de arriba de la barra de abajo: la asignatura y el curso, que se elige pulsando el curso.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Pulsando el texto se puede cambiar por otro.
            // Pulsando el curso se abre la lista para cambiarlo.
            Text(
                if (course.isNotBlank()) course else "Elige curso",
                style = MaterialTheme.typography.titleMedium,
                color = highlightTextColor(),
                maxLines = 1,
                modifier = Modifier
                    .clickable { pickingCourse = true }
                    .highlightBox(),
            )
        }

        // Lista de cursos: de 1º de primaria a 4º de la ESO.
        if (pickingCourse) {
            AlertDialog(
                onDismissRequest = { pickingCourse = false },
                title = { Text("Elige tu curso") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        CoursePrefs.courses.forEach { option ->
                            TextButton(
                                onClick = {
                                    course = option
                                    CoursePrefs.save(context, option)
                                    pickingCourse = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    option,
                                    color = if (option == course) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { pickingCourse = false }) { Text("Cancelar") }
                },
            )
        }

        if (editingTitle) {
            AlertDialog(
                onDismissRequest = { editingTitle = false },
                title = { Text("Texto del título") },
                text = {
                    TextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        label = { Text("Texto") },
                        singleLine = true,
                    )
                },
                confirmButton = {
                    AppButton(
                        enabled = titleDraft.isNotBlank(),
                        onClick = {
                            homeTitle = titleDraft.trim()
                            HomeTitlePrefs.save(context, homeTitle)
                            editingTitle = false
                        },
                    ) { Text("Confirmar") }
                },
                dismissButton = {
                    TextButton(onClick = { editingTitle = false }) { Text("Cancelar") }
                },
            )
        }

        if (editingSchool) {
            AlertDialog(
                onDismissRequest = { editingSchool = false },
                title = { Text("Nombre de tu escuela") },
                text = {
                    TextField(
                        value = schoolDraft,
                        onValueChange = { schoolDraft = it },
                        label = { Text("Escuela") },
                        singleLine = true,
                    )
                },
                confirmButton = {
                    AppButton(
                        enabled = schoolDraft.isNotBlank(),
                        onClick = {
                            school = schoolDraft.trim()
                            SchoolPrefs.save(context, school)
                            editingSchool = false
                        },
                    ) { Text("Confirmar") }
                },
                dismissButton = {
                    TextButton(onClick = { editingSchool = false }) { Text("Cancelar") }
                },
            )
        }

    }
}

// Logo de la app dentro de la pantalla: DPE en fichas con los colores del tema.
@Composable
internal fun DpeLogo(modifier: Modifier = Modifier, tile: Color = Color.Unspecified) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        listOf("D", "P", "E").forEach { letter ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (tile != Color.Unspecified) tile else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 3.dp),
            ) {
                Text(
                    letter,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun SubjectScreen(
    dao: StudyDao,
    keys: ApiKeyStore,
    subjectId: Long,
    onOpenTopic: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val topics by dao.topicsOf(subjectId).collectAsState(initial = emptyList())
    var newTitle by remember { mutableStateOf("") }
    var showCreateTopic by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<Long>()) }
    var renaming by remember { mutableStateOf<Topic?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var selecting by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<TopicAction?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    fun toggle(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }

    val selectionMode = selecting
    val chosen = topics.filter { it.id in selected }
    val single = chosen.singleOrNull()

    // Crea un tema nuevo con el resumen de los temas indicados.
    // Si `fromSelection` es true, además se limpia la selección.
    fun summarizeTopics(apiKey: String, source: List<Topic>, prefix: String, fromSelection: Boolean) {
        val withText = source.filter { it.scannedText.isNotBlank() }
        if (withText.isEmpty()) {
            message = "Los temas seleccionados todavía no tienen texto escaneado."
            return
        }
        busy = true
        scope.launch {
            try {
                val notes = withText.joinToString("\n\n") { "## ${it.title}\n${plainScan(it.scannedText)}" }
                val summary = GeminiClient.summarizeForExam(apiKey, notes)
                val title = (prefix + withText.joinToString(", ") { it.title }).take(60)
                dao.insertTopic(Topic(subjectId = subjectId, title = title, scannedText = notes, summary = summary))
                if (fromSelection) {
                    selected = emptySet()
                    selecting = false
                }
                message = "Resumen creado. Lo tienes en la lista de temas."
            } catch (e: Exception) {
                AppLog.e("GEMINI", "Fallo al resumir: ${e.message}", e)
                message = "No se pudo resumir: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    renaming?.let { topic ->
        ItemActionsDialog(
            name = topic.title,
            onRename = { newText ->
                scope.launch { dao.updateTopic(topic.copy(title = newText)) }
                renaming = null
                selected = emptySet()
                selecting = false
            },
            onDelete = {},
            onDismiss = { renaming = null },
            startWith = ItemAction.Rename,
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("¿Eliminar ${chosen.size} tema(s)?") },
            text = { Text("No se puede deshacer.") },
            confirmButton = {
                AppButton(onClick = {
                    val toDelete = chosen
                    scope.launch { toDelete.forEach { dao.deleteTopic(it) } }
                    selected = emptySet()
                    selecting = false
                    confirmDelete = false
                }) { Text("Sí, eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("No") }
            },
        )
    }

    // Ventana para escribir el nombre de un tema nuevo.
    if (showCreateTopic) {
        AlertDialog(
            onDismissRequest = {
                showCreateTopic = false
                newTitle = ""
            },
            title = { Text("Nuevo tema") },
            text = {
                TextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Nombre") },
                )
            },
            confirmButton = {
                AppButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        val title = newTitle.trim()
                        newTitle = ""
                        showCreateTopic = false
                        scope.launch { dao.insertTopic(Topic(subjectId = subjectId, title = title)) }
                    },
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreateTopic = false
                    newTitle = ""
                }) { Text("Cancelar") }
            },
        )
    }

    // Aplica la acción elegida en el menú ⋮ a los temas seleccionados.
    fun applyPending() {
        when (pending) {
            TopicAction.Rename -> renaming = single
            TopicAction.Clear -> confirmClear = true
            TopicAction.Delete -> confirmDelete = true
            null -> return
        }
        pending = null
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("¿Vaciar el chat de ${chosen.size} tema(s)?") },
            text = { Text("Se borrarán las preguntas y respuestas. Los temas se conservan.") },
            confirmButton = {
                AppButton(onClick = {
                    val toClear = chosen
                    scope.launch { toClear.forEach { dao.clearChat(it.id) } }
                    selected = emptySet()
                    selecting = false
                    confirmClear = false
                }) { Text("Sí, vaciar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("No") }
            },
        )
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Asignaturas") }
        Text("Temas", style = MaterialTheme.typography.headlineMedium)


        if (busy) CircularProgressIndicator(Modifier.padding(top = 8.dp))
        message?.let { Text(it, Modifier.padding(top = 8.dp)) }

        // Panel redondeado un poco más oscuro que el fondo, con todos los temas dentro.
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = 0.10f),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 12.dp),
        ) {
            // Temas en bloques redondeados: de izquierda a derecha y bajando al llenarse la línea.
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    topics.forEach { topic ->
                        val isSelected = topic.id in selected
                        Surface(
                            modifier = Modifier.tapOrHold(
                                onTap = {
                                    if (selectionMode) toggle(topic.id) else onOpenTopic(topic.id)
                                },
                                onHold = {
                                    selecting = true
                                    toggle(topic.id)
                                },
                            ),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = if (isSelected) BorderStroke(3.dp, Color(0xFF1E88E5)) else null,
                            tonalElevation = 2.dp,
                        ) {
                            Text(
                                topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            )
                        }
                    }

                    // Botón + para crear un tema nuevo, al final de los temas.
                    Surface(
                        onClick = { showCreateTopic = true },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        tonalElevation = 2.dp,
                    ) {
                        Text(
                            "+",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Barra de abajo: resumir o aplicar una acción sobre los temas elegidos.
        if (selecting) {
            val hint = when (pending) {
                TopicAction.Rename -> "Elige el tema para renombrar"
                TopicAction.Clear -> "Elige los temas para vaciar"
                TopicAction.Delete -> "Elige los temas para eliminar"
                null -> "${selected.size} seleccionado(s)"
            }
            Text(hint, Modifier.fillMaxWidth().padding(top = 8.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pending == null) {
                    AppButton(
                        enabled = !busy && selected.isNotEmpty(),
                        onClick = {
                            val key = keys.geminiKey
                            if (key.isNullOrBlank()) {
                                message = "Añade tu clave de Gemini en Ajustes."
                            } else {
                                summarizeTopics(key, chosen, "Examen: ", fromSelection = true)
                            }
                        },
                    ) { Text("Resumir para el examen") }
                } else {
                    AppButton(
                        enabled = when (pending) {
                            TopicAction.Rename -> selected.size == 1
                            else -> selected.isNotEmpty()
                        },
                        onClick = { applyPending() },
                    ) { Text("Aplicar") }
                }
                TextButton(onClick = {
                    selecting = false
                    pending = null
                    selected = emptySet()
                }) { Text("Cancelar") }
            }
        }

        // Resumir todos los temas de la asignatura, y menú de tres puntos.
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppButton(
                enabled = !busy && !selecting && topics.isNotEmpty(),
                onClick = {
                    val key = keys.geminiKey
                    if (key.isNullOrBlank()) {
                        message = "Añade tu clave de Gemini en Ajustes."
                    } else {
                        summarizeTopics(key, topics, "Todos los temas: ", fromSelection = false)
                    }
                },
            ) { Text("Resumir todos los temas") }
            Spacer(Modifier.weight(1f))
            Box {
                TextButton(onClick = { menuOpen = true }) {
                    Text("⋮", style = MaterialTheme.typography.headlineSmall, color = dotsColor())
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Seleccionar", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            pending = null
                            selecting = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Renombrar", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            selected = emptySet()
                            pending = TopicAction.Rename
                            selecting = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Vaciar chat", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            selected = emptySet()
                            pending = TopicAction.Clear
                            selecting = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            selected = emptySet()
                            pending = TopicAction.Delete
                            selecting = true
                        },
                    )
                }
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
    var menuOpen by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var confirmDeleteTopic by remember { mutableStateOf(false) }
    var mindMap by remember { mutableStateOf<MindMap?>(null) }
    var translating by remember { mutableStateOf(false) }
    var translation by remember { mutableStateOf<Pair<String, String>?>(null) }
    val chat by dao.chatOf(topicId).collectAsState(initial = emptyList())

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
                        dao.updateTopic(topic.copy(scannedText = listOf(topic.scannedText, text).filter { it.isNotBlank() }.joinToString(SCAN_SEP)))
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

    // Mapa mental generado por Gemini; ocupa toda la pantalla hasta que se vuelve.
    mindMap?.let { map ->
        MindMapView(map = map, onBack = { mindMap = null })
        return
    }

    if (showRename) {
        ItemActionsDialog(
            name = topic.title,
            onRename = { newText ->
                scope.launch { dao.updateTopic(topic.copy(title = newText)) }
                showRename = false
            },
            onDelete = {},
            onDismiss = { showRename = false },
            startWith = ItemAction.Rename,
        )
    }

    if (confirmDeleteTopic) {
        AlertDialog(
            onDismissRequest = { confirmDeleteTopic = false },
            title = { Text("¿Eliminar \"${topic.title}\"?") },
            text = { Text("Se borrarán el tema, su texto y su resumen. No se puede deshacer.") },
            confirmButton = {
                AppButton(onClick = {
                    // Se borra y luego se vuelve atrás, dentro de la misma corrutina.
                    scope.launch {
                        dao.deleteTopic(topic)
                        onBack()
                    }
                }) { Text("Sí, eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTopic = false }) { Text("No") }
            },
        )
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("← Temas") }
            Box {
                TextButton(onClick = { menuOpen = true }) {
                    Text("⋮", style = MaterialTheme.typography.headlineSmall, color = dotsColor())
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Eliminar chat", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            scope.launch { dao.clearChat(topicId) }
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar tema", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            confirmDeleteTopic = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Renombrar", color = Color.Black) },
                        onClick = {
                            menuOpen = false
                            showRename = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Pasar a mapa mental", color = Color.Black) },
                        enabled = !busy,
                        onClick = {
                            menuOpen = false
                            val key = keys.geminiKey
                            val source = plainScan(topic.scannedText).ifBlank { topic.summary }
                            when {
                                key.isNullOrBlank() -> message = "Añade tu clave de Gemini en Ajustes."
                                source.isBlank() -> message = "Este tema todavía no tiene texto escaneado."
                                else -> {
                                    busy = true
                                    scope.launch {
                                        try {
                                            val raw = GeminiClient.mindMap(key, source)
                                            mindMap = MindMapParser.parse(raw)
                                            message = null
                                        } catch (e: Exception) {
                                            AppLog.e("GEMINI", "Fallo al crear el mapa mental: ${e.message}", e)
                                            message = "No se pudo crear el mapa mental: ${e.message}"
                                        } finally {
                                            busy = false
                                        }
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
        Text(topic.title, style = MaterialTheme.typography.headlineMedium)

        // Traducir los apuntes a otro idioma; la traducción sale en una tarjeta debajo.
        Row(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Español", "Inglés", "Euskera").forEach { label ->
                OutlinedButton(
                    enabled = !busy && !translating && topic.scannedText.isNotBlank(),
                    onClick = {
                        val key = keys.geminiKey
                        if (key.isNullOrBlank()) {
                            message = "Añade tu clave de Gemini en Ajustes."
                            return@OutlinedButton
                        }
                        translating = true
                        translation = null
                        scope.launch {
                            try {
                                val text = GeminiClient.translate(key, plainScan(topic.scannedText), label.lowercase())
                                translation = label to text
                                message = null
                            } catch (e: Exception) {
                                AppLog.e("GEMINI", "Fallo al traducir: ${e.message}", e)
                                message = e.message
                            } finally {
                                translating = false
                            }
                        }
                    },
                ) { Text(label) }
            }
        }
        if (translating) {
            Text("Traduciendo…", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
        }
        translation?.let { (label, text) ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Traducción al $label",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { translation = null }) { Text("Cerrar") }
                    }
                    SimpleMarkdown(text, Modifier.padding(top = 6.dp))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            AppButton(onClick = { scanning = true }) { Text("Escanear") }
            AppButton(
                enabled = !busy && topic.scannedText.isNotBlank(),
                onClick = {
                    val key = keys.geminiKey
                    if (key.isNullOrBlank()) {
                        message = "Añade tu clave de Gemini en Ajustes."
                        return@AppButton
                    }
                    busy = true
                    scope.launch {
                        try {
                            val summary = GeminiClient.summarize(key, plainScan(topic.scannedText))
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
            ) { Text("Resumen completo") }
        }

        message?.let { Text(it, Modifier.padding(top = 8.dp)) }

        // Fila del texto escaneado: plegada por defecto; al tocarla se despliega el texto.
        var scanOpen by remember { mutableStateOf(false) }
        Surface(
            onClick = { scanOpen = !scanOpen },
            shape = RoundedCornerShape(20.dp),
            color = LocalButtonColor.current,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Texto escaneado",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(if (scanOpen) "▴" else "▾", style = MaterialTheme.typography.titleMedium)
                }
                if (scanOpen) {
                    ScanBlocksView(topic.scannedText, Modifier.padding(top = 12.dp))
                }
            }
        }

        // Resumen: mientras Gemini trabaja se muestra "Pensando…"; después, el resumen en una tarjeta.
        Text("Resumen completo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        // Resumen con cuadradito del color de los cuadritos, para que la letra se lea bien.
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = LocalButtonColor.current,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            if (busy) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Text(
                        "Pensando…",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            } else {
                // Letra del resumen: el color que elijas en Ajustes (por defecto, el del tema).
                val summaryColor = ElementColors.load(context, ElementColors.SUMMARY).let {
                    if (it == 0L) Color.Unspecified else Color(it)
                }
                SimpleMarkdown(
                    topic.summary.ifBlank { "Aún no hay resumen." },
                    Modifier.padding(16.dp),
                    textColor = summaryColor,
                )
            }
        }

        Text("Dudas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        // Historial del chat de dudas, guardado en el móvil.
        // Cada mensaje en su tarjeta: tuyo en color claro y el de Gemini en gris.
        chat.forEach { message ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (message.fromUser) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (message.fromUser) "Tú" else "Profesor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    SimpleMarkdown(message.text, Modifier.padding(top = 6.dp))
                }
            }
        }
        if (busy) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    Text("Profesor: Pensando…", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }
        // La barra para escribir va debajo de la última respuesta, para no tener que subir.
        TextField(
            value = question,
            onValueChange = { question = it },
            label = { Text("Escribe tu duda") },
            colors = TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.onSurface,
                focusedIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        AppButton(
            enabled = !busy && question.isNotBlank(),
            onClick = {
                val key = keys.geminiKey
                if (key.isNullOrBlank()) {
                    message = "Añade tu clave de Gemini en Ajustes."
                    return@AppButton
                }
                val q = question
                question = ""
                busy = true
                AppScope.scope.launch {
                    dao.insertMessage(ChatMessage(topicId = topicId, fromUser = true, text = q))
                    try {
                        val reply = GeminiClient.ask(key, plainScan(topic.scannedText), topic.summary, q)
                        dao.insertMessage(ChatMessage(topicId = topicId, fromUser = false, text = reply))
                    } catch (e: Exception) {
                        AppLog.e("GEMINI", "Fallo al preguntar: ${e.message}", e)
                        dao.insertMessage(ChatMessage(topicId = topicId, fromUser = false, text = "Error: ${e.message}"))
                    } finally {
                        busy = false
                    }
                }
            },
            modifier = Modifier.padding(vertical = 8.dp),
        ) { Text("Preguntar") }
    }
}

@Composable
fun SettingsScreen(
    keys: ApiKeyStore,
    theme: ThemeSettings,
    onThemeChange: (ThemeSettings) -> Unit,
    onBack: () -> Unit,
    onLogs: () -> Unit,
    onAbout: () -> Unit,
    onHelp: () -> Unit,
    onApiKey: () -> Unit,
) {
    var message by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick = onBack) { Text("← Volver") }
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium)

        // Logs arriba para que siempre se vea, sin tener que hacer scroll.
        AppButton(onClick = onLogs, modifier = Modifier.padding(top = 12.dp)) { Text("Logs") }
        AppButton(onClick = onApiKey, modifier = Modifier.padding(top = 8.dp)) { Text("Clave de API de Gemini") }

        // Foto de la galería como fondo de toda la app. No pide permisos: el selector del sistema solo da la foto elegida.
        val context = LocalContext.current
        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                try {
                    GalleryBackdrop.save(context, uri)
                    onThemeChange(theme.copy(pattern = PATTERN_GALLERY))
                } catch (e: Exception) {
                    AppLog.e("UI", "No se pudo guardar la foto de fondo: ${e.message}", e)
                    message = "No se pudo usar esa foto: ${e.message}"
                }
            }
        }
        AppButton(
            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.padding(top = 8.dp),
        ) { Text("Elegir fondo de mi galería") }
        // Leer la versión hace que este botón se actualice al cambiar la foto.
        val photoVersion = GalleryBackdrop.version
        val hasPhoto = photoVersion >= 0 && GalleryBackdrop.exists(context)
        if (hasPhoto) {
            TextButton(onClick = {
                GalleryBackdrop.remove(context)
                if (theme.pattern == PATTERN_GALLERY) onThemeChange(theme.copy(pattern = 0))
            }) { Text("Quitar foto de la galería") }
        }
        // Nitidez de fondo: quita la capa de color para que la foto se vea con sus colores reales.
        AppButton(
            onClick = { onThemeChange(theme.copy(sharpBackground = !theme.sharpBackground)) },
            modifier = Modifier.padding(top = 8.dp),
        ) { Text(if (theme.sharpBackground) "Nitidez del fondo ✓" else "Nitidez del fondo") }
        AppButton(
            onClick = { onThemeChange(theme.copy(snowflakes = !theme.snowflakes)) },
            modifier = Modifier.padding(top = 8.dp),
        ) { Text(if (theme.snowflakes) "Copos de nieve ✓" else "Copos de nieve") }
        // Animación de la pantalla de carga.
        var splashStyle by remember { mutableStateOf(SplashPrefs.load(context)) }
        Text(
            "Animación de la pantalla de carga",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 16.dp),
        )
        listOf(
            "Navidad" to SPLASH_NAVIDAD,
            "Por defecto" to SPLASH_POR_DEFECTO,
            "Cartas" to SPLASH_CARTAS,
        ).forEach { (label, value) ->
            AppButton(
                onClick = {
                    splashStyle = value
                    SplashPrefs.save(context, value)
                },
                modifier = Modifier.padding(top = 6.dp),
            ) { Text(if (splashStyle == value) "$label ✓" else label) }
        }
        message?.let { Text(it, Modifier.padding(top = 8.dp)) }

        // Letra de los resúmenes: se elige con el círculo arcoíris.
        var elementColors by remember { mutableStateOf(ElementColors.loadAll(context)) }
        Spacer(Modifier.height(16.dp))
        // Un círculo arcoíris por cada cosa: al tocarlo salen los colores y el que elijas se aplica a esa cosa.
        var openColorKey by remember { mutableStateOf<String?>(null) }
        ElementColors.labels.forEach { (key, label) ->
            val chosen = elementColors[key] ?: 0L
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.sweepGradient(rainbowColors))
                        .clickable { openColorKey = if (openColorKey == key) null else key },
                    contentAlignment = Alignment.Center,
                ) {
                    // En el centro, el color ya elegido (si hay alguno).
                    if (chosen != 0L) {
                        Box(Modifier.size(18.dp).clip(CircleShape).background(Color(chosen)))
                    }
                }
            }
            if (openColorKey == key) {
                CalendarColorPicker(
                    title = "Elige un color para $label",
                    selected = chosen,
                    onPick = { color ->
                        elementColors = elementColors + (key to color)
                        ElementColors.save(context, key, color)
                        openColorKey = null
                    },
                )
            }
        }

        ThemeSection(
            theme = theme,
            onChange = onThemeChange,
            onReset = { onThemeChange(ThemeSettings()) },
        )

        AppButton(onClick = onHelp, modifier = Modifier.padding(top = 24.dp)) { Text("Ayuda") }
        AppButton(onClick = onAbout, modifier = Modifier.padding(top = 12.dp)) { Text("Acerca de") }
    }
}
