package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.PosturaYoga
import com.example.meutreino.data.local.entity.PraticaYoga
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.YogaViewModel

import kotlinx.coroutines.launch

import kotlin.math.roundToInt

// ============================================
// TELA DE EXECUÇÃO DE YOGA
// ============================================

@Composable
fun ExecucaoYogaScreen(
    container: AppContainer,
    sessaoId: Long,
    onVoltar: () -> Unit
) {

    val vm: YogaViewModel = viewModel(
        key = "yoga_$sessaoId"
    ) {

        YogaViewModel(
            container,
            sessaoId
        )
    }

    val scope = rememberCoroutineScope()

    val estadoLista = rememberLazyListState()

    // ========================================
    // NAVEGAÇÃO
    // ========================================

    LaunchedEffect(vm.voltar) {

        if (vm.voltar) {
            onVoltar()
        }
    }

    val dados = vm.dados

    // ========================================
    // CARREGAMENTO
    // ========================================

    if (dados == null) {

        Box(

            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrincipal),

            contentAlignment = Alignment.Center

        ) {

            if (vm.erro == null) {

                CircularProgressIndicator(
                    color = YogaIcone
                )

            } else {

                Column(

                    modifier = Modifier.padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)

                ) {

                    Icon(

                        imageVector = Icons.Outlined.ErrorOutline,

                        contentDescription = null,

                        tint = VermelhoErro,

                        modifier = Modifier.size(42.dp)
                    )

                    Text(
                        text = vm.erro.orEmpty(),

                        color = TextoPrincipal,

                        textAlign = TextAlign.Center
                    )

                    TextButton(
                        onClick = onVoltar
                    ) {
                        Text("Voltar")
                    }
                }
            }
        }

        return
    }

    // ========================================
    // ESTADOS
    // ========================================

    var confirmar by rememberSaveable(sessaoId) {
        mutableStateOf(false)
    }

    var aberta by rememberSaveable(sessaoId) {
        mutableStateOf<Long?>(null)
    }

    val feitas = dados.posturas.count {
        it.concluida
    }

    val total = dados.posturas.size

    val restantes = total - feitas

    val completa = feitas == total && total > 0

    val primeiraPendente = dados.posturas
        .indexOfFirst {
            !it.concluida
        }

    // ========================================
    // VOLTAR SEM FINALIZAR
    // ========================================

    BackHandler {

        if (confirmar) {

            confirmar = false

        } else if (!vm.saindo) {

            vm.sair(false)
        }
    }

    // ========================================
    // TELA PRINCIPAL
    // ========================================

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(FundoPrincipal)
            .imePadding()
            .padding(horizontal = 20.dp)

    ) {

        // CABEÇALHO

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 12.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            IconButton(

                onClick = {
                    vm.sair(false)
                },

                enabled = !vm.saindo,

                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = YogaFundo,
                    contentColor = YogaIcone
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

                    text = "Yoga Ashtanga",

                    style = MaterialTheme.typography
                        .headlineMedium,

                    fontWeight = FontWeight.ExtraBold,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(3.dp))

                Text(

                    text = dados.titulo,

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = TextoSecundario
                )
            }

            Icon(

                imageVector = Icons.Outlined.SelfImprovement,

                contentDescription = null,

                tint = YogaIcone,

                modifier = Modifier.size(34.dp)
            )
        }

        // ====================================
        // ERRO DE SALVAMENTO
        // ====================================

        vm.erro?.let { mensagem ->

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = VermelhoErroClaro,

                shape = FormatoCampo

            ) {

                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Text(
                        text = mensagem,

                        color = VermelhoErro,

                        style = MaterialTheme.typography
                            .bodyMedium
                    )

                    TextButton(

                        onClick = vm::salvar,

                        enabled = !vm.salvando &&
                                !vm.saindo

                    ) {

                        Text(
                            text = "Tentar salvar novamente",

                            color = VermelhoErro
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        // ====================================
        // LISTAGEM DAS POSTURAS
        // ====================================

        LazyColumn(

            state = estadoLista,

            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            verticalArrangement =
                Arrangement.spacedBy(12.dp),

            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = 30.dp
            )

        ) {

            // PROGRESSO

            item(
                key = "progresso_yoga"
            ) {

                CardProgressoYoga(

                    feitas = feitas,

                    total = total,

                    salvando = vm.salvando,

                    possuiErro = vm.erro != null,

                    aoContinuar = {

                        if (
                            primeiraPendente >= 0 &&
                            !vm.saindo
                        ) {

                            aberta = dados.posturas[
                                primeiraPendente
                            ].id

                            scope.launch {

                                estadoLista.animateScrollToItem(
                                    primeiraPendente + 2
                                )
                            }
                        }
                    }
                )
            }

            // TÍTULO DA SEQUÊNCIA

            item(
                key = "titulo_sequencia"
            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = "Minha sequência",

                        modifier = Modifier.weight(1f),

                        style = MaterialTheme.typography
                            .headlineSmall,

                        fontWeight = FontWeight.Bold,

                        color = TextoPrincipal
                    )

                    Text(

                        text = when {

                            total == 0 ->
                                "0 posturas"

                            restantes == 0 ->
                                "Concluída"

                            restantes == 1 ->
                                "1 restante"

                            else ->
                                "$restantes restantes"
                        },

                        color = if (completa) {
                            VerdeSucesso
                        } else {
                            TextoSecundario
                        },

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }
            }

            // POSTURAS

            itemsIndexed(

                items = dados.posturas,

                key = { _, postura ->
                    postura.id
                }

            ) { indice, postura ->

                CardPosturaYoga(

                    postura = postura,

                    numero = indice + 1,

                    expandida = aberta == postura.id,

                    habilitada = !vm.saindo,

                    expandir = {

                        aberta = if (aberta == postura.id) {
                            null
                        } else {
                            postura.id
                        }
                    },

                    mudar = { alterar ->

                        vm.editar { atual ->

                            val lista = atual.posturas
                                .map { item ->

                                    if (item.id == postura.id) {
                                        alterar(item)
                                    } else {
                                        item
                                    }
                                }

                            atual.copy(
                                posturas = lista
                            )
                        }
                    }
                )
            }

            // AVALIAÇÃO GERAL

            item(
                key = "avaliacao_yoga"
            ) {

                Spacer(Modifier.height(4.dp))

                AvaliacaoYoga(

                    pratica = dados.pratica,

                    habilitada = !vm.saindo,

                    mudar = { alterar ->

                        vm.editar { atual ->

                            atual.copy(

                                pratica = alterar(
                                    atual.pratica
                                )
                            )
                        }
                    }
                )
            }

            // FINALIZAR PRÁTICA

            item(
                key = "finalizar_yoga"
            ) {

                Spacer(Modifier.height(6.dp))

                Button(

                    onClick = {
                        confirmar = true
                    },

                    enabled = feitas > 0 &&
                            !vm.saindo,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(

                        containerColor = RoxoPrincipal,

                        contentColor = TextoBranco,

                        disabledContainerColor =
                            LilasDesabilitado,

                        disabledContentColor =
                            TextoDesabilitado
                    )

                ) {

                    Icon(

                        imageVector = Icons.Outlined.CheckCircle,

                        contentDescription = null,

                        modifier = Modifier.size(21.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(

                        text = when {

                            vm.saindo ->
                                "Salvando..."

                            completa ->
                                "Finalizar prática"

                            else ->
                                "Encerrar prática incompleta"
                        },

                        style = MaterialTheme.typography
                            .labelLarge
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(

                    onClick = {
                        vm.sair(false)
                    },

                    enabled = !vm.saindo,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),

                    shape = FormatoBotao,

                    border = BorderStroke(
                        1.dp,
                        YogaIcone.copy(alpha = 0.4f)
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(

                        containerColor = FundoCard,

                        contentColor = TextoPrincipal
                    )

                ) {

                    Icon(

                        imageVector = Icons.Outlined.PauseCircle,

                        contentDescription = null,

                        tint = YogaIcone,

                        modifier = Modifier.size(21.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Continuar depois")
                }
            }
        }
    }

    // ========================================
    // CONFIRMAÇÃO DE FINALIZAÇÃO
    // ========================================

    if (confirmar) {

        AlertDialog(

            onDismissRequest = {
                confirmar = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Surface(

                    color = if (completa) {
                        VerdeSucessoClaro
                    } else {
                        YogaFundo
                    },

                    shape = FormatoIcone

                ) {

                    Box(

                        modifier = Modifier.size(56.dp),

                        contentAlignment = Alignment.Center

                    ) {

                        Icon(

                            imageVector = if (completa) {
                                Icons.Outlined.CheckCircle
                            } else {
                                Icons.Outlined.SelfImprovement
                            },

                            contentDescription = null,

                            tint = if (completa) {
                                VerdeSucesso
                            } else {
                                YogaIcone
                            },

                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            },

            title = {

                Text(

                    text = if (completa) {
                        "Finalizar prática?"
                    } else {
                        "Encerrar prática incompleta?"
                    },

                    color = TextoPrincipal
                )
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)

                ) {

                    Surface(

                        modifier = Modifier.fillMaxWidth(),

                        color = YogaFundo,

                        shape = FormatoCampo

                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(

                                text = dados.titulo,

                                style = MaterialTheme.typography
                                    .titleMedium,

                                color = TextoPrincipal
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(

                                text = "$feitas de $total posturas",

                                style = MaterialTheme.typography
                                    .bodyMedium,

                                color = TextoSecundario
                            )
                        }
                    }

                    Text(

                        text = if (completa) {

                            "Sua prática será registrada " +
                                    "e contabilizada na meta semanal."

                        } else {

                            "A prática ficará salva como incompleta " +
                                    "e não contará para a meta semanal. " +
                                    "Se quiser retomá-la mais tarde, " +
                                    "escolha Continuar depois."
                        },

                        color = TextoSecundario
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled = !vm.saindo,

                    onClick = {

                        confirmar = false

                        vm.sair(true)
                    },

                    shape = FormatoBotao

                ) {

                    Text(
                        if (completa) {
                            "Finalizar"
                        } else {
                            "Salvar incompleta"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmar = false
                    }
                ) {

                    Text("Continuar praticando")
                }
            }
        )
    }
}

// ============================================
// CARD DE PROGRESSO DA YOGA
// ============================================

@Composable
private fun CardProgressoYoga(
    feitas: Int,
    total: Int,
    salvando: Boolean,
    possuiErro: Boolean,
    aoContinuar: () -> Unit
) {

    val progresso = if (total > 0) {

        (feitas.toFloat() / total)
            .coerceIn(0f, 1f)

    } else {

        0f
    }

    val completa = feitas == total && total > 0

    val progressoAnimado by animateFloatAsState(

        targetValue = progresso,

        animationSpec = tween(
            durationMillis = 650
        ),

        label = "Progresso da yoga"
    )

    val percentual = (progressoAnimado * 100)
        .roundToInt()

    val gradiente = Brush.linearGradient(

        colors = listOf(
            YogaFundo,
            GradienteRosa,
            GradienteLavanda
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

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "Prática de hoje",

                    style = MaterialTheme.typography
                        .titleSmall,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(9.dp))

                Text(

                    text = "$feitas de $total",

                    style = MaterialTheme.typography
                        .displaySmall,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.height(5.dp))

                Text(

                    text = if (completa) {
                        "Sequência concluída!"
                    } else {
                        "Posturas realizadas"
                    },

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = TextoSecundario
                )
            }

            // GRÁFICO CIRCULAR

            Box(

                modifier = Modifier.size(90.dp),

                contentAlignment = Alignment.Center

            ) {

                CircularProgressIndicator(

                    progress = {
                        progressoAnimado
                    },

                    modifier = Modifier.fillMaxSize(),

                    strokeWidth = 8.dp,

                    strokeCap = StrokeCap.Round,

                    color = YogaIcone,

                    trackColor = Color.White.copy(
                        alpha = 0.7f
                    )
                )

                Text(

                    text = "$percentual%",

                    style = MaterialTheme.typography
                        .titleLarge,

                    fontSize = 20.sp,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold,

                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // SALVAMENTO AUTOMÁTICO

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
                    YogaIcone
                },

                modifier = Modifier.size(16.dp)
            )

            Text(

                text = when {

                    possuiErro ->
                        "Erro ao salvar"

                    salvando ->
                        "Salvando..."

                    else ->
                        "Salvamento automático ativo"
                },

                style = MaterialTheme.typography.bodySmall,

                color = TextoSecundario
            )
        }

        // ATALHO PARA A PRÓXIMA POSTURA

        if (!completa && total > 0) {

            Spacer(Modifier.height(12.dp))

            Surface(

                onClick = aoContinuar,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),

                shape = FormatoBotao,

                color = FundoCard.copy(alpha = 0.78f)

            ) {

                Row(

                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    ),

                    horizontalArrangement = Arrangement.Center,

                    verticalAlignment = Alignment.CenterVertically

                ) {

                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = YogaIcone,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(

                        text = if (feitas == 0) {
                            "Começar sequência"
                        } else {
                            "Continuar sequência"
                        },

                        style = MaterialTheme.typography
                            .labelLarge,

                        color = TextoPrincipal
                    )
                }
            }
        }
    }
}

// ============================================
// CARD INDIVIDUAL DA POSTURA
// ============================================

@Composable
private fun CardPosturaYoga(
    postura: PosturaYoga,
    numero: Int,
    expandida: Boolean,
    habilitada: Boolean,
    expandir: () -> Unit,
    mudar: ((PosturaYoga) -> PosturaYoga) -> Unit
) {

    val concluida = postura.concluida

    val fundoAnimado by animateColorAsState(

        targetValue = if (concluida) {
            VerdeSucessoClaro
        } else {
            FundoCard
        },

        animationSpec = tween(250),

        label = "Fundo da postura"
    )

    val rotacao by animateFloatAsState(

        targetValue = if (expandida) {
            180f
        } else {
            0f
        },

        animationSpec = tween(220),

        label = "Expandir postura"
    )

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = fundoAnimado
        ),

        border = BorderStroke(

            width = if (expandida) {
                1.5.dp
            } else {
                1.dp
            },

            color = when {

                concluida ->
                    VerdeSucesso.copy(alpha = 0.3f)

                expandida ->
                    YogaIcone.copy(alpha = 0.45f)

                else ->
                    LilasBorda
            }
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )

    ) {

        // CABEÇALHO DA POSTURA

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = habilitada,
                    onClick = expandir
                )
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                color = if (concluida) {
                    FundoCard
                } else {
                    YogaFundo
                },

                shape = FormatoIcone

            ) {

                Box(

                    modifier = Modifier.size(46.dp),

                    contentAlignment = Alignment.Center

                ) {

                    if (concluida) {

                        Icon(

                            imageVector =
                                Icons.Outlined.CheckCircle,

                            contentDescription =
                                "Postura concluída",

                            tint = VerdeSucesso,

                            modifier = Modifier.size(26.dp)
                        )

                    } else {

                        Text(

                            text = numero.toString(),

                            color = YogaIcone,

                            fontWeight = FontWeight.Bold,

                            style = MaterialTheme.typography
                                .titleMedium
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = postura.nomePostura,

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                val planejadas =
                    postura.repeticoesPlanejadas

                val realizadas =
                    postura.repeticoesRealizadas

                Text(

                    text = when {

                        realizadas != null &&
                                planejadas != null ->

                            "$realizadas de $planejadas repetições"

                        realizadas == 1 ->
                            "1 repetição realizada"

                        realizadas != null ->
                            "$realizadas repetições realizadas"

                        planejadas == 1 ->
                            "1 repetição planejada"

                        planejadas != null ->
                            "$planejadas repetições planejadas"

                        concluida ->
                            "Postura concluída"

                        else ->
                            "Toque para registrar"
                    },

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = if (concluida) {
                        VerdeSucesso
                    } else {
                        TextoSecundario
                    }
                )

                // INDICADOR DE ADAPTAÇÃO

                if (postura.adaptada == true) {

                    Spacer(Modifier.height(6.dp))

                    Surface(
                        color = YogaFundo,
                        shape = FormatoIndicador
                    ) {

                        Text(

                            text = "Adaptada",

                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 4.dp
                            ),

                            style = MaterialTheme.typography
                                .labelSmall,

                            color = TextoPrincipal
                        )
                    }
                }

                // RESUMO DA AVALIAÇÃO

                if (
                    postura.dificuldade != null ||
                    postura.desconforto != null
                ) {

                    Spacer(Modifier.height(6.dp))

                    val indicadores = buildList<String> {

                        postura.dificuldade?.let {
                            add("Dificuldade $it/10")
                        }

                        postura.desconforto?.let {
                            add("Desconforto $it/10")
                        }
                    }

                    Text(

                        text = indicadores.joinToString(" · "),

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .labelSmall
                    )
                }
            }

            Icon(

                imageVector = Icons.Outlined.ExpandMore,

                contentDescription = if (expandida) {
                    "Recolher postura"
                } else {
                    "Abrir postura"
                },

                tint = TextoSecundario,

                modifier = Modifier.rotate(rotacao)
            )
        }

        // ====================================
        // CONTEÚDO EXPANSÍVEL
        // ====================================

        AnimatedVisibility(
            visible = expandida
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)

            ) {

                HorizontalDivider(
                    color = LilasBorda
                )

                Text(

                    text = "O que realizei",

                    style = MaterialTheme.typography
                        .titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = TextoPrincipal
                )

                // REPETIÇÕES

                ContadorRepeticoesYoga(

                    valor = postura.repeticoesRealizadas,

                    planejadas = postura.repeticoesPlanejadas,

                    habilitado = habilitada,

                    mudar = { valor ->

                        mudar {
                            it.copy(
                                repeticoesRealizadas = valor
                            )
                        }
                    }
                )

                HorizontalDivider(
                    color = LilasBorda
                )

                // DIFICULDADE

                EscalaYoga(

                    nome = "Dificuldade",

                    valor = postura.dificuldade,

                    minimo = "Muito fácil",

                    maximo = "Muito difícil",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(
                            dificuldade = valor
                        )
                    }
                }

                // DESCONFORTO

                EscalaYoga(

                    nome = "Desconforto",

                    valor = postura.desconforto,

                    minimo = "Nenhum",

                    maximo = "Máximo",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(
                            desconforto = valor
                        )
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                // ADAPTAÇÕES

                Text(

                    text = "Fiz uma adaptação?",

                    style = MaterialTheme.typography
                        .titleSmall,

                    color = TextoPrincipal
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    listOf(true, false).forEach { opcao ->

                        val selecionada =
                            postura.adaptada == opcao

                        FilterChip(

                            selected = selecionada,

                            enabled = habilitada,

                            onClick = {

                                mudar {

                                    it.copy(

                                        adaptada = if (
                                            it.adaptada == opcao
                                        ) {
                                            null
                                        } else {
                                            opcao
                                        }
                                    )
                                }
                            },

                            label = {

                                Text(
                                    if (opcao) "Sim" else "Não"
                                )
                            },

                            leadingIcon = if (selecionada) {

                                {
                                    Icon(
                                        imageVector =
                                            Icons.Outlined.Check,

                                        contentDescription = null,

                                        modifier =
                                            Modifier.size(17.dp)
                                    )
                                }

                            } else {
                                null
                            },

                            shape = FormatoBotao,

                            colors =
                                FilterChipDefaults.filterChipColors(

                                    containerColor = FundoCard,

                                    selectedContainerColor =
                                        YogaFundo,

                                    selectedLabelColor =
                                        TextoPrincipal,

                                    selectedLeadingIconColor =
                                        YogaIcone
                                )
                        )
                    }
                }

                // OBSERVAÇÕES DA POSTURA

                CampoObservacoesYoga(

                    valor = postura.observacoes.orEmpty(),

                    titulo = "Observações",

                    exemplo =
                        "Adaptações, equilíbrio, alongamento...",

                    habilitado = habilitada,

                    mudar = { texto ->

                        mudar {

                            it.copy(

                                observacoes = texto.ifBlank {
                                    null
                                }
                            )
                        }
                    }
                )

                // CONCLUIR OU DESMARCAR

                Button(

                    onClick = {

                        mudar {
                            it.copy(
                                concluida = !it.concluida
                            )
                        }

                        if (!concluida) {
                            expandir()
                        }
                    },

                    enabled = habilitada,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(

                        containerColor = if (concluida) {
                            FundoCard
                        } else {
                            YogaFundo
                        },

                        contentColor = TextoPrincipal
                    )

                ) {

                    Icon(

                        imageVector = if (concluida) {
                            Icons.Outlined.Undo
                        } else {
                            Icons.Outlined.Check
                        },

                        contentDescription = null,

                        tint = if (concluida) {
                            TextoSecundario
                        } else {
                            YogaIcone
                        },

                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(

                        text = if (concluida) {
                            "Desmarcar postura"
                        } else {
                            "Concluir postura"
                        },

                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ============================================
// CONTADOR DE REPETIÇÕES
// ============================================

@Composable
private fun ContadorRepeticoesYoga(
    valor: Int?,
    planejadas: Int?,
    habilitado: Boolean,
    mudar: (Int?) -> Unit
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = RosaClaro,

        shape = FormatoCampo

    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally

        ) {

            Text(

                text = "Repetições realizadas",

                style = MaterialTheme.typography.titleSmall,

                color = TextoPrincipal
            )

            Spacer(Modifier.height(12.dp))

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.Center

            ) {

                // DIMINUIR

                IconButton(

                    enabled = habilitado &&
                            (valor ?: 0) > 0,

                    onClick = {

                        mudar(
                            ((valor ?: 0) - 1)
                                .coerceAtLeast(0)
                        )
                    },

                    colors = IconButtonDefaults.iconButtonColors(

                        containerColor = YogaFundo,

                        contentColor = YogaIcone
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = "Diminuir repetição"
                    )
                }

                Spacer(Modifier.width(12.dp))

                // CAMPO MANUAL

                OutlinedTextField(

                    value = valor?.toString().orEmpty(),

                    onValueChange = { texto ->

                        when {

                            texto.isEmpty() -> {
                                mudar(null)
                            }

                            texto.all { it in '0'..'9' } -> {

                                texto.toIntOrNull()
                                    ?.let(mudar)
                            }
                        }
                    },

                    enabled = habilitado,

                    modifier = Modifier.width(90.dp),

                    textStyle = MaterialTheme.typography
                        .titleLarge.copy(

                            textAlign = TextAlign.Center,

                            fontWeight = FontWeight.Bold,

                            color = TextoPrincipal
                        ),

                    placeholder = {

                        Text(
                            text = "—",

                            modifier = Modifier.fillMaxWidth(),

                            textAlign = TextAlign.Center
                        )
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),

                    singleLine = true,

                    shape = FormatoCampo,

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = YogaIcone,

                        unfocusedBorderColor = LilasBorda,

                        focusedContainerColor = FundoCard,

                        unfocusedContainerColor = FundoCard,

                        cursorColor = YogaIcone
                    )
                )

                Spacer(Modifier.width(12.dp))

                // AUMENTAR

                IconButton(

                    enabled = habilitado &&
                            (valor ?: 0) < Int.MAX_VALUE,

                    onClick = {

                        mudar(
                            (valor ?: 0) + 1
                        )
                    },

                    colors = IconButtonDefaults.iconButtonColors(

                        containerColor = YogaFundo,

                        contentColor = YogaIcone
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Adicionar repetição"
                    )
                }
            }

            // USAR PLANEJAMENTO

            planejadas?.let { quantidade ->

                Spacer(Modifier.height(8.dp))

                TextButton(

                    enabled = habilitado,

                    onClick = {
                        mudar(quantidade)
                    }

                ) {

                    Icon(

                        imageVector = Icons.Outlined.ContentCopy,

                        contentDescription = null,

                        tint = YogaIcone,

                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(

                        text = if (quantidade == 1) {
                            "Usar 1 repetição planejada"
                        } else {
                            "Usar $quantidade repetições planejadas"
                        },

                        color = TextoPrincipal,

                        style = MaterialTheme.typography
                            .labelMedium
                    )
                }
            }
        }
    }
}

// ============================================
// ESCALA DE AVALIAÇÃO
// ============================================

@Composable
private fun EscalaYoga(
    nome: String,
    valor: Int?,
    minimo: String,
    maximo: String,
    habilitada: Boolean,
    mudar: (Int?) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Text(

                text = nome,

                modifier = Modifier.weight(1f),

                style = MaterialTheme.typography
                    .titleSmall,

                fontWeight = FontWeight.SemiBold,

                color = TextoPrincipal
            )

            Surface(

                color = YogaFundo,

                shape = FormatoIndicador

            ) {

                Text(

                    text = valor?.let {
                        "$it/10"
                    } ?: "—",

                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    ),

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold,

                    style = MaterialTheme.typography
                        .labelLarge
                )
            }

            if (valor != null) {

                IconButton(

                    enabled = habilitada,

                    onClick = {
                        mudar(null)
                    }

                ) {

                    Icon(

                        imageVector = Icons.Outlined.Clear,

                        contentDescription =
                            "Limpar avaliação de $nome",

                        tint = TextoSecundario,

                        modifier = Modifier.size(18.dp)
                    )
                }

            } else {

                TextButton(

                    enabled = habilitada,

                    onClick = {
                        mudar(0)
                    }

                ) {

                    Text(
                        text = "Zero",

                        color = YogaIcone,

                        style = MaterialTheme.typography
                            .labelMedium
                    )
                }
            }
        }

        Slider(

            value = (valor ?: 0).toFloat(),

            enabled = habilitada,

            onValueChange = {

                val novoValor = it.roundToInt()

                if (novoValor != valor) {
                    mudar(novoValor)
                }
            },

            valueRange = 0f..10f,

            steps = 9,

            colors = SliderDefaults.colors(

                thumbColor = YogaIcone,

                activeTrackColor = YogaIcone,

                inactiveTrackColor = YogaFundo,

                activeTickColor = TextoBranco.copy(
                    alpha = 0.6f
                ),

                inactiveTickColor = YogaIcone.copy(
                    alpha = 0.25f
                )
            )
        )

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween

        ) {

            Text(

                text = minimo,

                color = TextoSecundario,

                style = MaterialTheme.typography
                    .bodySmall
            )

            Text(

                text = maximo,

                color = TextoSecundario,

                style = MaterialTheme.typography
                    .bodySmall
            )
        }
    }
}

