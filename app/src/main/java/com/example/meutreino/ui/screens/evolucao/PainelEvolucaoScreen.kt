package com.example.meutreino.ui.screens.evolucao

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.TipoMedida

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

import kotlin.math.roundToLong
import kotlin.math.sqrt

// ============================================
// FUNÇÕES AUXILIARES
// ============================================

private fun List<Double>.mediaSegura(): Double? {

    return if (isEmpty()) {
        null
    } else {
        average()
    }
}

private fun comUnidade(
    valor: Double?,
    unidade: String
): String {

    return if (valor == null) {
        "—"
    } else {
        "${numeroEvolucao(valor)} $unidade"
    }
}

@Composable
private fun <T> observarListaEvolucao(
    fluxo: Flow<List<T>>
): List<T> {

    val lista by fluxo.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    return lista
}

private fun maiorSequencia(
    datas: Set<LocalDate>
): Int {

    val ordenadas = datas.sorted()

    var melhor = 0
    var atual = 0

    var anterior: LocalDate? = null

    ordenadas.forEach { data ->

        atual = if (
            anterior?.plusDays(1) == data
        ) {
            atual + 1
        } else {
            1
        }

        melhor = maxOf(
            melhor,
            atual
        )

        anterior = data
    }

    return melhor
}

private fun paceTexto(
    segundos: Double?
): String {

    if (
        segundos == null ||
        !segundos.isFinite() ||
        segundos <= 0
    ) {

        return "—"
    }

    val total = segundos.roundToLong()

    return "${total / 60}:" +
            "${(total % 60).toString().padStart(2, '0')}"
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun PainelEvolucaoScreen(
    container: AppContainer
) {

    var aba by rememberSaveable {
        mutableIntStateOf(0)
    }

    var periodo by rememberSaveable {
        mutableIntStateOf(30)
    }

    var abrirMedidas by rememberSaveable {
        mutableStateOf(false)
    }

    val abas = listOf(
        "Geral",
        "Musculação",
        "Corrida",
        "Yoga",
        "Corpo",
        "Recuperação",
        "Bem-estar",
        "Respiração",
        "Correlações"
    )

    val periodos = listOf(
        7 to "7 dias",
        30 to "30 dias",
        90 to "90 dias",
        365 to "1 ano",
        0 to "Tudo"
    )

    val hoje = LocalDate.now()

    val inicio = if (periodo == 0) {

        LocalDate.of(1900, 1, 1)

    } else {

        hoje.minusDays(
            periodo.toLong() - 1
        )
    }

    val formato =
        DateTimeFormatter.ofPattern("dd/MM/yyyy")

    // ========================================
    // MEDIDAS CORPORAIS EXISTENTES
    // ========================================

    if (abrirMedidas) {

        BackHandler {
            abrirMedidas = false
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            TextButton(

                modifier = Modifier.padding(
                    horizontal = 12.dp
                ),

                onClick = {
                    abrirMedidas = false
                }
            ) {

                Icon(
                    Icons.Outlined.ChevronLeft,
                    contentDescription = null
                )

                Text("Voltar às estatísticas")
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {

                EvolucaoScreen()
            }
        }

        return
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {

        Spacer(Modifier.height(20.dp))

        CabecalhoApp(
            titulo = "Evolução",
            icone = Icons.Outlined.BarChart
        )

        Spacer(Modifier.height(16.dp))

        // ====================================
        // CATEGORIAS
        // ====================================

        Surface(

            modifier = Modifier.fillMaxWidth(),

            color = LilasPrincipal,

            shape = FormatoCard
        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    )
                    .padding(4.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                abas.forEachIndexed { indice, nome ->

                    val selecionada = aba == indice

                    Surface(

                        onClick = {
                            aba = indice
                        },

                        shape = FormatoCampo,

                        color = if (selecionada) {
                            RoxoPrincipal
                        } else {
                            LilasPrincipal
                        }
                    ) {

                        Text(

                            text = nome,

                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 13.dp
                            ),

                            color = if (selecionada) {
                                TextoBranco
                            } else {
                                RoxoEscuro
                            },

                            style = MaterialTheme
                                .typography.labelLarge
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // ====================================
        // FILTRO DE PERÍODO
        // ====================================

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            periodos.forEach { (dias, titulo) ->

                FilterChip(

                    selected = periodo == dias,

                    onClick = {
                        periodo = dias
                    },

                    label = {
                        Text(titulo)
                    },

                    colors = FilterChipDefaults
                        .filterChipColors(

                            selectedContainerColor =
                                LilasPrincipal,

                            selectedLabelColor =
                                RoxoPrincipal
                        )
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = if (periodo == 0) {

                "Todo o histórico"

            } else {

                "${inicio.format(formato)} até ${hoje.format(formato)}"
            },

            style = MaterialTheme
                .typography.bodySmall,

            color = TextoSecundario
        )

        Spacer(Modifier.height(14.dp))

        // ====================================
        // CONTEÚDO
        // ====================================

        key(aba, inicio, hoje) {

            Column(

                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                when (aba) {

                    0 -> EstatisticasGerais(
                        container,
                        inicio,
                        hoje
                    )

                    1 -> EstatisticasMusculacao(
                        container,
                        inicio,
                        hoje
                    )

                    2 -> EstatisticasCorrida(
                        container,
                        inicio,
                        hoje
                    )

                    3 -> EstatisticasYoga(
                        container,
                        inicio,
                        hoje
                    )

                    4 -> EstatisticasCorpo(
                        container,
                        inicio,
                        hoje,
                        abrir = {
                            abrirMedidas = true
                        }
                    )

                    5 -> EstatisticasRecuperacao(
                        container,
                        inicio,
                        hoje
                    )

                    6 -> EstatisticasBemEstar(
                        container,
                        inicio,
                        hoje
                    )

                    7 -> EstatisticasRespiracao(
                        container,
                        inicio,
                        hoje
                    )

                    8 -> EstatisticasCorrelacoes(
                        container,
                        inicio,
                        hoje
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ============================================
// VISÃO GERAL
// ============================================

@Composable
private fun EstatisticasGerais(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val frequencia = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarFrequenciaDiaria(inicio, fim)
        }
    )

    val historico = observarListaEvolucao(
        remember {
            container.database.historicoDao()
                .listarHistorico()
        }
    )

    val treinos = historico.filter {
        it.dia in inicio..fim
    }

    val concluidos = treinos.filter {
        it.sessao.status == "CONCLUIDO"
    }

    val parciais = treinos.size - concluidos.size

    val dias = frequencia.associate {
        it.data to it.quantidadeTreinos
    }

    val meta by remember {
        container.progressoRepository
            .observarMetaSemanal(fim)
    }.collectAsStateWithLifecycle(
        initialValue = null
    )

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Dias ativos",
                dias.size.toString(),
                Icons.Outlined.CalendarMonth
            ),

            IndicadorEvolucao(
                "Treinos concluídos",
                concluidos.size.toString(),
                Icons.Outlined.CheckCircle
            ),

            IndicadorEvolucao(
                "Melhor sequência",
                "${maiorSequencia(dias.keys)} dias",
                Icons.Outlined.LocalFireDepartment
            ),

            IndicadorEvolucao(
                "Treinos parciais",
                parciais.toString(),
                Icons.Outlined.Timelapse
            )
        )
    )

    meta?.let { resumo ->

        CardApp {

            Text(
                "Meta desta semana",

                style = MaterialTheme.typography.titleMedium,

                color = TextoPrincipal
            )

            Spacer(Modifier.height(12.dp))

            Text(

                text = resumo.objetivo?.let {
                    "${resumo.diasTreinados} de $it dias"
                } ?: "${resumo.diasTreinados} dias ativos",

                style = MaterialTheme.typography.headlineSmall,

                color = RoxoPrincipal,

                fontWeight = FontWeight.Bold
            )

            resumo.objetivo?.let {

                Spacer(Modifier.height(14.dp))

                ProgressoSemanal(
                    diasTreinados = resumo.diasTreinados,
                    objetivo = it
                )
            }
        }
    }

    CalendarioEvolucao(
        frequencia = dias,
        inicio = inicio,
        fim = fim
    )

    val modalidades = concluidos
        .groupingBy { it.modalidade }
        .eachCount()
        .map {
            it.key to it.value.toDouble()
        }
        .sortedByDescending {
            it.second
        }

    RankingEvolucao(
        titulo = "Treinos por modalidade",
        dados = modalidades,
        unidade = "treinos"
    )

    val diasSemana = listOf(
        "Segunda-feira",
        "Terça-feira",
        "Quarta-feira",
        "Quinta-feira",
        "Sexta-feira",
        "Sábado",
        "Domingo"
    )

    RankingEvolucao(

        titulo = "Frequência por dia da semana",

        dados = diasSemana.mapIndexed { indice, nome ->

            nome to dias.keys.count {

                it.dayOfWeek.value == indice + 1

            }.toDouble()
        },

        unidade = "dias"
    )

    NotaEstatistica(
        "A frequência considera dias com pelo menos " +
                "um treino concluído. A sequência considera " +
                "dias consecutivos dentro do período selecionado."
    )
}

// ============================================
// MUSCULAÇÃO
// ============================================

@Composable
private fun EstatisticasMusculacao(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val series = observarListaEvolucao(
        remember {
            container.database
                .painelEstatisticaDao()
                .listarSeries(inicio, fim)
        }
    )

    val musculos = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarEstatisticasMusculares(
                    inicio,
                    fim
                )
        }
    )

    if (series.isEmpty()) {

        SemEstatisticas(
            "Nenhuma série efetiva registrada."
        )

        return
    }

    val repeticoes = series.sumOf {
        it.reps?.toLong() ?: 0L
    }

    val volume = series.mapNotNull { serie ->

        val peso = serie.kg
        val reps = serie.reps

        if (peso != null && reps != null) {
            peso * reps
        } else {
            null
        }
    }

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Séries efetivas",
                series.size.toString(),
                Icons.Outlined.FitnessCenter
            ),

            IndicadorEvolucao(
                "Repetições informadas",
                repeticoes.toString(),
                Icons.Outlined.Repeat
            ),

            IndicadorEvolucao(
                "Exercícios diferentes",
                series.map {
                    it.exercicio
                }.distinct().size.toString(),
                Icons.Outlined.FormatListBulleted
            ),

            IndicadorEvolucao(
                "Volume registrado",
                if (volume.isEmpty()) {
                    "—"
                } else {
                    "${numeroEvolucao(volume.sum())} kg"
                },
                Icons.Outlined.BarChart
            )
        )
    )

    NotaEstatistica(
        "O volume soma a carga registrada multiplicada " +
                "pelas repetições de cada série. Para halteres, " +
                "utiliza o peso por halter informado no cadastro."
    )

    val exercicios = series
        .groupBy { it.exercicio }
        .mapValues {
            it.value.last().nome
        }

    var exercicioId by remember {
        mutableStateOf<Long?>(null)
    }

    val escolhido = exercicioId
        ?.takeIf { it in exercicios }
        ?: exercicios.keys.first()

    val opcoes = exercicios.map { (id, nome) ->

        val repetido = exercicios.values.count {
            it == nome
        } > 1

        id to if (repetido) {
            "$nome (#$id)"
        } else {
            nome
        }
    }

    SeletorEvolucao(

        titulo = "Escolher exercício",

        selecionado = opcoes.first {
            it.first == escolhido
        }.second,

        opcoes = opcoes.map {
            it.second
        }.sorted(),

        alterar = { nome ->

            exercicioId = opcoes.first {
                it.second == nome
            }.first
        }
    )

    val filtradas = series.filter {
        it.exercicio == escolhido
    }

    val porDia = filtradas.groupBy {
        it.dia
    }.toSortedMap()

    val recorde = filtradas
        .mapNotNull { it.kg }
        .maxOrNull()

    val unidade = if (
        filtradas.first().tipo == "POR_HALTER"
    ) {
        "kg/halter"
    } else {
        "kg"
    }

    CardApp {

        Text(
            "Maior carga no período",

            color = TextoSecundario
        )

        Spacer(Modifier.height(8.dp))

        Text(
            comUnidade(recorde, unidade),

            style = MaterialTheme.typography.headlineMedium,

            fontWeight = FontWeight.Bold,

            color = RoxoPrincipal
        )
    }

    GraficoBarrasEvolucao(

        titulo = "Evolução da carga máxima",

        pontos = porDia.mapNotNull { (data, lista) ->

            lista.mapNotNull { it.kg }
                .maxOrNull()
                ?.let {
                    pontoData(data, it)
                }
        },

        unidade = unidade
    )

    GraficoBarrasEvolucao(

        titulo = "Repetições por dia",

        pontos = porDia.mapNotNull { (data, lista) ->

            val valores = lista.mapNotNull {
                it.reps
            }

            if (valores.isEmpty()) {
                null
            } else {
                pontoData(
                    data,
                    valores.sum().toDouble()
                )
            }
        },

        unidade = "rep."
    )

    RankingEvolucao(

        titulo = "Músculos mais trabalhados",

        dados = musculos.map {

            it.nome to it.quantidadeSeries.toDouble()
        },

        unidade = "séries"
    )

    NotaEstatistica(
        "São consideradas séries efetivas concluídas, " +
                "inclusive em treinos parciais. O ranking utiliza " +
                "os grupos musculares principais de cada exercício."
    )
}

// ============================================
// CORRIDA
// ============================================

@Composable
private fun EstatisticasCorrida(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val corridas = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarEvolucaoCorrida(
                    inicio,
                    fim
                )
        }
    )

    if (corridas.isEmpty()) {

        SemEstatisticas("Nenhuma corrida registrada.")

        return
    }

    val tempo = corridas.sumOf {
        it.tempoTotal
    }

    val correndo = corridas.sumOf {
        it.tempoCorrendo
    }

    val comDistancia = corridas.filter {
        (it.distanciaMetros ?: 0.0) > 0 &&
                it.tempoTotal > 0
    }

    val distancia = comDistancia.sumOf {
        it.distanciaMetros ?: 0.0
    }

    val tempoComDistancia = comDistancia.sumOf {
        it.tempoTotal
    }

    val velocidade = if (tempoComDistancia > 0) {

        distancia / tempoComDistancia * 3.6

    } else {

        null
    }

    val pace = if (distancia > 0) {

        tempoComDistancia / (distancia / 1000)

    } else {

        null
    }

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Corridas",
                corridas.size.toString(),
                Icons.Outlined.DirectionsRun
            ),

            IndicadorEvolucao(
                "Distância registrada",
                if (comDistancia.isEmpty()) {
                    "—"
                } else {
                    "${numeroEvolucao(distancia / 1000)} km"
                },
                Icons.Outlined.Route
            ),

            IndicadorEvolucao(
                "Tempo total",
                tempoEvolucao(tempo),
                Icons.Outlined.Schedule
            ),

            IndicadorEvolucao(
                "Tempo correndo",
                tempoEvolucao(correndo),
                Icons.Outlined.DirectionsRun
            ),

            IndicadorEvolucao(
                "Velocidade média",
                comUnidade(velocidade, "km/h"),
                Icons.Outlined.Speed
            ),

            IndicadorEvolucao(
                "Pace médio (min/km)",
                paceTexto(pace),
                Icons.Outlined.Timer
            )
        )
    )

    if (tempo > 0) {

        val percentual = correndo.toDouble() /
                tempo * 100

        RankingEvolucao(

            titulo = "Distribuição do tempo",

            dados = listOf(
                "Correndo" to percentual,
                "Demais etapas" to (100 - percentual)
            ),

            unidade = "%",

            limite = 100.0
        )
    }

    GraficoBarrasEvolucao(

        titulo = "Tempo correndo por registro",

        pontos = corridas.map {

            pontoData(
                it.data,
                it.tempoCorrendo / 60.0
            )
        },

        unidade = "min"
    )

    GraficoBarrasEvolucao(

        titulo = "Maior intervalo de corrida",

        pontos = corridas.mapNotNull { corrida ->

            corrida.maiorIntervalo?.let {

                pontoData(
                    corrida.data,
                    it / 60.0
                )
            }
        },

        unidade = "min"
    )

    GraficoBarrasEvolucao(

        titulo = "Distância por registro",

        pontos = corridas.mapNotNull { corrida ->

            corrida.distanciaMetros?.let {

                pontoData(
                    corrida.data,
                    it / 1000
                )
            }
        },

        unidade = "km"
    )

    GraficoBarrasEvolucao(

        titulo = "Esforço respiratório",

        pontos = corridas.mapNotNull { corrida ->

            corrida.esforcoRespiratorio?.let {

                pontoData(
                    corrida.data,
                    it.toDouble()
                )
            }
        },

        unidade = "/10",

        limite = 10.0
    )

    NotaEstatistica(
        "Velocidade e pace consideram a sessão completa, " +
                "incluindo as caminhadas. Foram utilizados " +
                "${comDistancia.size} registros com distância e tempo."
    )
}

