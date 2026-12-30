package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "metas",

    indices = [
        Index(value = ["tipo"]),
        Index(value = ["status"])
    ]
)
data class Meta(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val titulo: String,

    val tipo: String,

    val modalidade: String,

    val valorObjetivo: Double,

    val unidade: String,

    val dataInicio: LocalDate = LocalDate.now(),

    val dataLimite: LocalDate? = null,

    val dataConclusao: LocalDate? = null,

    val status: String = "ATIVA",

    val observacoes: String? = null
)