package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "avaliacoes_treino",

    foreignKeys = [

        ForeignKey(
            entity = SessaoTreino::class,
            parentColumns = ["id"],
            childColumns = ["sessaoId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = ExercicioRealizado::class,
            parentColumns = ["id"],
            childColumns = ["exercicioMaisDificilId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [

        Index(
            value = ["sessaoId"],
            unique = true
        ),

        Index(value = ["exercicioMaisDificilId"])
    ]
)
data class AvaliacaoTreino(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val sessaoId: Long,

    // Percepção de esforço
    val esforcoFisico: Int? = null,

    val esforcoRespiratorio: Int? = null,

    // Avaliação pessoal
    val satisfacao: Int? = null,

    val exercicioMaisDificilId: Long? = null,

    val motivoDificuldade: String? = null,

    val observacoes: String? = null
)