// ============================================
// YOGA
// ============================================

@Composable
private fun EstatisticasYoga(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val praticas = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarEvolucaoYoga(
                    inicio,
                    fim
                )
        }
    )

    val posturas = observarListaEvolucao(
        remember {
            container.database
                .painelEstatisticaDao()
                .listarPosturas(
                    inicio,
                    fim
                )
        }
    )

    if (praticas.isEmpty()) {

        SemEstatisticas(
            "Nenhuma prática de yoga registrada."
        )

        return
    }

    val flexibilidade = praticas
        .mapNotNull {
            it.flexibilidade?.toDouble()
        }
        .mediaSegura()

    val equilibrio = praticas
        .mapNotNull {
            it.equilibrio?.toDouble()
        }
        .mediaSegura()

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Práticas",
                praticas.size.toString(),
                Icons.Outlined.SelfImprovement
            ),

            IndicadorEvolucao(
                "Posturas realizadas",
                praticas.sumOf {
                    it.posturasConcluidas
                }.toString(),
                Icons.Outlined.CheckCircle
            ),

            IndicadorEvolucao(
                "Flexibilidade média",
                comUnidade(flexibilidade, "/10"),
                Icons.Outlined.AccessibilityNew
            ),

            IndicadorEvolucao(
                "Equilíbrio médio",
                comUnidade(equilibrio, "/10"),
                Icons.Outlined.Balance
            )
        )
    )

    GraficoBarrasEvolucao(

        titulo = "Posturas por prática",

        pontos = praticas.map {

            pontoData(
                it.data,
                it.posturasConcluidas.toDouble()
            )
        }
    )

    val indicadores = listOf(
        "Flexibilidade",
        "Equilíbrio",
        "Concentração",
        "Relaxamento"
    )

    var indicador by remember {
        mutableStateOf("Flexibilidade")
    }

    SeletorEvolucao(

        titulo = "Indicador da prática",

        selecionado = indicador,

        opcoes = indicadores,

        alterar = {
            indicador = it
        }
    )

    GraficoBarrasEvolucao(

        titulo = indicador,

        pontos = praticas.mapNotNull { pratica ->

            val valor = when (indicador) {

                "Flexibilidade" -> pratica.flexibilidade

                "Equilíbrio" -> pratica.equilibrio

                "Concentração" -> pratica.concentracao

                else -> pratica.relaxamento
            }

            valor?.let {

                pontoData(
                    pratica.data,
                    it.toDouble()
                )
            }
        },

        unidade = "/10",

        limite = 10.0
    )

    val dificuldades = posturas
        .groupBy {
            it.nome
        }
        .mapNotNull { (nome, lista) ->

            lista.mapNotNull {
                it.dificuldade?.toDouble()
            }
                .mediaSegura()
                ?.let {
                    nome to it
                }
        }
        .sortedByDescending {
            it.second
        }

    RankingEvolucao(

        titulo = "Posturas com maior dificuldade média",

        dados = dificuldades.take(10),

        unidade = "/10",

        limite = 10.0
    )

    val desconfortos = posturas
        .groupBy {
            it.nome
        }
        .mapNotNull { (nome, lista) ->

            lista.mapNotNull {
                it.desconforto?.toDouble()
            }
                .mediaSegura()
                ?.let {
                    nome to it
                }
        }
        .sortedByDescending {
            it.second
        }

    RankingEvolucao(

        titulo = "Desconforto médio por postura",

        dados = desconfortos.take(10),

        unidade = "/10",

        limite = 10.0
    )
}

