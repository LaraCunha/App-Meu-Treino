package com.example.meutreino.utils

import java.text.Normalizer
import java.util.Locale

private val marcasDiacriticas = Regex("\\p{M}+")

fun String.normalizarPesquisa(): String {

    return Normalizer.normalize(
        this,
        Normalizer.Form.NFD
    )
        .replace(marcasDiacriticas, "")
        .lowercase(Locale.ROOT)
        .trim()
}

fun String.correspondePesquisa(
    pesquisa: String
): Boolean {

    return this.normalizarPesquisa()
        .contains(pesquisa.normalizarPesquisa())
}