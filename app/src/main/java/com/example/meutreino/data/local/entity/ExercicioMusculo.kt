package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "exercicio_musculos",

    primaryKeys = [
        "exercicioId",
        "grupoMuscularId"
    ],

    foreignKeys = [

        ForeignKey(
            entity = Exercicio::class,
            parentColumns = ["id"],
            childColumns = ["exercicioId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = GrupoMuscular::class,
            parentColumns = ["id"],
            childColumns = ["grupoMuscularId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["grupoMuscularId"])
    ]
)
data class ExercicioMusculo(

    val exercicioId: Long,

    val grupoMuscularId: Long,

    val principal: Boolean = true
)