// ============================================
// CORPO
// ============================================

@Composable
private fun EstatisticasCorpo(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate,
    abrir: () -> Unit
) {

    val medidas = observarListaEvolucao(
        remember {
            container.progressoRepository
                .listarMedidasPorPeriodo(
                    inicio,
                    fim
                )
        }
    )

    BotaoPrincipal(

        texto = "Registrar e comparar medidas",

        icone = Icons.Outlined.Straighten,

        onClick = abrir
    )

    if (medidas.isEmpty()) {

        SemEstatisticas(
            "Nenhuma medida corporal neste período."
        )

        return
    }

    var tipo by remember {
        mutableStateOf(TipoMedida.PESO)
    }

    SeletorEvolucao(

        titulo = "Medida corporal",

        selecionado = tipo.titulo,

        opcoes = TipoMedida.entries.map {
            it.titulo
        },

        alterar = { nome ->

            tipo = TipoMedida.entries.first {
                it.titulo == nome
            }
        }
    )

    val pontos = medidas.mapNotNull { medida ->

        tipo.obterValor(medida)?.let {

            pontoData(
                medida.data,
                it
            )
        }
    }

    val inicial = pontos.firstOrNull()?.valor
    val atual = pontos.lastOrNull()?.valor

    val variacao = if (
        pontos.size >= 2 &&
        inicial != null &&
        atual != null
    ) {

        atual - inicial

    } else {

        null
    }

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Primeiro valor",
                comUnidade(inicial, tipo.unidade),
                Icons.Outlined.Flag
            ),

            IndicadorEvolucao(
                "Último valor",
                comUnidade(atual, tipo.unidade),
                Icons.Outlined.Straighten
            ),

            IndicadorEvolucao(
                "Variação",
                comUnidade(variacao, tipo.unidade),
                Icons.Outlined.CompareArrows
            ),

            IndicadorEvolucao(
                "Avaliações",
                pontos.size.toString(),
                Icons.Outlined.CalendarMonth
            )
        )
    )

    GraficoBarrasEvolucao(

        titulo = "Evolução de ${tipo.titulo.lowercase()}",

        pontos = pontos,

        unidade = tipo.unidade
    )
}

