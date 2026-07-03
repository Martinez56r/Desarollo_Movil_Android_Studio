package com.example.proyectofinal.Datos.BD

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyectofinal.Datos.DAO.MultimediaDao
import com.example.proyectofinal.Datos.DAO.MultimediaTareaDao
import com.example.proyectofinal.Datos.DAO.NotaDao
import com.example.proyectofinal.Datos.DAO.RecordatorioDAO
import com.example.proyectofinal.Datos.DAO.TareaDao
import com.example.proyectofinal.Datos.ENTIDADES.Multimedia
import com.example.proyectofinal.Datos.ENTIDADES.MultimediaTarea
import com.example.proyectofinal.Datos.ENTIDADES.Nota
import com.example.proyectofinal.Datos.ENTIDADES.Recordatorio
import com.example.proyectofinal.Datos.ENTIDADES.Tarea

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // No se agrega ninguna columna nueva, así que no es necesario ALTER TABLE
    }
}

@Database(entities = [Nota::class, Multimedia::class,Tarea::class,MultimediaTarea::class,Recordatorio::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun notaDao(): NotaDao
    abstract fun multimediaDao(): MultimediaDao
    abstract fun TareaDao(): TareaDao
    abstract fun MultimediaTareaDao(): MultimediaTareaDao
    abstract fun RecordatorioDAO(): RecordatorioDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mi_bd"
                )
                    .addMigrations(MIGRATION_1_2) // Añadir la migración aquí
                    .fallbackToDestructiveMigration() // Permitir migraciones destructivas durante el desarrollo
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
