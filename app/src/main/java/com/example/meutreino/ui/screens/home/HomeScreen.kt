package com.example.meutreino.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.data.repository.iniciarYoga
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(

    container: AppContainer,

    onAbrirTreinos: () -> Unit,

    onAbrirSessao: (Long) -> Unit

) {

    val scope = rememberCoroutineScope()

    val fluxoMeta = remember(container) {

        container.progressoRepository
            .observarMetaSemanal()
    }

    val fluxoFichas = remember(container) {

        container.fichaRepository
            .listarFichasAtivas()
    }

    val fluxoSessoes = remember(container) {

        container.treinoRepository
            .listarSessoesEmAndamento()
    }

    val resumo by fluxoMeta.collectAsStateWithLifecycle(
        initialValue = null
    )

    val fichas by fluxoFichas.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val sessoes by fluxoSessoes.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    var iniciando by remember {
        mutableStateOf(false)
    }

    var fichaSelecionada by remember {
        mutableStateOf<Ficha?>(null)
    }

    val sessoesComFicha = sessoes.filter {
        it.fichaId != null
    }

    // ========================================
    // INICIAR TREINO OU YOGA
    // ========================================

    fun iniciarTreino(ficha: Ficha) {

        if (iniciando) return

        iniciando = true

        scope.launch {

            try {

                val sessaoId = when (
                    ficha.modalidade
                ) {

                    "YOGA" -> {

                        container.iniciarYoga(
                            ficha.id
                        )
                    }

                    else -> {

                        container.treinoRepository
                            .iniciarTreino(ficha.id)
                    }
                }

                onAbrirSessao(sessaoId)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível iniciar o treino."

            } finally {

                iniciando = false
            }
        }
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 20.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        // ====================================
        // CABEÇALHO
        // ====================================

        item {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Box(
                    modifier = Modifier.size(42.dp)
                ) {

                    Icon(

                        imageVector =
                            Icons.Outlined.FitnessCenter,

                        contentDescription = null,

                        tint = RoxoPrincipal,

                        modifier = Modifier
                            .size(35.dp)
                            .align(Alignment.CenterStart)
                            .rotate(-15f)
                    )

                    Icon(

                        imageVector =
                            Icons.Outlined.AutoAwesome,

                        contentDescription = null,

                        tint = RoxoMedio,

                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.TopEnd)
                    )
                }

                Text(

                    text = "Meu Treino",

                    style = MaterialTheme.typography
                        .headlineLarge,

                    color = TextoPrincipal
                )
            }
        }

        item {

            Text(

                text = "Oi, Lara!",

                style = MaterialTheme.typography
                    .displaySmall,

                color = TextoPrincipal,

                fontWeight = FontWeight.ExtraBold
            )
        }

        // ====================================
        // META SEMANAL
        // ====================================

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = FormatoCardDestaque,

                colors = CardDefaults.cardColors(
                    containerColor = LilasPrincipal
                )

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)

                ) {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = "Esta semana",

                                style = MaterialTheme.typography
                                    .titleMedium,

                                color = RoxoPrincipal
                            )

                            Spacer(Modifier.height(8.dp))

                            val dias = resumo
                                ?.diasTreinados ?: 0

                            val objetivo = resumo?.objetivo

                            Text(

                                text = when {

                                    resumo == null ->
                                        "Carregando..."

                                    objetivo != null ->
                                        "$dias de $objetivo dias"

                                    else ->
                                        "$dias dias de treino"
                                },

                                style = MaterialTheme.typography
                                    .headlineMedium,

                                color = TextoPrincipal,

                                fontWeight =
                                    FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier.size(75.dp)
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Outlined.FitnessCenter,

                                contentDescription = null,

                                tint = RoxoMedio,

                                modifier = Modifier
                                    .size(65.dp)
                                    .align(Alignment.Center)
                                    .rotate(-20f)
                            )

                            Icon(

                                imageVector =
                                    Icons.Outlined.AutoAwesome,

                                contentDescription = null,

                                tint = RoxoPrincipal,

                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }

                    resumo?.objetivo?.let { objetivo ->

                        Spacer(Modifier.height(16.dp))

                        ProgressoSemanal(

                            diasTreinados =
                                resumo?.diasTreinados ?: 0,

                            objetivo = objetivo
                        )
                    }

                    if (resumo?.metaAtingida == true) {

                        Spacer(Modifier.height(12.dp))

                        Text(

                            text = "Meta semanal atingida! ✧",

                            style = MaterialTheme.typography
                                .bodyMedium,

                            color = RoxoPrincipal
                        )
                    }
                }
            }
        }

        // ====================================
        // SESSÕES EM ANDAMENTO
        // ====================================

        if (sessoesComFicha.isNotEmpty()) {

            item {

                TituloSecao(
                    titulo = "Continuar treino"
                )
            }

            items(

                items = sessoesComFicha,

                key = {
                    "sessao_${it.id}"
                }

            ) { sessao ->

                Card(

                    onClick = {
                        onAbrirSessao(sessao.id)
                    },

                    enabled = !iniciando,

                    modifier = Modifier.fillMaxWidth(),

                    shape = FormatoCard,

                    colors = CardDefaults.cardColors(
                        containerColor = RoxoPrincipal
                    )

                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(14.dp)

                    ) {

                        Icon(

                            Icons.Outlined.PlayCircle,

                            contentDescription = null,

                            tint = TextoBranco,

                            modifier = Modifier.size(32.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = sessao.nomeFicha
                                    ?: "Continuar",

                                style = MaterialTheme.typography
                                    .titleMedium,

                                color = TextoBranco
                            )

                            Text(

                                text = sessao.tituloFicha
                                    .orEmpty(),

                                style = MaterialTheme.typography
                                    .bodyMedium,

                                color = TextoBranco
                            )
                        }

                        Icon(

                            Icons.AutoMirrored.Outlined
                                .KeyboardArrowRight,

                            contentDescription = "Continuar",

                            tint = TextoBranco
                        )
                    }
                }
            }
        }

        // ====================================
        // MINHAS FICHAS
        // ====================================

        item {

            TituloSecao(
                titulo = "Minhas fichas"
            )
        }

        if (fichas.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = "Nenhuma ficha cadastrada",

                    descricao =
                        "Crie sua primeira ficha de treino.",

                    icone =
                        Icons.Outlined.FormatListBulleted
                )
            }
        }

        items(

            items = fichas,

            key = {
                "ficha_${it.id}"
            }

        ) { ficha ->

            Card(

                onClick = {
                    fichaSelecionada = ficha
                },

                enabled = !iniciando,

                modifier = Modifier.fillMaxWidth(),

                shape = FormatoCard,

                colors = CardDefaults.cardColors(
                    containerColor = FundoCard
                ),

                border = BorderStroke(
                    1.dp,
                    LilasBorda
                )

            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(14.dp)

                ) {

                    Surface(

                        color = LilasPrincipal,

                        shape = FormatoIcone

                    ) {

                        Box(

                            modifier = Modifier
                                .sizeIn(
                                    minWidth = 46.dp,
                                    minHeight = 46.dp,
                                    maxWidth = 80.dp
                                )
                                .padding(8.dp),

                            contentAlignment =
                                Alignment.Center

                        ) {

                            if (ficha.modalidade == "YOGA") {

                                Icon(

                                    Icons.Outlined
                                        .SelfImprovement,

                                    contentDescription = null,

                                    tint = RoxoPrincipal
                                )

                            } else {

                                Text(

                                    text = ficha.nome,

                                    color = RoxoPrincipal,

                                    style = MaterialTheme
                                        .typography.titleLarge
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = ficha.titulo,

                            style = MaterialTheme.typography
                                .titleMedium,

                            color = TextoPrincipal
                        )

                        if (ficha.modalidade == "YOGA") {

                            Text(

                                text = "Yoga Ashtanga",

                                style = MaterialTheme.typography
                                    .bodySmall,

                                color = TextoSecundario
                            )
                        }
                    }

                    Icon(

                        Icons.AutoMirrored.Outlined
                            .KeyboardArrowRight,

                        contentDescription = "Abrir ficha",

                        tint = RoxoPrincipal
                    )
                }
            }
        }

        item {

            BotaoSecundario(

                texto = "Gerenciar fichas",

                onClick = onAbrirTreinos
            )
        }

        item {

            Spacer(Modifier.height(12.dp))
        }
    }

    // ========================================
    // CONFIRMAR INÍCIO
    // ========================================

    fichaSelecionada?.let { ficha ->

        val yoga = ficha.modalidade == "YOGA"

        AlertDialog(

            onDismissRequest = {
                fichaSelecionada = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(

                    imageVector = if (yoga) {

                        Icons.Outlined.SelfImprovement

                    } else {

                        Icons.Outlined.FitnessCenter
                    },

                    contentDescription = null,

                    tint = RoxoPrincipal
                )
            },

            title = {

                Text(

                    if (yoga) {

                        "Abrir prática de yoga?"

                    } else {

                        "Iniciar treino ${ficha.nome}?"
                    }
                )
            },

            text = {

                Text(ficha.titulo)
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        fichaSelecionada = null

                        iniciarTreino(ficha)
                    }

                ) {

                    Text(
                        if (yoga) "Abrir"
                        else "Iniciar"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        fichaSelecionada = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // ========================================
    // ERROS
    // ========================================

    erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = {
                erro = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Meu Treino")
            },

            text = {
                Text(mensagem)
            },

            confirmButton = {

                TextButton(

                    onClick = {
                        erro = null
                    }

                ) {

                    Text("Entendi")
                }
            }
        )
    }
}