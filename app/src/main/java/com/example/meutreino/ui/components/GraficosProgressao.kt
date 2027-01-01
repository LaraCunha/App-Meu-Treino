package com.example.meutreino.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.example.meutreino.data.local.dao.SerieEstatistica
import com.example.meutreino.data.local.dao.EvolucaoCorrida
import com.example.meutreino.data.local.dao.EvolucaoYoga
import com.example.meutreino.ui.theme.*

import kotlin.math.roundToInt

// ============================================
// GRÁFICO DE LINHA INTERATIVO
// ============================================

@Composable
fun GraficoLinhaProgressao(

    titulo: String,

    pontos: List<PontoEvolucao>,

    unidade: String = "",

    cor: Color = RoxoPrincipal,

    limite: Double? = null

) {

    val dados = pontos.filter {
        it.valor.isFinite() && it.valor >= 0
    }

    var selecionado by remember(titulo, dados) {

        mutableIntStateOf(dados.lastIndex)
    }

    CardApp {

        Text(

            text = titulo,

            style = MaterialTheme.typography.titleMedium,

            fontWeight = FontWeight.Bold,

            color = TextoPrincipal
        )

        Spacer(Modifier.height(16.dp))

        if (dados.isEmpty()) {

            Text(

                text = "Nenhum registro disponível neste período.",

                style = MaterialTheme.typography.bodyMedium,

                color = TextoSecundario
            )

        } else {

            val inicial = dados.first().valor

            val atual = dados.last().valor

            val diferenca = atual - inicial

            val maximo = maxOf(

                dados.maxOf { it.valor },

                limite ?: 0.0,

                1.0
            )

            val indiceAtivo = selecionado.coerceIn(
                dados.indices
            )

            val pontoAtivo = dados[indiceAtivo]

            // RESUMO DO PROGRESSO

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                IndicadorProgressao(

                    titulo = "Inicial",

                    valor = numeroEvolucao(inicial),

                    unidade = unidade,

                    cor = cor,

                    modifier = Modifier.weight(1f)
                )

                IndicadorProgressao(

                    titulo = "Atual",

                    valor = numeroEvolucao(atual),

                    unidade = unidade,

                    cor = cor,

                    modifier = Modifier.weight(1f)
                )

                IndicadorProgressao(

                    titulo = "Variação",

                    valor = if (dados.size < 2) {

                        "—"

                    } else if (diferenca > 0) {

                        "+${numeroEvolucao(diferenca)}"

                    } else {

                        numeroEvolucao(diferenca)
                    },

                    unidade = unidade,

                    cor = cor,

                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))

            // EIXO VERTICAL E GRÁFICO

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)

            ) {

                Column(

                    modifier = Modifier
                        .width(40.dp)
                        .fillMaxHeight()
                        .padding(vertical = 3.dp),

                    verticalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    for (i in 4 downTo 0) {

                        Text(

                            text = numeroEvolucao(
                                maximo * i / 4.0
                            ),

                            style = MaterialTheme
                                .typography.labelSmall,

                            color = TextoDiscreto
                        )
                    }
                }

                Canvas(

                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(dados) {

                            detectTapGestures { toque ->

                                if (dados.size == 1) {

                                    selecionado = 0

                                } else {

                                    val margem = 10.dp.toPx()

                                    val largura = (
                                            size.width -
                                                    margem * 2
                                            ).coerceAtLeast(1f)

                                    val fracao = (
                                            (toque.x - margem) /
                                                    largura
                                            ).coerceIn(0f, 1f)

                                    selecionado = (

                                            fracao *
                                                    dados.lastIndex

                                            ).roundToInt()
                                        .coerceIn(dados.indices)
                                }
                            }
                        }

                ) {

                    val margemX = 10.dp.toPx()

                    val margemY = 8.dp.toPx()

                    val largura = (
                            size.width - margemX * 2
                            ).coerceAtLeast(1f)

                    val altura = (
                            size.height - margemY * 2
                            ).coerceAtLeast(1f)

                    val inferior =
                        margemY + altura

                    // LINHAS DE GRADE

                    for (i in 0..4) {

                        val y = margemY +
                                altura * i / 4f

                        drawLine(

                            color = GraficoGrade,

                            start = Offset(
                                margemX, y
                            ),

                            end = Offset(
                                margemX + largura, y
                            ),

                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val coordenadas = dados.mapIndexed {
                            indice, ponto ->

                        val x = if (dados.size == 1) {

                            margemX + largura / 2

                        } else {

                            margemX +
                                    largura *
                                    indice /
                                    dados.lastIndex
                        }

                        val y = inferior -

                                (
                                        ponto.valor /
                                                maximo
                                        ).toFloat() * altura

                        Offset(x, y)
                    }

                    if (coordenadas.size > 1) {

                        // ÁREA ABAIXO DA LINHA

                        val area = Path().apply {

                            moveTo(
                                coordenadas.first().x,
                                inferior
                            )

                            coordenadas.forEach {

                                lineTo(it.x, it.y)
                            }

                            lineTo(
                                coordenadas.last().x,
                                inferior
                            )

                            close()
                        }

                        drawPath(

                            path = area,

                            brush = Brush.verticalGradient(

                                colors = listOf(

                                    cor.copy(alpha = 0.22f),

                                    cor.copy(alpha = 0.015f)
                                ),

                                startY = margemY,

                                endY = inferior
                            )
                        )

                        // LINHA DO PROGRESSO

                        coordenadas.zipWithNext()
                            .forEach { (inicio, fim) ->

                                drawLine(

                                    color = cor,

                                    start = inicio,

                                    end = fim,

                                    strokeWidth =
                                        2.5.dp.toPx(),

                                    cap = StrokeCap.Round
                                )
                            }
                    }

                    // PONTOS DO GRÁFICO

                    if (coordenadas.size <= 40) {

                        coordenadas.forEach {

                            drawCircle(

                                color = cor,

                                radius = 3.dp.toPx(),

                                center = it
                            )
                        }
                    }

                    val ativo =
                        coordenadas[indiceAtivo]

                    // DESTAQUE DO PONTO SELECIONADO

                    drawLine(

                        color = cor.copy(alpha = 0.3f),

                        start = Offset(
                            ativo.x,
                            margemY
                        ),

                        end = Offset(
                            ativo.x,
                            inferior
                        ),

                        strokeWidth = 1.dp.toPx()
                    )

                    drawCircle(

                        color = FundoCard,

                        radius = 7.dp.toPx(),

                        center = ativo
                    )

                    drawCircle(

                        color = cor,

                        radius = 5.dp.toPx(),

                        center = ativo
                    )
                }
            }

            // DATAS

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 45.dp,
                        end = 6.dp
                    ),

                horizontalArrangement =
                    if (dados.size == 1) {

                        Arrangement.Center

                    } else {

                        Arrangement.SpaceBetween
                    }

            ) {

                Text(

                    dados.first().rotulo,

                    style = MaterialTheme
                        .typography.labelSmall,

                    color = TextoSecundario
                )

                if (dados.size > 2) {

                    Text(

                        dados[dados.size / 2].rotulo,

                        style = MaterialTheme
                            .typography.labelSmall,

                        color = TextoSecundario
                    )
                }

                if (dados.size > 1) {

                    Text(

                        dados.last().rotulo,

                        style = MaterialTheme
                            .typography.labelSmall,

                        color = TextoSecundario
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // CONSULTA DO REGISTRO

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = cor.copy(alpha = 0.10f),

                shape = FormatoCampo

            ) {

                Row(

                    modifier = Modifier.padding(4.dp),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    IconButton(

                        enabled = indiceAtivo > 0,

                        onClick = {

                            selecionado = indiceAtivo - 1
                        }

                    ) {

                        Icon(

                            Icons.Outlined.ChevronLeft,

                            contentDescription =
                                "Registro anterior",

                            tint = if (indiceAtivo > 0) {

                                cor

                            } else {

                                TextoDesabilitado
                            }
                        )
                    }

                    Column(

                        modifier = Modifier.weight(1f),

                        horizontalAlignment =
                            Alignment.CenterHorizontally

                    ) {

                        Text(

                            pontoAtivo.detalhe,

                            style = MaterialTheme
                                .typography.labelMedium,

                            color = TextoSecundario
                        )

                        Text(

                            "${numeroEvolucao(pontoAtivo.valor)} $unidade"
                                .trim(),

                            style = MaterialTheme
                                .typography.titleLarge,

                            fontWeight = FontWeight.Bold,

                            color = cor
                        )

                        Text(

                            "${indiceAtivo + 1} de ${dados.size}",

                            style = MaterialTheme
                                .typography.labelSmall,

                            color = TextoDiscreto
                        )
                    }

                    IconButton(

                        enabled =
                            indiceAtivo < dados.lastIndex,

                        onClick = {

                            selecionado = indiceAtivo + 1
                        }

                    ) {

                        Icon(

                            Icons.Outlined.ChevronRight,

                            contentDescription =
                                "Próximo registro",

                            tint = if (
                                indiceAtivo < dados.lastIndex
                            ) {

                                cor

                            } else {

                                TextoDesabilitado
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(

                text = "Registros em ordem cronológica. " +
                        "Toque no gráfico para consultar os valores.",

                style = MaterialTheme
                    .typography.bodySmall,

                color = TextoSecundario
            )
        }
    }
}

// ============================================
// INDICADOR DE PROGRESSO
// ============================================

@Composable
private fun IndicadorProgressao(

    titulo: String,

    valor: String,

    unidade: String,

    cor: Color,

    modifier: Modifier = Modifier

) {

    Surface(

        modifier = modifier,

        color = cor.copy(alpha = 0.09f),

        shape = FormatoCampo

    ) {

        Column(

            modifier = Modifier.padding(
                vertical = 12.dp,
                horizontal = 4.dp
            ),

            horizontalAlignment =
                Alignment.CenterHorizontally

        ) {

            Text(

                titulo,

                style = MaterialTheme
                    .typography.labelSmall,

                color = TextoSecundario
            )

            Spacer(Modifier.height(4.dp))

            Text(

                valor,

                style = MaterialTheme
                    .typography.titleLarge,

                fontWeight = FontWeight.Bold,

                color = cor
            )

            if (unidade.isNotBlank()) {

                Text(

                    unidade,

                    style = MaterialTheme
                        .typography.labelSmall,

                    color = TextoSecundario
                )
            }
        }
    }
}

// ============================================
// PROGRESSÃO DE MUSCULAÇÃO
// ============================================

@Composable
fun ProgressoCargaEvolucao(
    series: List<SerieEstatistica>
) {

    val tipos = series.map {
        it.tipo
    }.distinct()

    var tipoSelecionado by remember(tipos, series.firstOrNull()?.exercicio) {

        mutableStateOf(tipos.lastOrNull().orEmpty())
    }

    val filtradas = series.filter {

        it.tipo == tipoSelecionado
    }

    val unidade = if (
        tipoSelecionado == "POR_HALTER"
    ) {

        "kg/halter"

    } else {

        "kg"
    }

    if (tipos.size > 1) {

        SeletorEvolucao(

            titulo = "Tipo de carga",

            selecionado = tipoSelecionado,

            opcoes = tipos,

            alterar = {

                tipoSelecionado = it
            }
        )
    }

    val pontos = filtradas

        .groupBy { it.dia }

        .toSortedMap()

        .mapNotNull { (data, registros) ->

            registros

                .mapNotNull { it.kg }

                .filter {
                    it.isFinite() && it >= 0
                }

                .maxOrNull()

                ?.let {

                    pontoData(data, it)
                }
        }

    GraficoLinhaProgressao(

        titulo = "Evolução da carga máxima",

        pontos = pontos,

        unidade = unidade,

        cor = MusculacaoIcone
    )
}

// ============================================
// PROGRESSÃO DA CORRIDA
// ============================================

@Composable
fun ProgressoCorridaEvolucao(
    corridas: List<EvolucaoCorrida>
) {

    val opcoes = listOf(

        "Tempo correndo",

        "Maior corrida contínua",

        "Distância",

        "Duração total",

        "Velocidade média",

        "Esforço físico",

        "Esforço respiratório"
    )

    var indicador by remember {

        mutableStateOf(opcoes.first())
    }

    SeletorEvolucao(

        titulo = "Indicador da corrida",

        selecionado = indicador,

        opcoes = opcoes,

        alterar = {

            indicador = it
        }
    )

    val pontos = corridas.mapNotNull { corrida ->

        val valor = when (indicador) {

            "Tempo correndo" ->

                corrida.tempoCorrendo / 60.0

            "Maior corrida contínua" ->

                corrida.maiorIntervalo?.div(60.0)

            "Distância" ->

                corrida.distanciaMetros?.div(1000.0)

            "Duração total" ->

                corrida.tempoTotal / 60.0

            "Velocidade média" -> {

                val distancia = corrida.distanciaMetros

                if (

                    distancia != null &&
                    distancia > 0 &&
                    corrida.tempoTotal > 0

                ) {

                    distancia /
                            corrida.tempoTotal * 3.6

                } else {

                    null
                }
            }

            "Esforço físico" ->

                corrida.esforcoFisico?.toDouble()

            else ->

                corrida.esforcoRespiratorio?.toDouble()
        }

        valor?.let {

            pontoData(corrida.data, it)
        }
    }

    val unidade = when (indicador) {

        "Distância" -> "km"

        "Velocidade média" -> "km/h"

        "Esforço físico",
        "Esforço respiratório" -> "/10"

        else -> "min"
    }

    GraficoLinhaProgressao(

        titulo = indicador,

        pontos = pontos,

        unidade = unidade,

        cor = CorridaIcone,

        limite = if (unidade == "/10") {

            10.0

        } else {

            null
        }
    )
}

// ============================================
// PROGRESSÃO DO YOGA
// ============================================

@Composable
fun ProgressoYogaEvolucao(
    praticas: List<EvolucaoYoga>
) {

    val opcoes = listOf(

        "Equilíbrio",

        "Flexibilidade",

        "Concentração",

        "Relaxamento",

        "Posturas realizadas",

        "Saudações ao Sol",

        "Duração da prática"
    )

    var indicador by remember {

        mutableStateOf(opcoes.first())
    }

    SeletorEvolucao(

        titulo = "Indicador da prática",

        selecionado = indicador,

        opcoes = opcoes,

        alterar = {

            indicador = it
        }
    )

    val pontos = praticas.mapNotNull { pratica ->

        val valor = when (indicador) {

            "Equilíbrio" ->

                pratica.equilibrio?.toDouble()

            "Flexibilidade" ->

                pratica.flexibilidade?.toDouble()

            "Concentração" ->

                pratica.concentracao?.toDouble()

            "Relaxamento" ->

                pratica.relaxamento?.toDouble()

            "Posturas realizadas" ->

                pratica.posturasConcluidas.toDouble()

            "Saudações ao Sol" ->

                pratica.totalSaudacoes.toDouble()

            else ->

                pratica.duracaoMinutos?.toDouble()
        }

        valor?.let {

            pontoData(pratica.data, it)
        }
    }

    val unidade = when (indicador) {

        "Posturas realizadas" -> "posturas"

        "Saudações ao Sol" -> "rep."

        "Duração da prática" -> "min"

        else -> "/10"
    }

    GraficoLinhaProgressao(

        titulo = indicador,

        pontos = pontos,

        unidade = unidade,

        cor = YogaIcone,

        limite = if (unidade == "/10") {

            10.0

        } else {

            null
        }
    )
}