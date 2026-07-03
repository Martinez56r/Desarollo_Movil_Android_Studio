package com.example.proyectofinal.Datos.ENTIDADES

import com.example.proyectofinal.Datos.DAO.MultimediaTareaDao
import com.example.proyectofinal.Datos.DAO.RecordatorioDAO
import com.example.proyectofinal.Datos.DAO.TareaDao
import kotlinx.coroutines.flow.Flow


class TareaRepository(
    private val multimediaTareaDao: MultimediaTareaDao,
    private val tareaDao: TareaDao,
    private val recordatorioDao: RecordatorioDAO
) {
    val tarea: Flow<List<Tarea>> = tareaDao.getAllTareas()

    suspend fun insertar(multimediaTarea: MultimediaTarea): Long {
        return multimediaTareaDao.insertar(multimediaTarea)
    }

    suspend fun insertar(tarea: Tarea): Long {
        return tareaDao.insertar(tarea)
    }

    suspend fun existeTarea(tareaId: Int): Boolean {
        return tareaDao.existeTarea(tareaId)
    }

    suspend fun getTareaById(id: Int): Tarea? {
        return tareaDao.getTareaById(id)
    }

    fun getMultimediaByTareaId(tareaId: Int): Flow<List<MultimediaTarea>> {
        return multimediaTareaDao.getMultimediaByTareaId(tareaId)
    }

    suspend fun insertarMultimedia(multimediaTareas: List<MultimediaTarea>) {
        multimediaTareaDao.insertar(multimediaTareas)
    }

    suspend fun borrar(id: Int) {
        tareaDao.borrarTarea(id)
    }

    suspend fun insertarRecordatorios(recordatorios: List<Recordatorio>) {
        recordatorioDao.insertar(recordatorios)
    }
    suspend fun borrarMultimedia(multimediaId: Int) {
        multimediaTareaDao.borrarMultimedia(multimediaId) }
    suspend fun borrarRecordatorio(recordatorioId: Int) {
        recordatorioDao.borrarRecordatorio(recordatorioId) }

    suspend fun insertarTareaConMultimedia(
        tarea: Tarea,
        uris: List<String>,
        tipos: List<MediaType>,
        recordatorios: List<Recordatorio>
    ) {
        try {
            // Inserta la tarea
            val tareaId = insertar(tarea).toInt()
            println("Inserted Tarea ID: $tareaId")

            if (tareaId > 0) {
                // Procesar multimedia
                val multimediaTareas = uris.mapIndexed { index, uri ->
                    MultimediaTarea(
                        uri = uri,
                        type = tipos[index],
                        timestamp = System.currentTimeMillis(),
                        tareaId = tareaId
                    )
                }

                // Insertar multimedia en un solo lote y manejar errores
                try {
                    insertarMultimedia(multimediaTareas)

                } catch (e: Exception) {

                    e.printStackTrace()
                }

                // Insertar los recordatorios en un solo lote y manejar errores
                val recordatoriosConTareaId = recordatorios.map { it.copy(tareaId = tareaId) }
                try {
                    insertarRecordatorios(recordatoriosConTareaId)

                } catch (e: Exception) {

                    e.printStackTrace()
                }
            } else {
                throw Exception("Error al insertar la tarea.")
            }
        } catch (e: Exception) {
            println("Error en la operación: ${e.message}")
            e.printStackTrace()
        }
    }
}

