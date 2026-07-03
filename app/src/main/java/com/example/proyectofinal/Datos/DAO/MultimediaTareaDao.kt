package com.example.proyectofinal.Datos.DAO

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.proyectofinal.Datos.ENTIDADES.Multimedia
import com.example.proyectofinal.Datos.ENTIDADES.MultimediaTarea
import kotlinx.coroutines.flow.Flow

@Dao
interface MultimediaTareaDao {
    @Insert
    suspend fun insertar(multimediaTarea: MultimediaTarea): Long
    @Insert
    suspend fun insertar(multimediaTareas: List<MultimediaTarea>)
    @Query("SELECT * FROM MultimediaTarea WHERE TareaId = :tareaId")
    fun getMultimediaByTareaId(tareaId: Int): Flow<List<MultimediaTarea>>

    @Transaction
    suspend fun insertarMultimedia(multimediaTareas: List<MultimediaTarea>) {
        multimediaTareas.forEach { multimediaTarea ->
            insertar(multimediaTarea)
        }
    }
    @Query("DELETE FROM MultimediaTarea WHERE Id = :multimediaId")
    suspend fun borrarMultimedia(multimediaId: Int)

        @Query("SELECT EXISTS(SELECT 1 FROM MultimediaTarea WHERE uri = :uri)")
        suspend fun existeMultimedia(uri: String): Boolean


}

