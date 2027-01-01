package com.example.meutreino.ui.screens.diario

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.MeuTreinoApplication
import com.example.meutreino.data.local.dao.ItemHistorico
import com.example.meutreino.data.local.entity.*
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.*

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ============================================
// FORMATAÇÃO
// ============================================

private val idiomaDiario =
    Locale.forLanguageTag("pt-BR")

private fun formatarTempoDiario(
    segundos: Int
): String {

    val minutos = segundos / 60
    val restante = segundos % 60

    return when {

        segundos <= 0 -> "0 min"

        minutos == 0 -> "${restante}s"

        restante == 0 -> "$minutos min"

        else -> "$minutos min ${restante}s"
    }
}

private fun formatarNumeroDiario(
    valor: Double
): String {

    return String.format(
        idiomaDiario,
        "%.2f",
        valor
    ).trimEnd('0').trimEnd(',')
}

private fun formatarDataDiario(
    data: LocalDate
): String {

    val formato = DateTimeFormatter.ofPattern(
        "dd/MM"
    )

    return when (data) {

        LocalDate.now() ->
            "Hoje · ${data.format(formato)}"

        LocalDate.now().minusDays(1) ->
            "Ontem · ${data.format(formato)}"

        else -> data.format(
            DateTimeFormatter.ofPattern(
                "EEEE, dd 'de' MMMM",
                idiomaDiario
            )
        ).replaceFirstChar {
            it.uppercase()
        }
    }
}

private fun iconeModalidade(
    modalidade: String
): ImageVector {

    return when (modalidade) {

        "Corrida" -> Icons.Outlined.DirectionsRun

        "Yoga" -> Icons.Outlined.SelfImprovement

        "Musculação" -> Icons.Outlined.FitnessCenter

        else -> Icons.Outlined.History
    }
}

private fun tituloTreino(
    item: ItemHistorico
): String {

    return item.sessao.tituloFicha
        ?.takeIf { it.isNotBlank() }
        ?: item.sessao.nomeFicha
            ?.takeIf { it.isNotBlank() }
        ?: item.modalidade
}

