package com.example.meutreino.ui.screens.diario

import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook

import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*

@Composable
fun DiarioScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.margemHorizontal),

        verticalArrangement =
            Arrangement.spacedBy(20.dp)
    ) {

        CabecalhoApp(
            titulo = "Diário",
            icone = Icons.Outlined.MenuBook
        )

        EstadoVazio(
            titulo = "Meu diário pessoal",

            descricao =
                "Em breve você poderá registrar seu sono, disposição, saúde e recuperação muscular.",

            icone = Icons.Outlined.MenuBook
        )
    }
}