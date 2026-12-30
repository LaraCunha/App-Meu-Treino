package com.example.meutreino.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*

import androidx.compose.material3.*

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.meutreino.ui.theme.*

// ============================================
// CABEÇALHO
// ============================================

@Composable
fun CabecalhoApp(
    titulo: String,
    icone: ImageVector,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(Dimens.espacoMedio)
    ) {

        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = RoxoPrincipal,
            modifier = Modifier.size(34.dp)
        )

        Text(
            text = titulo,

            style = MaterialTheme.typography.headlineLarge,

            color = TextoPrincipal,

            fontWeight = FontWeight.ExtraBold
        )
    }
}

// ============================================
// TÍTULO DE SEÇÃO
// ============================================

@Composable
fun TituloSecao(
    titulo: String,
    modifier: Modifier = Modifier
) {

    Text(
        text = titulo,

        modifier = modifier,

        style = MaterialTheme.typography.headlineSmall,

        color = TextoPrincipal,

        fontWeight = FontWeight.Bold
    )
}

// ============================================
// CARD PADRÃO
// ============================================

@Composable
fun CardApp(
    modifier: Modifier = Modifier,
    corFundo: Color = FundoCard,
    conteudo: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = corFundo
        ),

        border = BorderStroke(
            width = Dimens.espessuraBorda,
            color = LilasBorda
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = Dimens.elevacaoCard
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.paddingCard),

            content = conteudo
        )
    }
}

// ============================================
// BOTÃO PRINCIPAL
// ============================================

@Composable
fun BotaoPrincipal(
    texto: String,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icone: ImageVector? = null,
    onClick: () -> Unit
) {

    Button(

        onClick = onClick,

        enabled = habilitado,

        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.alturaBotao),

        shape = FormatoBotao,

        colors = ButtonDefaults.buttonColors(

            containerColor = RoxoPrincipal,

            contentColor = TextoBranco,

            disabledContainerColor = LilasDesabilitado,

            disabledContentColor = TextoDesabilitado
        )
    ) {

        if (icone != null) {

            Icon(
                imageVector = icone,
                contentDescription = null,
                modifier = Modifier.size(21.dp)
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )
        }

        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// ============================================
// BOTÃO SECUNDÁRIO
// ============================================

@Composable
fun BotaoSecundario(
    texto: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    OutlinedButton(

        onClick = onClick,

        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.alturaBotao),

        shape = FormatoBotao,

        border = BorderStroke(
            width = 1.dp,
            color = RoxoClaro
        ),

        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = FundoCard,
            contentColor = RoxoPrincipal
        )
    ) {

        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// ============================================
// PROGRESSO SEMANAL
// ============================================

@Composable
fun ProgressoSemanal(
    diasTreinados: Int,
    objetivo: Int,
    modifier: Modifier = Modifier
) {

    if (objetivo <= 0) return

    Row(
        modifier = modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {

        repeat(objetivo) { indice ->

            val concluido = indice < diasTreinados

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.alturaProgresso)
                    .background(
                        color = if (concluido) {
                            RoxoPrincipal
                        } else {
                            FundoCard
                        },

                        shape = FormatoIndicador
                    )
            )
        }
    }
}

// ============================================
// CONTEÚDO VAZIO
// ============================================

@Composable
fun EstadoVazio(
    titulo: String,
    descricao: String,
    icone: ImageVector,
    modifier: Modifier = Modifier
) {

    CardApp(
        modifier = modifier
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(
                imageVector = icone,
                contentDescription = null,
                modifier = Modifier.size(46.dp),
                tint = RoxoMedio
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Text(
                text = titulo,

                style = MaterialTheme.typography.titleMedium,

                color = TextoPrincipal,

                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = descricao,

                style = MaterialTheme.typography.bodyMedium,

                color = TextoSecundario,

                textAlign = TextAlign.Center
            )
        }
    }
}