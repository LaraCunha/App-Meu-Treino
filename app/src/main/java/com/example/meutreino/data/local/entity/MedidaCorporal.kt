package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "medidas_corporais",

    indices = [
        Index(
            value = ["data"],
            unique = true
        )
    ]
)
data class MedidaCorporal(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val data: LocalDate = LocalDate.now(),

    // Peso
    val pesoKg: Double? = null,

    // Tronco
    val cinturaCm: Double? = null,

    val abdomenCm: Double? = null,

    val quadrilCm: Double? = null,

    // Braços
    val bracoDireitoCm: Double? = null,

    val bracoEsquerdoCm: Double? = null,

    // Coxas
    val coxaDireitaCm: Double? = null,

    val coxaEsquerdaCm: Double? = null,

    // Panturrilhas
    val panturrilhaDireitaCm: Double? = null,

    val panturrilhaEsquerdaCm: Double? = null,

    val observacoes: String? = null
)