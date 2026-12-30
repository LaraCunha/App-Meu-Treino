package com.example.meutreino.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

import java.time.LocalDate

@Entity(tableName = "fichas")
data class Ficha(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val nome: String,

    val titulo: String,

    @ColumnInfo(defaultValue = "'MUSCULACAO'")
    val modalidade: String = "MUSCULACAO",

    val dataCriacao: LocalDate = LocalDate.now(),

    val ativa: Boolean = true,

    val dataArquivamento: LocalDate? = null,

    val ordemExibicao: Int = 0
)