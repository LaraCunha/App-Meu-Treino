package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercicios_realizados",

    foreignKeys = [

        ForeignKey(
            entity = SessaoTreino::class,
            parentColumns = ["id"],
            childColumns = ["sessaoId"],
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
        Index(value = ["sessaoId"]),
        Index(value = ["exercicioId"])
    ]
)
data class ExercicioRealizado(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val sessaoId: Long,

    val exercicioId: Long,

    // Histórico do exercício
    val nomeExercicio: String,

    val tipoCarga: String,

    val unilateral: Boolean = false,

    val ordemExibicao: Int = 0,

    // Planejamento original
    val seriesPlanejadas: Int? = null,

    val repeticoesMinimas: Int? = null,

    val repeticoesMaximas: Int? = null,

    val cargaPlanejada: Double? = null,

    val duracaoPlanejadaSegundos: Int? = null,

    // Execução do dia
    val concluido: Boolean = false,

    val esforco: Int? = null,

    val observacoes: String? = null
)