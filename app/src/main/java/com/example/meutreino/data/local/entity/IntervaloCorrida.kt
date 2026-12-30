package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "intervalos_corrida",

    foreignKeys = [

        ForeignKey(
            entity = Corrida::class,
            parentColumns = ["id"],
            childColumns = ["corridaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(
            value = ["corridaId", "ordem"],
            unique = true
        )
    ]
)
data class IntervaloCorrida(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val corridaId: Long,

    val ordem: Int,

    val tipo: String,

    // Planejamento
    val duracaoPlanejadaSegundos: Int? = null,

    val velocidadePlanejadaKmh: Double? = null,

    // Execução
    val duracaoSegundos: Int? = null,

    val velocidadeKmh: Double? = null,

    val concluido: Boolean = false,

    val observacoes: String? = null
)