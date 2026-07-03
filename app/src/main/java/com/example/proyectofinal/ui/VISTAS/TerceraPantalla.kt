package com.example.proyectofinal.ui.VISTAS

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.proyectofinal.Datos.ENTIDADES.MediaType
import com.example.proyectofinal.Datos.ENTIDADES.Recordatorio
import com.example.proyectofinal.Datos.ENTIDADES.Tarea
import com.example.proyectofinal.R
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarTareaScreen(modifier: Modifier = Modifier, viewModel: LoginViewModel, navController: NavController?) {

    val titulo: String by viewModel.titulo.observeAsState(initial = "")
    val descripcion: String by viewModel.descripcion.observeAsState(initial = "")
    val fechaSeleccionada: String by viewModel.fecha.observeAsState(initial = "")
    val archivoSeleccionado: String by viewModel.ruta.observeAsState(initial = "")
    // Agregado para las fotos y videos
    val uris = remember { mutableStateListOf<String>() }
    val tipos = remember { mutableStateListOf<MediaType>() }

    // Agregado para los recordatorios
    val recordatorios = remember { mutableStateListOf<Recordatorio>() }

    // Variables para guardar los datos del recordatorio temporal
    var recordatorioMensaje by remember { mutableStateOf("") }
    var recordatorioFecha by remember { mutableStateOf(Calendar.getInstance().timeInMillis) }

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
    val alarmScheduler = AlarmSchedulerImpl(context)


    val calendario = Calendar.getInstance()
    val anio = calendario.get(Calendar.YEAR)
    val mes = calendario.get(Calendar.MONTH)
    val dia = calendario.get(Calendar.DAY_OF_MONTH)


    var showDatePicker by remember { mutableStateOf(false) }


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
    var showTimePicker by remember { mutableStateOf(false) }
    if (showTimePicker) {
        TimePickerDialog(
            LocalContext.current,
            { _: TimePicker, selectedHour: Int, selectedMinute: Int ->
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, selectedHour)
                    set(Calendar.MINUTE, selectedMinute)
                }
                recordatorioFecha = cal.timeInMillis
                showTimePicker = false // Cierra el TimePicker después de seleccionar
            },
            calendario.get(Calendar.HOUR_OF_DAY), calendario.get(Calendar.MINUTE), true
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
            Text(text = stringResource(id = R.string.add_task), style = MaterialTheme.typography.headlineMedium)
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

        // Campo y botones para agregar recordatorios
        item {
            OutlinedTextField(
                value = recordatorioMensaje,
                onValueChange = { recordatorioMensaje = it },
                label = { Text(text = "Mensaje del recordatorio") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            OutlinedButton(onClick = {
                showTimePicker = true // Abre el TimePicker
            }) {
                Text(text = "Seleccionar hora del recordatorio")
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            Button(
                onClick = {
                    if (recordatorioMensaje.isNotEmpty()) {
                        val recordatorio = Recordatorio(
                            mensaje = recordatorioMensaje,
                            fechaHora = recordatorioFecha,
                            tareaId = 0 // Temporal, se actualizará en el ViewModel
                        )
                        recordatorios.add(recordatorio)
                        recordatorioMensaje = ""
                    }
                },
                enabled = recordatorioMensaje.isNotEmpty()
            ) {
                Text(text = "Agregar Recordatorio")
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Mostrar los recordatorios añadidos
        items(recordatorios) { recordatorio ->
            Text(text = "${recordatorio.mensaje} a las ${Date(recordatorio.fechaHora)}")
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Botón para agregar la tarea con multimedia y recordatorios
            Button(onClick = {
                if (descripcion.isNotEmpty() && uris.isNotEmpty()) {
                    val tarea = Tarea(
                        descripcion = descripcion,
                        titulo = titulo,
                        fecha = fechaSeleccionada,
                        ruta = archivoSeleccionado,
                        bandera = false
                    )
                    viewModel.insertarTareaConMultimedia(tarea, uris, tipos, recordatorios)
                    navController?.navigate("PantallainicioTareas")

                    // Configurar las alarmas para los recordatorios
                    recordatorios.forEach { recordatorio ->
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = recordatorio.fechaHora
                        }
                        val alarmItem = AlarmItem(
                            alarmTime = calendar,
                            message = recordatorio.mensaje
                        )
                        alarmScheduler.schedule(alarmItem)
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(id = R.string.add_task))
            }


        }
    }
}

class AlarmReceiverPerro : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val message = intent?.getStringExtra("EXTRA_MESSAGE") ?: return
        val channelId = "notify-channel"
        context?.let { ctx ->
            val notificationManager =
                ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = NotificationCompat.Builder(ctx, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Recordatorio")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
            notificationManager.notify(1, builder.build())
        }
    }
}

data class AlarmItem(
    val alarmTime: Calendar,
    val message: String
)

interface AlarmScheduler {
    fun schedule(alarmItem: AlarmItem)
    fun cancel(alarmItem: AlarmItem)
}

class AlarmSchedulerImpl(
    private val context: Context
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(alarmItem: AlarmItem) {
        val intent = Intent(context, AlarmReceiverPerro::class.java).apply {
            putExtra("EXTRA_MESSAGE", alarmItem.message)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmItem.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            alarmItem.alarmTime.timeInMillis,
            pendingIntent
        )
        Log.e("Alarm", "Inexact alarm set for ${alarmItem.alarmTime.time}")
    }

    override fun cancel(alarmItem: AlarmItem) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmItem.hashCode(),
            Intent(context, AlarmReceiverPerro::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

