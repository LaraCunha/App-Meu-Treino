package com.example.meutreino.ui.screens.evolucao

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.dao.EvolucaoCorrida
import com.example.meutreino.data.local.dao.EvolucaoYoga
import com.example.meutreino.data.local.dao.IntervaloRecordeCorrida
import com.example.meutreino.data.local.dao.SerieEstatistica
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ============================================
// MODELOS
// ============================================

private data class ItemRecorde(

    val titulo: String,
    val valor: String,
    val data: LocalDate,
    val detalhe: String = ""
)

private data class DadosRecordes(

    val musculacao: List<ItemRecorde> = emptyList(),
    val corrida: List<ItemRecorde> = emptyList(),
    val yoga: List<ItemRecorde> = emptyList(),
    val erro: String? = null
)

private data class CorridaComRecordes(

    val corrida: EvolucaoCorrida,

    val distanciaMetros: Double?,

    val maiorCorridaContinua: Long,

    val velocidadeMaxima: Double?
)

private val formatoDataRecorde =
    DateTimeFormatter.ofPattern("dd/MM/yyyy")

// ============================================
// CÁLCULOS
// ============================================

private fun <T> recordeNumerico(

    registros: List<T>,

    titulo: String,

    valor: (T) -> Double?,

    data: (T) -> LocalDate,

    formatar: (Double) -> String,

    detalhe: (T) -> String = { "" }

): ItemRecorde? {

    val melhor = registros
        .mapNotNull { registro ->

            valor(registro)
                ?.takeIf { it.isFinite() && it > 0 }
                ?.let { numero ->
                    registro to numero
                }
        }
        .maxWithOrNull(

            compareBy<Pair<T, Double>> { it.second }
                .thenBy { data(it.first) }
        ) ?: return null

    return ItemRecorde(

        titulo = titulo,

        valor = formatar(melhor.second),

        data = data(melhor.first),

        detalhe = detalhe(melhor.first)
    )
}

