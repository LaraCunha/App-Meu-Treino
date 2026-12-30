package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.PosturaYoga
import com.example.meutreino.data.local.entity.PraticaYoga
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.YogaViewModel

import kotlin.math.roundToInt

@Composable
fun ExecucaoYogaScreen(

    container: AppContainer,
    sessaoId: Long,
    onVoltar: () -> Unit

) {

    val vm: YogaViewModel = viewModel(
        key = "yoga_$sessaoId"
    ) {
        YogaViewModel(container, sessaoId)
    }

    LaunchedEffect(vm.voltar) {

        if (vm.voltar) {
            onVoltar()
        }
    }

    val dados = vm.dados

    if (dados == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            if (vm.erro == null) {

                CircularProgressIndicator(
                    color = RoxoPrincipal
                )

            } else {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(vm.erro.orEmpty())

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

    val completa = feitas == total

    BackHandler {

        if (confirmar) {

            confirmar = false

        } else {

            vm.sair(false)
        }
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 20.dp)

    ) {

        // ========================================
        // CABEÇALHO
        // ========================================

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            IconButton(

                onClick = {
                    vm.sair(false)
                },

                enabled = !vm.saindo

            ) {

                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Voltar",
                    tint = RoxoPrincipal
                )
            }

            Text(

                text = "Yoga Ashtanga",

                modifier = Modifier.weight(1f),

                style = MaterialTheme.typography
                    .headlineSmall,

                color = TextoPrincipal
            )

            Icon(

                imageVector =
                    Icons.Outlined.SelfImprovement,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        // ========================================
        // PROGRESSO DA PRÁTICA
        // ========================================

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
                    .padding(18.dp)

            ) {

                Text(

                    text = dados.titulo,

                    style = MaterialTheme.typography
                        .titleLarge,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(10.dp))

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = "$feitas de $total posturas",

                        modifier = Modifier.weight(1f),

                        color = RoxoPrincipal,

                        style = MaterialTheme.typography
                            .titleMedium
                    )

                    Text(

                        text = when {

                            vm.erro != null ->
                                "Erro ao salvar"

                            vm.salvando ->
                                "Salvando..."

                            else ->
                                "Salvo"
                        },

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(

                    progress = {
                        feitas.toFloat() / total
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),

                    color = RoxoPrincipal,

                    trackColor = FundoCard
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        vm.erro?.let { mensagem ->

            Text(
                text = mensagem,
                color = VermelhoErro
            )

            TextButton(

                onClick = vm::salvar,

                enabled = !vm.salvando

            ) {

                Text("Tentar salvar novamente")
            }
        }

        // ========================================
        // LISTA DE POSTURAS
        // ========================================

        LazyColumn(

            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(14.dp),

            contentPadding = PaddingValues(
                vertical = 12.dp
            )

        ) {

            item {

                Text(

                    text = "Minha sequência",

                    style = MaterialTheme.typography
                        .titleLarge,

                    color = TextoPrincipal
                )
            }

            itemsIndexed(

                items = dados.posturas,

                key = { _, postura ->
                    postura.id
                }

            ) { index, postura ->

                CardPosturaYoga(

                    postura = postura,

                    expandida = aberta == postura.id,

                    expandir = {

                        aberta = if (
                            aberta == postura.id
                        ) {

                            null

                        } else {

                            postura.id
                        }
                    },

                    mudar = { alterar ->

                        vm.editar { atual ->

                            val lista = atual
                                .posturas
                                .toMutableList()

                            lista[index] = alterar(
                                lista[index]
                            )

                            atual.copy(
                                posturas = lista
                            )
                        }
                    }
                )
            }

            // ====================================
            // AVALIAÇÃO GERAL
            // ====================================

            item {

                AvaliacaoYoga(

                    pratica = dados.pratica,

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

            // ====================================
            // BOTÕES
            // ====================================

            item {

                Button(

                    onClick = {
                        confirmar = true
                    },

                    enabled = feitas > 0 && !vm.saindo,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoxoPrincipal
                    )

                ) {

                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(

                        if (completa) {

                            "Finalizar prática"

                        } else {

                            "Encerrar prática incompleta"
                        }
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
                        .heightIn(min = 54.dp),

                    shape = FormatoBotao

                ) {

                    Icon(
                        Icons.Outlined.PauseCircle,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Continuar depois")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ========================================
    // CONFIRMAR FINALIZAÇÃO
    // ========================================

    if (confirmar) {

        AlertDialog(

            onDismissRequest = {
                confirmar = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    Icons.Outlined.SelfImprovement,
                    contentDescription = null,
                    tint = RoxoPrincipal
                )
            },

            title = {

                Text(
                    if (completa) {
                        "Finalizar prática?"
                    } else {
                        "Encerrar prática incompleta?"
                    }
                )
            },

            text = {

                Text(

                    if (completa) {

                        "Sua prática será registrada " +
                                "e contabilizada na meta semanal."

                    } else {

                        "Você concluiu $feitas de $total " +
                                "posturas. A prática ficará salva " +
                                "como incompleta e não contará " +
                                "para a meta semanal."
                    }
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        confirmar = false

                        vm.sair(true)
                    }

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
// CARD INDIVIDUAL DA POSTURA
// ============================================

@Composable
private fun CardPosturaYoga(

    postura: PosturaYoga,

    expandida: Boolean,

    expandir: () -> Unit,

    mudar: ((PosturaYoga) -> PosturaYoga) -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = expandir)
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                color = LilasPrincipal,

                shape = FormatoIcone

            ) {

                Box(

                    modifier = Modifier.size(44.dp),

                    contentAlignment = Alignment.Center

                ) {

                    if (postura.concluida) {

                        Icon(

                            Icons.Outlined.CheckCircle,

                            contentDescription =
                                "Postura concluída",

                            tint = VerdeSucesso
                        )

                    } else {

                        Text(

                            text = postura.ordem.toString(),

                            color = RoxoPrincipal,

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

                    color = TextoPrincipal
                )

                val planejamento = listOfNotNull(

                    postura.repeticoesPlanejadas?.let {
                        "$it rep."
                    },

                    postura.respiracoesPlanejadas?.let {
                        "$it respirações"
                    }

                ).joinToString(" • ")

                if (planejamento.isNotEmpty()) {

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = planejamento,

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodyMedium
                    )
                }

                val realizado = listOfNotNull(

                    postura.repeticoesRealizadas?.let {
                        "$it rep."
                    },

                    postura.respiracoesRealizadas?.let {
                        "$it respirações"
                    }

                ).joinToString(" • ")

                if (realizado.isNotEmpty()) {

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = "Realizado · $realizado",

                        color = RoxoPrincipal,

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }
            }

            Icon(

                imageVector = if (expandida) {

                    Icons.Outlined.ExpandLess

                } else {

                    Icons.Outlined.ExpandMore
                },

                contentDescription = if (expandida) {

                    "Recolher postura"

                } else {

                    "Abrir postura"
                },

                tint = RoxoPrincipal
            )
        }

        if (expandida) {

            HorizontalDivider(
                color = LilasBorda
            )

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Text(

                    text = "O que realizei",

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = TextoPrincipal
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    NumeroYoga(

                        nome = "Repetições",

                        valor = postura
                            .repeticoesRealizadas,

                        modifier = Modifier.weight(1f)

                    ) { valor ->

                        mudar {

                            it.copy(
                                repeticoesRealizadas = valor
                            )
                        }
                    }

                    NumeroYoga(

                        nome = "Respirações",

                        valor = postura
                            .respiracoesRealizadas,

                        modifier = Modifier.weight(1f)

                    ) { valor ->

                        mudar {

                            it.copy(
                                respiracoesRealizadas = valor
                            )
                        }
                    }
                }

                if (
                    postura.repeticoesPlanejadas != null ||
                    postura.respiracoesPlanejadas != null
                ) {

                    TextButton(

                        onClick = {

                            mudar {

                                it.copy(

                                    repeticoesRealizadas =
                                        it.repeticoesPlanejadas
                                            ?: it.repeticoesRealizadas,

                                    respiracoesRealizadas =
                                        it.respiracoesPlanejadas
                                            ?: it.respiracoesRealizadas
                                )
                            }
                        }

                    ) {

                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Usar valores planejados")
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                EscalaYoga(

                    nome = "Dificuldade",

                    valor = postura.dificuldade

                ) { valor ->

                    mudar {
                        it.copy(dificuldade = valor)
                    }
                }

                EscalaYoga(

                    nome = "Desconforto",

                    valor = postura.desconforto

                ) { valor ->

                    mudar {
                        it.copy(desconforto = valor)
                    }
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                Text(

                    text = "Fiz uma adaptação?",

                    style = MaterialTheme.typography
                        .titleSmall,

                    color = TextoPrincipal
                )

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    listOf(true, false).forEach { opcao ->

                        FilterChip(

                            selected =
                                postura.adaptada == opcao,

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
                                    if (opcao) "Sim"
                                    else "Não"
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(

                    value = postura.observacoes.orEmpty(),

                    onValueChange = { texto ->

                        mudar {

                            it.copy(
                                observacoes = texto.ifBlank {
                                    null
                                }
                            )
                        }
                    },

                    label = {
                        Text("Observações")
                    },

                    placeholder = {
                        Text("Como foi essa postura?")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 2,

                    shape = FormatoCampo
                )

                Button(

                    onClick = {

                        mudar {

                            it.copy(
                                concluida = !it.concluida
                            )
                        }

                        if (!postura.concluida) {
                            expandir()
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoxoPrincipal
                    )

                ) {

                    Icon(

                        imageVector = if (
                            postura.concluida
                        ) {

                            Icons.Outlined.Undo

                        } else {

                            Icons.Outlined.Check
                        },

                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(

                        if (postura.concluida) {

                            "Desmarcar postura"

                        } else {

                            "Concluir postura"
                        }
                    )
                }
            }
        }
    }
}

// ============================================
// CAMPO NUMÉRICO
// ============================================

@Composable
private fun NumeroYoga(

    nome: String,

    valor: Int?,

    modifier: Modifier = Modifier,

    mudar: (Int?) -> Unit

) {

    OutlinedTextField(

        value = valor?.toString().orEmpty(),

        onValueChange = { texto ->

            if (texto.isEmpty()) {

                mudar(null)

            } else if (
                texto.all { it in '0'..'9' }
            ) {

                texto.toIntOrNull()?.let(mudar)
            }
        },

        label = {
            Text(nome)
        },

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),

        singleLine = true,

        shape = FormatoCampo,

        modifier = modifier
    )
}

// ============================================
// ESCALA DE 0 A 10
// ============================================

@Composable
private fun EscalaYoga(

    nome: String,

    valor: Int?,

    mudar: (Int?) -> Unit

) {

    Column {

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

                color = TextoPrincipal
            )

            Text(

                text = valor?.let {
                    "$it/10"
                } ?: "—",

                color = RoxoPrincipal,

                style = MaterialTheme.typography
                    .titleMedium
            )

            if (valor != null) {

                IconButton(

                    onClick = {
                        mudar(null)
                    }

                ) {

                    Icon(

                        Icons.Outlined.Clear,

                        contentDescription =
                            "Limpar avaliação",

                        tint = TextoSecundario,

                        modifier = Modifier.size(18.dp)
                    )
                }

            } else {

                TextButton(

                    onClick = {
                        mudar(0)
                    }

                ) {

                    Text("Zero")
                }
            }
        }

        Slider(

            value = (valor ?: 0).toFloat(),

            onValueChange = {

                mudar(it.roundToInt())
            },

            valueRange = 0f..10f,

            steps = 9,

            colors = SliderDefaults.colors(

                thumbColor = RoxoPrincipal,

                activeTrackColor = RoxoPrincipal,

                inactiveTrackColor = LilasBorda
            )
        )
    }
}

// ============================================
// AVALIAÇÃO GERAL DA PRÁTICA
// ============================================

@Composable
private fun AvaliacaoYoga(

    pratica: PraticaYoga,

    mudar: ((PraticaYoga) -> PraticaYoga) -> Unit

) {

    var aberta by rememberSaveable(pratica.id) {
        mutableStateOf(false)
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = LilasPrincipal
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    aberta = !aberta
                }
                .padding(18.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Icon(

                Icons.Outlined.SelfImprovement,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(30.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "Como foi a prática?",

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = TextoPrincipal
                )

                Text(

                    text = "Avaliação opcional",

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = TextoSecundario
                )
            }

            Icon(

                if (aberta) {

                    Icons.Outlined.ExpandLess

                } else {

                    Icons.Outlined.ExpandMore
                },

                contentDescription = null,

                tint = RoxoPrincipal
            )
        }

        if (aberta) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                EscalaYoga(
                    "Esforço físico",
                    pratica.esforcoFisico
                ) { valor ->

                    mudar {
                        it.copy(esforcoFisico = valor)
                    }
                }

                EscalaYoga(
                    "Esforço respiratório",
                    pratica.esforcoRespiratorio
                ) { valor ->

                    mudar {
                        it.copy(esforcoRespiratorio = valor)
                    }
                }

                EscalaYoga(
                    "Flexibilidade",
                    pratica.flexibilidadePercebida
                ) { valor ->

                    mudar {
                        it.copy(flexibilidadePercebida = valor)
                    }
                }

                EscalaYoga(
                    "Equilíbrio",
                    pratica.equilibrioPercebido
                ) { valor ->

                    mudar {
                        it.copy(equilibrioPercebido = valor)
                    }
                }

                EscalaYoga(
                    "Concentração",
                    pratica.concentracao
                ) { valor ->

                    mudar {
                        it.copy(concentracao = valor)
                    }
                }

                EscalaYoga(
                    "Relaxamento",
                    pratica.relaxamento
                ) { valor ->

                    mudar {
                        it.copy(relaxamento = valor)
                    }
                }

                OutlinedTextField(

                    value = pratica.observacoes.orEmpty(),

                    onValueChange = { texto ->

                        mudar {

                            it.copy(
                                observacoes = texto.ifBlank {
                                    null
                                }
                            )
                        }
                    },

                    label = {
                        Text("Como me senti hoje")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 3,

                    shape = FormatoCampo
                )
            }
        }
    }
}