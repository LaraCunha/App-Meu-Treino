package com.example.meutreino.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState

import com.example.meutreino.navigation.itensNavegacao
import com.example.meutreino.ui.theme.*

@Composable
fun BarraNavegacao(
    navController: NavController
) {

    val entradaAtual by
    navController.currentBackStackEntryAsState()

    val destinoAtual = entradaAtual?.destination

    Column {

        HorizontalDivider(
            thickness = 1.dp,
            color = LilasBorda
        )

        NavigationBar(

            containerColor = FundoNavegacao,

            contentColor = TextoSecundario,

            tonalElevation = 0.dp
        ) {

            itensNavegacao.forEach { item ->

                val selecionado =
                    destinoAtual?.hierarchy?.any {
                        it.route == item.rota
                    } == true

                NavigationBarItem(

                    selected = selecionado,

                    onClick = {

                        navController.navigate(item.rota) {

                            popUpTo(
                                navController.graph
                                    .findStartDestination().id
                            ) {
                                saveState = true
                            }

                            launchSingleTop = true

                            restoreState = true
                        }
                    },

                    icon = {

                        Icon(
                            imageVector = item.icone,

                            contentDescription = null,

                            modifier = Modifier.size(25.dp)
                        )
                    },

                    label = {

                        Text(
                            text = item.titulo,

                            style = MaterialTheme.typography
                                .labelMedium,

                            fontWeight = if (selecionado) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Medium
                            },

                            maxLines = 1
                        )
                    },

                    alwaysShowLabel = true,

                    colors = NavigationBarItemDefaults.colors(

                        selectedIconColor = RoxoPrincipal,

                        selectedTextColor = RoxoPrincipal,

                        indicatorColor = LilasSelecionado,

                        unselectedIconColor = TextoSecundario,

                        unselectedTextColor = TextoSecundario
                    )
                )
            }
        }
    }
}