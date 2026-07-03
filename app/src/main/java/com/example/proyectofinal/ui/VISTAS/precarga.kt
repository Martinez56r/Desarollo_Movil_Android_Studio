package com.example.proyectofinal.ui.VISTAS

import androidx.lifecycle.ViewModelProvider
import com.example.proyectofinal.Datos.DAO.NotaDao
import androidx.lifecycle.ViewModel
import com.example.proyectofinal.Datos.DAO.MultimediaDao
import com.example.proyectofinal.Datos.DAO.MultimediaTareaDao
import com.example.proyectofinal.Datos.DAO.RecordatorioDAO
import com.example.proyectofinal.Datos.DAO.TareaDao
import com.example.proyectofinal.Datos.ENTIDADES.RecordatorioRepository
import com.example.proyectofinal.Datos.ENTIDADES.TareaRepository
import com.example.proyectofinal.Datos.NotaRepository

class LoginViewModelFactory(
    private val notaDao: NotaDao,
    private val multimediaDao: MultimediaDao,
    private val tareaDao: TareaDao,
    private val multimediaTareaDao: MultimediaTareaDao,
    private val RecordatorioDao: RecordatorioDAO
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(
                notaRepository = NotaRepository(notaDao, multimediaDao),

                tareaRepository = TareaRepository(multimediaTareaDao, tareaDao,RecordatorioDao),
                recordatorioRepository = RecordatorioRepository(RecordatorioDao)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
