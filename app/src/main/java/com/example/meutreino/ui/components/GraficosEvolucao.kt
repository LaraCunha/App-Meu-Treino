package com.example.meutreino.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.meutreino.ui.theme.*

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ============================================
// MODELOS
// ============================================

data class PontoEvolucao(

    val rotulo: String,

    val valor: Double,

    val detalhe: String = rotulo
)

data class IndicadorEvolucao(

    val titulo: String,

    val valor: String,

    val icone: ImageVector
)

// ============================================
// FORMATAÇÃO
// ============================================

fun numeroEvolucao(
    valor: Double?
): String {

    if (valor == null || !valor.isFinite()) {
        return "—"
    }

    return String.format(
        Locale.forLanguageTag("pt-BR"),
        "%.2f",
        valor
    )
        .trimEnd('0')
        .trimEnd(',')
}

fun tempoEvolucao(
    segundos: Long
): String {

    val horas = segundos / 3600

    val minutos = (segundos % 3600) / 60

    val restante = segundos % 60

    return when {

        horas > 0 ->
            "${horas}h ${minutos}min ${restante}s"

        minutos > 0 && restante > 0 ->
            "${minutos}min ${restante}s"

        minutos > 0 ->
            "${minutos}min"

        else ->
            "${restante}s"
    }
}

fun pontoData(
    data: LocalDate,
    valor: Double
): PontoEvolucao {

    return PontoEvolucao(

        rotulo = data.format(
            DateTimeFormatter.ofPattern("dd/MM")
        ),

        valor = valor,

        detalhe = data.format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")
        )
    )
}

// ============================================
// GRADE DE INDICADORES
// ============================================

