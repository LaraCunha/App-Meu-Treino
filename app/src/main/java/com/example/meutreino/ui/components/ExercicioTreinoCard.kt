package com.example.meutreino.ui.components

import androidx.compose.animation.AnimatedVisibility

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.entity.ExercicioRealizado
import com.example.meutreino.data.local.entity.SerieRealizada
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.TreinoViewModel

import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt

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

    val fluxoSeries = remember(exercicio.id) {
        vm.listarSeries(exercicio.id)
    }

    val series by fluxoSeries.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var anteriores by remember(exercicio.id) {
        mutableStateOf<List<SerieRealizada>>(emptyList())
    }

    var execucaoAnterior by remember(exercicio.id) {
        mutableStateOf<ExercicioRealizado?>(null)
    }

    var historicoCarregado by remember(exercicio.id) {
        mutableStateOf(false)
    }

    val editavel =
        !exercicio.concluido && !vm.finalizando

    LaunchedEffect(expandido, exercicio.id) {

        if (expandido && !historicoCarregado) {

            try {

                anteriores = vm.buscarSeriesAnteriores(
                    exercicio.exercicioId
                )

                execucaoAnterior = vm.buscarExecucaoAnterior(
                    exercicio.exercicioId
                )

                historicoCarregado = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                vm.mostrarErro(
                    "Não foi possível consultar o histórico."
                )
            }
        }
    }

    LaunchedEffect(exercicio.concluido) {

        if (exercicio.concluido) {
            expandido = false
        }
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        border = BorderStroke(

            width = if (expandido) 1.5.dp else 1.dp,

            color = if (expandido) {
                RoxoClaro
            } else {
                LilasBorda
            }
        )
    ) {

        // ====================================
        // CABEÇALHO DO EXERCÍCIO
        // ====================================

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expandido = !expandido
                }
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Icon(

                imageVector = if (exercicio.concluido) {
                    Icons.Outlined.CheckCircle
                } else {
                    Icons.Outlined.RadioButtonUnchecked
                },

                contentDescription = if (exercicio.concluido) {
                    "Concluído"
                } else {
                    "Pendente"
                },

                tint = if (exercicio.concluido) {
                    RoxoPrincipal
                } else {
                    RoxoClaro
                },

                modifier = Modifier.size(25.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = exercicio.nomeExercicio,

                    style = MaterialTheme.typography.titleMedium,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(4.dp))

                Text(

                    text = montarPlanejamento(exercicio),

                    style = MaterialTheme.typography.bodySmall,

                    color = TextoSecundario
                )

                val realizadas = series.count {
                    it.concluida
                }

                if (realizadas > 0) {

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "$realizadas de ${series.size} registros concluídos",

                        style = MaterialTheme.typography.labelSmall,

                        color = RoxoPrincipal
                    )
                }
            }

            Icon(

                imageVector = if (expandido) {
                    Icons.Outlined.ExpandLess
                } else {
                    Icons.Outlined.ExpandMore
                },

                contentDescription = "Expandir exercício",

                tint = RoxoEscuro
            )
        }

        // ====================================
        // CONTEÚDO EXPANDIDO
        // ====================================

        AnimatedVisibility(
            visible = expandido
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
            ) {

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(14.dp))

                // ====================================
                // HISTÓRICO ANTERIOR
                // ====================================

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    color = LilasClaro,

                    shape = FormatoCampo
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        Text(
                            text = "Último treino",

                            style = MaterialTheme.typography
                                .titleSmall,

                            color = RoxoPrincipal
                        )

                        Spacer(Modifier.height(6.dp))

                        when {

                            !historicoCarregado -> {

                                Text(
                                    text = "Consultando histórico...",
                                    color = TextoSecundario,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            anteriores.isEmpty() -> {

                                Text(
                                    text = "Primeiro registro deste exercício.",
                                    color = TextoSecundario,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            else -> {

                                anteriores.forEach { serie ->

                                    val peso = serie.cargaKg
                                        ?.toString()
                                        ?.removeSuffix(".0")
                                        ?.replace(".", ",")

                                    val lado = when (serie.lado) {
                                        "DIREITO" -> "D"
                                        "ESQUERDO" -> "E"
                                        else -> ""
                                    }

                                    val cargaTexto =
                                        if (peso != null) {
                                            "$peso kg × "
                                        } else {
                                            ""
                                        }

                                    Text(

                                        text =
                                            "${serie.numeroSerie}$lado. " +
                                                    "$cargaTexto${serie.repeticoes ?: "—"} reps",

                                        color = TextoPrincipal,

                                        style = MaterialTheme.typography
                                            .bodyMedium
                                    )
                                }

                                execucaoAnterior?.esforco?.let {

                                    Spacer(Modifier.height(6.dp))

                                    Text(

                                        text = "Esforço anterior: $it/10",

                                        color = TextoSecundario,

                                        style = MaterialTheme.typography
                                            .bodySmall
                                    )
                                }

                                execucaoAnterior?.observacoes?.let {

                                    if (it.isNotBlank()) {

                                        Spacer(Modifier.height(6.dp))

                                        Text(
                                            text = it,

                                            color = TextoSecundario,

                                            style = MaterialTheme.typography
                                                .bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // ====================================
                // SÉRIES DE HOJE
                // ====================================

                Text(
                    text = "Treino de hoje",

                    style = MaterialTheme.typography.titleSmall,

                    color = TextoPrincipal
                )

                if (exercicio.tipoCarga == "POR_HALTER") {

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Peso por halter",

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(12.dp))

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    color = LilasPrincipal,

                    shape = FormatoIcone
                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Nº",

                            modifier = Modifier.width(32.dp),

                            style = MaterialTheme.typography
                                .labelMedium,

                            textAlign =
                                androidx.compose.ui.text.style
                                    .TextAlign.Center,

                            color = RoxoEscuro
                        )

                        Text(
                            text = "Kg",

                            modifier = Modifier.weight(1f),

                            style = MaterialTheme.typography
                                .labelMedium,

                            textAlign =
                                androidx.compose.ui.text.style
                                    .TextAlign.Center,

                            color = RoxoEscuro
                        )

                        Text(
                            text = "Reps.",

                            modifier = Modifier.weight(1f),

                            style = MaterialTheme.typography
                                .labelMedium,

                            textAlign =
                                androidx.compose.ui.text.style
                                    .TextAlign.Center,

                            color = RoxoEscuro
                        )

                        Spacer(Modifier.width(48.dp))
                    }
                }

                Spacer(Modifier.height(8.dp))

                series.forEach { serie ->

                    key(serie.id) {

                        val serieAnterior = series.find {

                            it.numeroSerie ==
                                    serie.numeroSerie - 1 &&

                                    it.lado == serie.lado
                        }

                        SerieTreinoCard(

                            serie = serie,

                            serieAnterior = serieAnterior,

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

                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (editavel) {

                    TextButton(

                        onClick = {
                            vm.adicionarSerie(exercicio.id)
                        }
                    ) {

                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Adicionar série")
                    }
                }

                Spacer(Modifier.height(14.dp))

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(18.dp))

                // ====================================
                // ESFORÇO GERAL
                // ====================================

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Esforço geral",

                        style = MaterialTheme.typography
                            .titleSmall,

                        color = TextoPrincipal
                    )

                    Text(
                        text = esforco?.let {
                            "$it/10"
                        } ?: "—",

                        fontWeight = FontWeight.Bold,

                        color = RoxoPrincipal
                    )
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
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Máximo",
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall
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
                // CONCLUSÃO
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
// FORMATAÇÃO DO PLANEJAMENTO
// ============================================

private fun montarPlanejamento(
    exercicio: ExercicioRealizado
): String {

    val partes = mutableListOf<String>()

    exercicio.seriesPlanejadas?.let {
        partes.add("$it séries")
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

        val peso = it.toString()
            .removeSuffix(".0")
            .replace(".", ",")

        partes.add("$peso kg")
    }

    return partes.joinToString(" • ")
}