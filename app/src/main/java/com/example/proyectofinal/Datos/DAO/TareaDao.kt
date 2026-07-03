package com.example.proyectofinal.Datos.DAO



import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.proyectofinal.Datos.ENTIDADES.Tarea
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {
    @Insert
    suspend fun insertar(tarea: Tarea): Long

    @Query("SELECT * FROM Tarea WHERE Id = :id")
    suspend fun getTareaById(id: Int): Tarea?

    @Query("SELECT * FROM Tarea")
    fun getAllTareas(): Flow<List<Tarea>>

    @Query("DELETE FROM Tarea WHERE Id = :id")
    suspend fun borrarTarea(id: Int)
    @Delete
    suspend fun borrar(tarea: Tarea)
    @Query("SELECT EXISTS(SELECT 1 FROM Tarea WHERE Id = :id)")
    suspend fun existeTarea(id: Int): Boolean
}
