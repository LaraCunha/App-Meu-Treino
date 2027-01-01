package com.example.meutreino.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.entity.ExercicioRealizado
import com.example.meutreino.data.local.entity.SerieRealizada
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.TreinoViewModel

import kotlinx.coroutines.CancellationException

import java.math.BigDecimal
import kotlin.math.roundToInt

// ============================================
// FORMATAÇÃO DE CARGAS
// ============================================

private fun formatarCargaTreino(
    valor: Double
): String {

    return BigDecimal.valueOf(valor)
        .stripTrailingZeros()
        .toPlainString()
        .replace(".", ",")
}

// ============================================
// IDENTIFICAÇÃO DA SÉRIE
// ============================================

private fun identificarSerie(
    serie: SerieRealizada
): String {

    val lado = when (serie.lado) {

        "DIREITO" -> "D"

        "ESQUERDO" -> "E"

        else -> ""
    }

    return "${serie.numeroSerie}$lado"
}

// ============================================
// RESUMO DE UMA SÉRIE
// ============================================

private fun resumoSerieTreino(
    serie: SerieRealizada
): String {

    val carga = serie.cargaKg

    val repeticoes = serie.repeticoes

    val duracao = serie.duracaoSegundos

    return when {

        carga != null && repeticoes != null ->
            "${formatarCargaTreino(carga)} kg × $repeticoes reps"

        repeticoes != null ->
            "$repeticoes reps"

        carga != null ->
            "${formatarCargaTreino(carga)} kg"

        duracao != null ->
            "$duracao s"

        else ->
            "Sem valores registrados"
    }
}

// ============================================
// CARD DO EXERCÍCIO
// ============================================

