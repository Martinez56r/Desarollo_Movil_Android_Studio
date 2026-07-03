package com.example.proyectofinal.Datos.ENTIDADES

import com.example.proyectofinal.Datos.DAO.RecordatorioDAO
import kotlinx.coroutines.flow.Flow

class RecordatorioRepository(private val recordatorioDAO: RecordatorioDAO) {

    suspend fun insertar(recordatorio: Recordatorio): Long {
        return recordatorioDAO.insertar(recordatorio)
    }
    fun getRecordatoriosByTareaId(tareaId: Int): Flow<List<Recordatorio>> {
        return recordatorioDAO.getRecordatoriosByTareaId(tareaId)
    }

    suspend fun insertarRecordatorios(recordatorios: List<Recordatorio>) {
        recordatorioDAO.insertar(recordatorios)
    }
}
