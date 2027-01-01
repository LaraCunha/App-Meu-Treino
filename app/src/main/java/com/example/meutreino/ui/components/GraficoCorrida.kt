package com.example.meutreino.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.meutreino.ui.viewmodel.IntervaloFormularioCorrida

fun corIntervaloCorrida(tipo: String): Color {
    return when (tipo) {
        "AQUECIMENTO" -> Color(0xFFE8C78C)
        "CAMINHADA" -> Color(0xFFB9DDF1)
        "CORRIDA" -> Color(0xFF729FCF)
        "DESACELERACAO" -> Color(0xFFBBDCC9)
        else -> Color(0xFFD8CBEA)
    }
}

fun corTextoIntervaloCorrida(tipo: String): Color {
    return when (tipo) {
        "AQUECIMENTO" -> Color(0xFF89662D)
        "CAMINHADA" -> Color(0xFF427A9D)
        "CORRIDA" -> Color(0xFF416A9D)
        "DESACELERACAO" -> Color(0xFF487D61)
        else -> Color(0xFF79649A)
    }
}

private data class SegmentoCorrida(
    val tipo: String,
    val segundos: Int,
    val velocidade: Float
)

@Composable
fun GraficoCorrida(
    intervalos: List<IntervaloFormularioCorrida>,
    modifier: Modifier = Modifier
) {
    val segmentos = intervalos.mapNotNull { item ->

        val segundos = item.duracaoTotal() ?: 0

        val velocidade = item.velocidade
            .replace(",", ".")
            .toFloatOrNull()
            ?.takeIf { it.isFinite() && it >= 0f }
            ?: 0f

        if (segundos > 0) {
            SegmentoCorrida(
                tipo = item.tipo,
                segundos = segundos,
                velocidade = velocidade
            )
        } else {
            null
        }
    }

    val totalSegundos = segmentos.sumOf {
        it.segundos
    }

    val velocidadeMaxima = segmentos
        .maxOfOrNull { it.velocidade }
        ?.coerceAtLeast(1f) ?: 1f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F9FD)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = "Sequência da esteira",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF416A9D)
            )

            Text(
                text = "Duração e velocidade dos intervalos",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF738496)
            )

            if (segmentos.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Preencha os intervalos para visualizar o gráfico.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF738496)
                    )
                }

            } else {

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                ) {
                    val alturaUtil = size.height - 4.dp.toPx()
                    val larguraTotal = size.width

                    for (linha in 0..4) {
                        val y = alturaUtil * linha / 4f

                        drawLine(
                            color = Color(0xFFE0E9F2),
                            start = Offset(0f, y),
                            end = Offset(larguraTotal, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    var x = 0f

                    segmentos.forEach { segmento ->

                        val largura = larguraTotal *
                                segmento.segundos.toFloat() /
                                totalSegundos.toFloat()

                        val altura = (
                                alturaUtil *
                                        segmento.velocidade /
                                        velocidadeMaxima
                                ).coerceIn(
                                3.dp.toPx(),
                                alturaUtil
                            )

                        val espaco = minOf(
                            3.dp.toPx(),
                            largura * 0.15f
                        )

                        drawRoundRect(
                            color = corIntervaloCorrida(
                                segmento.tipo
                            ),
                            topLeft = Offset(
                                x + espaco / 2,
                                alturaUtil - altura
                            ),
                            size = Size(
                                largura - espaco,
                                altura
                            ),
                            cornerRadius = CornerRadius(
                                4.dp.toPx(),
                                4.dp.toPx()
                            )
                        )

                        x += largura
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    for (i in 0..4) {

                        val segundos =
                            totalSegundos * i / 4

                        Text(
                            text = formatarTempoGrafico(
                                segundos
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF738496)
                        )
                    }
                }

                HorizontalDivider(
                    color = Color(0xFFE0E9F2)
                )

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        LegendaCorrida(
                            "AQUECIMENTO",
                            "Aquecimento"
                        )

                        LegendaCorrida(
                            "CAMINHADA",
                            "Caminhada"
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        LegendaCorrida(
                            "CORRIDA",
                            "Corrida"
                        )

                        LegendaCorrida(
                            "DESACELERACAO",
                            "Desaceleração"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendaCorrida(
    tipo: String,
    nome: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color = corIntervaloCorrida(tipo),
                    shape = RoundedCornerShape(3.dp)
                )
        )

        Text(
            text = nome,
            style = MaterialTheme.typography.labelMedium,
            color = corTextoIntervaloCorrida(tipo)
        )
    }
}

private fun formatarTempoGrafico(
    segundos: Int
): String {
    val minutos = segundos / 60
    val restante = segundos % 60

    return "$minutos:${restante.toString().padStart(2, '0')}"
}