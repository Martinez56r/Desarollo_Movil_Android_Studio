package com.example.proyectofinal.Datos.DAO

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.proyectofinal.Datos.ENTIDADES.Recordatorio
import kotlinx.coroutines.flow.Flow
@Dao
interface RecordatorioDAO {

    @Insert
    suspend fun insertar(recordatorio: Recordatorio): Long

    @Insert
    suspend fun insertar(recordatorios: List<Recordatorio>): List<Long>

    @Query("SELECT * FROM Recordatorio WHERE TareaId = :tareaId")
    fun getRecordatoriosByTareaId(tareaId: Int): Flow<List<Recordatorio>>
    @Query("DELETE FROM Recordatorio WHERE Id = :recordatorioId")
    suspend fun borrarRecordatorio(recordatorioId: Int)

}