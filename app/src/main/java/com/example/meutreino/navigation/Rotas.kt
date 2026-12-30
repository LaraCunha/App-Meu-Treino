package com.example.meutreino.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook

import androidx.compose.ui.graphics.vector.ImageVector

sealed class Rotas(

    val rota: String,
    val titulo: String,
    val icone: ImageVector

) {

    data object Inicio : Rotas(
        rota = "inicio",
        titulo = "Início",
        icone = Icons.Outlined.Home
    )

    data object Treinos : Rotas(
        rota = "treinos",
        titulo = "Treinos",
        icone = Icons.Outlined.FitnessCenter
    )

    data object Diario : Rotas(
        rota = "diario",
        titulo = "Diário",
        icone = Icons.Outlined.MenuBook
    )

    data object Evolucao : Rotas(
        rota = "evolucao",
        titulo = "Evolução",
        icone = Icons.Outlined.BarChart
    )
}

val itensNavegacao = listOf(
    Rotas.Inicio,
    Rotas.Treinos,
    Rotas.Diario,
    Rotas.Evolucao
)