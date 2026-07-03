package com.example.proyectofinal.Datos

import com.example.proyectofinal.Datos.DAO.MultimediaDao
import com.example.proyectofinal.Datos.DAO.NotaDao
import com.example.proyectofinal.Datos.ENTIDADES.Multimedia
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import kotlinx.coroutines.flow.Flow

class NotaRepository(private val notaDao: NotaDao,private val multimediaDao:MultimediaDao) {
    val notas: Flow<List<Nota>> = notaDao.getAllNotas()

    suspend fun insertar(nota: Nota): Long {
        return notaDao.insertar(nota)
    }

    suspend fun delete(nota: Nota) {
        notaDao.delete(nota)
    }

    suspend fun update(nota: Nota) {
        notaDao.update(nota)
    }

    suspend fun getNotaById(id: Int): Nota? {
        return notaDao.getNotaById(id)
    }

    suspend fun insertarMultimedia(multimedia: Multimedia) {
        multimediaDao.insertar(multimedia)
    }

    fun getMultimediaByNotaId(notaId: Int): Flow<List<Multimedia>> {
        return multimediaDao.getMultimediaByNotaId(notaId)
    }

}

