package com.inhartxu.dpe.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.inhartxu.dpe.album.Album
import com.inhartxu.dpe.album.AlbumStore
import java.io.File

// Sección de álbumes al final de "Mi examen": "+ Crear álbum" y cada álbum como un cuaderno con anillas.
@Composable
fun AlbumsSection(albums: List<Album>, onOpen: (Album) -> Unit, onCreate: (String) -> Unit) {
    var showCreate by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }

    // Todo el bloque de álbumes va sobre un cuaderno abierto con anillas.
    NotebookSpread(Modifier.fillMaxWidth().padding(top = 24.dp)) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Álbumes", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        AppButton(onClick = {
            draft = ""
            showCreate = true
        }) { Text("+ Crear álbum") }
    }

    if (albums.isEmpty()) {
        Text(
            "Todavía no tienes álbumes. Crea uno para guardar fotos de lo que tienes que aprender.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    albums.forEach { album ->
        BinderCover(album = album, onClick = { onOpen(album) })
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Nuevo álbum", color = Color.Black) },
            text = {
                TextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Por ejemplo: Chostén de mates") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        onCreate(draft)
                        showCreate = false
                    },
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancelar") }
            },
        )
    }
    }
}

// Portada de un cuaderno con anillas: el lomo con sus anillas a la izquierda, las hojas asomando
// por la derecha, y arriba una hoja de examen con renglones y margen. Las letras van en negro sobre el papel.
@Composable
private fun BinderCover(album: Album, onClick: () -> Unit) {
    val count = AlbumStore.photos(album).size
    val cover = LocalButtonColor.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .height(190.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        // Tapa, lomo y anillas.
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(color = cover, cornerRadius = CornerRadius(14.dp.toPx()))
            // Hojas asomando por la derecha.
            for (i in 1..3) {
                drawLine(
                    color = Color(0xFFFFFCF5),
                    start = Offset(size.width - i * 3.dp.toPx(), 10.dp.toPx()),
                    end = Offset(size.width - i * 3.dp.toPx(), size.height - 10.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            // Lomo oscuro a la izquierda.
            drawRect(color = Color(0x33000000), size = Size(34.dp.toPx(), size.height))
            for (i in 1..4) {
                drawCircle(
                    color = Color(0xFFBDBDBD),
                    radius = 8.dp.toPx(),
                    center = Offset(17.dp.toPx(), size.height * i / 5f),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        Column(Modifier.fillMaxSize().padding(start = 46.dp, end = 14.dp, top = 12.dp, bottom = 10.dp)) {
            // Hoja de examen: renglones azules, margen rojo, nombre y número de hojas.
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFFFCF5))
                    .padding(start = 34.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val step = 22.dp.toPx()
                    var y = step * 2f
                    while (y < size.height) {
                        drawLine(
                            color = Color(0xFF9FC5E8),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                        y += step
                    }
                    drawLine(
                        color = Color(0xFFE57373),
                        start = Offset(24.dp.toPx(), 0f),
                        end = Offset(24.dp.toPx(), size.height),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                Column {
                    Text(
                        "EXAMEN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                    )
                    Text(album.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    Text(
                        if (count == 1) "1 hoja" else "$count hojas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black,
                    )
                }
            }
            DpeLogo(Modifier.padding(top = 8.dp))
        }
    }
}

// Álbum abierto: una hoja por foto. Se pasan las hojas deslizando el dedo a izquierda o derecha.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumViewer(album: Album, onBack: () -> Unit) {
    val context = LocalContext.current
    var photos by remember { mutableStateOf(AlbumStore.photos(album)) }
    var adding by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { photos.size.coerceAtLeast(1) })

    if (adding) {
        CameraScreen(
            onPhotoTaken = { photo: File ->
                AlbumStore.addPhoto(album, photo)
                photos = AlbumStore.photos(album)
                adding = false
            },
            onCancel = { adding = false },
        )
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            AppButton(onClick = { adding = true }) { Text("+ Foto") }
        }
        Text(
            album.name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 8.dp),
        )

        if (photos.isEmpty()) {
            Text(
                "Todavía no hay fotos. Pulsa + Foto para hacer la primera.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp),
            )
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp),
            ) { page ->
                AlbumPage(photos[page])
            }
            Text(
                "Hoja ${pagerState.currentPage + 1} de ${photos.size} · desliza para pasar",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            AppButton(
                onClick = {
                    photos.getOrNull(pagerState.currentPage)?.let { AlbumStore.deletePhoto(it) }
                    photos = AlbumStore.photos(album)
                },
                modifier = Modifier.padding(top = 8.dp),
            ) { Text("Borrar esta hoja") }
        }
    }
}

// Una hoja del cuaderno: papel claro, anillas arriba y la foto dentro.
@Composable
private fun AlbumPage(photo: File) {
    val bitmap = remember(photo.absolutePath) {
        BitmapFactory.decodeFile(photo.absolutePath)?.asImageBitmap()
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFCF5),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxWidth().height(24.dp)) {
                val gap = size.width / 7f
                for (i in 1..6) {
                    drawCircle(
                        color = Color(0xFFBDBDBD),
                        radius = 7f,
                        center = Offset(gap * i, size.height / 2f),
                        style = Stroke(width = 3f),
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Foto de la hoja",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                    )
                } else {
                    Text("No se pudo abrir esta foto.", color = Color.Black, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
