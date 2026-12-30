package com.example.meutreino.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.example.meutreino.data.local.entity.SerieRealizada
import com.example.meutreino.ui.theme.*

@Composable
fun SerieTreinoCard(

    serie: SerieRealizada,

    serieAnterior: SerieRealizada?,

    habilitado: Boolean = true,

    aoSalvar: (SerieRealizada) -> Unit,

    aoRemover: () -> Unit,

    aoErro: (String) -> Unit
) {

    var carga by rememberSaveable(serie.id) {

        mutableStateOf(
            serie.cargaKg
                ?.toString()
                ?.removeSuffix(".0")
                ?.replace(".", ",")
                .orEmpty()
        )
    }

    var repeticoes by rememberSaveable(serie.id) {

        mutableStateOf(
            serie.repeticoes?.toString().orEmpty()
        )
    }

    var concluida by rememberSaveable(serie.id) {

        mutableStateOf(serie.concluida)
    }

    var confirmarRemocao by remember {
        mutableStateOf(false)
    }

    fun salvar(
        novaCarga: String = carga,
        novasRepeticoes: String = repeticoes,
        novaConclusao: Boolean = concluida
    ) {

        val cargaConvertida = novaCarga
            .replace(",", ".")
            .toDoubleOrNull()

        val repsConvertidas =
            novasRepeticoes.toIntOrNull()

        if (
            novaCarga.isNotBlank() &&
            cargaConvertida == null
        ) {
            return
        }

        if (
            novasRepeticoes.isNotBlank() &&
            repsConvertidas == null
        ) {
            return
        }

        aoSalvar(
            serie.copy(
                cargaKg = cargaConvertida,
                repeticoes = repsConvertidas,
                concluida = novaConclusao
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            // Número da série

            Column(

                modifier = Modifier.width(32.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = serie.numeroSerie.toString(),

                    style = MaterialTheme.typography.titleMedium,

                    color = if (concluida) {
                        RoxoPrincipal
                    } else {
                        TextoPrincipal
                    }
                )

                if (serie.lado != "AMBOS") {

                    Text(
                        text = if (serie.lado == "DIREITO") {
                            "D"
                        } else {
                            "E"
                        },

                        color = TextoSecundario,

                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Carga

            OutlinedTextField(

                value = carga,

                onValueChange = { valor ->

                    if (
                        valor.matches(
                            Regex("^\\d{0,5}([.,]\\d{0,2})?$")
                        )
                    ) {

                        carga = valor

                        salvar(
                            novaCarga = valor
                        )
                    }
                },

                enabled = habilitado && !concluida,

                modifier = Modifier.weight(1f),

                singleLine = true,

                shape = FormatoCampo,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),

                colors = coresCampoSerie()
            )

            // Repetições

            OutlinedTextField(

                value = repeticoes,

                onValueChange = { valor ->

                    if (
                        valor.length <= 4 &&
                        valor.all { it.isDigit() }
                    ) {

                        repeticoes = valor

                        salvar(
                            novasRepeticoes = valor
                        )
                    }
                },

                enabled = habilitado && !concluida,

                modifier = Modifier.weight(1f),

                singleLine = true,

                shape = FormatoCampo,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                colors = coresCampoSerie()
            )

            // Marcar série

            Checkbox(

                checked = concluida,

                enabled = habilitado,

                onCheckedChange = { marcado ->

                    if (
                        marcado &&
                        (repeticoes.toIntOrNull() ?: 0) <= 0
                    ) {

                        aoErro(
                            "Informe as repetições da série."
                        )

                    } else if (
                        marcado &&
                        carga.isNotBlank() &&
                        carga.replace(",", ".")
                            .toDoubleOrNull() == null
                    ) {

                        aoErro("Informe uma carga válida.")

                    } else {

                        concluida = marcado

                        salvar(
                            novaConclusao = marcado
                        )
                    }
                },

                colors = CheckboxDefaults.colors(

                    checkedColor = RoxoPrincipal,

                    uncheckedColor = RoxoClaro,

                    checkmarkColor = TextoBranco
                )
            )
        }

        // Ações auxiliares

        if (habilitado && !concluida) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement = Arrangement.End
            ) {

                if (serieAnterior?.concluida == true) {

                    TextButton(

                        onClick = {

                            carga = serieAnterior.cargaKg
                                ?.toString()
                                ?.removeSuffix(".0")
                                ?.replace(".", ",")
                                .orEmpty()

                            repeticoes =
                                serieAnterior.repeticoes
                                    ?.toString().orEmpty()

                            salvar(
                                novaCarga = carga,
                                novasRepeticoes = repeticoes,
                                novaConclusao = false
                            )
                        }
                    ) {

                        Icon(
                            Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            text = "Copiar anterior",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                IconButton(
                    onClick = {
                        confirmarRemocao = true
                    }
                ) {

                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Remover série",
                        tint = VermelhoErro,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }

    if (confirmarRemocao) {

        AlertDialog(

            onDismissRequest = {
                confirmarRemocao = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Remover série?")
            },

            text = {
                Text("Os dados desta série serão removidos.")
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarRemocao = false
                        aoRemover()
                    }
                ) {

                    Text(
                        text = "Remover",
                        color = VermelhoErro
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarRemocao = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun coresCampoSerie() =
    OutlinedTextFieldDefaults.colors(

        focusedBorderColor = RoxoPrincipal,

        unfocusedBorderColor = LilasBorda,

        focusedContainerColor = FundoCard,

        unfocusedContainerColor = FundoCard,

        disabledContainerColor = LilasClaro,

        disabledBorderColor = LilasBorda,

        disabledTextColor = RoxoEscuro,

        cursorColor = RoxoPrincipal
    )