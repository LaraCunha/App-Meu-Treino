package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ficha_exercicios",

    foreignKeys = [

        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id"],
            childColumns = ["fichaId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = Exercicio::class,
            parentColumns = ["id"],
            childColumns = ["exercicioId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["fichaId"]),
        Index(value = ["exercicioId"])
    ]
)
data class FichaExercicio(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val fichaId: Long,

    val exercicioId: Long,

    val seriesPlanejadas: Int = 3,

    val repeticoesMinimas: Int? = null,

    val repeticoesMaximas: Int? = null,

    val cargaPlanejada: Double? = null,

    val duracaoSegundos: Int? = null,

    val respiracoesPlanejadas: Int? = null,

    val ordemExibicao: Int = 0,

    val observacoes: String? = null
)