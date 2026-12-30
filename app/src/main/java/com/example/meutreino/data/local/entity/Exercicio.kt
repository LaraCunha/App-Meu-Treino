package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercicios",

    indices = [
        Index(value = ["modalidade"])
    ]
)
data class Exercicio(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val modalidade: String = "MUSCULACAO",

    val equipamento: String? = null,

    val unilateral: Boolean = false,

    val tipoCarga: String = "TOTAL",

    val regulagem: String? = null,

    val ativo: Boolean = true
)