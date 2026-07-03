package com.example.proyectofinal.Datos.ENTIDADES

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "Multimedia",
    foreignKeys = [ForeignKey(
        entity = Nota::class,
        parentColumns = ["Id"],
        childColumns = ["Id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Multimedia(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id") val id: Int = 0,
    @ColumnInfo(name = "Uri") val uri: String,
    @ColumnInfo(name = "Type") val type: MediaType,
    @ColumnInfo(name = "Timestamp") val timestamp: Long,
    @ColumnInfo(name = "NotaId") val notaId: Int // Relación con la entidad Nota
)