@Composable
fun ExercicioTreinoCard(
    exercicio: ExercicioRealizado,
    vm: TreinoViewModel
) {

    var expandido by rememberSaveable(exercicio.id) {
        mutableStateOf(false)
    }

    var observacoes by rememberSaveable(exercicio.id) {
        mutableStateOf(exercicio.observacoes.orEmpty())
    }

    var esforco by rememberSaveable(exercicio.id) {
        mutableStateOf(exercicio.esforco)
    }

    // ========================================
    // SÉRIES ATUAIS
    // ========================================

    val fluxoSeries = remember(exercicio.id) {
        vm.listarSeries(exercicio.id)
    }

    val series by fluxoSeries.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    // ========================================
    // HISTÓRICO DO EXERCÍCIO
    // ========================================

    var anteriores by remember(exercicio.id) {

        mutableStateOf<List<SerieRealizada>>(
            emptyList()
        )
    }

    var execucaoAnterior by remember(exercicio.id) {

        mutableStateOf<ExercicioRealizado?>(null)
    }

    var historicoCarregado by remember(exercicio.id) {

        mutableStateOf(false)
    }

    var erroHistorico by remember(exercicio.id) {

        mutableStateOf(false)
    }

    var tentativaHistorico by remember(exercicio.id) {

        mutableIntStateOf(0)
    }

    val editavel =
        !exercicio.concluido && !vm.finalizando

    val realizadas = series.count {
        it.concluida
    }

    // ========================================
    // CONSULTAR ÚLTIMO TREINO
    // ========================================

    LaunchedEffect(
        expandido,
        exercicio.id,
        tentativaHistorico
    ) {

        if (expandido && !historicoCarregado) {

            try {

                erroHistorico = false

                val anterior = vm.buscarExecucaoAnterior(
                    exercicio.exercicioId
                )

                val seriesAnteriores =
                    vm.buscarSeriesAnteriores(
                        exercicio.exercicioId
                    )

                execucaoAnterior = anterior

                anteriores = seriesAnteriores.filter {

                    it.concluida &&
                            it.exercicioRealizadoId == anterior?.id
                }

                historicoCarregado = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erroHistorico = true
            }
        }
    }

    LaunchedEffect(exercicio.concluido) {

        if (exercicio.concluido) {
            expandido = false
        }
    }

    // ========================================
    // ANIMAÇÕES
    // ========================================

    val fundoCard by animateColorAsState(

        targetValue = if (exercicio.concluido) {
            VerdeSucessoClaro.copy(alpha = 0.55f)
        } else {
            FundoCard
        },

        animationSpec = tween(250),

        label = "Fundo do exercício"
    )

    val rotacao by animateFloatAsState(

        targetValue = if (expandido) {
            180f
        } else {
            0f
        },

        animationSpec = tween(250),

        label = "Seta do exercício"
    )

    // ========================================
    // CARD PRINCIPAL
    // ========================================

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = fundoCard
        ),

        border = BorderStroke(

            width = if (expandido) {
                1.5.dp
            } else {
                1.dp
            },

            color = when {

                exercicio.concluido ->
                    VerdeSucesso.copy(alpha = 0.3f)

                expandido ->
                    RoxoClaro

                else ->
                    LilasBorda
            }
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )

    ) {

        // CABEÇALHO DO EXERCÍCIO

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expandido = !expandido
                }
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                color = if (exercicio.concluido) {
                    VerdePastel
                } else {
                    MusculacaoFundo
                },

                shape = FormatoIcone

            ) {

                Box(

                    modifier = Modifier.size(46.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        imageVector = if (exercicio.concluido) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.FitnessCenter
                        },

                        contentDescription = if (
                            exercicio.concluido
                        ) {
                            "Concluído"
                        } else {
                            "Pendente"
                        },

                        tint = if (exercicio.concluido) {
                            VerdeSucesso
                        } else {
                            MusculacaoIcone
                        },

                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = exercicio.nomeExercicio,

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                val planejamento =
                    montarPlanejamento(exercicio)

                if (planejamento.isNotBlank()) {

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = planejamento,

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = TextoSecundario
                    )
                }

                if (exercicio.concluido) {

                    Spacer(Modifier.height(5.dp))

                    Text(

                        text = "Exercício concluído",

                        style = MaterialTheme.typography
                            .labelSmall,

                        color = VerdeSucesso
                    )

                } else if (realizadas > 0) {

                    Spacer(Modifier.height(6.dp))

                    Text(

                        text = if (exercicio.unilateral) {

                            "$realizadas de ${series.size} registros"

                        } else {

                            "$realizadas de ${series.size} séries"
                        },

                        style = MaterialTheme.typography
                            .labelSmall,

                        color = RoxoPrincipal
                    )

                    Spacer(Modifier.height(5.dp))

                    LinearProgressIndicator(

                        progress = {

                            if (series.isEmpty()) {
                                0f
                            } else {
                                realizadas.toFloat() / series.size
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp),

                        color = RoxoPrincipal,

                        trackColor = LilasPrincipal
                    )
                }
            }

            Icon(

                imageVector = Icons.Outlined.ExpandMore,

                contentDescription = if (expandido) {
                    "Recolher exercício"
                } else {
                    "Expandir exercício"
                },

                tint = TextoSecundario,

                modifier = Modifier.rotate(rotacao)
            )
        }

        // ====================================
        // DETALHES DO EXERCÍCIO
        // ====================================

        AnimatedVisibility(
            visible = expandido
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 16.dp)

            ) {

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(14.dp))

                // HISTÓRICO

                HistoricoExercicioCard(

                    carregado = historicoCarregado,

                    erro = erroHistorico,

                    anteriores = anteriores,

                    execucaoAnterior = execucaoAnterior,

                    aoTentarNovamente = {
                        tentativaHistorico++
                    }
                )

                Spacer(Modifier.height(18.dp))

                // TREINO ATUAL

                Text(

                    text = "Treino de hoje",

                    style = MaterialTheme.typography
                        .titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = TextoPrincipal
                )

                if (exercicio.tipoCarga == "POR_HALTER") {

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Informe o peso de cada halter.",

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }

                if (exercicio.unilateral) {

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "D = direito   •   E = esquerdo",

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }

                Spacer(Modifier.height(12.dp))

                CabecalhoSeriesTreino()

                Spacer(Modifier.height(10.dp))

                // ====================================
                // SÉRIES
                // ====================================

                series.forEach { serie ->

                    key(serie.id) {

                        // Série anterior do treino atual

                        val serieAnteriorHoje = series.find {

                            it.numeroSerie ==
                                    serie.numeroSerie - 1 &&

                                    it.lado == serie.lado
                        }

                        // Mesma série do treino anterior

                        val referencia = anteriores.find {

                            it.numeroSerie == serie.numeroSerie &&

                                    it.lado == serie.lado &&

                                    it.tipoSerie == serie.tipoSerie
                        }

                        val referenciaCompativel =
                            referencia != null &&
                                    execucaoAnterior?.tipoCarga ==
                                    exercicio.tipoCarga

                        if (
                            referencia != null &&
                            referenciaCompativel
                        ) {

                            ReferenciaSerieAnterior(
                                serie = referencia
                            )

                            Spacer(Modifier.height(6.dp))
                        }

                        // CAMPOS DE REGISTRO

                        SerieTreinoCard(

                            serie = serie,

                            serieAnterior = serieAnteriorHoje,

                            habilitado = editavel,

                            aoSalvar = {
                                vm.salvarSerie(it)
                            },

                            aoRemover = {
                                vm.removerSerie(serie.id)
                            },

                            aoErro = {
                                vm.mostrarErro(it)
                            }
                        )

                        // COMPARAÇÃO DE EVOLUÇÃO

                        if (
                            serie.concluida &&
                            referencia != null &&
                            referenciaCompativel
                        ) {

                            Spacer(Modifier.height(6.dp))

                            ComparacaoSerieTreino(

                                atual = serie,

                                anterior = referencia
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }

                // ADICIONAR SÉRIE

                if (editavel) {

                    OutlinedButton(

                        onClick = {
                            vm.adicionarSerie(exercicio.id)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = FormatoBotao,

                        border = BorderStroke(
                            1.dp,
                            LilasMedio
                        ),

                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = FundoCard,
                            contentColor = RoxoPrincipal
                        )

                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Add,

                            contentDescription = null,

                            modifier = Modifier.size(19.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Adicionar série")
                    }
                }

                Spacer(Modifier.height(18.dp))

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(18.dp))

                // ====================================
                // ESFORÇO
                // ====================================

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = "Esforço geral",

                        modifier = Modifier.weight(1f),

                        style = MaterialTheme.typography
                            .titleSmall,

                        color = TextoPrincipal
                    )

                    Surface(

                        shape = FormatoIndicador,

                        color = LilasPrincipal

                    ) {

                        Text(

                            text = esforco?.let {
                                "$it/10"
                            } ?: "—",

                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            ),

                            fontWeight = FontWeight.Bold,

                            color = RoxoPrincipal
                        )
                    }
                }

                Slider(

                    value = (esforco ?: 0).toFloat(),

                    enabled = editavel,

                    onValueChange = { valor ->
                        esforco = valor.roundToInt()
                    },

                    onValueChangeFinished = {

                        vm.salvarEsforco(
                            exercicio.id,
                            esforco
                        )
                    },

                    valueRange = 0f..10f,

                    steps = 9,

                    colors = SliderDefaults.colors(

                        thumbColor = RoxoPrincipal,

                        activeTrackColor = RoxoPrincipal,

                        inactiveTrackColor = LilasPrincipal
                    )
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    Text(
                        text = "Muito fácil",

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodySmall
                    )

                    Text(
                        text = "Máximo",

                        color = TextoSecundario,

                        style = MaterialTheme.typography
                            .bodySmall
                    )
                }

                Spacer(Modifier.height(18.dp))

                // ====================================
                // OBSERVAÇÕES
                // ====================================

                OutlinedTextField(

                    value = observacoes,

                    onValueChange = {

                        observacoes = it

                        vm.salvarObservacoes(
                            exercicio.id,
                            it
                        )
                    },

                    readOnly = !editavel,

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Observações de hoje")
                    },

                    placeholder = {
                        Text("Como foi esse exercício?")
                    },

                    minLines = 2,

                    shape = FormatoCampo,

                    colors = OutlinedTextFieldDefaults.colors(

                        focusedBorderColor = RoxoPrincipal,

                        unfocusedBorderColor = LilasBorda,

                        focusedContainerColor = FundoCard,

                        unfocusedContainerColor = FundoCard
                    )
                )

                Spacer(Modifier.height(18.dp))

                // ====================================
                // CONCLUSÃO DO EXERCÍCIO
                // ====================================

                if (exercicio.concluido) {

                    BotaoSecundario(

                        texto = "Editar exercício",

                        onClick = {
                            vm.reabrirExercicio(exercicio.id)
                        }
                    )

                } else {

                    BotaoPrincipal(

                        texto = "Concluir exercício",

                        icone = Icons.Outlined.Check,

                        habilitado =
                            !vm.finalizando &&
                                    vm.operacoesPendentes == 0,

                        onClick = {

                            vm.concluirExercicio(

                                exercicioRealizadoId =
                                    exercicio.id,

                                esforco = esforco,

                                observacoes = observacoes
                            )
                        }
                    )
                }
            }
        }
    }
}

