package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "series_realizadas",

    foreignKeys = [

        ForeignKey(
            entity = ExercicioRealizado::class,
            parentColumns = ["id"],
            childColumns = ["exercicioRealizadoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(
            value = [
                "exercicioRealizadoId",
                "numeroSerie",
                "lado"
            ],
            unique = true
        )
    ]
)
data class SerieRealizada(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val exercicioRealizadoId: Long,

    val numeroSerie: Int,

    // Dados da execução
    val cargaKg: Double? = null,

    val repeticoes: Int? = null,

    val duracaoSegundos: Int? = null,

    // Informações opcionais
    val rir: Int? = null,

    val falhaMuscular: Boolean? = null,

    val tipoSerie: String = "EFETIVA",

    val lado: String = "AMBOS",

    val concluida: Boolean = false
)