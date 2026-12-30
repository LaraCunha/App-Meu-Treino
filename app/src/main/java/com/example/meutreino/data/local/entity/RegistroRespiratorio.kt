package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalTime

@Entity(
    tableName = "registros_respiratorios",

    foreignKeys = [

        ForeignKey(
            entity = Diario::class,
            parentColumns = ["id"],
            childColumns = ["diarioId"],
            onDelete = ForeignKey.RESTRICT
        ),

        ForeignKey(
            entity = SessaoTreino::class,
            parentColumns = ["id"],
            childColumns = ["sessaoId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [
        Index(value = ["diarioId"]),
        Index(value = ["sessaoId"])
    ]
)
data class RegistroRespiratorio(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val diarioId: Long,

    val sessaoId: Long? = null,

    // Momento do registro
    val momento: String,

    val horario: LocalTime? = null,

    // Sintomas respiratórios
    val faltaDeAr: Boolean? = null,

    val chiado: Boolean? = null,

    val tosse: Boolean? = null,

    val apertoNoPeito: Boolean? = null,

    // Intensidade percebida
    val intensidadeSintomas: Int? = null,

    // Uso de medicação
    val usoBombinha: Boolean? = null,

    val horarioBombinha: LocalTime? = null,

    // Recuperação
    val recuperacaoMinutos: Int? = null,

    // Condições externas
    val condicaoAmbiental: String? = null,

    val observacoes: String? = null
)