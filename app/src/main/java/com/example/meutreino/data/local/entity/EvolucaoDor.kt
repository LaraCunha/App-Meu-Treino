package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "evolucao_dor",

    foreignKeys = [

        ForeignKey(
            entity = DorMuscular::class,
            parentColumns = ["id"],
            childColumns = ["dorMuscularId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [

        Index(
            value = ["dorMuscularId", "data"],
            unique = true
        ),

        Index(value = ["data"])
    ]
)
data class EvolucaoDor(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val dorMuscularId: Long,

    val data: LocalDate = LocalDate.now(),

    val intensidade: Int,

    val observacoes: String? = null
)