private fun statusTreino(
    status: String
): String {

    return when (status) {

        "CONCLUIDO" -> "Concluído"

        "INCOMPLETO" -> "Incompleto"

        "INTERROMPIDO" -> "Interrompido"

        else -> status
    }
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun DiarioScreen() {

    val context = LocalContext.current

    val app = context.applicationContext
            as MeuTreinoApplication

    val vm: HistoricoViewModel = viewModel {
        HistoricoViewModel(app.container)
    }

    val historico by vm.historico
        .collectAsStateWithLifecycle()

    val fluxoPreservados = remember(app) {

        app.container.database
            .recuperacaoDao()
            .listarSemTreino()
    }

    val preservados by fluxoPreservados
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    // DIA SELECIONADO NO CALENDÁRIO

    var diaSelecionadoIso by
    androidx.compose.runtime.saveable.rememberSaveable(
        vm.mesSelecionado.toString(),
        vm.todosOsMeses
    ) {
        mutableStateOf<String?>(null)
    }

    val diaSelecionado =
        diaSelecionadoIso?.let {
            LocalDate.parse(it)
        }

    // FILTRAGEM

    val listaPeriodo = remember(

        historico,
        vm.mesSelecionado,
        vm.modalidade,
        vm.todosOsMeses

    ) {

        vm.filtrarHistorico(historico)
    }

    val lista = remember(
        listaPeriodo,
        diaSelecionado
    ) {

        if (diaSelecionado == null) {

            listaPeriodo

        } else {

            listaPeriodo.filter {
                it.dia == diaSelecionado
            }
        }
    }

    val agrupados = remember(lista) {

        lista.groupBy {
            it.dia
        }
    }

    var treinoParaExcluir by remember {
        mutableStateOf<ItemHistorico?>(null)
    }

    var mostrarPreservados by remember {
        mutableStateOf(false)
    }

    val snackbar = remember {
        SnackbarHostState()
    }

    val estadoLista = rememberLazyListState()

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let {

            snackbar.showSnackbar(it)

            vm.limparMensagem()
        }
    }

    LaunchedEffect(

        vm.modalidade,
        vm.mesSelecionado,
        vm.todosOsMeses

    ) {

        estadoLista.scrollToItem(0)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        LazyColumn(

            modifier = Modifier.fillMaxSize(),

            state = estadoLista,

            contentPadding = PaddingValues(

                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 32.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)

        ) {

            item {

                CabecalhoApp(

                    titulo = "Diário",

                    icone = Icons.Outlined.MenuBook
                )
            }

            // NOVO CALENDÁRIO

            item {

                CalendarioDiario(

                    vm = vm,

                    historico = historico,

                    diaSelecionado = diaSelecionado,

                    aoSelecionarDia = { data ->

                        diaSelecionadoIso =
                            data?.toString()

                        vm.sessaoExpandida?.let {

                            vm.alternarDetalhes(it)
                        }
                    }
                )
            }

            // FILTRO POR MODALIDADE

            item {

                FiltrosDiario(vm)
            }

            // RESUMO

            item {

                ResumoDiario(lista)
            }

            // HISTÓRICO

            item {

                Text(

                    text = if (
                        diaSelecionado == null
                    ) {

                        "Meu histórico"

                    } else {

                        "Treinos do dia"
                    },

                    style = MaterialTheme
                        .typography.headlineSmall,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )
            }

            // ESTADO VAZIO

            if (lista.isEmpty()) {

                item {

                    EstadoVazio(

                        titulo = "Nenhum treino encontrado",

                        descricao = when {

                            diaSelecionado != null ->

                                "Não há treinos para esta data " +
                                        "e modalidade."

                            historico.isEmpty() ->

                                "Seus treinos finalizados " +
                                        "aparecerão aqui."

                            else ->

                                "Experimente outro mês " +
                                        "ou modalidade."
                        },

                        icone = Icons.Outlined.History
                    )
                }
            }

            // TREINOS AGRUPADOS POR DATA

            agrupados.forEach { (data, treinos) ->

                item(
                    key = "dia_$data"
                ) {

                    CabecalhoDia(

                        data = data,

                        quantidade = treinos.size,

                        mostrarAno = vm.todosOsMeses
                    )
                }

                items(

                    items = treinos,

                    key = {
                        "sessao_${it.sessao.id}"
                    }

                ) { treino ->

                    CardHistoricoTreino(

                        item = treino,

                        expandido =
                            vm.sessaoExpandida ==
                                    treino.sessao.id,

                        carregando =
                            vm.carregandoDetalhes,

                        detalhes = vm.detalhes
                            ?.takeIf {

                                it.sessaoId ==
                                        treino.sessao.id
                            },

                        habilitado = !vm.excluindo,

                        aoExpandir = {

                            vm.alternarDetalhes(
                                treino.sessao.id
                            )
                        },

                        aoExcluir = {

                            treinoParaExcluir = treino
                        }
                    )
                }
            }

            // AVALIAÇÕES PRESERVADAS

            if (preservados.isNotEmpty()) {

                item {

                    OutlinedButton(

                        onClick = {

                            mostrarPreservados =
                                !mostrarPreservados
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape = FormatoBotao

                    ) {

                        Icon(

                            Icons.Outlined.History,

                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(

                            "Avaliações de treinos excluídos " +
                                    "(${preservados.size})"
                        )
                    }
                }

                if (mostrarPreservados) {

                    items(

                        items = preservados,

                        key = {
                            "preservado_${it.id}"
                        }

                    ) { registro ->

                        CardApp {

                            Text(

                                text = registro.titulo,

                                style = MaterialTheme
                                    .typography.titleMedium,

                                color = TextoPrincipal
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(

                                text =
                                    "Treino de " +
                                            registro.diaTreino
                                                .format(
                                                    DateTimeFormatter
                                                        .ofPattern(
                                                            "dd/MM/yyyy"
                                                        )
                                                ),

                                color = TextoSecundario,

                                style = MaterialTheme
                                    .typography.bodySmall
                            )

                            Spacer(Modifier.height(10.dp))

                            LinhaDiario(

                                registro.musculo,

                                "${registro.intensidade}/10"
                            )

                            LinhaDiario(

                                "Avaliação",

                                registro.data.format(

                                    DateTimeFormatter.ofPattern(
                                        "dd/MM/yyyy"
                                    )
                                )
                            )

                            registro.nota?.let {

                                Spacer(Modifier.height(8.dp))

                                ObservacaoDiario(

                                    "Observações",

                                    it
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(

            hostState = snackbar,

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // CONFIRMAÇÃO DE EXCLUSÃO

    treinoParaExcluir?.let { treino ->

        ConfirmacaoExcluirTreino(

            item = treino,

            excluindo = vm.excluindo,

            confirmar = {

                vm.excluirTreino(
                    treino.sessao.id
                )

                treinoParaExcluir = null
            },

            cancelar = {

                treinoParaExcluir = null
            }
        )
    }

    // TRATAMENTO DE ERROS

    vm.erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = vm::limparErro,

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {

                Text("Ops!")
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
// SELETOR DE MÊS
// ============================================

@Composable
private fun SeletorMesDiario(
    vm: HistoricoViewModel
) {

    val tituloMes = vm.mesSelecionado.format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            idiomaDiario
        )
    ).replaceFirstChar {
        it.uppercase()
    }

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        color = LilasPrincipal
    ) {

        Column(
            modifier = Modifier.padding(8.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                IconButton(

                    enabled = !vm.todosOsMeses,

                    onClick = vm::mesAnterior
                ) {

                    Icon(
                        Icons.Outlined.ChevronLeft,

                        contentDescription = "Mês anterior",

                        tint = if (vm.todosOsMeses) {
                            LilasBorda
                        } else {
                            RoxoPrincipal
                        }
                    )
                }

                Text(
                    text = if (vm.todosOsMeses) {
                        "Todo o histórico"
                    } else {
                        tituloMes
                    },

                    style = MaterialTheme
                        .typography.titleLarge,

                    color = RoxoEscuro,

                    fontWeight = FontWeight.Bold
                )

                val podeAvancar =
                    !vm.todosOsMeses &&
                            vm.mesSelecionado < YearMonth.now()

                IconButton(

                    enabled = podeAvancar,

                    onClick = vm::proximoMes
                ) {

                    Icon(
                        Icons.Outlined.ChevronRight,

                        contentDescription = "Próximo mês",

                        tint = if (podeAvancar) {
                            RoxoPrincipal
                        } else {
                            LilasBorda
                        }
                    )
                }
            }

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.Center
            ) {

                TextButton(
                    onClick = vm::voltarMesAtual
                ) {

                    Icon(
                        Icons.Outlined.Today,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Mês atual")
                }

                TextButton(
                    onClick = vm::alternarTodosOsMeses
                ) {

                    Icon(
                        Icons.Outlined.History,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        if (vm.todosOsMeses) {
                            "Ver mês"
                        } else {
                            "Ver tudo"
                        }
                    )
                }
            }
        }
    }
}

// ============================================
// FILTROS
// ============================================

@Composable
private fun FiltrosDiario(
    vm: HistoricoViewModel
) {

    val opcoes = listOf(
        "Todos",
        "Musculação",
        "Corrida",
        "Yoga"
    )

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(
                rememberScrollState()
            ),

        horizontalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        opcoes.forEach { opcao ->

            FilterChip(

                selected = vm.modalidade == opcao,

                onClick = {
                    vm.alterarModalidade(opcao)
                },

                label = {
                    Text(opcao)
                },

                leadingIcon = {

                    Icon(
                        imageVector = iconeModalidade(opcao),

                        contentDescription = null,

                        modifier = Modifier.size(18.dp)
                    )
                },

                colors = FilterChipDefaults.filterChipColors(

                    selectedContainerColor = RoxoPrincipal,

                    selectedLabelColor = TextoBranco,

                    selectedLeadingIconColor = TextoBranco,

                    containerColor = FundoCard
                )
            )
        }
    }
}

// ============================================
// RESUMO
// ============================================

@Composable
private fun ResumoDiario(
    lista: List<ItemHistorico>
) {

    val concluidos = lista.filter {
        it.sessao.status == "CONCLUIDO"
    }

    val dias = concluidos
        .map { it.dia }
        .distinct()
        .size

    val incompletos = lista.size - concluidos.size

    CardApp {

        Text(
            text = "Resumo do período",

            style = MaterialTheme
                .typography.titleMedium,

            color = TextoPrincipal
        )

        Spacer(Modifier.height(16.dp))

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            IndicadorDiario(
                "Dias ativos",
                dias,
                Icons.Outlined.CalendarMonth,
                Modifier.weight(1f)
            )

            IndicadorDiario(
                "Concluídos",
                concluidos.size,
                Icons.Outlined.CheckCircle,
                Modifier.weight(1f)
            )

            IndicadorDiario(
                "Parciais",
                incompletos,
                Icons.Outlined.Timelapse,
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun IndicadorDiario(
    titulo: String,
    valor: Int,
    icone: ImageVector,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,

        color = LilasPrincipal,

        shape = FormatoCampo
    ) {

        Column(

            modifier = Modifier.padding(
                horizontal = 4.dp,
                vertical = 14.dp
            ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(
                imageVector = icone,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(22.dp)
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = valor.toString(),

                style = MaterialTheme
                    .typography.headlineSmall,

                color = RoxoEscuro,

                fontWeight = FontWeight.Bold
            )

            Text(
                text = titulo,

                style = MaterialTheme
                    .typography.labelSmall,

                color = TextoSecundario
            )
        }
    }
}

// ============================================
// CABEÇALHO DOS DIAS
// ============================================

@Composable
private fun CabecalhoDia(
    data: LocalDate,
    quantidade: Int,
    mostrarAno: Boolean
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            Icons.Outlined.CalendarToday,
            contentDescription = null,
            tint = RoxoPrincipal,
            modifier = Modifier.size(19.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = if (mostrarAno) {
                "${formatarDataDiario(data)} · ${data.year}"
            } else {
                formatarDataDiario(data)
            },

            modifier = Modifier.weight(1f),

            style = MaterialTheme
                .typography.titleSmall,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Text(
            text = if (quantidade == 1) {
                "1 treino"
            } else {
                "$quantidade treinos"
            },

            color = TextoSecundario,

            style = MaterialTheme
                .typography.bodySmall
        )
    }
}

// ============================================
// CARD DO TREINO
// ============================================

@Composable
private fun CardHistoricoTreino(
    item: ItemHistorico,
    expandido: Boolean,
    carregando: Boolean,
    detalhes: DetalhesHistorico?,
    habilitado: Boolean,
    aoExpandir: () -> Unit,
    aoExcluir: () -> Unit
) {

    val sessao = item.sessao

    var mostrarRecuperacao by remember(
        sessao.id
    ) {
        mutableStateOf(false)
    }

    CardApp {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                color = LilasPrincipal,
                shape = FormatoIcone
            ) {

                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            iconeModalidade(item.modalidade),

                        contentDescription = null,

                        tint = RoxoPrincipal,

                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = item.modalidade,

                    style = MaterialTheme
                        .typography.labelMedium,

                    color = RoxoPrincipal
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = tituloTreino(item),

                    style = MaterialTheme
                        .typography.titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                if (
                    item.modalidade != "Corrida" &&
                    !sessao.nomeFicha.isNullOrBlank()
                ) {

                    Text(
                        text = "Ficha ${sessao.nomeFicha}",

                        style = MaterialTheme
                            .typography.bodySmall,

                        color = TextoSecundario
                    )
                }
            }

            IconButton(

                enabled = habilitado,

                onClick = aoExcluir
            ) {

                Icon(
                    Icons.Outlined.DeleteOutline,

                    contentDescription =
                        "Excluir treino do histórico",

                    tint = VermelhoErro,

                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Surface(

                color = if (sessao.status == "CONCLUIDO") {
                    VerdeSucesso.copy(alpha = 0.12f)
                } else {
                    LilasPrincipal
                },

                shape = FormatoCampo
            ) {

                Text(
                    text = statusTreino(sessao.status),

                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    ),

                    color = if (sessao.status == "CONCLUIDO") {
                        VerdeSucesso
                    } else {
                        RoxoPrincipal
                    },

                    style = MaterialTheme
                        .typography.labelMedium
                )
            }

            sessao.duracaoMinutos?.let { minutos ->

                Icon(
                    Icons.Outlined.Schedule,

                    contentDescription = null,

                    modifier = Modifier.size(16.dp),

                    tint = TextoSecundario
                )

                Text(
                    text = "$minutos min",

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.bodySmall
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // ====================================
        // BOTÕES DE DETALHES E RECUPERAÇÃO
        // ====================================

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            TextButton(

                onClick = aoExpandir,

                modifier = Modifier.weight(1f)
            ) {

                Icon(
                    imageVector = if (expandido) {
                        Icons.Outlined.ExpandLess
                    } else {
                        Icons.Outlined.ExpandMore
                    },

                    contentDescription = null,

                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = "Detalhes",

                    style = MaterialTheme
                        .typography.labelMedium
                )
            }

            FilledTonalButton(

                onClick = {
                    mostrarRecuperacao =
                        !mostrarRecuperacao
                },

                modifier = Modifier.weight(1.25f),

                shape = FormatoBotao,

                contentPadding = PaddingValues(
                    horizontal = 6.dp,
                    vertical = 10.dp
                ),

                colors = ButtonDefaults
                    .filledTonalButtonColors(

                        containerColor =
                            if (mostrarRecuperacao) {
                                RoxoPrincipal
                            } else {
                                LilasPrincipal
                            },

                        contentColor =
                            if (mostrarRecuperacao) {
                                TextoBranco
                            } else {
                                RoxoPrincipal
                            }
                    )
            ) {

                Icon(
                    Icons.Outlined.MonitorHeart,

                    contentDescription = null,

                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = "Recuperação",

                    style = MaterialTheme
                        .typography.labelMedium
                )
            }
        }

        // ====================================
        // RECUPERAÇÃO MUSCULAR
        // ====================================

        if (mostrarRecuperacao) {

            Spacer(Modifier.height(12.dp))

            RecuperacaoMuscular(
                item = item
            )
        }

        // ====================================
        // DETALHES DA EXECUÇÃO
        // ====================================

        if (expandido) {

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(
                color = LilasBorda
            )

            Spacer(Modifier.height(14.dp))

            if (carregando) {

                Box(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = RoxoPrincipal,

                        modifier = Modifier.size(30.dp)
                    )
                }

            } else if (detalhes != null) {

                DetalhesTreinoDiario(detalhes)

                sessao.motivoInterrupcao
                    ?.takeIf { it.isNotBlank() }
                    ?.let {

                        Spacer(Modifier.height(12.dp))

                        ObservacaoDiario(
                            "Motivo da interrupção",
                            it
                        )
                    }
            }
        }
    }
}

// ============================================
// DETALHES GERAIS
// ============================================

@Composable
private fun DetalhesTreinoDiario(
    detalhes: DetalhesHistorico
) {

    Column(

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        if (detalhes.exercicios.isNotEmpty()) {

            DetalhesMusculacao(
                detalhes.exercicios
            )
        }

        detalhes.corridas.forEach {

            DetalhesCorridaDiario(it)
        }

        detalhes.praticas.forEach {

            DetalhesYogaDiario(it)
        }

        detalhes.avaliacao?.let {

            DetalhesAvaliacaoTreino(
                avaliacao = it,
                exercicios = detalhes.exercicios
            )
        }

        detalhes.registrosRespiratorios.forEach {

            DetalhesRespiratoriosDiario(it)
        }

        if (
            detalhes.exercicios.isEmpty() &&
            detalhes.corridas.isEmpty() &&
            detalhes.praticas.isEmpty() &&
            detalhes.avaliacao == null &&
            detalhes.registrosRespiratorios.isEmpty()
        ) {

            Text(
                "Nenhum detalhe registrado.",
                color = TextoSecundario
            )
        }
    }
}

// ============================================
// MUSCULAÇÃO
// ============================================

@Composable
private fun DetalhesMusculacao(
    exercicios: List<ExercicioHistorico>
) {

    val concluidos = exercicios.count {
        it.exercicio.concluido
    }

    val totalSeries = exercicios.sumOf {
        it.series.count { serie ->
            serie.concluida
        }
    }

    TituloDetalheDiario(
        "Musculação",
        Icons.Outlined.FitnessCenter
    )

    LinhaDiario(
        "Exercícios concluídos",
        "$concluidos de ${exercicios.size}"
    )

    LinhaDiario(
        "Séries realizadas",
        totalSeries.toString()
    )

    exercicios.forEach { registro ->

        val exercicio = registro.exercicio

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = LilasPrincipal.copy(alpha = 0.55f),

            shape = FormatoCampo
        ) {

            Column(

                modifier = Modifier.padding(12.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector = if (exercicio.concluido) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.RadioButtonUnchecked
                        },

                        contentDescription = null,

                        tint = if (exercicio.concluido) {
                            VerdeSucesso
                        } else {
                            TextoSecundario
                        },

                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = exercicio.nomeExercicio,

                        style = MaterialTheme
                            .typography.titleSmall,

                        color = TextoPrincipal
                    )
                }

                val realizadas = registro.series.filter {
                    it.concluida
                }

                if (realizadas.isEmpty()) {

                    Text(
                        "Nenhuma série concluída.",

                        color = TextoSecundario,

                        style = MaterialTheme
                            .typography.bodySmall
                    )
                }

                realizadas.forEach { serie ->

                    val lado = when (serie.lado) {

                        "DIREITO" -> " · Direito"

                        "ESQUERDO" -> " · Esquerdo"

                        else -> ""
                    }

                    val valores = buildList<String> {

                        serie.repeticoes?.let {
                            add("$it rep.")
                        }

                        serie.cargaKg?.let {

                            val unidade =
                                if (exercicio.tipoCarga == "POR_HALTER") {
                                    "kg/halter"
                                } else {
                                    "kg"
                                }

                            add(
                                "${formatarNumeroDiario(it)} $unidade"
                            )
                        }

                        serie.duracaoSegundos?.let {
                            add(formatarTempoDiario(it))
                        }

                        serie.rir?.let {
                            add("RIR $it")
                        }

                        if (serie.falhaMuscular == true) {
                            add("Falha")
                        }
                    }

                    LinhaDiario(

                        "Série ${serie.numeroSerie}$lado",

                        valores.joinToString(" · ")
                            .ifBlank { "Concluída" }
                    )
                }

                exercicio.esforco?.let {

                    LinhaDiario(
                        "Esforço",
                        "$it/10"
                    )
                }

                exercicio.observacoes
                    ?.takeIf { it.isNotBlank() }
                    ?.let {

                        Text(
                            text = it,

                            color = TextoSecundario,

                            style = MaterialTheme
                                .typography.bodySmall
                        )
                    }
            }
        }
    }
}

// ============================================
// CORRIDA
// ============================================

@Composable
private fun DetalhesCorridaDiario(
    registro: CorridaHistorico
) {

    val resumo = registro.resumo
    val corrida = registro.corrida

    TituloDetalheDiario(
        "Resumo da corrida",
        Icons.Outlined.DirectionsRun
    )

    LinhaDiario(
        "Tempo total",
        formatarTempoDiario(resumo.tempoTotalSegundos)
    )

    LinhaDiario(
        "Tempo correndo",
        formatarTempoDiario(resumo.tempoCorrendoSegundos)
    )

    LinhaDiario(
        "Tempo caminhando",
        formatarTempoDiario(resumo.tempoCaminhandoSegundos)
    )

    LinhaDiario(
        "Aquecimento",
        formatarTempoDiario(resumo.tempoAquecimentoSegundos)
    )

    LinhaDiario(
        "Desaceleração",
        formatarTempoDiario(resumo.tempoDesaceleracaoSegundos)
    )

    LinhaDiario(
        "Maior corrida contínua",
        formatarTempoDiario(resumo.maiorCorridaContinuaSegundos)
    )

    resumo.distanciaMetros?.let {

        LinhaDiario(
            "Distância",
            "${formatarNumeroDiario(it / 1000)} km"
        )
    }

    resumo.velocidadeMediaKmh?.let {

        LinhaDiario(
            "Velocidade média",
            "${formatarNumeroDiario(it)} km/h"
        )
    }

    resumo.velocidadeMaximaKmh?.let {

        LinhaDiario(
            "Velocidade máxima",
            "${formatarNumeroDiario(it)} km/h"
        )
    }

    LinhaDiario(
        "Percentual correndo",
        "${formatarNumeroDiario(resumo.percentualCorrendo)}%"
    )

    HorizontalDivider(color = LilasBorda)

    TituloDetalheDiario(
        "Intervalos",
        Icons.Outlined.FormatListNumbered
    )

    registro.intervalos.forEach { intervalo ->

        val tipo = when (intervalo.tipo) {

            "AQUECIMENTO" -> "Aquecimento"

            "CAMINHADA" -> "Caminhada"

            "CORRIDA" -> "Corrida"

            "DESACELERACAO" -> "Desaceleração"

            else -> intervalo.tipo
        }

        val valores = buildList<String> {

            intervalo.duracaoSegundos?.let {
                add(formatarTempoDiario(it))
            }

            intervalo.velocidadeKmh?.let {
                add("${formatarNumeroDiario(it)} km/h")
            }
        }

        LinhaDiario(

            "${intervalo.ordem}. $tipo",

            if (intervalo.concluido) {

                valores.joinToString(" · ")
                    .ifBlank { "Concluído" }

            } else {

                "Não realizado"
            }
        )

        intervalo.observacoes
            ?.takeIf { it.isNotBlank() }
            ?.let {

                Text(
                    text = it,

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.bodySmall
                )
            }
    }

    if (
        corrida.esforcoFisico != null ||
        corrida.esforcoRespiratorio != null ||
        !corrida.observacoes.isNullOrBlank()
    ) {

        HorizontalDivider(color = LilasBorda)

        TituloDetalheDiario(
            "Avaliação",
            Icons.Outlined.FavoriteBorder
        )

        corrida.esforcoFisico?.let {
            LinhaDiario("Esforço físico", "$it/10")
        }

        corrida.esforcoRespiratorio?.let {
            LinhaDiario("Esforço respiratório", "$it/10")
        }

        corrida.observacoes
            ?.takeIf { it.isNotBlank() }
            ?.let {

                ObservacaoDiario(
                    "Observações",
                    it
                )
            }
    }
}

// ============================================
// YOGA
// ============================================

@Composable
private fun DetalhesYogaDiario(
    registro: YogaHistorico
) {

    val pratica = registro.pratica

    val posturas = registro.posturas

    val concluidas = posturas.count {
        it.concluida
    }

    TituloDetalheDiario(
        "Yoga Ashtanga",
        Icons.Outlined.SelfImprovement
    )

    LinhaDiario(
        "Posturas concluídas",
        "$concluidas de ${posturas.size}"
    )

    LinhaDiario(
        "Posturas adaptadas",

        posturas.count {
            it.adaptada == true && it.concluida
        }.toString()
    )

    posturas.forEach { postura ->

        Surface(

            modifier = Modifier.fillMaxWidth(),

            shape = FormatoCampo,

            color = LilasPrincipal.copy(alpha = 0.55f)
        ) {

            Column(

                modifier = Modifier.padding(12.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector = if (postura.concluida) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.RadioButtonUnchecked
                        },

                        contentDescription = null,

                        tint = if (postura.concluida) {
                            VerdeSucesso
                        } else {
                            TextoSecundario
                        },

                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = postura.nomePostura,

                        style = MaterialTheme
                            .typography.titleSmall,

                        color = TextoPrincipal
                    )
                }

                if (!postura.concluida) {

                    Text(
                        "Não concluída",

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                postura.repeticoesRealizadas?.let {
                    LinhaDiario("Repetições", it.toString())
                }

                postura.dificuldade?.let {
                    LinhaDiario("Dificuldade", "$it/10")
                }

                postura.desconforto?.let {
                    LinhaDiario("Desconforto", "$it/10")
                }

                postura.adaptada?.let {

                    LinhaDiario(
                        "Adaptação",
                        if (it) "Sim" else "Não"
                    )
                }

                postura.observacoes
                    ?.takeIf { it.isNotBlank() }
                    ?.let {

                        Text(
                            it,

                            color = TextoSecundario,

                            style = MaterialTheme
                                .typography.bodySmall
                        )
                    }
            }
        }
    }

    val avaliacoes = listOfNotNull(

        pratica.esforcoFisico?.let {
            "Esforço físico" to it
        },

        pratica.esforcoRespiratorio?.let {
            "Esforço respiratório" to it
        },

        pratica.flexibilidadePercebida?.let {
            "Flexibilidade" to it
        },

        pratica.equilibrioPercebido?.let {
            "Equilíbrio" to it
        },

        pratica.concentracao?.let {
            "Concentração" to it
        },

        pratica.relaxamento?.let {
            "Relaxamento" to it
        }
    )

    if (avaliacoes.isNotEmpty()) {

        HorizontalDivider(color = LilasBorda)

        TituloDetalheDiario(
            "Avaliação da prática",
            Icons.Outlined.FavoriteBorder
        )

        avaliacoes.forEach { (nome, valor) ->

            LinhaDiario(
                nome,
                "$valor/10"
            )
        }
    }

    pratica.observacoes
        ?.takeIf { it.isNotBlank() }
        ?.let {

            ObservacaoDiario(
                "Como me senti",
                it
            )
        }
}

// ============================================
// AVALIAÇÃO DA MUSCULAÇÃO
// ============================================

@Composable
private fun DetalhesAvaliacaoTreino(
    avaliacao: AvaliacaoTreino,
    exercicios: List<ExercicioHistorico>
) {

    HorizontalDivider(color = LilasBorda)

    TituloDetalheDiario(
        "Avaliação do treino",
        Icons.Outlined.FavoriteBorder
    )

    avaliacao.esforcoFisico?.let {
        LinhaDiario("Esforço físico", "$it/10")
    }

    avaliacao.esforcoRespiratorio?.let {
        LinhaDiario("Esforço respiratório", "$it/10")
    }

    avaliacao.satisfacao?.let {
        LinhaDiario("Satisfação", "$it/10")
    }

    avaliacao.exercicioMaisDificilId?.let { id ->

        val nome = exercicios.firstOrNull {
            it.exercicio.id == id
        }?.exercicio?.nomeExercicio

        if (nome != null) {

            LinhaDiario(
                "Mais difícil",
                nome
            )
        }
    }

    avaliacao.motivoDificuldade
        ?.takeIf { it.isNotBlank() }
        ?.let {

            ObservacaoDiario(
                "Motivo da dificuldade",
                it
            )
        }

    avaliacao.observacoes
        ?.takeIf { it.isNotBlank() }
        ?.let {

            ObservacaoDiario(
                "Observações",
                it
            )
        }
}

// ============================================
// SAÚDE RESPIRATÓRIA
// ============================================

@Composable
private fun DetalhesRespiratoriosDiario(
    registro: RegistroRespiratorio
) {

    HorizontalDivider(color = LilasBorda)

    TituloDetalheDiario(
        "Saúde respiratória",
        Icons.Outlined.Air
    )

    val sintomas = buildList<String> {

        if (registro.faltaDeAr == true) {
            add("Falta de ar")
        }

        if (registro.chiado == true) {
            add("Chiado")
        }

        if (registro.tosse == true) {
            add("Tosse")
        }

        if (registro.apertoNoPeito == true) {
            add("Aperto no peito")
        }
    }

    val avaliados = listOf(
        registro.faltaDeAr,
        registro.chiado,
        registro.tosse,
        registro.apertoNoPeito
    )

    LinhaDiario(

        "Sintomas",

        when {

            sintomas.isNotEmpty() ->
                sintomas.joinToString(", ")

            avaliados.all { it == false } ->
                "Nenhum"

            else ->
                "Sem informação completa"
        }
    )

    registro.intensidadeSintomas?.let {
        LinhaDiario("Intensidade", "$it/10")
    }

    registro.usoBombinha?.let {

        LinhaDiario(
            "Uso de bombinha",
            if (it) "Sim" else "Não"
        )
    }

    registro.recuperacaoMinutos?.let {
        LinhaDiario("Recuperação", "$it min")
    }

    registro.observacoes
        ?.takeIf { it.isNotBlank() }
        ?.let {

            ObservacaoDiario(
                "Observações respiratórias",
                it
            )
        }
}

// ============================================
// COMPONENTES AUXILIARES
// ============================================

@Composable
private fun TituloDetalheDiario(
    titulo: String,
    icone: ImageVector
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icone,

            contentDescription = null,

            tint = RoxoPrincipal,

            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = titulo,

            style = MaterialTheme
                .typography.titleMedium,

            color = RoxoPrincipal,

            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LinhaDiario(
    titulo: String,
    valor: String
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = titulo,

            modifier = Modifier.weight(1f),

            style = MaterialTheme
                .typography.bodyMedium,

            color = TextoSecundario
        )

        Text(
            text = valor,

            modifier = Modifier.weight(
                weight = 1f,
                fill = false
            ),

            style = MaterialTheme
                .typography.titleSmall,

            color = TextoPrincipal
        )
    }
}

@Composable
private fun ObservacaoDiario(
    titulo: String,
    texto: String
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = LilasPrincipal,

        shape = FormatoCampo
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = titulo,

                color = RoxoPrincipal,

                style = MaterialTheme
                    .typography.labelMedium
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = texto,

                color = TextoPrincipal,

                style = MaterialTheme
                    .typography.bodyMedium
            )
        }
    }
}

// ============================================
// CONFIRMAÇÃO DE EXCLUSÃO
// ============================================

@Composable
private fun ConfirmacaoExcluirTreino(
    item: ItemHistorico,
    excluindo: Boolean,
    confirmar: () -> Unit,
    cancelar: () -> Unit
) {

    val data = item.dia.format(
        DateTimeFormatter.ofPattern(
            "dd/MM/yyyy"
        )
    )

    AlertDialog(

        onDismissRequest = cancelar,

        containerColor = FundoCard,

        shape = FormatoModal,

        icon = {

            Icon(
                Icons.Outlined.DeleteOutline,

                contentDescription = null,

                tint = VermelhoErro,

                modifier = Modifier.size(36.dp)
            )
        },

        title = {

            Text(
                "Excluir treino realizado?",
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

                    color = LilasPrincipal,

                    shape = FormatoCampo
                ) {

                    Row(

                        modifier = Modifier.padding(14.dp),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                iconeModalidade(item.modalidade),

                            contentDescription = null,

                            tint = RoxoPrincipal
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {

                            Text(
                                tituloTreino(item),

                                color = TextoPrincipal,

                                style = MaterialTheme
                                    .typography.titleMedium
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                "${item.modalidade} · $data",

                                color = TextoSecundario,

                                style = MaterialTheme
                                    .typography.bodySmall
                            )
                        }
                    }
                }

                Text(
                    "Este treino e os detalhes da execução " +
                            "serão excluídos do histórico."
                )

                Text(
                    text =
                        "A ficha original, as avaliações de " +
                                "recuperação muscular e os registros " +
                                "de saúde serão preservados.",

                    color = RoxoPrincipal,

                    style = MaterialTheme
                        .typography.bodyMedium
                )

                Text(
                    "As estatísticas e a meta semanal " +
                            "serão recalculadas.",

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.bodySmall
                )

                Text(
                    "Essa ação não poderá ser desfeita.",

                    color = VermelhoErro,

                    style = MaterialTheme
                        .typography.bodySmall
                )
            }
        },

        confirmButton = {

            Button(

                enabled = !excluindo,

                onClick = confirmar,

                shape = FormatoBotao,

                colors = ButtonDefaults.buttonColors(
                    containerColor = VermelhoErro,
                    contentColor = TextoBranco
                )
            ) {

                Icon(
                    Icons.Outlined.DeleteOutline,

                    contentDescription = null,

                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    if (excluindo) {
                        "Excluindo..."
                    } else {
                        "Excluir"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = cancelar
            ) {

                Text("Cancelar")
            }
        }
    )
}