// ============================================
// HISTÓRICO DO EXERCÍCIO
// ============================================

@Composable
private fun HistoricoExercicioCard(
    carregado: Boolean,
    erro: Boolean,
    anteriores: List<SerieRealizada>,
    execucaoAnterior: ExercicioRealizado?,
    aoTentarNovamente: () -> Unit
) {

    var mostrarDetalhes by rememberSaveable {
        mutableStateOf(false)
    }

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = LilasClaro,

        shape = FormatoCampo

    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)

            ) {

                Icon(
                    imageVector = Icons.Outlined.History,

                    contentDescription = null,

                    tint = RoxoPrincipal,

                    modifier = Modifier.size(21.dp)
                )

                Text(

                    text = "Último treino",

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography
                        .titleSmall,

                    color = RoxoPrincipal,

                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(10.dp))

            when {

                erro -> {

                    Text(
                        text = "Não foi possível consultar o histórico.",

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodySmall
                    )

                    TextButton(
                        onClick = aoTentarNovamente
                    ) {
                        Text("Tentar novamente")
                    }
                }

                !carregado -> {

                    Text(
                        text = "Consultando histórico...",

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                execucaoAnterior == null -> {

                    Text(
                        text = "Primeiro registro deste exercício.",

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> {

                    val efetivas = anteriores.filter {
                        it.tipoSerie == "EFETIVA"
                    }

                    val maiorCarga = efetivas
                        .mapNotNull { it.cargaKg }
                        .maxOrNull()

                    val totalRepeticoes = efetivas
                        .mapNotNull { it.repeticoes }
                        .sum()

                    if (efetivas.isNotEmpty()) {

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)

                        ) {

                            IndicadorHistoricoExercicio(

                                titulo = if (
                                    execucaoAnterior.tipoCarga ==
                                    "POR_HALTER"
                                ) {
                                    "Máx. por halter"
                                } else {
                                    "Maior carga"
                                },

                                valor = maiorCarga?.let {
                                    "${formatarCargaTreino(it)} kg"
                                } ?: "—",

                                modifier = Modifier.weight(1f)
                            )

                            IndicadorHistoricoExercicio(

                                titulo = "Repetições",

                                valor = if (
                                    efetivas.any {
                                        it.repeticoes != null
                                    }
                                ) {
                                    totalRepeticoes.toString()
                                } else {
                                    "—"
                                },

                                modifier = Modifier.weight(1f)
                            )
                        }

                    } else {

                        Text(
                            text = "Sem séries efetivas concluídas.",

                            color = TextoSecundario,

                            style = MaterialTheme.typography
                                .bodySmall
                        )
                    }

                    execucaoAnterior.esforco?.let {

                        Spacer(Modifier.height(10.dp))

                        Text(

                            text = "Esforço anterior: $it/10",

                            color = TextoSecundario,

                            style = MaterialTheme.typography
                                .bodyMedium
                        )
                    }

                    execucaoAnterior.observacoes
                        ?.takeIf {
                            it.isNotBlank()
                        }
                        ?.let {

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = it,

                                color = TextoSecundario,

                                style = MaterialTheme.typography
                                    .bodyMedium
                            )
                        }

                    if (anteriores.isNotEmpty()) {

                        TextButton(

                            onClick = {
                                mostrarDetalhes =
                                    !mostrarDetalhes
                            },

                            contentPadding = PaddingValues(
                                horizontal = 0.dp
                            )

                        ) {

                            Icon(

                                imageVector = if (
                                    mostrarDetalhes
                                ) {
                                    Icons.Outlined.ExpandLess
                                } else {
                                    Icons.Outlined.ExpandMore
                                },

                                contentDescription = null,

                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                if (mostrarDetalhes) {
                                    "Ocultar séries"
                                } else {
                                    "Ver todas as séries"
                                }
                            )
                        }

                        AnimatedVisibility(
                            visible = mostrarDetalhes
                        ) {

                            Column(

                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                anteriores.forEach { serie ->

                                    Row(

                                        modifier = Modifier
                                            .fillMaxWidth(),

                                        verticalAlignment =
                                            Alignment.CenterVertically,

                                        horizontalArrangement =
                                            Arrangement.spacedBy(8.dp)

                                    ) {

                                        Text(

                                            text =
                                                "Série ${identificarSerie(serie)}",

                                            modifier =
                                                Modifier.weight(1f),

                                            style = MaterialTheme
                                                .typography.bodySmall,

                                            color = TextoSecundario
                                        )

                                        Text(

                                            text =
                                                resumoSerieTreino(serie),

                                            style = MaterialTheme
                                                .typography.labelMedium,

                                            color = TextoPrincipal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================
// INDICADORES DO HISTÓRICO
// ============================================

@Composable
private fun IndicadorHistoricoExercicio(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {

    Surface(

        modifier = modifier,

        color = FundoCard,

        shape = FormatoIcone

    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(

                text = titulo,

                style = MaterialTheme.typography.bodySmall,

                color = TextoSecundario
            )

            Spacer(Modifier.height(5.dp))

            Text(

                text = valor,

                style = MaterialTheme.typography.titleLarge,

                color = RoxoPrincipal,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ============================================
// CABEÇALHO DAS SÉRIES
// ============================================

@Composable
private fun CabecalhoSeriesTreino() {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = LilasPrincipal,

        shape = FormatoIcone

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Text(

                text = "Nº",

                modifier = Modifier.width(32.dp),

                style = MaterialTheme.typography.labelMedium,

                textAlign = TextAlign.Center,

                color = TextoPrincipal
            )

            Text(

                text = "Kg",

                modifier = Modifier.weight(1f),

                style = MaterialTheme.typography.labelMedium,

                textAlign = TextAlign.Center,

                color = TextoPrincipal
            )

            Text(

                text = "Reps.",

                modifier = Modifier.weight(1f),

                style = MaterialTheme.typography.labelMedium,

                textAlign = TextAlign.Center,

                color = TextoPrincipal
            )

            Spacer(Modifier.width(48.dp))
        }
    }
}

// ============================================
// REFERÊNCIA DA SÉRIE ANTERIOR
// ============================================

@Composable
private fun ReferenciaSerieAnterior(
    serie: SerieRealizada
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(6.dp)

    ) {

        Icon(

            imageVector = Icons.Outlined.History,

            contentDescription = null,

            tint = RoxoMedio,

            modifier = Modifier.size(16.dp)
        )

        Text(

            text = "Anterior: ${resumoSerieTreino(serie)}",

            style = MaterialTheme.typography.bodySmall,

            color = TextoSecundario
        )
    }
}

// ============================================
// COMPARAÇÃO DE DESEMPENHO
// ============================================

@Composable
private fun ComparacaoSerieTreino(
    atual: SerieRealizada,
    anterior: SerieRealizada
) {

    val cargaAtual = atual.cargaKg
    val cargaAnterior = anterior.cargaKg

    val repsAtual = atual.repeticoes
    val repsAnterior = anterior.repeticoes

    val diferencaCarga = if (
        cargaAtual != null &&
        cargaAnterior != null
    ) {

        BigDecimal.valueOf(cargaAtual)
            .subtract(
                BigDecimal.valueOf(cargaAnterior)
            )

    } else {

        null
    }

    val diferencaReps = if (
        repsAtual != null &&
        repsAnterior != null
    ) {

        repsAtual - repsAnterior

    } else {

        null
    }

    if (
        diferencaCarga == null &&
        diferencaReps == null
    ) {
        return
    }

    val mudouCarga =
        diferencaCarga != null &&
                diferencaCarga.signum() != 0

    val mudouReps =
        diferencaReps != null &&
                diferencaReps != 0

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(5.dp)

    ) {

        if (mudouCarga && diferencaCarga != null) {

            val positiva = diferencaCarga.signum() > 0

            val valor = diferencaCarga
                .stripTrailingZeros()
                .toPlainString()
                .replace(".", ",")

            IndicadorComparacaoTreino(

                texto = if (positiva) {
                    "+$valor kg"
                } else {
                    "$valor kg"
                },

                direcao = diferencaCarga.signum()
            )
        }

        if (mudouReps && diferencaReps != null) {

            val unidade = if (
                kotlin.math.abs(diferencaReps) == 1
            ) {
                "repetição"
            } else {
                "repetições"
            }

            IndicadorComparacaoTreino(

                texto = if (diferencaReps > 0) {
                    "+$diferencaReps $unidade"
                } else {
                    "$diferencaReps $unidade"
                },

                direcao = diferencaReps
            )
        }

        if (!mudouCarga && !mudouReps) {

            IndicadorComparacaoTreino(

                texto = when {

                    diferencaCarga != null &&
                            diferencaReps != null ->
                        "Carga e repetições mantidas"

                    diferencaCarga != null ->
                        "Carga mantida"

                    else ->
                        "Repetições mantidas"
                },

                direcao = 0
            )
        }
    }
}

// ============================================
// INDICADOR VISUAL DE EVOLUÇÃO
// ============================================

@Composable
private fun IndicadorComparacaoTreino(
    texto: String,
    direcao: Int
) {

    val fundo = when {

        direcao > 0 -> VerdeSucessoClaro

        direcao < 0 -> AzulInformacaoClaro

        else -> LilasClaro
    }

    val cor = when {

        direcao > 0 -> VerdeSucesso

        direcao < 0 -> AzulInformacao

        else -> RoxoPrincipal
    }

    val icone = when {

        direcao > 0 ->
            Icons.Outlined.ArrowUpward

        direcao < 0 ->
            Icons.Outlined.ArrowDownward

        else ->
            Icons.Outlined.Remove
    }

    Surface(

        color = fundo,

        shape = FormatoIndicador

    ) {

        Row(

            modifier = Modifier.padding(
                horizontal = 11.dp,
                vertical = 6.dp
            ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(5.dp)

        ) {

            Icon(

                imageVector = icone,

                contentDescription = null,

                tint = cor,

                modifier = Modifier.size(15.dp)
            )

            Text(

                text = texto,

                color = cor,

                fontWeight = FontWeight.SemiBold,

                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// ============================================
// PLANEJAMENTO DO EXERCÍCIO
// ============================================

private fun montarPlanejamento(
    exercicio: ExercicioRealizado
): String {

    val partes = mutableListOf<String>()

    exercicio.seriesPlanejadas?.let {

        partes.add(
            if (it == 1) {
                "1 série"
            } else {
                "$it séries"
            }
        )
    }

    val minimo = exercicio.repeticoesMinimas

    val maximo = exercicio.repeticoesMaximas

    when {

        minimo != null &&
                maximo != null &&
                minimo != maximo -> {

            partes.add("$minimo–$maximo reps")
        }

        minimo != null -> {
            partes.add("$minimo reps")
        }

        maximo != null -> {
            partes.add("$maximo reps")
        }
    }

    exercicio.cargaPlanejada?.let {

        val peso = formatarCargaTreino(it)

        partes.add(

            if (exercicio.tipoCarga == "POR_HALTER") {
                "$peso kg/halter"
            } else {
                "$peso kg"
            }
        )
    }

    return partes.joinToString(" • ")
}