// ============================================
// RECUPERAÇÃO MUSCULAR
// ============================================

@Composable
private fun EstatisticasRecuperacao(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val historico = observarListaEvolucao(
        remember {
            container.database
                .recuperacaoDao()
                .listarHistorico()
        }
    )

    val registros = historico.filter {
        it.data in inicio..fim
    }

    if (registros.isEmpty()) {

        SemEstatisticas(
            "Registre sua recuperação muscular no Diário."
        )

        return
    }

    val media = registros
        .map {
            it.intensidade.toDouble()
        }
        .average()

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Avaliações musculares",
                registros.size.toString(),
                Icons.Outlined.MonitorHeart
            ),

            IndicadorEvolucao(
                "Dor média",
                comUnidade(media, "/10"),
                Icons.Outlined.FavoriteBorder
            ),

            IndicadorEvolucao(
                "Maior intensidade",
                "${registros.maxOf { it.intensidade }}/10",
                Icons.Outlined.TrendingUp
            ),

            IndicadorEvolucao(
                "Registros sem dor",
                registros.count {
                    it.intensidade == 0
                }.toString(),
                Icons.Outlined.CheckCircle
            )
        )
    )

    val musculos = registros.map {
        it.musculo
    }.distinct().sorted()

    var escolhido by remember {
        mutableStateOf("Todos")
    }

    val selecionado = if (escolhido in musculos) {
        escolhido
    } else {
        "Todos"
    }

    SeletorEvolucao(

        titulo = "Grupo muscular",

        selecionado = selecionado,

        opcoes = listOf("Todos") + musculos,

        alterar = {
            escolhido = it
        }
    )

    val filtrados = registros.filter {

        selecionado == "Todos" ||
                it.musculo == selecionado
    }

    val porDia = (1..3).mapNotNull { dia ->

        val valores = filtrados.filter {

            ChronoUnit.DAYS.between(
                it.diaTreino,
                it.data
            ) == dia.toLong()
        }

        if (valores.isEmpty()) {

            null

        } else {

            PontoEvolucao(

                rotulo = "D+$dia",

                valor = valores.map {
                    it.intensidade
                }.average(),

                detalhe =
                    "D+$dia · ${valores.size} avaliações"
            )
        }
    }

    GraficoBarrasEvolucao(

        titulo = "Dor média após o treino",

        pontos = porDia,

        unidade = "/10",

        limite = 10.0
    )

    GraficoBarrasEvolucao(

        titulo = "Evolução da dor por data",

        pontos = filtrados
            .groupBy { it.data }
            .toSortedMap()
            .map { (data, lista) ->

                pontoData(
                    data,
                    lista.map {
                        it.intensidade
                    }.average()
                )
            },

        unidade = "/10",

        limite = 10.0
    )

    RankingEvolucao(

        titulo = "Dor média por músculo",

        dados = registros
            .groupBy { it.musculo }
            .map { (nome, lista) ->

                nome to lista.map {
                    it.intensidade
                }.average()
            }
            .sortedByDescending {
                it.second
            },

        unidade = "/10",

        limite = 10.0
    )

    NotaEstatistica(
        "O período considera a data da avaliação. " +
                "Dias não preenchidos ficam fora da média. " +
                "Avaliações de intensidade zero são incluídas. " +
                "Os grupos de D+1, D+2 e D+3 podem ter " +
                "quantidades diferentes de registros."
    )
}

