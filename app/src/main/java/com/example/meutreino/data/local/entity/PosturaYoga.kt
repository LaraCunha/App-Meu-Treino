package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "posturas_yoga",

    foreignKeys = [

        ForeignKey(
            entity = PraticaYoga::class,
            parentColumns = ["id"],
            childColumns = ["praticaYogaId"],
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
        Index(value = ["praticaYogaId"]),
        Index(value = ["exercicioId"])
    ]
)
data class PosturaYoga(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val praticaYogaId: Long,

    val exercicioId: Long,

    val nomePostura: String,

    val categoria: String,

    val ordem: Int,

    // Planejamento
    val repeticoesPlanejadas: Int? = null,

    val respiracoesPlanejadas: Int? = null,

    // Execução
    val repeticoesRealizadas: Int? = null,

    val respiracoesRealizadas: Int? = null,

    val duracaoSegundos: Int? = null,

    val lado: String = "AMBOS",

    // Avaliação individual
    val dificuldade: Int? = null,

    val desconforto: Int? = null,

    val adaptada: Boolean? = null,

    val concluida: Boolean = false,

    val observacoes: String? = null
)