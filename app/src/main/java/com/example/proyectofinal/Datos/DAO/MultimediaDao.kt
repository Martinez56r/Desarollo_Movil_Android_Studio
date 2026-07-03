package com.example.proyectofinal.Datos.DAO

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.proyectofinal.Datos.ENTIDADES.Multimedia
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import kotlinx.coroutines.flow.Flow


@Dao interface MultimediaDao {
    @Insert
    fun insert(multimedia: Multimedia)
    @Query("SELECT * FROM Multimedia WHERE notaId = :notaId")
    fun getMultimediaByNotaId(notaId: Int): Flow<List<Multimedia>>
    @Insert
    suspend fun insertar(multimedia: Multimedia): Long

    companion object
}