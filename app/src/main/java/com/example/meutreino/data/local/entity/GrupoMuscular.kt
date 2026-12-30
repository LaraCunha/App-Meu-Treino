package com.example.meutreino.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "grupos_musculares",
    indices = [
        Index(
            value = ["nome"],
            unique = true
        )
    ]
)
data class GrupoMuscular(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val regiao: String
)