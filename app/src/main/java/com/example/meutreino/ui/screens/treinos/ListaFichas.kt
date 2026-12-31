package com.example.meutreino.ui.screens.treinos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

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

    var fichaParaExcluir by remember {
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

        // ====================================
        // NOVA FICHA
        // ====================================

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

        // ====================================
        // CABEÇALHO
        // ====================================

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

                    style = MaterialTheme
                        .typography.titleLarge,

                    color = TextoPrincipal
                )

                TextButton(
                    onClick = {
                        mostrarArquivadas =
                            !mostrarArquivadas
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

        // ====================================
        // ESTADO VAZIO
        // ====================================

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

            // ====================================
            // LISTAGEM
            // ====================================

            items(
                items = lista,
                key = { it.id }
            ) { ficha ->

                CardFicha(
                    ficha = ficha,

                    habilitado = !vm.salvando,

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
                    },

                    aoExcluir = {
                        fichaParaExcluir = ficha
                    }
                )
            }
        }
    }

    // ========================================
    // CONFIRMAÇÃO DE ARQUIVAMENTO
    // ========================================

    fichaParaArquivar?.let { ficha ->

        AlertDialog(

            onDismissRequest = {
                fichaParaArquivar = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {
                Icon(
                    imageVector = Icons.Outlined.Archive,
                    contentDescription = null,
                    tint = RoxoPrincipal,
                    modifier = Modifier.size(32.dp)
                )
            },

            title = {
                Text("Arquivar ficha ${ficha.nome}?")
            },

            text = {

                Text(
                    "A ficha será removida da tela inicial. " +
                            "Você poderá recuperá-la quando quiser. " +
                            "Seu histórico será preservado."
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !vm.salvando,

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

    // ========================================
    // CONFIRMAÇÃO DE EXCLUSÃO
    // ========================================

    fichaParaExcluir?.let { ficha ->

        AlertDialog(

            onDismissRequest = {
                fichaParaExcluir = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    imageVector =
                        Icons.Outlined.DeleteOutline,

                    contentDescription = null,

                    tint = VermelhoErro,

                    modifier = Modifier.size(34.dp)
                )
            },

            title = {

                Text(
                    text = "Excluir ficha ${ficha.nome}?",
                    color = TextoPrincipal
                )
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = ficha.titulo,

                        style = MaterialTheme
                            .typography.titleMedium,

                        color = TextoPrincipal
                    )

                    Text(
                        text =
                            "A ficha e seu planejamento " +
                                    "serão excluídos permanentemente.",

                        color = TextoSecundario
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),

                        shape = FormatoCampo,

                        color = LilasPrincipal
                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Outlined.History,

                                contentDescription = null,

                                tint = RoxoPrincipal
                            )

                            Text(
                                text =
                                    "Seus treinos realizados " +
                                            "e seu histórico serão preservados.",

                                style = MaterialTheme
                                    .typography.bodyMedium,

                                color = RoxoEscuro
                            )
                        }
                    }

                    Text(
                        text =
                            "Essa ação não poderá ser desfeita.",

                        style = MaterialTheme
                            .typography.bodySmall,

                        color = VermelhoErro
                    )
                }
            },

            confirmButton = {

                Button(
                    enabled = !vm.salvando,

                    onClick = {
                        vm.excluirFicha(ficha.id)
                        fichaParaExcluir = null
                    },

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = VermelhoErro,
                        contentColor = TextoBranco
                    )
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.DeleteOutline,

                        contentDescription = null,

                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Excluir")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        fichaParaExcluir = null
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = RoxoPrincipal
                    )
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
    habilitado: Boolean,
    aoEditar: () -> Unit,
    aoDuplicar: () -> Unit,
    aoArquivar: () -> Unit,
    aoReativar: () -> Unit,
    aoExcluir: () -> Unit
) {

    var menuAberto by remember {
        mutableStateOf(false)
    }

    CardApp {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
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

                        style = MaterialTheme
                            .typography.titleLarge
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Text(
                text = ficha.titulo,

                modifier = Modifier.weight(1f),

                color = TextoPrincipal,

                style = MaterialTheme
                    .typography.titleMedium
            )

            Box {

                IconButton(
                    enabled = habilitado,

                    onClick = {
                        menuAberto = true
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.MoreVert,

                        contentDescription =
                            "Opções da ficha ${ficha.nome}",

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

                    // EDITAR

                    if (ficha.ativa) {

                        DropdownMenuItem(

                            text = {
                                Text("Editar")
                            },

                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = RoxoPrincipal
                                )
                            },

                            onClick = {
                                menuAberto = false
                                aoEditar()
                            }
                        )
                    }

                    // DUPLICAR

                    DropdownMenuItem(

                        text = {
                            Text("Duplicar")
                        },

                        leadingIcon = {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                tint = RoxoPrincipal
                            )
                        },

                        onClick = {
                            menuAberto = false
                            aoDuplicar()
                        }
                    )

                    // ARQUIVAR OU RECUPERAR

                    if (ficha.ativa) {

                        DropdownMenuItem(

                            text = {
                                Text("Arquivar")
                            },

                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Archive,
                                    contentDescription = null,
                                    tint = RoxoPrincipal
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
                                    contentDescription = null,
                                    tint = RoxoPrincipal
                                )
                            },

                            onClick = {
                                menuAberto = false
                                aoReativar()
                            }
                        )
                    }

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    // EXCLUIR

                    DropdownMenuItem(

                        text = {
                            Text(
                                text = "Excluir",
                                color = VermelhoErro
                            )
                        },

                        leadingIcon = {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = VermelhoErro
                            )
                        },

                        onClick = {
                            menuAberto = false
                            aoExcluir()
                        }
                    )
                }
            }
        }
    }
}