// ============================================
// CAMPO DE OBSERVAÇÕES
// ============================================

@Composable
private fun CampoObservacoesYoga(
    valor: String,
    titulo: String,
    exemplo: String,
    habilitado: Boolean,
    mudar: (String) -> Unit
) {

    OutlinedTextField(

        value = valor,

        onValueChange = mudar,

        enabled = habilitado,

        label = {
            Text(titulo)
        },

        placeholder = {
            Text(exemplo)
        },

        modifier = Modifier.fillMaxWidth(),

        minLines = 2,

        shape = FormatoCampo,

        colors = OutlinedTextFieldDefaults.colors(

            focusedBorderColor = YogaIcone,

            unfocusedBorderColor = LilasBorda,

            focusedContainerColor = FundoCard,

            unfocusedContainerColor = FundoCard,

            cursorColor = YogaIcone
        )
    )
}

// ============================================
// AVALIAÇÃO GERAL DA PRÁTICA
// ============================================

@Composable
private fun AvaliacaoYoga(
    pratica: PraticaYoga,
    habilitada: Boolean,
    mudar: ((PraticaYoga) -> PraticaYoga) -> Unit
) {

    var aberta by rememberSaveable(pratica.id) {
        mutableStateOf(false)
    }

    val quantidadeAvaliacoes = listOf(

        pratica.esforcoFisico,

        pratica.esforcoRespiratorio,

        pratica.flexibilidadePercebida,

        pratica.equilibrioPercebido,

        pratica.concentracao,

        pratica.relaxamento

    ).count {
        it != null
    }

    val rotacao by animateFloatAsState(

        targetValue = if (aberta) {
            180f
        } else {
            0f
        },

        animationSpec = tween(220),

        label = "Expandir avaliação"
    )

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        border = BorderStroke(
            1.dp,
            LilasBorda
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )

    ) {

        // CABEÇALHO

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = habilitada
                ) {
                    aberta = !aberta
                }
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                color = YogaFundo,

                shape = FormatoIcone

            ) {

                Box(

                    modifier = Modifier.size(46.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        imageVector =
                            Icons.Outlined.SelfImprovement,

                        contentDescription = null,

                        tint = YogaIcone,

                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "Como foi a prática?",

                    style = MaterialTheme.typography
                        .titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(4.dp))

                Text(

                    text = when (quantidadeAvaliacoes) {

                        0 ->
                            "Avaliação opcional"

                        6 ->
                            "Avaliação preenchida"

                        else ->
                            "$quantidadeAvaliacoes de 6 avaliações"
                    },

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = if (quantidadeAvaliacoes == 6) {
                        VerdeSucesso
                    } else {
                        TextoSecundario
                    }
                )
            }

            Icon(

                imageVector = Icons.Outlined.ExpandMore,

                contentDescription = if (aberta) {
                    "Recolher avaliação"
                } else {
                    "Abrir avaliação"
                },

                tint = TextoSecundario,

                modifier = Modifier.rotate(rotacao)
            )
        }

        // CONTEÚDO

        AnimatedVisibility(
            visible = aberta
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)

            ) {

                HorizontalDivider(
                    color = LilasBorda
                )

                // ====================================
                // ESFORÇO
                // ====================================

                TituloAvaliacaoYoga(
                    titulo = "Esforço"
                )

                EscalaYoga(

                    nome = "Esforço físico",

                    valor = pratica.esforcoFisico,

                    minimo = "Muito leve",

                    maximo = "Máximo",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(esforcoFisico = valor)
                    }
                }

                EscalaYoga(

                    nome = "Esforço respiratório",

                    valor = pratica.esforcoRespiratorio,

                    minimo = "Muito leve",

                    maximo = "Máximo",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(esforcoRespiratorio = valor)
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                // ====================================
                // DESEMPENHO CORPORAL
                // ====================================

                TituloAvaliacaoYoga(
                    titulo = "Movimento e equilíbrio"
                )

                EscalaYoga(

                    nome = "Flexibilidade",

                    valor = pratica.flexibilidadePercebida,

                    minimo = "Pouca",

                    maximo = "Excelente",

                    habilitada = habilitada

                ) { valor ->

                    mudar {

                        it.copy(
                            flexibilidadePercebida = valor
                        )
                    }
                }

                EscalaYoga(

                    nome = "Equilíbrio",

                    valor = pratica.equilibrioPercebido,

                    minimo = "Instável",

                    maximo = "Excelente",

                    habilitada = habilitada

                ) { valor ->

                    mudar {

                        it.copy(
                            equilibrioPercebido = valor
                        )
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                // ====================================
                // BEM-ESTAR
                // ====================================

                TituloAvaliacaoYoga(
                    titulo = "Bem-estar"
                )

                EscalaYoga(

                    nome = "Concentração",

                    valor = pratica.concentracao,

                    minimo = "Distraída",

                    maximo = "Muito concentrada",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(concentracao = valor)
                    }
                }

                EscalaYoga(

                    nome = "Relaxamento",

                    valor = pratica.relaxamento,

                    minimo = "Tensa",

                    maximo = "Muito relaxada",

                    habilitada = habilitada

                ) { valor ->

                    mudar {
                        it.copy(relaxamento = valor)
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                // OBSERVAÇÕES GERAIS

                CampoObservacoesYoga(

                    valor = pratica.observacoes.orEmpty(),

                    titulo = "Como me senti hoje",

                    exemplo =
                        "O que melhorou? O que foi mais desafiador?",

                    habilitado = habilitada,

                    mudar = { texto ->

                        mudar {

                            it.copy(

                                observacoes = texto.ifBlank {
                                    null
                                }
                            )
                        }
                    }
                )

                // RECOLHER AVALIAÇÃO

                Button(

                    onClick = {
                        aberta = false
                    },

                    enabled = habilitada,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(

                        containerColor = YogaFundo,

                        contentColor = TextoPrincipal
                    )

                ) {

                    Icon(

                        imageVector = Icons.Outlined.Check,

                        contentDescription = null,

                        tint = YogaIcone,

                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Pronto")
                }
            }
        }
    }
}

// ============================================
// TÍTULOS DAS AVALIAÇÕES
// ============================================

@Composable
private fun TituloAvaliacaoYoga(
    titulo: String
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoIcone,

        color = RosaClaro

    ) {

        Text(

            text = titulo,

            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 11.dp
            ),

            style = MaterialTheme.typography.titleSmall,

            fontWeight = FontWeight.Bold,

            color = TextoPrincipal
        )
    }
}