// ============================================
// BEM-ESTAR
// ============================================

@Composable
private fun EstatisticasBemEstar(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val diarios = observarListaEvolucao(
        remember {
            container.saudeRepository
                .listarDiariosPorPeriodo(
                    inicio,
                    fim
                )
        }
    ).sortedBy { it.data }

    val sono = diarios.mapNotNull {
        it.sonoMinutos?.toDouble()
    }.mediaSegura()

    val qualidade = diarios.mapNotNull {
        it.qualidadeSono?.toDouble()
    }.mediaSegura()

    val disposicao = diarios.mapNotNull {
        it.disposicao?.toDouble()
    }.mediaSegura()

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Sono médio",
                sono?.let {
                    tempoEvolucao(
                        it.roundToLong() * 60
                    )
                } ?: "—",
                Icons.Outlined.Bedtime
            ),

            IndicadorEvolucao(
                "Qualidade do sono",
                comUnidade(qualidade, "/10"),
                Icons.Outlined.NightsStay
            ),

            IndicadorEvolucao(
                "Disposição média",
                comUnidade(disposicao, "/10"),
                Icons.Outlined.Bolt
            ),

            IndicadorEvolucao(
                "Dias de descanso registrados",
                diarios.count {
                    it.motivoDescanso != null
                }.toString(),
                Icons.Outlined.Spa
            )
        )
    )

    val opcoes = listOf(
        "Horas de sono",
        "Qualidade do sono",
        "Humor",
        "Motivação",
        "Disposição",
        "Cansaço",
        "Estresse"
    )

    var escolhido by remember {
        mutableStateOf("Horas de sono")
    }

    SeletorEvolucao(

        titulo = "Indicador de bem-estar",

        selecionado = escolhido,

        opcoes = opcoes,

        alterar = {
            escolhido = it
        }
    )

    GraficoBarrasEvolucao(

        titulo = escolhido,

        pontos = diarios.mapNotNull { diario ->

            val valor = when (escolhido) {

                "Horas de sono" ->
                    diario.sonoMinutos?.div(60.0)

                "Qualidade do sono" ->
                    diario.qualidadeSono?.toDouble()

                "Humor" ->
                    diario.humor?.toDouble()

                "Motivação" ->
                    diario.motivacao?.toDouble()

                "Disposição" ->
                    diario.disposicao?.toDouble()

                "Cansaço" ->
                    diario.cansaco?.toDouble()

                else ->
                    diario.estresse?.toDouble()
            }

            valor?.let {
                pontoData(diario.data, it)
            }
        },

        unidade = if (escolhido == "Horas de sono") {
            "h"
        } else {
            "/10"
        },

        limite = if (escolhido == "Horas de sono") {
            null
        } else {
            10.0
        }
    )

    val medias = listOf(

        "Humor" to diarios.mapNotNull {
            it.humor?.toDouble()
        }.mediaSegura(),

        "Motivação" to diarios.mapNotNull {
            it.motivacao?.toDouble()
        }.mediaSegura(),

        "Disposição" to disposicao,

        "Cansaço" to diarios.mapNotNull {
            it.cansaco?.toDouble()
        }.mediaSegura(),

        "Estresse" to diarios.mapNotNull {
            it.estresse?.toDouble()
        }.mediaSegura()
    )

    RankingEvolucao(

        titulo = "Médias do período",

        dados = medias.mapNotNull { (nome, valor) ->

            valor?.let {
                nome to it
            }
        },

        unidade = "/10",

        limite = 10.0
    )

    RankingEvolucao(

        titulo = "Motivos de descanso",

        dados = diarios.mapNotNull {
            it.motivoDescanso
        }
            .groupingBy { it }
            .eachCount()
            .map {
                it.key to it.value.toDouble()
            }
            .sortedByDescending {
                it.second
            },

        unidade = "dias"
    )
}

