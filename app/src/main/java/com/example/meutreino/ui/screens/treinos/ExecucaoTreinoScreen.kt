package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.repository.ProgressoTreino
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.TreinoViewModel

import kotlin.math.roundToInt

// ============================================
// TELA DE EXECUÇÃO DO TREINO
// ============================================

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

    // ========================================
    // DADOS DO TREINO
    // ========================================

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

    var confirmarFinalizacao by rememberSaveable(sessaoId) {
        mutableStateOf(false)
    }

    // ========================================
    // NAVEGAÇÃO
    // ========================================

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

    // ========================================
    // CARREGAMENTO
    // ========================================

    if (sessao == null) {

        Box(

            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrincipal),

            contentAlignment = Alignment.Center

        ) {

            CircularProgressIndicator(
                color = RoxoPrincipal
            )
        }

        return
    }

    // ========================================
    // CONTEÚDO DA TELA
    // ========================================

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(FundoPrincipal)
            .imePadding(),

        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 16.dp,
            bottom = 32.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)

    ) {

        // CABEÇALHO

        item(
            key = "cabecalho"
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                IconButton(

                    enabled = !vm.finalizando,

                    onClick = {
                        vm.sairDoTreino()
                    },

                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MusculacaoFundo,
                        contentColor = MusculacaoIcone
                    )

                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Outlined.ArrowBack,

                        contentDescription = "Voltar"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = "Treino ${sessao?.nomeFicha.orEmpty()}",

                        style = MaterialTheme.typography
                            .headlineLarge,

                        color = TextoPrincipal,

                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(

                        text = sessao?.tituloFicha.orEmpty(),

                        style = MaterialTheme.typography
                            .bodyLarge,

                        color = TextoSecundario
                    )
                }
            }
        }

        // PROGRESSO DO TREINO

        item(
            key = "progresso"
        ) {

            CardProgressoExecucao(

                progresso = progresso,

                salvando = vm.operacoesPendentes > 0,

                possuiErro = vm.erro != null
            )
        }

        // TÍTULO DOS EXERCÍCIOS

        item(
            key = "titulo_exercicios"
        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = "Exercícios",

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography
                        .headlineSmall,

                    fontWeight = FontWeight.Bold,

                    color = TextoPrincipal
                )

                Text(

                    text = when (
                        progresso.exerciciosPendentes
                    ) {

                        0 -> if (progresso.totalExercicios > 0) {
                            "Concluídos"
                        } else {
                            "0 exercícios"
                        }

                        1 -> "1 restante"

                        else ->
                            "${progresso.exerciciosPendentes} restantes"
                    },

                    color = if (progresso.finalizado) {
                        VerdeSucesso
                    } else {
                        TextoSecundario
                    },

                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // LISTAGEM DOS EXERCÍCIOS

        items(
            items = exercicios,
            key = { it.id }
        ) { exercicio ->

            ExercicioTreinoCard(
                exercicio = exercicio,
                vm = vm
            )
        }

        // FINALIZAR TREINO

        item(
            key = "finalizar"
        ) {

            Spacer(Modifier.height(8.dp))

            BotaoPrincipal(

                texto = if (vm.finalizando) {
                    "Finalizando..."
                } else {
                    "Finalizar treino"
                },

                icone = Icons.Outlined.CheckCircle,

                habilitado =
                    exercicios.isNotEmpty() &&
                            !vm.finalizando &&
                            vm.operacoesPendentes == 0,

                onClick = {
                    confirmarFinalizacao = true
                }
            )
        }

        // CONTINUAR DEPOIS

        item(
            key = "continuar"
        ) {

            OutlinedButton(

                onClick = {
                    vm.sairDoTreino()
                },

                enabled = !vm.finalizando,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),

                shape = FormatoBotao,

                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = FundoCard,
                    contentColor = RoxoPrincipal
                )

            ) {

                Icon(
                    imageVector = Icons.Outlined.PauseCircle,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Continuar depois",

                    style = MaterialTheme.typography.labelLarge
                )
            }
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

            icon = {

                Surface(

                    color = if (incompleto) {
                        AmareloAlertaClaro
                    } else {
                        VerdeSucessoClaro
                    },

                    shape = FormatoIcone

                ) {

                    Box(
                        modifier = Modifier.size(54.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(

                            imageVector = if (incompleto) {
                                Icons.Outlined.Info
                            } else {
                                Icons.Outlined.CheckCircle
                            },

                            contentDescription = null,

                            tint = if (incompleto) {
                                AmareloAlerta
                            } else {
                                VerdeSucesso
                            },

                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            },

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

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Surface(

                        modifier = Modifier.fillMaxWidth(),

                        color = LilasClaro,

                        shape = FormatoCampo

                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = "Progresso do treino",

                                style = MaterialTheme.typography
                                    .bodyMedium,

                                color = TextoSecundario
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(

                                text =
                                    "${progresso.exerciciosConcluidos} " +
                                            "de ${progresso.totalExercicios} exercícios",

                                style = MaterialTheme.typography
                                    .titleMedium,

                                color = RoxoPrincipal,

                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(

                        text = if (incompleto) {

                            "Ainda existem exercícios pendentes. " +
                                    "Os registros realizados serão preservados."

                        } else {

                            "Todos os exercícios foram concluídos. " +
                                    "Deseja finalizar o treino de hoje?"
                        },

                        color = TextoSecundario
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled =
                        !vm.finalizando &&
                                vm.operacoesPendentes == 0,

                    onClick = {

                        confirmarFinalizacao = false

                        vm.finalizarTreino(incompleto)
                    },

                    shape = FormatoBotao

                ) {

                    Text(
                        if (incompleto) {
                            "Encerrar"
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

            onDismissRequest = vm::limparErro,

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = VermelhoErro
                )
            },

            title = {
                Text("Não foi possível concluir")
            },

            text = {
                Text(mensagem)
            },

            confirmButton = {

                TextButton(
                    onClick = vm::limparErro
                ) {
                    Text("Entendi")
                }
            }
        )
    }
}

// ============================================
// CARD DE PROGRESSO
// ============================================

@Composable
private fun CardProgressoExecucao(
    progresso: ProgressoTreino,
    salvando: Boolean,
    possuiErro: Boolean
) {

    val progressoAnimado by animateFloatAsState(

        targetValue = progresso.percentual,

        animationSpec = tween(
            durationMillis = 650
        ),

        label = "Progresso do treino"
    )

    val percentual = (progressoAnimado * 100)
        .roundToInt()

    val gradiente = Brush.linearGradient(
        colors = listOf(
            GradienteLavanda,
            GradienteRosa
        )
    )

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .clip(FormatoCardDestaque)
            .background(gradiente)
            .padding(20.dp)

    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "Progresso de hoje",

                    style = MaterialTheme.typography
                        .titleSmall,

                    color = RoxoPrincipal
                )

                Spacer(Modifier.height(8.dp))

                Text(

                    text =
                        "${progresso.exerciciosConcluidos} " +
                                "de ${progresso.totalExercicios}",

                    style = MaterialTheme.typography
                        .displaySmall,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.height(3.dp))

                Text(

                    text = "Exercícios concluídos",

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = TextoPrincipal
                )
            }

            Text(

                text = "$percentual%",

                style = MaterialTheme.typography
                    .headlineLarge,

                color = RoxoPrincipal,

                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(Modifier.height(18.dp))

        LinearProgressIndicator(

            progress = {
                progressoAnimado
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(FormatoIndicador),

            color = RoxoPrincipal,

            trackColor = Color.White.copy(
                alpha = 0.7f
            )
        )

        Spacer(Modifier.height(14.dp))

        Row(

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(6.dp)

        ) {

            Icon(

                imageVector = when {

                    possuiErro ->
                        Icons.Outlined.ErrorOutline

                    salvando ->
                        Icons.Outlined.Sync

                    else ->
                        Icons.Outlined.CheckCircle
                },

                contentDescription = null,

                tint = if (possuiErro) {
                    VermelhoErro
                } else {
                    RoxoPrincipal
                },

                modifier = Modifier.size(16.dp)
            )

            Text(

                text = when {

                    possuiErro ->
                        "Verifique o salvamento."

                    salvando ->
                        "Salvando..."

                    else ->
                        "Salvamento automático ativo"
                },

                color = TextoSecundario,

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}