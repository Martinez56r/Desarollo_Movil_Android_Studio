package com.example.proyectofinal.ui.VISTAS





import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.proyectofinal.Datos.ENTIDADES.MediaType
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import com.example.proyectofinal.Datos.ENTIDADES.Tarea
import com.example.proyectofinal.R
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimeraPantallaTASK(navController: NavController,viewModel: LoginViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed) // Cambiamos scaffoldState por drawerState
    val scope = rememberCoroutineScope() // Alcance para abrir el drawer

    // Usamos ModalNavigationDrawer
    val tarea by viewModel.tarea.collectAsState(initial = emptyList())

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text("Notas", modifier = Modifier.clickable {
                        navController.navigate("primeraPantalla")
                    })
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Tareas", modifier = Modifier.clickable {
                        navController.navigate("PanatallainicioTareas")
                    })
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = stringResource(id = R.string.app_name))
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        }) {
                            Icon(imageVector = Icons.Filled.Menu, contentDescription = "Menu")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(tarea) { Tarea ->
                        NotaItemTASK(Tarea, navController, viewModel) { notaAEliminar -> viewModel.borrarTarea(notaAEliminar.id)
                        }
                    }
                }

                IconInBottomLeftTASK(navController)
            }
        }
    }
}
@Composable
fun NotaItemTASK(tarea: Tarea, navController: NavController, viewModel: LoginViewModel, onDelete: (Tarea) -> Unit) {
    val multimedia by viewModel.getMultimediaByTareaId(tarea.id).observeAsState(emptyList())
    val recordatorios by viewModel.getRecordatoriosByTareaId(tarea.id).observeAsState(emptyList())

    var expanded by remember { mutableStateOf<Int?>(null) } // Para saber cuál media está expandida

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Información de la tarea (izquierda)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(text = tarea.titulo, style = MaterialTheme.typography.headlineSmall)
            Text(text = tarea.descripcion, style = MaterialTheme.typography.bodyMedium)
            Text(text = tarea.fecha, style = MaterialTheme.typography.bodySmall)

            // Mostrar las fechas de los recordatorios
            recordatorios.forEach { recordatorio ->
                Text(text = "Recordatorio: ${recordatorio.mensaje} - Fecha: ${recordatorio.fechaHora.toFormattedDate()}")
            }

            LazyRow {
                items(multimedia) { media ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .clickable {
                                expanded = if (expanded == media.id) null else media.id // Alternar estado expandido
                            }
                    ) {
                        if (media.type == MediaType.IMAGE) {
                            AsyncImage(
                                model = media.uri,
                                contentDescription = "Image",
                                modifier = Modifier
                                    .size(if (expanded == media.id) 300.dp else 100.dp) // Tamaño original o pequeño
                            )
                        } else if (media.type == MediaType.VIDEO) {
                            VideoPlayer(
                                videoUri = Uri.parse(media.uri),
                                modifier = Modifier
                                    .size(if (expanded == media.id) 300.dp else 100.dp) // Tamaño original o pequeño
                            )
                        }

                        // Botón para eliminar multimedia
                        IconButton(
                            onClick = { viewModel.borrarMultimedia(media.id) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Borrar multimedia"
                            )
                        }
                    }
                }
            }


        }

        // Botón de borrado de tarea (derecha)
        IconButton(
            onClick = { onDelete(tarea) }
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Borrar tarea"
            )
        }
        IconButton(
            onClick = { navController.navigate("Pantallaeditar") }
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Editar"
            )
        }
    }
}




@Composable
fun IconItemTASK(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.agregar),
        contentDescription = stringResource(id = R.string.app_name),
        modifier = modifier
            .size(40.dp)
            .border(
                width = 2.dp,
                color = Color.Black,
                shape = RoundedCornerShape(0.dp)
            )
    )
}

@Composable
fun IconInBottomLeftTASK(navController: NavController, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.agregar),
            contentDescription = stringResource(id = R.string.app_name),
            modifier = Modifier
                .size(60.dp)
                .border(
                    width = 2.dp,
                    color = Color.Black,
                    shape = RoundedCornerShape(8.dp)
                )
                .align(Alignment.BottomStart)
                .clickable {
                    // Navegamos a la segunda pantalla al hacer clic en el ícono
                    navController.navigate("TerceraPantalla")

                }
        )
    }

}
fun Long.toFormattedDate(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    return format.format(date)
}


