package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "corridas",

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
data class Corrida(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val sessaoId: Long,

    val modalidade: String = "ESTEIRA",

    val distanciaMetros: Double? = null,

    // Percepção de esforço
    val esforcoFisico: Int? = null,

    val esforcoRespiratorio: Int? = null,

    val observacoes: String? = null
)