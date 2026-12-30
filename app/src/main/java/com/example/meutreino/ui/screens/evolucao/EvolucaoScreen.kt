package com.example.meutreino.ui.screens.evolucao

import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*

@Composable
fun EvolucaoScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.margemHorizontal),

        verticalArrangement =
            Arrangement.spacedBy(20.dp)
    ) {

        CabecalhoApp(
            titulo = "Evolução",
            icone = Icons.Outlined.BarChart
        )

        EstadoVazio(
            titulo = "Sua evolução",

            descricao =
                "Em breve você poderá acompanhar suas estatísticas, recordes e gráficos de desempenho.",

            icone = Icons.Outlined.BarChart
        )
    }
}