private fun tipoCargaRecorde(tipo: String): String {

    return when (tipo) {

        "POR_HALTER" -> "Por halter"

        "TOTAL" -> "Carga total"

        "PESO_CORPORAL" -> "Peso corporal"

        else -> tipo.replace('_', ' ')
            .lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}

private fun calcularRecordesMusculacao(
    series: List<SerieEstatistica>
): List<ItemRecorde> {

    return series

        // Mantém os tipos de carga separados.

        .groupBy {
            it.exercicio to it.tipo
        }

        .mapNotNull { (_, registros) ->

            val melhor = registros

                .filter {
                    it.kg?.let { kg ->
                        kg.isFinite() && kg > 0
                    } == true
                }

                .maxWithOrNull(

                    compareBy<SerieEstatistica> {
                        it.kg ?: 0.0
                    }
                        .thenBy { it.dia }
                        .thenBy { it.sessao }
                ) ?: return@mapNotNull null

            val unidade = if (
                melhor.tipo == "POR_HALTER"
            ) {
                "kg/halter"
            } else {
                "kg"
            }

            val detalhe = buildString {

                append(
                    tipoCargaRecorde(melhor.tipo)
                )

                melhor.reps?.let {

                    append(" · ")
                    append(
                        if (it == 1) {
                            "1 repetição"
                        } else {
                            "$it repetições"
                        }
                    )
                }
            }

            ItemRecorde(

                titulo = melhor.nome,

                valor = "${numeroEvolucao(melhor.kg)} $unidade",

                data = melhor.dia,

                detalhe = detalhe
            )
        }

        .sortedBy {
            it.titulo.lowercase()
        }
}

// Soma segmentos consecutivos de corrida,
// inclusive quando há mudança de velocidade.
// Uma caminhada, etapa não concluída ou
// interrupção na sequência encerra o trecho.

private fun maiorTrechoContinuo(

    intervalos: List<IntervaloRecordeCorrida>

): Long {

    var melhor = 0L

    var atual = 0L

    var ordemAnterior: Int? = null

    intervalos.sortedBy { it.ordem }
        .forEach { intervalo ->

            if (
                ordemAnterior != null &&
                intervalo.ordem !=
                ordemAnterior!! + 1
            ) {
                atual = 0L
            }

            val segundos =
                intervalo.duracaoSegundos ?: 0

            if (
                intervalo.concluido &&
                intervalo.tipo == "CORRIDA" &&
                segundos > 0
            ) {

                atual += segundos.toLong()

                melhor = maxOf(
                    atual,
                    melhor
                )

            } else {

                atual = 0L
            }

            ordemAnterior = intervalo.ordem
        }

    return melhor
}

private fun calcularDistanciaEstimada(

    intervalos: List<IntervaloRecordeCorrida>

): Double? {

    val realizados = intervalos.filter {
        it.concluido
    }

    if (realizados.isEmpty()) {
        return null
    }

    // Só estima a distância quando todos os
    // segmentos realizados possuem tempo e velocidade.

    if (

        realizados.any {

            val segundos = it.duracaoSegundos
            val velocidade = it.velocidadeKmh

            segundos == null ||
                    segundos <= 0 ||
                    velocidade == null ||
                    !velocidade.isFinite() ||
                    velocidade < 0
        }

    ) {

        return null
    }

    return realizados.sumOf {

        (it.velocidadeKmh ?: 0.0) *
                (it.duracaoSegundos ?: 0) / 3.6
    }.takeIf {

        it.isFinite() && it > 0
    }
}

private fun calcularRecordesCorrida(

    corridas: List<EvolucaoCorrida>,

    intervalos: List<IntervaloRecordeCorrida>

): List<ItemRecorde> {

    val porCorrida = intervalos.groupBy {
        it.corridaId
    }

    val registros = corridas.map { corrida ->

        val segmentos =
            porCorrida[corrida.corridaId].orEmpty()

        val velocidadeMaxima = segmentos

            .filter {
                it.concluido &&
                        it.tipo == "CORRIDA" &&
                        (it.duracaoSegundos ?: 0) > 0
            }

            .mapNotNull { it.velocidadeKmh }

            .filter {
                it.isFinite() && it > 0
            }

            .maxOrNull()

        val distanciaRegistrada =
            corrida.distanciaMetros?.takeIf {
                it.isFinite() && it > 0
            }

        CorridaComRecordes(

            corrida = corrida,

            distanciaMetros = distanciaRegistrada
                ?: calcularDistanciaEstimada(segmentos),

            maiorCorridaContinua =
                maiorTrechoContinuo(segmentos),

            velocidadeMaxima = velocidadeMaxima
        )
    }

    return listOfNotNull(

        recordeNumerico(

            registros = registros,

            titulo = "Maior distância",

            valor = { it.distanciaMetros },

            data = { it.corrida.data },

            formatar = {
                "${numeroEvolucao(it / 1000.0)} km"
            },

            detalhe = {

                val informada = it.corrida.distanciaMetros

                if (
                    informada != null &&
                    informada.isFinite() &&
                    informada > 0
                ) {
                    "Distância registrada na sessão"
                } else {
                    "Estimativa pelos intervalos"
                }
            }
        ),

        recordeNumerico(

            registros = registros,

            titulo = "Maior corrida contínua",

            valor = {
                it.maiorCorridaContinua.toDouble()
            },

            data = { it.corrida.data },

            formatar = {
                tempoEvolucao(it.toLong())
            },

            detalhe = {
                "Trecho consecutivo correndo"
            }
        ),

        recordeNumerico(

            registros = registros,

            titulo = "Maior velocidade registrada",

            valor = { it.velocidadeMaxima },

            data = { it.corrida.data },

            formatar = {
                "${numeroEvolucao(it)} km/h"
            },

            detalhe = {
                "Velocidade informada em um trecho de corrida"
            }
        ),

        recordeNumerico(

            registros = registros,

            titulo = "Maior tempo total correndo",

            valor = {
                it.corrida.tempoCorrendo.toDouble()
            },

            data = { it.corrida.data },

            formatar = {
                tempoEvolucao(it.toLong())
            },

            detalhe = {
                "Soma dos trechos de corrida da sessão"
            }
        ),

        recordeNumerico(

            registros = registros,

            titulo = "Sessão mais longa",

            valor = {
                it.corrida.tempoTotal.toDouble()
            },

            data = { it.corrida.data },

            formatar = {
                tempoEvolucao(it.toLong())
            },

            detalhe = {
                "Inclui as demais etapas da sessão"
            }
        )
    )
}

private fun calcularRecordesYoga(

    praticas: List<EvolucaoYoga>

): List<ItemRecorde> {

    return listOfNotNull(

        recordeNumerico(

            registros = praticas,

            titulo = "Prática mais longa",

            valor = {
                it.duracaoMinutos?.toDouble()
            },

            data = { it.data },

            formatar = {
                tempoEvolucao(it.toLong() * 60)
            }
        ),

        recordeNumerico(

            registros = praticas,

            titulo = "Mais etapas concluídas",

            valor = {
                it.posturasConcluidas.toDouble()
            },

            data = { it.data },

            formatar = {
                "${it.toInt()} etapas"
            }
        ),

        recordeNumerico(

            registros = praticas,

            titulo = "Mais saudações ao Sol",

            valor = {
                it.totalSaudacoes.toDouble()
            },

            data = { it.data },

            formatar = {
                "${it.toLong()} rep."
            }
        )
    )
}

// ============================================
// TELA DE RECORDES
// ============================================

@Composable
fun RecordesPessoaisScreen(

    container: AppContainer,

    inicio: LocalDate,

    fim: LocalDate

) {

    val fluxo = remember(container, inicio, fim) {

        val painel = container.database.painelEstatisticaDao()

        combine(

            painel.listarSeries(inicio, fim),

            container.estatisticaRepository
                .buscarEvolucaoCorrida(inicio, fim),

            painel.listarIntervalosRecordes(inicio, fim),

            container.estatisticaRepository
                .buscarEvolucaoYoga(inicio, fim)

        ) { series, corridas, intervalos, praticas ->

            DadosRecordes(

                musculacao = calcularRecordesMusculacao(
                    series
                ),

                corrida = calcularRecordesCorrida(
                    corridas,
                    intervalos
                ),

                yoga = calcularRecordesYoga(
                    praticas
                )
            )

        }.flowOn(Dispatchers.Default)
            .catch {

                emit(

                    DadosRecordes(

                        erro = it.message
                            ?: "Falha ao carregar os recordes."
                    )
                )
            }
    }

    val resultado by fluxo.collectAsStateWithLifecycle(
        initialValue = null
    )

    val dados = resultado

    var modalidade by rememberSaveable {

        mutableStateOf("Todos")
    }

    var busca by rememberSaveable {

        mutableStateOf("")
    }

    CardApp {

        Row(

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Surface(

                color = AmareloPastel,

                shape = FormatoIcone

            ) {

                Box(

                    Modifier.size(48.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        Icons.Outlined.EmojiEvents,

                        contentDescription = null,

                        tint = AmareloAlerta,

                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(Modifier.weight(1f)) {

                Text(

                    "Meus recordes pessoais",

                    style = MaterialTheme
                        .typography.titleLarge,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    "Melhores resultados do período.",

                    style = MaterialTheme
                        .typography.bodyMedium,

                    color = TextoSecundario
                )
            }
        }
    }

    if (dados == null) {

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .padding(30.dp),

            contentAlignment = Alignment.Center

        ) {

            CircularProgressIndicator(
                color = RoxoPrincipal
            )
        }

        return
    }

    if (dados.erro != null) {

        CardApp {

            Text(

                "Não foi possível carregar os recordes.",

                color = VermelhoErro,

                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(

                dados.erro,

                color = TextoSecundario,

                style = MaterialTheme.typography.bodySmall
            )
        }

        return
    }

    SeletorEvolucao(

        titulo = "Modalidade",

        selecionado = modalidade,

        opcoes = listOf(
            "Todos",
            "Musculação",
            "Corrida",
            "Yoga"
        ),

        alterar = {
            modalidade = it
        }
    )

    if (
        modalidade == "Todos" ||
        modalidade == "Musculação"
    ) {

        if (dados.musculacao.isNotEmpty()) {

            OutlinedTextField(

                value = busca,

                onValueChange = {
                    busca = it
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                shape = FormatoCampo,

                label = {
                    Text("Buscar exercício")
                },

                leadingIcon = {

                    Icon(

                        Icons.Outlined.Search,

                        contentDescription = null
                    )
                },

                trailingIcon = {

                    if (busca.isNotEmpty()) {

                        IconButton(
                            onClick = { busca = "" }
                        ) {

                            Icon(

                                Icons.Outlined.Close,

                                contentDescription =
                                    "Limpar busca"
                            )
                        }
                    }
                }
            )
        }

        SecaoRecordes(

            titulo = "Musculação",

            icone = Icons.Outlined.FitnessCenter,

            cor = MusculacaoIcone,

            fundo = MusculacaoFundo,

            itens = dados.musculacao.filter {

                it.titulo.contains(
                    busca.trim(),
                    ignoreCase = true
                )
            },

            mensagemVazia = if (
                dados.musculacao.isEmpty()
            ) {
                "Nenhuma carga registrada neste período."
            } else {
                "Nenhum exercício encontrado."
            }
        )
    }

    if (
        modalidade == "Todos" ||
        modalidade == "Corrida"
    ) {

        SecaoRecordes(

            titulo = "Corrida",

            icone = Icons.Outlined.DirectionsRun,

            cor = CorridaIcone,

            fundo = CorridaFundo,

            itens = dados.corrida,

            mensagemVazia =
                "Nenhum recorde de corrida disponível."
        )
    }

    if (
        modalidade == "Todos" ||
        modalidade == "Yoga"
    ) {

        SecaoRecordes(

            titulo = "Yoga",

            icone = Icons.Outlined.SelfImprovement,

            cor = YogaIcone,

            fundo = YogaFundo,

            itens = dados.yoga,

            mensagemVazia =
                "Nenhum recorde de yoga disponível."
        )
    }

    Text(

        text = "Os recordes consideram o histórico " +
                "salvo no período. Em caso de empate, " +
                "exibimos o registro mais recente.",

        style = MaterialTheme.typography.bodySmall,

        color = TextoSecundario
    )
}

// ============================================
// SEÇÃO POR MODALIDADE
// ============================================

@Composable
private fun SecaoRecordes(

    titulo: String,

    icone: ImageVector,

    cor: Color,

    fundo: Color,

    itens: List<ItemRecorde>,

    mensagemVazia: String

) {

    CardApp {

        Row(

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Surface(

                shape = FormatoIcone,

                color = fundo

            ) {

                Box(

                    modifier = Modifier.size(42.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        imageVector = icone,

                        contentDescription = null,

                        tint = cor,

                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Text(

                text = titulo,

                style = MaterialTheme
                    .typography.titleLarge,

                color = TextoPrincipal,

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        if (itens.isEmpty()) {

            Text(

                text = mensagemVazia,

                style = MaterialTheme
                    .typography.bodyMedium,

                color = TextoSecundario
            )

        } else {

            itens.forEachIndexed { indice, item ->

                if (indice > 0) {

                    Spacer(Modifier.height(12.dp))

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    Spacer(Modifier.height(12.dp))
                }

                LinhaRecorde(

                    item = item,

                    cor = cor,

                    fundo = fundo
                )
            }
        }
    }
}

// ============================================
// LINHA DE RECORDE
// ============================================

@Composable
private fun LinhaRecorde(

    item: ItemRecorde,

    cor: Color,

    fundo: Color

) {

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(6.dp)

    ) {

        Text(

            text = item.titulo,

            style = MaterialTheme.typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Surface(

                color = fundo,

                shape = FormatoCampo

            ) {

                Text(

                    text = item.valor,

                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 8.dp
                    ),

                    style = MaterialTheme
                        .typography.titleMedium,

                    color = cor,

                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.weight(1f))

            Text(

                text = item.data.format(
                    formatoDataRecorde
                ),

                style = MaterialTheme
                    .typography.bodySmall,

                color = TextoSecundario
            )
        }

        if (item.detalhe.isNotBlank()) {

            Text(

                text = item.detalhe,

                style = MaterialTheme
                    .typography.bodySmall,

                color = TextoSecundario
            )
        }
    }
}