package com.example.meutreino.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// ============================================
// TEMA CLARO DO MEU TREINO
// ============================================

private val EsquemaCores = lightColorScheme(

    // CORES PRIMÁRIAS

    primary = RoxoPrincipal,

    onPrimary = TextoBranco,

    primaryContainer = LilasPrincipal,

    onPrimaryContainer = TextoPrincipal,

    // CORES SECUNDÁRIAS

    secondary = RoxoSecundario,

    onSecondary = TextoBranco,

    secondaryContainer = LilasSelecionado,

    onSecondaryContainer = TextoPrincipal,

    // CORES TERCIÁRIAS

    tertiary = MusculacaoIcone,

    onTertiary = TextoBranco,

    tertiaryContainer = RosaPastel,

    onTertiaryContainer = TextoPrincipal,

    // FUNDOS

    background = FundoPrincipal,

    onBackground = TextoPrincipal,

    surface = FundoCard,

    onSurface = TextoPrincipal,

    surfaceVariant = FundoSecundario,

    onSurfaceVariant = TextoSecundario,

    surfaceTint = RoxoPrincipal,

    // SUPERFÍCIES

    surfaceBright = FundoCard,

    surfaceDim = LilasBorda,

    surfaceContainerLowest = FundoCard,

    surfaceContainerLow = FundoCard,

    surfaceContainer = FundoSecundario,

    surfaceContainerHigh = LilasClaro,

    surfaceContainerHighest = LilasPrincipal,

    // BORDAS

    outline = RoxoClaro,

    outlineVariant = LilasBorda,

    // ERROS

    error = VermelhoErro,

    onError = TextoBranco,

    errorContainer = VermelhoErroClaro,

    onErrorContainer = VermelhoErro,

    // MENSAGENS E CONTRASTES

    inverseSurface = TextoPrincipal,

    inverseOnSurface = TextoBranco,

    inversePrimary = LilasMedio
)

// ============================================
// APLICAÇÃO DO TEMA
// ============================================

@Composable
fun MeuTreinoTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(

        colorScheme = EsquemaCores,

        typography = Typography,

        shapes = FormasApp,

        content = content
    )
}