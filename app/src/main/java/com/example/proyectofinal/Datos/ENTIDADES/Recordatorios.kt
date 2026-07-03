package com.example.proyectofinal.Datos.ENTIDADES

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Recordatorio",
    foreignKeys = [ForeignKey(
        entity = Tarea::class,
        parentColumns = ["Id"],
        childColumns = ["TareaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["TareaId"])]
)
data class Recordatorio(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id") val id: Int = 0,
    @ColumnInfo(name = "Mensaje") val mensaje: String,
    @ColumnInfo(name = "FechaHora") val fechaHora: Long,
    @ColumnInfo(name = "TareaId") val tareaId: Int // Relación con la entidad Tarea
)
