package com.example.proyectofinal.Datos.ENTIDADES

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "MultimediaTarea",
    foreignKeys = [ForeignKey(
        entity = Tarea::class,
        parentColumns = ["Id"],
        childColumns = ["TareaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["TareaId"])]
)
data class MultimediaTarea(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id") val id: Int = 0,
    @ColumnInfo(name = "Uri") val uri: String,
    @ColumnInfo(name = "Type") val type: MediaType,
    @ColumnInfo(name = "Timestamp") val timestamp: Long,
    @ColumnInfo(name = "TareaId") val tareaId: Int // Relación con la entidad Tarea
)
