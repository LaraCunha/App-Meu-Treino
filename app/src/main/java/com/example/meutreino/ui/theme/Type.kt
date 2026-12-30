package com.example.meutreino.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import com.example.meutreino.R

// ============================================
// FAMÍLIA TIPOGRÁFICA MANROPE
// ============================================

val FontePrincipal = FontFamily(

    Font(
        R.font.manrope_extralight,
        FontWeight.ExtraLight
    ),

    Font(
        R.font.manrope_light,
        FontWeight.Light
    ),

    Font(
        R.font.manrope_regular,
        FontWeight.Normal
    ),

    Font(
        R.font.manrope_medium,
        FontWeight.Medium
    ),

    Font(
        R.font.manrope_semibold,
        FontWeight.SemiBold
    ),

    Font(
        R.font.manrope_bold,
        FontWeight.Bold
    ),

    Font(
        R.font.manrope_extrabold,
        FontWeight.ExtraBold
    )
)

// ============================================
// TIPOGRAFIA DO APLICATIVO
// ============================================

val Typography = Typography(

    displayLarge = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp,
        lineHeight = 48.sp
    ),

    displayMedium = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),

    displaySmall = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 39.sp,
        letterSpacing = (-0.8).sp
    ),

    headlineLarge = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.5).sp
    ),

    headlineMedium = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp
    ),

    headlineSmall = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),

    titleLarge = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),

    titleMedium = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),

    titleSmall = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),

    bodyLarge = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    bodyMedium = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),

    bodySmall = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),

    labelLarge = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),

    labelMedium = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),

    labelSmall = TextStyle(
        fontFamily = FontePrincipal,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)