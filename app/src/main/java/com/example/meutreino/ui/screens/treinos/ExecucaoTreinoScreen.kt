package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.repository.ProgressoTreino
import com.example.meutreino.di.AppContainer

import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.TreinoViewModel

@Composable
fun ExecucaoTreinoScreen(
    container: AppContainer,
    sessaoId: Long,
    onVoltar: () -> Unit
) {

    val vm: TreinoViewModel = viewModel(
        key = "treino_$sessaoId"
    ) {
        TreinoViewModel(
            container = container,
            sessaoId = sessaoId
        )
    }

    val sessao by vm.sessao
        .collectAsStateWithLifecycle()

    val exercicios by vm.exercicios
        .collectAsStateWithLifecycle()

    val progresso by vm.progresso
        .collectAsStateWithLifecycle(
            initialValue = ProgressoTreino(
                totalExercicios = 0,
                exerciciosConcluidos = 0
            )
        )

    var confirmarFinalizacao by remember {
        mutableStateOf(false)
    }

    BackHandler {

        vm.sairDoTreino()
    }

    LaunchedEffect(
        vm.finalizado,
        vm.voltarSolicitado
    ) {

        if (vm.finalizado || vm.voltarSolicitado) {
            onVoltar()
        }
    }

    if (sessao == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                color = RoxoPrincipal
            )
        }

        return
    }

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(
            horizontal = 18.dp,
            vertical = 16.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // ====================================
        // CABEÇALHO
        // ====================================

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(

                    enabled = !vm.finalizando,

                    onClick = {
                        vm.sairDoTreino()
                    }
                ) {

                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Voltar",
                        tint = RoxoEscuro
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = "Treino ${sessao?.nomeFicha.orEmpty()}",

                        style = MaterialTheme.typography
                            .headlineLarge,

                        color = TextoPrincipal
                    )

                    Text(

                        text = sessao?.tituloFicha.orEmpty(),

                        style = MaterialTheme.typography
                            .bodyLarge,

                        color = TextoSecundario
                    )
                }
            }
        }

        // ====================================
        // PROGRESSO
        // ====================================

        item {

            CardApp(
                corFundo = LilasPrincipal
            ) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(

                        text =
                            "${progresso.exerciciosConcluidos} " +
                                    "de ${progresso.totalExercicios} exercícios",

                        style = MaterialTheme.typography
                            .titleSmall,

                        color = RoxoEscuro
                    )

                    Text(

                        text =
                            "${(progresso.percentual * 100).toInt()}%",

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = RoxoPrincipal
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(

                    progress = {
                        progresso.percentual
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),

                    color = RoxoPrincipal,

                    trackColor = FundoCard
                )

                Spacer(Modifier.height(10.dp))

                Text(

                    text = if (vm.operacoesPendentes > 0) {

                        "Salvando..."

                    } else if (vm.erro != null) {

                        "Verifique o salvamento."

                    } else {

                        "Salvamento automático ativo"
                    },

                    color = TextoSecundario,

                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // ====================================
        // EXERCÍCIOS EXPANSÍVEIS
        // ====================================

        items(
            items = exercicios,
            key = { it.id }
        ) { exercicio ->

            ExercicioTreinoCard(
                exercicio = exercicio,
                vm = vm
            )
        }

        // ====================================
        // FINALIZAR
        // ====================================

        item {

            Spacer(Modifier.height(8.dp))

            BotaoPrincipal(

                texto = if (vm.finalizando) {
                    "Finalizando..."
                } else {
                    "Finalizar treino"
                },

                icone = Icons.Outlined.Check,

                habilitado =
                    exercicios.isNotEmpty() &&
                            !vm.finalizando &&
                            vm.operacoesPendentes == 0,

                onClick = {
                    confirmarFinalizacao = true
                }
            )
        }

        item {

            BotaoSecundario(

                texto = "Continuar depois",

                onClick = {
                    vm.sairDoTreino()
                }
            )
        }

        item {

            Spacer(Modifier.height(12.dp))
        }
    }

    // ========================================
    // CONFIRMAÇÃO DE FINALIZAÇÃO
    // ========================================

    if (confirmarFinalizacao) {

        val incompleto = !progresso.finalizado

        AlertDialog(

            onDismissRequest = {
                confirmarFinalizacao = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {

                Text(
                    text = if (incompleto) {
                        "Encerrar treino incompleto?"
                    } else {
                        "Finalizar treino?"
                    }
                )
            },

            text = {

                Text(
                    text = if (incompleto) {

                        "Você ainda possui " +
                                "${progresso.exerciciosPendentes} " +
                                "exercícios pendentes. " +
                                "Os registros realizados serão preservados."

                    } else {

                        "Todos os exercícios foram concluídos. " +
                                "Deseja finalizar o treino de hoje?"
                    }
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        confirmarFinalizacao = false

                        vm.finalizarTreino(incompleto)
                    }
                ) {

                    Text(
                        if (incompleto) {
                            "Encerrar mesmo assim"
                        } else {
                            "Finalizar"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        confirmarFinalizacao = false
                    }
                ) {

                    Text("Continuar treino")
                }
            }
        )
    }

    // ========================================
    // ERROS
    // ========================================

    vm.erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = {
                vm.limparErro()
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Não foi possível concluir")
            },

            text = {
                Text(mensagem)
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        vm.limparErro()
                    }
                ) {

                    Text("Entendi")
                }
            }
        )
    }
}