// ============================================
// RESPIRAÇÃO
// ============================================

@Composable
private fun EstatisticasRespiracao(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val dados = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarEstatisticasRespiratorias(
                    inicio,
                    fim
                )
        }
    )

    val registros = observarListaEvolucao(
        remember {
            container.database.respiratorioDao()
                .listarRegistrosPorPeriodo(
                    inicio,
                    fim
                )
        }
    )

    if (dados.isEmpty()) {

        SemEstatisticas(
            "Nenhum registro respiratório neste período."
        )

        return
    }

    val recuperacao = registros.mapNotNull {
        it.recuperacaoMinutos?.toDouble()
    }.mediaSegura()

    GradeIndicadoresEvolucao(

        listOf(

            IndicadorEvolucao(
                "Dias registrados",
                dados.size.toString(),
                Icons.Outlined.CalendarMonth
            ),

            IndicadorEvolucao(
                "Dias com sintomas",
                dados.count {
                    it.teveSintomas == 1
                }.toString(),
                Icons.Outlined.Air
            ),

            IndicadorEvolucao(
                "Dias com bombinha",
                dados.count {
                    it.usoBombinha == 1
                }.toString(),
                Icons.Outlined.Medication
            ),

            IndicadorEvolucao(
                "Recuperação média",
                comUnidade(recuperacao, "min"),
                Icons.Outlined.Schedule
            )
        )
    )

    GraficoBarrasEvolucao(

        titulo = "Intensidade máxima por dia",

        pontos = dados.mapNotNull { registro ->

            registro.intensidadeMaxima?.let {

                pontoData(
                    registro.data,
                    it.toDouble()
                )
            }
        },

        unidade = "/10",

        limite = 10.0
    )

    RankingEvolucao(

        titulo = "Sintomas registrados",

        dados = listOf(

            "Falta de ar" to registros.count {
                it.faltaDeAr == true
            }.toDouble(),

            "Chiado" to registros.count {
                it.chiado == true
            }.toDouble(),

            "Tosse" to registros.count {
                it.tosse == true
            }.toDouble(),

            "Aperto no peito" to registros.count {
                it.apertoNoPeito == true
            }.toDouble()
        ),

        unidade = "registros"
    )

    val momentos = mapOf(

        "ANTES" to "Antes do treino",

        "DURANTE" to "Durante o treino",

        "APOS" to "Após o treino",

        "FORA_TREINO" to "Fora do treino"
    )

    RankingEvolucao(

        titulo = "Quando houve sintomas",

        dados = momentos.map { (codigo, titulo) ->

            titulo to registros.count {

                it.momento == codigo && (

                        it.faltaDeAr == true ||
                                it.chiado == true ||
                                it.tosse == true ||
                                it.apertoNoPeito == true ||
                                (it.intensidadeSintomas ?: 0) > 0
                        )

            }.toDouble()
        },

        unidade = "registros"
    )

    NotaEstatistica(
        "Os indicadores usam apenas informações registradas. " +
                "A ausência de registro em um dia não significa " +
                "ausência de sintomas."
    )
}

