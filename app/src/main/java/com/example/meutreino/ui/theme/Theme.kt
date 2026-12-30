package com.example.meutreino.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme

import androidx.compose.runtime.Composable

private val EsquemaCores = lightColorScheme(

    // Cores primárias

    primary = RoxoPrincipal,

    onPrimary = TextoBranco,

    primaryContainer = LilasPrincipal,

    onPrimaryContainer = RoxoEscuro,

    // Cores secundárias

    secondary = RoxoSecundario,

    onSecondary = TextoBranco,

    secondaryContainer = LilasClaro,

    onSecondaryContainer = RoxoEscuro,

    // Cores terciárias

    tertiary = RoxoMedio,

    onTertiary = TextoBranco,

    tertiaryContainer = LilasMedio,

    onTertiaryContainer = RoxoEscuro,

    // Fundos

    background = FundoPrincipal,

    onBackground = TextoPrincipal,

    surface = FundoCard,

    onSurface = TextoPrincipal,

    surfaceVariant = FundoSecundario,

    onSurfaceVariant = TextoSecundario,

    surfaceTint = RoxoPrincipal,

    surfaceContainer = FundoSecundario,

    surfaceContainerLow = LilasClaro,

    surfaceContainerHigh = LilasPrincipal,

    // Bordas

    outline = RoxoClaro,

    outlineVariant = LilasBorda,

    // Erros

    error = VermelhoErro,

    onError = TextoBranco,

    errorContainer = VermelhoErroClaro,

    onErrorContainer = VermelhoErro
)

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