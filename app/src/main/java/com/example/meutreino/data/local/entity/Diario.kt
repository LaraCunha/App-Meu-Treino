package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "diario",

    indices = [
        Index(
            value = ["data"],
            unique = true
        )
    ]
)
data class Diario(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val data: LocalDate = LocalDate.now(),

    // Condições pessoais
    val humor: Int? = null,

    val motivacao: Int? = null,

    val disposicao: Int? = null,

    val cansaco: Int? = null,

    val estresse: Int? = null,

    // Sono
    val sonoMinutos: Int? = null,

    val qualidadeSono: Int? = null,

    // Saúde
    val estadoSaude: String? = null,

    val faseCiclo: String? = null,

    // Dias sem treino
    val motivoDescanso: String? = null,

    val observacoesDescanso: String? = null
)