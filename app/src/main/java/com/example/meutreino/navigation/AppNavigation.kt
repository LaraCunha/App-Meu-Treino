package com.example.meutreino.navigation

import androidx.compose.foundation.layout.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.navigation.NavType
import androidx.navigation.navArgument

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.meutreino.di.AppContainer

import com.example.meutreino.ui.components.BarraNavegacao

import com.example.meutreino.ui.screens.home.HomeScreen

import com.example.meutreino.ui.screens.treinos.TreinosScreen
import com.example.meutreino.ui.screens.treinos.ExecucaoTreinoScreen
import com.example.meutreino.ui.screens.treinos.ExecucaoYogaScreen

import com.example.meutreino.ui.screens.diario.DiarioScreen
import com.example.meutreino.ui.screens.evolucao.EvolucaoScreen

import com.example.meutreino.ui.theme.FundoPrincipal
import com.example.meutreino.ui.theme.RoxoPrincipal

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@Composable
fun AppNavigation(

    container: AppContainer

) {

    val navController = rememberNavController()

    val entradaAtual by
    navController.currentBackStackEntryAsState()

    val rotaAtual = entradaAtual
        ?.destination
        ?.route

    val mostrarBarra = itensNavegacao.any {

        it.rota == rotaAtual
    }

    Scaffold(

        modifier = Modifier.fillMaxSize(),

        containerColor = FundoPrincipal,

        bottomBar = {

            if (mostrarBarra) {

                BarraNavegacao(
                    navController = navController
                )
            }
        }

    ) { paddingValues ->

        NavHost(

            navController = navController,

            startDestination = Rotas.Inicio.rota,

            modifier = Modifier.padding(paddingValues)

        ) {

            // ====================================
            // INÍCIO
            // ====================================

            composable(Rotas.Inicio.rota) {

                HomeScreen(

                    container = container,

                    onAbrirTreinos = {

                        navController.navigate(
                            Rotas.Treinos.rota
                        ) {

                            launchSingleTop = true

                            restoreState = true
                        }
                    },

                    onAbrirSessao = { sessaoId ->

                        navController.navigate(
                            "execucao/$sessaoId"
                        ) {

                            launchSingleTop = true
                        }
                    }
                )
            }

            // ====================================
            // TREINOS
            // ====================================

            composable(Rotas.Treinos.rota) {

                TreinosScreen(
                    container = container
                )
            }

            // ====================================
            // EXECUÇÃO DE SESSÃO
            // ====================================

            composable(

                route = "execucao/{sessaoId}",

                arguments = listOf(

                    navArgument("sessaoId") {

                        type = NavType.LongType
                    }
                )

            ) { entrada ->

                val sessaoId = requireNotNull(
                    entrada.arguments
                ).getLong("sessaoId")

                var yoga by remember(sessaoId) {

                    mutableStateOf<Boolean?>(null)
                }

                var erro by remember(sessaoId) {

                    mutableStateOf<String?>(null)
                }

                val voltar: () -> Unit = {

                    if (
                        navController.currentBackStackEntry
                        == entrada
                    ) {

                        navController.popBackStack()
                    }
                }

                // Identificar modalidade da sessão

                LaunchedEffect(sessaoId) {

                    try {

                        val praticas = container
                            .atividadeRepository
                            .listarPraticasDaSessao(
                                sessaoId
                            )
                            .first()

                        yoga = praticas.isNotEmpty()

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        erro = e.message
                            ?: "Não foi possível abrir a sessão."
                    }
                }

                when {

                    erro != null -> {

                        AlertDialog(

                            onDismissRequest = voltar,

                            title = {

                                Text("Erro ao abrir sessão")
                            },

                            text = {

                                Text(erro.orEmpty())
                            },

                            confirmButton = {

                                TextButton(

                                    onClick = voltar

                                ) {

                                    Text("Voltar")
                                }
                            }
                        )
                    }

                    // ----------------------------
                    // YOGA
                    // ----------------------------

                    yoga == true -> {

                        ExecucaoYogaScreen(

                            container = container,

                            sessaoId = sessaoId,

                            onVoltar = voltar
                        )
                    }

                    // ----------------------------
                    // MUSCULAÇÃO
                    // ----------------------------

                    yoga == false -> {

                        ExecucaoTreinoScreen(

                            container = container,

                            sessaoId = sessaoId,

                            onVoltar = voltar
                        )
                    }

                    // ----------------------------
                    // CARREGAMENTO
                    // ----------------------------

                    else -> {

                        Box(

                            modifier = Modifier
                                .fillMaxSize(),

                            contentAlignment =
                                Alignment.Center

                        ) {

                            CircularProgressIndicator(

                                color = RoxoPrincipal
                            )
                        }
                    }
                }
            }

            // ====================================
            // DIÁRIO
            // ====================================

            composable(Rotas.Diario.rota) {

                DiarioScreen()
            }

            // ====================================
            // EVOLUÇÃO
            // ====================================

            composable(Rotas.Evolucao.rota) {

                EvolucaoScreen()
            }
        }
    }
}