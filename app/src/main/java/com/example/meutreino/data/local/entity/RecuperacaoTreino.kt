package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

import java.time.LocalDate

@Entity(

    tableName = "recuperacao_treino",

    foreignKeys = [

        ForeignKey(
            entity = SessaoTreino::class,

            parentColumns = ["id"],

            childColumns = ["sessaoId"],

            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [

        Index(
            value = [
                "sessaoId",
                "data",
                "musculo"
            ],

            unique = true
        )
    ]
)

data class RecuperacaoTreino(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Treino de origem

    val sessaoId: Long?,

    // Dados preservados mesmo com a exclusão do treino

    val diaTreino: LocalDate,

    val titulo: String,

    // Data da avaliação muscular

    val data: LocalDate,

    // Grupo muscular

    val musculo: String,

    // Intensidade de 0 a 10

    val intensidade: Int,

    // Observações pessoais

    val nota: String? = null
)