// ============================================
// CORRELAÇÕES
// ============================================

private fun correlacaoPearson(
    pares: List<Pair<Double, Double>>
): Double? {

    if (pares.size < 5) return null

    val mediaX = pares.map {
        it.first
    }.average()

    val mediaY = pares.map {
        it.second
    }.average()

    var numerador = 0.0

    var somaX = 0.0

    var somaY = 0.0

    pares.forEach { (x, y) ->

        val dx = x - mediaX

        val dy = y - mediaY

        numerador += dx * dy

        somaX += dx * dx

        somaY += dy * dy
    }

    val denominador = sqrt(
        somaX * somaY
    )

    if (denominador <= 0.0) {
        return null
    }

    return (numerador / denominador)
        .coerceIn(-1.0, 1.0)
}

@Composable
private fun EstatisticasCorrelacoes(
    container: AppContainer,
    inicio: LocalDate,
    fim: LocalDate
) {

    val diarios = observarListaEvolucao(
        remember {
            container.saudeRepository
                .listarDiariosPorPeriodo(
                    inicio,
                    fim
                )
        }
    )

    val corridas = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarEvolucaoCorrida(
                    inicio,
                    fim
                )
        }
    )

    val treinos = observarListaEvolucao(
        remember {
            container.estatisticaRepository
                .buscarSaudeDesempenho(
                    inicio,
                    fim
                )
        }
    )

    val recuperacao = observarListaEvolucao(
        remember {
            container.database
                .recuperacaoDao()
                .listarHistorico()
        }
    )

    CardApp(
        corFundo = LilasPrincipal
    ) {

        Text(
            "Relações entre indicadores",

            style = MaterialTheme.typography.titleMedium,

            color = RoxoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "O coeficiente de Pearson varia de −1 a +1. " +
                    "Valores positivos indicam que os indicadores " +
                    "tendem a aumentar juntos. Valores negativos " +
                    "indicam movimentos em sentidos opostos.",

            color = TextoPrincipal,

            style = MaterialTheme.typography.bodyMedium
        )
    }

    CardCorrelacao(

        titulo = "Sono × disposição",

        descricao =
            "Horas dormidas e disposição registrada no mesmo dia.",

        pares = diarios.mapNotNull { diario ->

            val sono = diario.sonoMinutos
            val disposicao = diario.disposicao

            if (sono != null && disposicao != null) {

                sono / 60.0 to disposicao.toDouble()

            } else null
        }
    )

    CardCorrelacao(

        titulo = "Sono × cansaço",

        descricao =
            "Horas dormidas e nível de cansaço.",

        pares = diarios.mapNotNull { diario ->

            val sono = diario.sonoMinutos
            val cansaco = diario.cansaco

            if (sono != null && cansaco != null) {

                sono / 60.0 to cansaco.toDouble()

            } else null
        }
    )

    CardCorrelacao(

        titulo = "Estresse × humor",

        descricao =
            "Estresse e humor avaliados no mesmo dia.",

        pares = diarios.mapNotNull { diario ->

            val estresse = diario.estresse
            val humor = diario.humor

            if (estresse != null && humor != null) {

                estresse.toDouble() to humor.toDouble()

            } else null
        }
    )

    CardCorrelacao(

        titulo = "Corrida × esforço respiratório",

        descricao =
            "Minutos correndo e esforço respiratório de cada corrida.",

        pares = corridas.mapNotNull { corrida ->

            corrida.esforcoRespiratorio?.let {

                corrida.tempoCorrendo / 60.0 to
                        it.toDouble()
            }
        }
    )

    CardCorrelacao(

        titulo = "Sono × esforço físico",

        descricao =
            "Sono e esforço das sessões com avaliação geral de treino.",

        pares = treinos.mapNotNull { treino ->

            val sono = treino.sonoMinutos
            val esforco = treino.esforcoFisico

            if (sono != null && esforco != null) {

                sono / 60.0 to esforco.toDouble()

            } else null
        }
    )

    val dorD1 = recuperacao
        .filter {

            it.sessaoId != null &&
                    it.data == it.diaTreino.plusDays(1)
        }
        .groupBy {
            it.sessaoId
        }
        .mapValues { (_, lista) ->

            lista.map {
                it.intensidade
            }.average()
        }

    CardCorrelacao(

        titulo = "Esforço físico × dor no dia seguinte",

        descricao =
            "Esforço geral do treino e média dos músculos " +
                    "avaliados no primeiro dia após a sessão.",

        pares = treinos.mapNotNull { treino ->

            val esforco = treino.esforcoFisico

            val dor = dorD1[treino.sessaoId]

            if (esforco != null && dor != null) {

                esforco.toDouble() to dor

            } else null
        }
    )

    NotaEstatistica(
        "As correlações são exploratórias e não demonstram " +
                "causa e efeito. Poucas observações podem produzir " +
                "resultados instáveis. Avaliações ausentes são " +
                "excluídas de cada análise."
    )
}

