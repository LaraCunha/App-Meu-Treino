package com.example.meutreino.ui.screens.diario

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.meutreino.data.local.dao.ItemHistorico
import com.example.meutreino.ui.components.CardApp
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.HistoricoViewModel

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val idiomaCalendario =
    Locale.forLanguageTag("pt-BR")

private val modalidadesCalendario = listOf(
    "Musculação",
    "Yoga",
    "Corrida"
)

private fun corModalidadeCalendario(
    modalidade: String
): Color {

    return when (modalidade) {

        "Musculação" -> MusculacaoIcone

        "Yoga" -> YogaIcone

        "Corrida" -> CorridaIcone

        else -> RoxoPrincipal
    }
}

private fun fundoModalidadeCalendario(
    modalidade: String
): Color {

    return when (modalidade) {

        "Musculação" -> MusculacaoFundo

        "Yoga" -> YogaFundo

        "Corrida" -> CorridaFundo

        else -> FundoSecundario
    }
}

@Composable
fun CalendarioDiario(

    vm: HistoricoViewModel,

    historico: List<ItemHistorico>,

    diaSelecionado: LocalDate?,

    aoSelecionarDia: (LocalDate?) -> Unit

) {

    val mes = vm.mesSelecionado

    val hoje = LocalDate.now()

    val tituloMes = mes.format(

        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            idiomaCalendario
        )

    ).replaceFirstChar {
        it.uppercase()
    }

    val registrosPorDia = remember(historico, mes) {

        historico
            .filter {
                YearMonth.from(it.dia) == mes
            }
            .groupBy {
                it.dia
            }
    }

    CardApp {

        // CABEÇALHO

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            IconButton(

                enabled = !vm.todosOsMeses,

                onClick = {

                    aoSelecionarDia(null)

                    vm.mesAnterior()
                }

            ) {

                Icon(

                    Icons.Outlined.ChevronLeft,

                    contentDescription = "Mês anterior",

                    tint = if (vm.todosOsMeses) {
                        TextoDesabilitado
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

                modifier = Modifier.weight(1f),

                textAlign = TextAlign.Center,

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                color = TextoPrincipal
            )

            val podeAvancar =
                !vm.todosOsMeses &&
                        mes < YearMonth.now()

            IconButton(

                enabled = podeAvancar,

                onClick = {

                    aoSelecionarDia(null)

                    vm.proximoMes()
                }

            ) {

                Icon(

                    Icons.Outlined.ChevronRight,

                    contentDescription = "Próximo mês",

                    tint = if (podeAvancar) {
                        RoxoPrincipal
                    } else {
                        TextoDesabilitado
                    }
                )
            }
        }

        if (!vm.todosOsMeses) {

            Spacer(Modifier.height(12.dp))

            // DIAS DA SEMANA

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                listOf(

                    "Seg", "Ter", "Qua",
                    "Qui", "Sex", "Sáb", "Dom"

                ).forEach { dia ->

                    Text(

                        text = dia,

                        modifier = Modifier.weight(1f),

                        textAlign = TextAlign.Center,

                        style = MaterialTheme
                            .typography.labelSmall,

                        color = TextoSecundario
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val primeiroDia = mes.atDay(1)

            val deslocamento =
                primeiroDia.dayOfWeek.value - 1

            val quantidadeDias =
                mes.lengthOfMonth()

            val quantidadeSemanas =
                (deslocamento + quantidadeDias + 6) / 7

            // GRADE DO CALENDÁRIO

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                repeat(quantidadeSemanas) { semana ->

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(4.dp)

                    ) {

                        repeat(7) { coluna ->

                            val numeroDia =
                                semana * 7 +
                                        coluna -
                                        deslocamento + 1

                            if (

                                numeroDia < 1 ||
                                numeroDia > quantidadeDias

                            ) {

                                Spacer(

                                    Modifier
                                        .weight(1f)
                                        .height(43.dp)
                                )

                            } else {

                                val data =
                                    mes.atDay(numeroDia)

                                val treinos =
                                    registrosPorDia[data]
                                        .orEmpty()

                                val modalidades =
                                    modalidadesCalendario
                                        .filter { modalidade ->

                                            treinos.any {
                                                it.modalidade ==
                                                        modalidade
                                            }
                                        }

                                CelulaCalendarioDiario(

                                    data = data,

                                    modalidades = modalidades,

                                    selecionado =
                                        diaSelecionado == data,

                                    hoje = data == hoje,

                                    habilitado =
                                        !data.isAfter(hoje),

                                    modifier =
                                        Modifier.weight(1f),

                                    onClick = {

                                        aoSelecionarDia(

                                            if (
                                                diaSelecionado ==
                                                data
                                            ) {

                                                null

                                            } else {

                                                data
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // LEGENDA

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceEvenly,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                modalidadesCalendario.forEach {

                    LegendaCalendarioDiario(it)
                }
            }

            // DIA SELECIONADO

            if (diaSelecionado != null) {

                Spacer(Modifier.height(14.dp))

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(8.dp))

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = diaSelecionado.format(

                                DateTimeFormatter.ofPattern(
                                    "dd 'de' MMMM",
                                    idiomaCalendario
                                )
                            ),

                            style = MaterialTheme
                                .typography.titleSmall,

                            color = TextoPrincipal,

                            fontWeight = FontWeight.Bold
                        )

                        val quantidade =
                            registrosPorDia[diaSelecionado]
                                .orEmpty()
                                .size

                        Text(

                            text = if (quantidade == 1) {

                                "1 treino registrado"

                            } else {

                                "$quantidade treinos registrados"
                            },

                            style = MaterialTheme
                                .typography.bodySmall,

                            color = TextoSecundario
                        )
                    }

                    TextButton(

                        onClick = {
                            aoSelecionarDia(null)
                        }

                    ) {

                        Text("Ver mês")
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // NAVEGAÇÃO RÁPIDA

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.Center

        ) {

            TextButton(

                onClick = {

                    aoSelecionarDia(null)

                    vm.voltarMesAtual()
                }

            ) {

                Icon(

                    Icons.Outlined.Today,

                    contentDescription = null,

                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(5.dp))

                Text("Mês atual")
            }

            TextButton(

                onClick = {

                    aoSelecionarDia(null)

                    vm.alternarTodosOsMeses()
                }

            ) {

                Icon(

                    Icons.Outlined.History,

                    contentDescription = null,

                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(5.dp))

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

// ============================================
// CÉLULA DO CALENDÁRIO
// ============================================

@Composable
private fun CelulaCalendarioDiario(

    data: LocalDate,

    modalidades: List<String>,

    selecionado: Boolean,

    hoje: Boolean,

    habilitado: Boolean,

    modifier: Modifier = Modifier,

    onClick: () -> Unit

) {

    val fundo = when {

        !habilitado -> FundoPrincipal

        modalidades.size == 1 ->

            fundoModalidadeCalendario(
                modalidades.first()
            )

        modalidades.size > 1 ->

            LilasSelecionado

        else -> FundoSecundario
    }

    val borda = when {

        selecionado -> BorderStroke(
            2.dp,
            RoxoPrincipal
        )

        hoje -> BorderStroke(
            1.dp,
            RoxoClaro
        )

        else -> null
    }

    Surface(

        onClick = onClick,

        enabled = habilitado,

        modifier = modifier.height(43.dp),

        shape = RoundedCornerShape(10.dp),

        color = fundo,

        border = borda

    ) {

        Column(

            modifier = Modifier.fillMaxSize(),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center

        ) {

            Text(

                text = data.dayOfMonth.toString(),

                color = if (habilitado) {

                    TextoPrincipal

                } else {

                    TextoDesabilitado
                },

                fontWeight = if (
                    selecionado || hoje
                ) {

                    FontWeight.Bold

                } else {

                    FontWeight.Normal
                },

                style = MaterialTheme
                    .typography.bodySmall
            )

            Spacer(Modifier.height(4.dp))

            Row(

                modifier = Modifier.height(5.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(2.dp),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                modalidades.forEach {

                    Box(

                        modifier = Modifier
                            .size(5.dp)
                            .background(
                                color =
                                    corModalidadeCalendario(it),

                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

// ============================================
// LEGENDA DAS MODALIDADES
// ============================================

@Composable
private fun LegendaCalendarioDiario(
    modalidade: String
) {

    Row(

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(4.dp)

    ) {

        Box(

            modifier = Modifier
                .size(8.dp)
                .background(

                    color =
                        corModalidadeCalendario(modalidade),

                    shape = CircleShape
                )
        )

        Text(

            text = modalidade,

            color = TextoSecundario,

            style = MaterialTheme.typography.labelSmall
        )
    }
}