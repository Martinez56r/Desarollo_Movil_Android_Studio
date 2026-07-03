package com.example.proyectofinal.Datos.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Insert suspend fun insertar(nota: Nota): Long

    @Query("SELECT * FROM Notas")
    fun getAllNotas(): Flow<List<Nota>>
    @Delete
    suspend fun delete(nota: Nota)
    @Query("SELECT * FROM Notas WHERE Id = :id")
    suspend fun getNotaById(id: Int): Nota?
    @Update
    suspend fun update(nota: Nota)

}