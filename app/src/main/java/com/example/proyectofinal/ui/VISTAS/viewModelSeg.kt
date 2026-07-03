package com.example.proyectofinal.ui.VISTAS

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.liveData
import androidx.lifecycle.viewModelScope
import com.example.proyectofinal.Datos.DAO.RecordatorioDAO
import com.example.proyectofinal.Datos.ENTIDADES.MediaType
import com.example.proyectofinal.Datos.ENTIDADES.Multimedia
import com.example.proyectofinal.Datos.ENTIDADES.MultimediaTarea
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import com.example.proyectofinal.Datos.ENTIDADES.Recordatorio
import com.example.proyectofinal.Datos.ENTIDADES.RecordatorioRepository
import com.example.proyectofinal.Datos.ENTIDADES.Tarea
import com.example.proyectofinal.Datos.ENTIDADES.TareaRepository
import com.example.proyectofinal.Datos.NotaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LoginViewModel(private val notaRepository: NotaRepository,private val tareaRepository: TareaRepository,private val recordatorioRepository: RecordatorioRepository) : ViewModel() {
    val notas: Flow<List<Nota>> = notaRepository.notas
    val tarea: Flow<List<Tarea>> = tareaRepository.tarea

    private val _titulo = MutableLiveData<String>()
    val titulo: LiveData<String> = _titulo

    private val _descripcion = MutableLiveData<String>()
    val descripcion: LiveData<String> = _descripcion

    private val _ruta = MutableLiveData<String>()
    val ruta: LiveData<String> = _ruta

    private val _fecha = MutableLiveData<String>()
    val fecha: LiveData<String> = _fecha

    private fun limpiarCampos() {
        _titulo.value = ""
        _descripcion.value = ""
        _ruta.value = ""
        _fecha.value = ""
    }

    fun setTitulo(titulo: String) {
        _titulo.value = titulo
    }

    fun setDescripcion(descripcion: String) {
        _descripcion.value = descripcion
    }

    fun setRuta(ruta: String) {
        _ruta.value = ruta
    }
    fun borrarRecordatorio(recordatorioId: Int) { viewModelScope.launch { tareaRepository.borrarRecordatorio(recordatorioId) } }

    fun setFecha(fecha: String) {
        _fecha.value = fecha
    }

    fun insertar(nota: Nota) = viewModelScope.launch {
        notaRepository.insertar(nota)
        limpiarCampos()
    }

    fun borrar(id: Int) = viewModelScope.launch {
        val nota = notaRepository.getNotaById(id)
        if (nota != null) {
            notaRepository.delete(nota)
            limpiarCampos()
        }
    }
     fun getMultimediaByNotaId(notaId: Int): LiveData<List<Multimedia>> {
        return notaRepository.getMultimediaByNotaId(notaId).asLiveData()
    }

    fun insertarNotaConMultimedia(nota: Nota, uris: List<String>, tipos: List<MediaType>) {
        viewModelScope.launch {
            val notaId = notaRepository.insertar(nota)
            uris.forEachIndexed { index, uri ->
                val multimedia = Multimedia(
                    uri = uri,
                    type = tipos[index],
                    timestamp = System.currentTimeMillis(),
                    notaId = notaId.toInt()
                )
                notaRepository.insertarMultimedia(multimedia)
            }
        }
    }


    fun getRecordatoriosByTareaId(tareaId: Int): LiveData<List<Recordatorio>> {
        return recordatorioRepository.getRecordatoriosByTareaId(tareaId).asLiveData()
    }


    fun borrarMultimedia(multimediaId: Int) { viewModelScope.launch { tareaRepository.borrarMultimedia(multimediaId) } }


    fun getMultimediaByTareaId(tareaId: Int): LiveData<List<MultimediaTarea>> {
        return liveData {
            tareaRepository.getMultimediaByTareaId(tareaId).collect { multimediaList ->
                emit(multimediaList)
            }
        }
    }




        fun insertarTareaConMultimedia(
            tarea: Tarea,
            uris: List<String>,
            tipos: List<MediaType>,
            recordatorios: List<Recordatorio>
        ) {
            viewModelScope.launch {
                try {
                    tareaRepository.insertarTareaConMultimedia(tarea, uris, tipos, recordatorios)
                } catch (e: Exception) {
                    println("Error en la operación: ${e.message}")
                    e.printStackTrace()
                }
            }
        }







    fun borrarTarea(id: Int) {
        viewModelScope.launch { tareaRepository.borrar(id) }
    }

}





