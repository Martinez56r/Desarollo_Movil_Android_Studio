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
import com.example.proyectofinal.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrimeraPantalla(navController: NavController,viewModel: LoginViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed) // Cambiamos scaffoldState por drawerState
    val scope = rememberCoroutineScope() // Alcance para abrir el drawer

    // Usamos ModalNavigationDrawer
    val notas by viewModel.notas.collectAsState(initial = emptyList())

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
                        navController.navigate("PantallainicioTareas")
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
                    items(notas) { nota ->
                        NotaItem(nota, navController, viewModel) { notaAEliminar -> viewModel.borrar(notaAEliminar.id)
                        }
                    }
                }

                IconInBottomLeft(navController)
            }
        }
    }
}

@Composable
fun NotaItem(nota: Nota, navController: NavController, viewModel: LoginViewModel, onDelete: (Nota) -> Unit) {
    val multimedia by viewModel.getMultimediaByNotaId(nota.id).observeAsState(emptyList())

    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Información de la nota (izquierda)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(text = nota.titulo, style = MaterialTheme.typography.headlineSmall)
            Text(text = nota.descripcion, style = MaterialTheme.typography.bodyMedium)
            Text(text = nota.fecha, style = MaterialTheme.typography.bodySmall)

            LazyRow {
                items(multimedia) { media ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (expanded) 150.dp else 100.dp)
                            .border(1.dp, Color.Gray)
                            .clickable {
                                expanded = !expanded
                            }
                    ) {
                        if (media.type == MediaType.IMAGE) {
                            AsyncImage(
                                model = media.uri,
                                contentDescription = "Image",
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (media.type == MediaType.VIDEO) {
                            VideoPlayer(videoUri = Uri.parse(media.uri), modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }

        // Botón de borrado (derecha)
        IconButton(
            onClick = { onDelete(nota) }
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Borrar nota"
            )
        }
        IconButton(
            onClick = { navController.navigate("terceraPantalla") }
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Editar"
            )
        }
    }
}





@Composable
fun Content(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        IconRow()
    }
}

@Composable
fun IconRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(5) {
            IconItem()
        }
    }
}

@Composable
fun IconItem(modifier: Modifier = Modifier) {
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
fun IconInBottomLeft(navController: NavController, modifier: Modifier = Modifier) {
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
                    navController.navigate("segundaPantalla")

                }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPrimeraPantalla() {
    val navController = rememberNavController() // Crear un controlador de navegación de muestra
    PrimeraPantalla(navController = navController, viewModel = viewModel()) // Pasar el controlador a la función
}
