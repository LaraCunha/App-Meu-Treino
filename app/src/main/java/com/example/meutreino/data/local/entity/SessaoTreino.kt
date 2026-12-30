package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "sessoes_treino",

    foreignKeys = [

        ForeignKey(
            entity = Diario::class,
            parentColumns = ["id"],
            childColumns = ["diarioId"],
            onDelete = ForeignKey.RESTRICT
        ),

        ForeignKey(
            entity = Ficha::class,
            parentColumns = ["id"],
            childColumns = ["fichaId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [
        Index(value = ["diarioId"]),
        Index(value = ["fichaId"]),
        Index(value = ["dataHoraInicio"])
    ]
)
data class SessaoTreino(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val diarioId: Long,

    val fichaId: Long? = null,

    // Histórico da ficha utilizada
    val nomeFicha: String? = null,

    val tituloFicha: String? = null,

    // Informações da sessão
    val dataHoraInicio: LocalDateTime = LocalDateTime.now(),

    val duracaoMinutos: Int? = null,

    val status: String = "EM_ANDAMENTO",

    val motivoInterrupcao: String? = null
)