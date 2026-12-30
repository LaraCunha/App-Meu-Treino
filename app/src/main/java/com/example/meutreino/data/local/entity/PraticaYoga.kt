package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "praticas_yoga",

    foreignKeys = [

        ForeignKey(
            entity = SessaoTreino::class,
            parentColumns = ["id"],
            childColumns = ["sessaoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["sessaoId"])
    ]
)
data class PraticaYoga(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val sessaoId: Long,

    val modalidade: String = "ASHTANGA",

    val duracaoMinutos: Int? = null,

    // Percepções gerais da prática
    val esforcoFisico: Int? = null,

    val esforcoRespiratorio: Int? = null,

    val flexibilidadePercebida: Int? = null,

    val equilibrioPercebido: Int? = null,

    val concentracao: Int? = null,

    val relaxamento: Int? = null,

    val observacoes: String? = null
)