package com.example.proyectofinal.ui.VISTAS

import android.app.DatePickerDialog
import android.net.Uri
import android.util.Log
import android.widget.DatePicker
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyectofinal.Datos.ENTIDADES.MediaType
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import com.example.proyectofinal.R
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.launch
import java.util.*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarNotaScreen(modifier: Modifier = Modifier, viewModel: LoginViewModel, navController: NavController?) {

    val titulo: String by viewModel.titulo.observeAsState(initial = "")
    val descripcion: String by viewModel.descripcion.observeAsState(initial = "")
    val fechaSeleccionada: String by viewModel.fecha.observeAsState(initial = "")
    val archivoSeleccionado: String by viewModel.ruta.observeAsState(initial = "")
    // Agregado para las fotos y videos
    val uris = remember { mutableStateListOf<String>() }
    val tipos = remember { mutableStateListOf<MediaType>() }

    // Variable para guardar la URI temporal
    var currentUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                uris.add(uri.toString())
                tipos.add(MediaType.IMAGE)
            }
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                currentUri?.let {
                    uris.add(it.toString())
                    tipos.add(MediaType.IMAGE)
                }
            }
        }
    )

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo(),
        onResult = { success ->
            if (success) {
                currentUri?.let {
                    uris.add(it.toString())
                    tipos.add(MediaType.VIDEO)
                }
            }
        }
    )

    val context = LocalContext.current

    // Configuración del calendario para la selección de fecha
    val calendario = Calendar.getInstance()
    val anio = calendario.get(Calendar.YEAR)
    val mes = calendario.get(Calendar.MONTH)
    val dia = calendario.get(Calendar.DAY_OF_MONTH)

    // State para mostrar el DatePicker
    var showDatePicker by remember { mutableStateOf(false) }

    // Mostrar el DatePickerDialog
    if (showDatePicker) {
        DatePickerDialog(
            LocalContext.current,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                viewModel.setFecha("$selectedDay/${selectedMonth + 1}/$selectedYear")
                showDatePicker = false // Cierra el DatePicker después de seleccionar
            },
            anio, mes, dia
        ).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(text = stringResource(id = R.string.add_Note), style = MaterialTheme.typography.headlineMedium)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            OutlinedTextField(
                value = titulo,
                onValueChange = { viewModel.setTitulo(it) },
                label = { Text(text = stringResource(id = R.string.titlebox)) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            OutlinedTextField(
                value = descripcion,
                onValueChange = { viewModel.setDescripcion(it) },
                label = { Text(text = stringResource(id = R.string.description)) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Botón para seleccionar fecha
            OutlinedButton(onClick = {
                showDatePicker = true // Abre el DatePicker
            }) {
                Text(text = if (fechaSeleccionada.isEmpty()) stringResource(id = R.string.date) else fechaSeleccionada)
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Mostrar las imágenes y videos seleccionados
            uris.forEachIndexed { index, uriString ->
                val uri = Uri.parse(uriString)
                if (tipos[index] == MediaType.IMAGE) {
                    AsyncImage(
                        model = uri,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        contentDescription = "Selected image",
                    )
                } else if (tipos[index] == MediaType.VIDEO) {
                    VideoPlayer(videoUri = uri, modifier = Modifier.fillMaxWidth().padding(8.dp))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Box(modifier = modifier) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Button(
                        onClick = { imagePicker.launch("image/*") },
                    ) {
                        Text(text = "Select Image")
                    }
                    Button(
                        modifier = Modifier.padding(top = 16.dp),
                        onClick = {
                            currentUri = ComposeFileProvider.getImageUri(context)
                            cameraLauncher.launch(currentUri!!)
                        },
                    ) {
                        Text(text = "Take photo")
                    }
                    Button(
                        modifier = Modifier.padding(top = 16.dp),
                        onClick = {
                            currentUri = ComposeFileProvider.getImageUri(context)
                            videoLauncher.launch(currentUri!!)
                        },
                    ) {
                        Text(text = "Take video")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Botón para agregar la tarea
            Button(onClick = {
                if (descripcion.isNotEmpty() && uris.isNotEmpty()) {
                    val nota = Nota(
                        descripcion = descripcion,
                        titulo = titulo,
                        fecha = fechaSeleccionada,
                        ruta = archivoSeleccionado
                    )
                    viewModel.insertarNotaConMultimedia(nota, uris, tipos)
                    navController?.navigate("primeraPantalla")
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(id = R.string.add_task))
            }
        }
    }
}

@Composable
fun VideoPlayer(videoUri: Uri, modifier: Modifier = Modifier.fillMaxWidth()) {
    val context = LocalContext.current
    val exoPlayer = remember {
        SimpleExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
        }
    }
    val playbackState = exoPlayer
    val isPlaying = playbackState?.isPlaying ?: false

    AndroidView(
        factory = { context ->
            PlayerView(context).apply {
                player = exoPlayer
            }
        },
        modifier = modifier
    )

    IconButton(
        onClick = {
            if (isPlaying) {
                exoPlayer.pause()
            } else {
                exoPlayer.play()
            }
        },
        modifier = Modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Refresh else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}
