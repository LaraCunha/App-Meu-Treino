package com.example.meutreino.ui.screens.treinos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Unarchive

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.FichaViewModel

@Composable
fun ListaFichas(
    vm: FichaViewModel,
    modifier: Modifier = Modifier
) {

    val ativas by vm.fichasAtivas
        .collectAsStateWithLifecycle()

    val arquivadas by vm.fichasArquivadas
        .collectAsStateWithLifecycle()

    var mostrarArquivadas by rememberSaveable {
        mutableStateOf(false)
    }

    var fichaParaArquivar by remember {
        mutableStateOf<Ficha?>(null)
    }

    val lista = if (mostrarArquivadas) {
        arquivadas
    } else {
        ativas
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            top = 4.dp,
            bottom = 24.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        item {

            BotaoPrincipal(

                texto = "Nova ficha",

                icone = Icons.Outlined.Add,

                habilitado = !vm.salvando,

                onClick = {
                    vm.novaFicha()
                }
            )
        }

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = if (mostrarArquivadas) {
                        "Arquivadas"
                    } else {
                        "Minhas fichas"
                    },

                    style = MaterialTheme.typography.titleLarge,

                    color = TextoPrincipal
                )

                TextButton(
                    onClick = {
                        mostrarArquivadas = !mostrarArquivadas
                    }
                ) {

                    Text(
                        text = if (mostrarArquivadas) {
                            "Ver ativas"
                        } else {
                            "Arquivadas (${arquivadas.size})"
                        }
                    )
                }
            }
        }

        if (lista.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = if (mostrarArquivadas) {
                        "Nenhuma ficha arquivada"
                    } else {
                        "Vamos montar seu treino?"
                    },

                    descricao = if (mostrarArquivadas) {
                        "Suas fichas antigas aparecerão aqui."
                    } else {
                        "Crie sua primeira ficha e escolha seus exercícios."
                    },

                    icone = Icons.Outlined.FitnessCenter
                )
            }

        } else {

            items(
                items = lista,
                key = { it.id }
            ) { ficha ->

                CardFicha(

                    ficha = ficha,

                    aoEditar = {
                        vm.abrirFicha(ficha)
                    },

                    aoDuplicar = {
                        vm.abrirFicha(
                            ficha = ficha,
                            duplicar = true
                        )
                    },

                    aoArquivar = {
                        fichaParaArquivar = ficha
                    },

                    aoReativar = {
                        vm.reativarFicha(ficha.id)
                    }
                )
            }
        }
    }

    fichaParaArquivar?.let { ficha ->

        AlertDialog(

            onDismissRequest = {
                fichaParaArquivar = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Arquivar ficha ${ficha.nome}?")
            },

            text = {

                Text(
                    "A ficha será removida da tela inicial. " +
                            "Seu histórico de treinos será preservado."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        vm.arquivarFicha(ficha.id)

                        fichaParaArquivar = null
                    }
                ) {

                    Text("Arquivar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        fichaParaArquivar = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// ============================================
// CARD INDIVIDUAL DA FICHA
// ============================================

@Composable
private fun CardFicha(
    ficha: Ficha,
    aoEditar: () -> Unit,
    aoDuplicar: () -> Unit,
    aoArquivar: () -> Unit,
    aoReativar: () -> Unit
) {

    var menuAberto by remember {
        mutableStateOf(false)
    }

    CardApp {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                color = LilasPrincipal,
                shape = FormatoIcone
            ) {

                Box(
                    modifier = Modifier
                        .sizeIn(
                            minWidth = 48.dp,
                            minHeight = 48.dp,
                            maxWidth = 90.dp
                        )
                        .padding(10.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = ficha.nome,
                        color = RoxoPrincipal,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Text(
                text = ficha.titulo,

                modifier = Modifier.weight(1f),

                color = TextoPrincipal,

                style = MaterialTheme.typography.titleMedium
            )

            Box {

                IconButton(
                    onClick = {
                        menuAberto = true
                    }
                ) {

                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Opções",
                        tint = RoxoPrincipal
                    )
                }

                DropdownMenu(

                    expanded = menuAberto,

                    onDismissRequest = {
                        menuAberto = false
                    },

                    containerColor = FundoCard
                ) {

                    if (ficha.ativa) {

                        DropdownMenuItem(

                            text = {
                                Text("Editar")
                            },

                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null
                                )
                            },

                            onClick = {
                                menuAberto = false
                                aoEditar()
                            }
                        )
                    }

                    DropdownMenuItem(

                        text = {
                            Text("Duplicar")
                        },

                        leadingIcon = {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = null
                            )
                        },

                        onClick = {
                            menuAberto = false
                            aoDuplicar()
                        }
                    )

                    if (ficha.ativa) {

                        DropdownMenuItem(

                            text = {
                                Text("Arquivar")
                            },

                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Archive,
                                    contentDescription = null
                                )
                            },

                            onClick = {
                                menuAberto = false
                                aoArquivar()
                            }
                        )

                    } else {

                        DropdownMenuItem(

                            text = {
                                Text("Recuperar")
                            },

                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Unarchive,
                                    contentDescription = null
                                )
                            },

                            onClick = {
                                menuAberto = false
                                aoReativar()
                            }
                        )
                    }
                }
            }
        }
    }
}