@Composable
private fun CardCorrelacao(
    titulo: String,
    descricao: String,
    pares: List<Pair<Double, Double>>
) {

    val resultado = correlacaoPearson(pares)

    CardApp {

        Text(
            titulo,

            style = MaterialTheme.typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            descricao,

            style = MaterialTheme.typography.bodySmall,

            color = TextoSecundario
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (resultado == null) {

                "—"

            } else {

                "r = " + String.format(
                    Locale.forLanguageTag("pt-BR"),
                    "%+.3f",
                    resultado
                )
            },

            color = RoxoPrincipal,

            style = MaterialTheme.typography.headlineSmall,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "${pares.size} observações pareadas",

            color = TextoSecundario,

            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(12.dp))

        if (resultado != null) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text("−1", color = TextoSecundario)

                Text("0", color = TextoSecundario)

                Text("+1", color = TextoSecundario)
            }

            Slider(

                value = resultado.toFloat(),

                onValueChange = {},

                enabled = false,

                valueRange = -1f..1f,

                colors = SliderDefaults.colors(
                    disabledThumbColor = RoxoPrincipal,
                    disabledActiveTrackColor = RoxoMedio,
                    disabledInactiveTrackColor = LilasPrincipal
                )
            )

        } else {

            Text(

                text = if (pares.size < 5) {

                    "Aguardando mais registros. " +
                            "O aplicativo exibe o cálculo a partir " +
                            "de cinco pares de dados."

                } else {

                    "Ainda não há variação suficiente " +
                            "nos indicadores para calcular a correlação."
                },

                color = RoxoPrincipal,

                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// ============================================
// COMPONENTES AUXILIARES
// ============================================

@Composable
private fun SemEstatisticas(
    descricao: String
) {

    EstadoVazio(
        titulo = "Ainda não temos dados",
        descricao = descricao,
        icone = Icons.Outlined.BarChart
    )
}

@Composable
private fun NotaEstatistica(
    texto: String
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCampo,

        color = LilasPrincipal.copy(
            alpha = 0.55f
        )
    ) {

        Row(

            modifier = Modifier.padding(14.dp),

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Icon(
                Icons.Outlined.Info,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(19.dp)
            )

            Text(
                texto,

                color = TextoSecundario,

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}