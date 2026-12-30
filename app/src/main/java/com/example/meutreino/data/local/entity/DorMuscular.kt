package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "dores_musculares",

    foreignKeys = [

        ForeignKey(
            entity = Diario::class,
            parentColumns = ["id"],
            childColumns = ["diarioId"],
            onDelete = ForeignKey.RESTRICT
        ),

        ForeignKey(
            entity = GrupoMuscular::class,
            parentColumns = ["id"],
            childColumns = ["grupoMuscularId"],
            onDelete = ForeignKey.RESTRICT
        ),

        ForeignKey(
            entity = ExercicioRealizado::class,
            parentColumns = ["id"],
            childColumns = ["exercicioRealizadoId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [
        Index(value = ["diarioId"]),
        Index(value = ["grupoMuscularId"]),
        Index(value = ["exercicioRealizadoId"]),
        Index(value = ["dataInicio"]),
        Index(value = ["dataFim"])
    ]
)
data class DorMuscular(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val diarioId: Long,

    val grupoMuscularId: Long,

    val exercicioRealizadoId: Long? = null,

    // Localização
    val lado: String = "AMBOS",

    // Características da dor
    val tipoDor: String? = null,

    val momentoInicio: String? = null,

    // Período
    val dataInicio: LocalDate = LocalDate.now(),

    val dataFim: LocalDate? = null,

    val observacoes: String? = null
)