@Composable
fun GradeIndicadoresEvolucao(
    indicadores: List<IndicadorEvolucao>
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        indicadores.chunked(2).forEach { linha ->

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                linha.forEach { indicador ->

                    Card(
                        modifier = Modifier.weight(1f),

                        shape = FormatoCard,

                        colors = CardDefaults.cardColors(
                            containerColor = LilasPrincipal
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {

                            Icon(
                                imageVector = indicador.icone,

                                contentDescription = null,

                                tint = RoxoPrincipal,

                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = indicador.valor,

                                style = MaterialTheme
                                    .typography.headlineSmall,

                                color = RoxoEscuro,

                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = indicador.titulo,

                                style = MaterialTheme
                                    .typography.bodySmall,

                                color = TextoSecundario
                            )
                        }
                    }
                }

                if (linha.size == 1) {

                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// ============================================
// GRÁFICO DE BARRAS INTERATIVO
// ============================================

@Composable
fun GraficoBarrasEvolucao(
    titulo: String,
    pontos: List<PontoEvolucao>,
    unidade: String = "",
    limite: Double? = null
) {

    val dados = pontos.filter {
        it.valor.isFinite() && it.valor >= 0
    }

    var selecionado by remember(titulo, dados) {
        mutableIntStateOf(dados.lastIndex)
    }

    val estado = rememberLazyListState()

    LaunchedEffect(dados) {

        if (dados.isNotEmpty()) {

            estado.scrollToItem(
                (dados.size - 5).coerceAtLeast(0)
            )
        }
    }

    CardApp {

        Text(
            text = titulo,

            style = MaterialTheme
                .typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        if (dados.isEmpty()) {

            Text(
                text = "Nenhum registro disponível neste período.",

                style = MaterialTheme
                    .typography.bodyMedium,

                color = TextoSecundario
            )

        } else {

            val maximo = maxOf(
                limite ?: 0.0,
                dados.maxOf { it.valor },
                1.0
            )

            val ponto = dados.getOrNull(selecionado)
                ?: dados.last()

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = LilasPrincipal,

                shape = FormatoCampo
            ) {

                Row(

                    modifier = Modifier.padding(12.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = ponto.detalhe,

                        modifier = Modifier.weight(1f),

                        color = TextoSecundario,

                        style = MaterialTheme
                            .typography.bodyMedium
                    )

                    Text(
                        text =
                            "${numeroEvolucao(ponto.valor)} $unidade",

                        color = RoxoPrincipal,

                        style = MaterialTheme
                            .typography.titleMedium,

                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "${numeroEvolucao(maximo)} $unidade",

                style = MaterialTheme
                    .typography.labelSmall,

                color = TextoSecundario
            )

            HorizontalDivider(
                color = LilasBorda
            )

            LazyRow(

                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),

                state = estado,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp),

                contentPadding = PaddingValues(
                    horizontal = 4.dp
                ),

                verticalAlignment = Alignment.Bottom
            ) {

                itemsIndexed(dados) { indice, item ->

                    val altura =
                        (item.valor / maximo * 128)
                            .toFloat()
                            .coerceIn(0f, 128f)

                    val ativo = selecionado == indice

                    Column(

                        modifier = Modifier
                            .width(52.dp)
                            .fillMaxHeight()
                            .clip(
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selecionado = indice
                            }
                            .padding(vertical = 5.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Bottom
                    ) {

                        Text(
                            text = numeroEvolucao(
                                item.valor
                            ),

                            style = MaterialTheme
                                .typography.labelSmall,

                            color = if (ativo) {
                                RoxoPrincipal
                            } else {
                                TextoSecundario
                            },

                            fontWeight = if (ativo) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            }
                        )

                        Spacer(Modifier.height(5.dp))

                        Box(

                            modifier = Modifier
                                .width(28.dp)
                                .height(altura.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 8.dp,
                                        topEnd = 8.dp
                                    )
                                )
                                .background(
                                    if (ativo) {
                                        RoxoPrincipal
                                    } else {
                                        RoxoMedio
                                    }
                                )
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = item.rotulo,

                            style = MaterialTheme
                                .typography.labelSmall,

                            color = if (ativo) {
                                RoxoPrincipal
                            } else {
                                TextoSecundario
                            },

                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            HorizontalDivider(
                color = LilasBorda
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text =
                    "Toque nas barras para consultar os valores.",

                style = MaterialTheme
                    .typography.bodySmall,

                color = TextoSecundario
            )
        }
    }
}

// ============================================
// RANKING HORIZONTAL
// ============================================

@Composable
fun RankingEvolucao(
    titulo: String,
    dados: List<Pair<String, Double>>,
    unidade: String = "",
    limite: Double? = null
) {

    CardApp {

        Text(
            text = titulo,

            style = MaterialTheme
                .typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        if (dados.isEmpty()) {

            Text(
                "Nenhum dado disponível.",

                color = TextoSecundario
            )

        } else {

            val maximo = maxOf(
                limite ?: 0.0,
                dados.maxOf { it.second },
                1.0
            )

            dados.forEach { (nome, valor) ->

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = nome,

                        modifier = Modifier.weight(1f),

                        style = MaterialTheme
                            .typography.bodyMedium,

                        color = TextoPrincipal
                    )

                    Text(
                        text = "${numeroEvolucao(valor)} $unidade",

                        color = RoxoPrincipal,

                        style = MaterialTheme
                            .typography.titleSmall
                    )
                }

                Spacer(Modifier.height(6.dp))

                LinearProgressIndicator(

                    progress = {
                        (valor / maximo)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(
                            RoundedCornerShape(10.dp)
                        ),

                    color = RoxoPrincipal,

                    trackColor = LilasPrincipal
                )

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ============================================
// CALENDÁRIO DE FREQUÊNCIA
// ============================================

@Composable
fun CalendarioEvolucao(
    frequencia: Map<LocalDate, Int>,
    inicio: LocalDate,
    fim: LocalDate
) {

    var mes by remember(inicio, fim) {
        mutableStateOf(
            YearMonth.from(fim)
        )
    }

    var selecionado by remember(mes) {
        mutableStateOf<LocalDate?>(null)
    }

    val primeiroDia = mes.atDay(1)

    val deslocamento =
        primeiroDia.dayOfWeek.value - 1

    val quantidadeDias = mes.lengthOfMonth()

    val semanas =
        (deslocamento + quantidadeDias + 6) / 7

    val tituloMes = mes.format(
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale.forLanguageTag("pt-BR")
        )
    ).replaceFirstChar {
        it.uppercase()
    }

    CardApp {

        Text(
            "Calendário de frequência",

            style = MaterialTheme.typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            IconButton(

                enabled = mes > YearMonth.from(inicio),

                onClick = {
                    mes = mes.minusMonths(1)
                }
            ) {

                Icon(
                    Icons.Outlined.ChevronLeft,
                    contentDescription = "Mês anterior"
                )
            }

            Text(
                tituloMes,

                color = RoxoPrincipal,

                style = MaterialTheme.typography.titleMedium
            )

            IconButton(

                enabled = mes < YearMonth.from(fim),

                onClick = {
                    mes = mes.plusMonths(1)
                }
            ) {

                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = "Próximo mês"
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            listOf(
                "S", "T", "Q", "Q", "S", "S", "D"
            ).forEach { dia ->

                Text(

                    text = dia,

                    modifier = Modifier.weight(1f),

                    textAlign = TextAlign.Center,

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.labelMedium
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        repeat(semanas) { semana ->

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                repeat(7) { coluna ->

                    val numero =
                        semana * 7 +
                                coluna -
                                deslocamento + 1

                    if (numero !in 1..quantidadeDias) {

                        Spacer(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )

                    } else {

                        val data = mes.atDay(numero)

                        val valido = data in inicio..fim

                        val quantidade =
                            frequencia[data] ?: 0

                        val fundo = when {

                            !valido ->
                                Color.Transparent

                            quantidade >= 2 ->
                                RoxoEscuro

                            quantidade == 1 ->
                                RoxoPrincipal

                            else ->
                                LilasPrincipal
                        }

                        Box(

                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(
                                    RoundedCornerShape(8.dp)
                                )
                                .background(fundo)
                                .clickable(
                                    enabled = valido
                                ) {
                                    selecionado = data
                                },

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(
                                text = numero.toString(),

                                color = when {

                                    !valido ->
                                        LilasBorda

                                    quantidade > 0 ->
                                        TextoBranco

                                    else ->
                                        RoxoEscuro
                                },

                                style = MaterialTheme
                                    .typography.labelMedium
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        Spacer(Modifier.height(12.dp))

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),

            horizontalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            LegendaCalendario(
                LilasPrincipal,
                "Sem treino"
            )

            LegendaCalendario(
                RoxoPrincipal,
                "1 treino"
            )

            LegendaCalendario(
                RoxoEscuro,
                "2 ou mais"
            )
        }

        selecionado?.let { data ->

            val quantidade = frequencia[data] ?: 0

            Spacer(Modifier.height(14.dp))

            Text(

                text =
                    data.format(
                        DateTimeFormatter.ofPattern(
                            "dd/MM/yyyy"
                        )
                    ) +
                            " · " +
                            if (quantidade == 1) {
                                "1 treino concluído"
                            } else {
                                "$quantidade treinos concluídos"
                            },

                color = RoxoPrincipal,

                style = MaterialTheme
                    .typography.bodyMedium
            )
        }
    }
}

@Composable
private fun LegendaCalendario(
    cor: Color,
    titulo: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(
                    RoundedCornerShape(4.dp)
                )
                .background(cor)
        )

        Spacer(Modifier.width(5.dp))

        Text(
            titulo,

            style = MaterialTheme.typography.labelSmall,

            color = TextoSecundario
        )
    }
}

// ============================================
// SELETOR DE GRÁFICO
// ============================================

@Composable
fun SeletorEvolucao(
    titulo: String,
    selecionado: String,
    opcoes: List<String>,
    alterar: (String) -> Unit
) {

    var aberto by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            titulo,

            style = MaterialTheme.typography.titleSmall,

            color = TextoPrincipal
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(

                onClick = {
                    aberto = true
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = FormatoCampo
            ) {

                Text(
                    selecionado,

                    modifier = Modifier.weight(1f),

                    color = RoxoPrincipal
                )

                Icon(
                    Icons.Outlined.ArrowDropDown,
                    contentDescription = null
                )
            }

            DropdownMenu(

                expanded = aberto,

                onDismissRequest = {
                    aberto = false
                },

                modifier = Modifier.heightIn(
                    max = 320.dp
                ),

                containerColor = FundoCard
            ) {

                opcoes.forEach { opcao ->

                    DropdownMenuItem(

                        text = {
                            Text(opcao)
                        },

                        onClick = {

                            alterar(opcao)

                            aberto = false
                        }
                    )
                }
            }
        }
    }
}