package com.example.meutreino.ui.screens.treinos

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.FichaViewModel

// ============================================
// LISTAGEM DE FICHAS
// ============================================

@Composable
fun ListaFichas(
    vm: FichaViewModel,
    modifier: Modifier = Modifier,
    modalidade: String = "MUSCULACAO"
) {

    val yoga = modalidade == "YOGA"

    val fundo = if (yoga) {
        YogaFundo
    } else {
        MusculacaoFundo
    }

    val cor = if (yoga) {
        YogaIcone
    } else {
        MusculacaoIcone
    }

    val icone = if (yoga) {
        Icons.Outlined.SelfImprovement
    } else {
        Icons.Outlined.FitnessCenter
    }

    // ========================================
    // FICHAS ATIVAS E ARQUIVADAS
    // ========================================

    val todasAtivas by vm.fichasAtivas
        .collectAsStateWithLifecycle()

    val todasArquivadas by vm.fichasArquivadas
        .collectAsStateWithLifecycle()

    val ativas = remember(
        todasAtivas,
        modalidade
    ) {

        todasAtivas.filter {
            it.modalidade == modalidade
        }
    }

    val arquivadas = remember(
        todasArquivadas,
        modalidade
    ) {

        todasArquivadas.filter {
            it.modalidade == modalidade
        }
    }

    var mostrarArquivadas by rememberSaveable(modalidade) {
        mutableStateOf(false)
    }

    var fichaParaArquivar by remember(modalidade) {
        mutableStateOf<Ficha?>(null)
    }

    var fichaParaExcluir by remember(modalidade) {
        mutableStateOf<Ficha?>(null)
    }

    val lista = if (mostrarArquivadas) {
        arquivadas
    } else {
        ativas
    }

    // ========================================
    // CONTEÚDO
    // ========================================

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            top = 2.dp,
            bottom = 30.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        // BOTÃO DE CRIAÇÃO

        item(
            key = "nova_$modalidade"
        ) {

            Surface(

                onClick = {
                    vm.novaFicha(modalidade)
                },

                enabled = !vm.salvando,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),

                color = fundo,

                shape = FormatoBotao

            ) {

                Row(

                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 14.dp
                    ),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.Center

                ) {

                    Icon(

                        imageVector = Icons.Outlined.Add,

                        contentDescription = null,

                        tint = cor,

                        modifier = Modifier.size(23.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(

                        text = if (yoga) {
                            "Nova prática de yoga"
                        } else {
                            "Nova ficha de treino"
                        },

                        style = MaterialTheme.typography
                            .labelLarge,

                        fontWeight = FontWeight.Bold,

                        color = TextoPrincipal
                    )
                }
            }
        }

        // CABEÇALHO

        item(
            key = "cabecalho_$modalidade"
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = when {

                            mostrarArquivadas ->
                                "Arquivadas"

                            yoga ->
                                "Minhas práticas"

                            else ->
                                "Minhas fichas"
                        },

                        style = MaterialTheme.typography
                            .titleLarge,

                        color = TextoPrincipal,

                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(

                        text = when {

                            yoga && lista.size == 1 ->
                                "1 prática"

                            yoga ->
                                "${lista.size} práticas"

                            lista.size == 1 ->
                                "1 ficha"

                            else ->
                                "${lista.size} fichas"
                        },

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = TextoSecundario
                    )
                }

                TextButton(

                    enabled = !vm.salvando,

                    onClick = {
                        mostrarArquivadas =
                            !mostrarArquivadas
                    }

                ) {

                    Icon(

                        imageVector = if (mostrarArquivadas) {
                            Icons.Outlined.FolderOpen
                        } else {
                            Icons.Outlined.Archive
                        },

                        contentDescription = null,

                        tint = cor,

                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(

                        text = if (mostrarArquivadas) {
                            "Ver ativas"
                        } else {
                            "Arquivadas (${arquivadas.size})"
                        },

                        color = TextoPrincipal,

                        style = MaterialTheme.typography
                            .labelMedium
                    )
                }
            }
        }

        // ESTADO VAZIO

        if (lista.isEmpty()) {

            item(
                key = "vazio_$modalidade"
            ) {

                EstadoVazio(

                    titulo = when {

                        mostrarArquivadas && yoga ->
                            "Nenhuma prática arquivada"

                        mostrarArquivadas ->
                            "Nenhuma ficha arquivada"

                        yoga ->
                            "Yoga Ashtanga"

                        else ->
                            "Vamos montar seu treino?"
                    },

                    descricao = when {

                        mostrarArquivadas ->
                            "Os itens arquivados aparecerão aqui."

                        yoga ->
                            "Monte sua sequência de posturas e saudações."

                        else ->
                            "Crie sua primeira ficha e escolha seus exercícios."
                    },

                    icone = if (mostrarArquivadas) {
                        Icons.Outlined.Archive
                    } else {
                        icone
                    }
                )
            }
        }

        // FICHAS

        items(
            items = lista,
            key = { it.id }
        ) { ficha ->

            CardFichaModalidade(

                ficha = ficha,

                yoga = yoga,

                fundo = fundo,

                cor = cor,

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

                Surface(
                    color = fundo,
                    shape = FormatoIcone
                ) {

                    Box(
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Archive,
                            contentDescription = null,
                            tint = cor,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                }
            },

            title = {

                Text(
                    if (yoga) {
                        "Arquivar prática?"
                    } else {
                        "Arquivar ficha?"
                    }
                )
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = ficha.titulo,

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = TextoPrincipal
                    )

                    Text(
                        text = if (yoga) {
                            "A prática será removida da tela inicial. " +
                                    "Você poderá recuperá-la na aba Yoga."
                        } else {
                            "A ficha será removida da tela inicial. " +
                                    "Você poderá recuperá-la na aba Musculação."
                        },

                        color = TextoSecundario
                    )

                    AvisoHistoricoPreservado(
                        yoga = yoga
                    )
                }
            },

            confirmButton = {

                TextButton(

                    enabled = !vm.salvando,

                    onClick = {

                        vm.arquivarFicha(ficha.id)

                        fichaParaArquivar = null
                    }

                ) {

                    Text(
                        text = "Arquivar",
                        color = RoxoPrincipal
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        fichaParaArquivar = null
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = TextoSecundario
                    )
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

                Surface(
                    color = VermelhoErroClaro,
                    shape = FormatoIcone
                ) {

                    Box(
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = VermelhoErro,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },

            title = {

                Text(
                    text = if (yoga) {
                        "Excluir prática?"
                    } else {
                        "Excluir ficha ${ficha.nome}?"
                    },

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

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = TextoPrincipal
                    )

                    Text(

                        text = if (yoga) {

                            "A prática e sua sequência de posturas " +
                                    "serão excluídas permanentemente."

                        } else {

                            "A ficha e seu planejamento serão " +
                                    "excluídos permanentemente."
                        },

                        color = TextoSecundario
                    )

                    AvisoHistoricoPreservado(
                        yoga = yoga
                    )

                    Text(
                        text = "Essa ação não poderá ser desfeita.",

                        style = MaterialTheme.typography
                            .bodySmall,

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
                        imageVector = Icons.Outlined.DeleteOutline,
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
                        color = TextoSecundario
                    )
                }
            }
        )
    }
}

// ============================================
// CARD DA FICHA
// ============================================

@Composable
private fun CardFichaModalidade(
    ficha: Ficha,
    yoga: Boolean,
    fundo: Color,
    cor: Color,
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

    Card(

        onClick = {

            if (ficha.ativa) {
                aoEditar()
            } else {
                menuAberto = true
            }
        },

        enabled = habilitado,

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        border = BorderStroke(
            1.dp,
            LilasBorda
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 14.dp,
                    end = 6.dp,
                    top = 13.dp,
                    bottom = 13.dp
                ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            // ÍCONE DA MODALIDADE

            Surface(

                color = if (ficha.ativa) {
                    fundo
                } else {
                    FundoSecundario
                },

                shape = FormatoIcone

            ) {

                Box(

                    modifier = Modifier.size(48.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        imageVector = when {

                            !ficha.ativa ->
                                Icons.Outlined.Archive

                            yoga ->
                                Icons.Outlined.SelfImprovement

                            else ->
                                Icons.Outlined.FitnessCenter
                        },

                        contentDescription = null,

                        tint = if (ficha.ativa) {
                            cor
                        } else {
                            TextoDiscreto
                        },

                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // IDENTIFICAÇÃO

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = ficha.titulo.ifBlank {
                        ficha.nome
                    },

                    color = TextoPrincipal,

                    style = MaterialTheme.typography
                        .titleMedium,

                    fontWeight = FontWeight.Bold,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(

                    text = when {

                        !ficha.ativa ->
                            "Ficha ${ficha.nome} · Arquivada"

                        yoga ->
                            "Ficha ${ficha.nome} · Yoga Ashtanga"

                        else ->
                            "Treino ${ficha.nome} · Musculação"
                    },

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = TextoSecundario
                )
            }

            // MENU DE AÇÕES

            Box {

                IconButton(

                    enabled = habilitado,

                    onClick = {
                        menuAberto = true
                    }

                ) {

                    Icon(

                        imageVector = Icons.Outlined.MoreVert,

                        contentDescription =
                            "Opções da ficha ${ficha.nome}",

                        tint = TextoSecundario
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

                        OpcaoMenuFicha(

                            titulo = "Editar",

                            icone = Icons.Outlined.Edit,

                            cor = cor,

                            aoClicar = {

                                menuAberto = false

                                aoEditar()
                            }
                        )
                    }

                    OpcaoMenuFicha(

                        titulo = "Duplicar",

                        icone = Icons.Outlined.ContentCopy,

                        cor = cor,

                        aoClicar = {

                            menuAberto = false

                            aoDuplicar()
                        }
                    )

                    if (ficha.ativa) {

                        OpcaoMenuFicha(

                            titulo = "Arquivar",

                            icone = Icons.Outlined.Archive,

                            cor = cor,

                            aoClicar = {

                                menuAberto = false

                                aoArquivar()
                            }
                        )

                    } else {

                        OpcaoMenuFicha(

                            titulo = "Recuperar",

                            icone = Icons.Outlined.Unarchive,

                            cor = VerdeSucesso,

                            aoClicar = {

                                menuAberto = false

                                aoReativar()
                            }
                        )
                    }

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    OpcaoMenuFicha(

                        titulo = "Excluir",

                        icone = Icons.Outlined.DeleteOutline,

                        cor = VermelhoErro,

                        destrutiva = true,

                        aoClicar = {

                            menuAberto = false

                            aoExcluir()
                        }
                    )
                }
            }
        }
    }
}

// ============================================
// OPÇÃO DO MENU
// ============================================

@Composable
private fun OpcaoMenuFicha(
    titulo: String,
    icone: ImageVector,
    cor: Color,
    destrutiva: Boolean = false,
    aoClicar: () -> Unit
) {

    DropdownMenuItem(

        text = {

            Text(

                text = titulo,

                color = if (destrutiva) {
                    VermelhoErro
                } else {
                    TextoPrincipal
                }
            )
        },

        leadingIcon = {

            Icon(

                imageVector = icone,

                contentDescription = null,

                tint = cor,

                modifier = Modifier.size(21.dp)
            )
        },

        onClick = aoClicar
    )
}

// ============================================
// AVISO DE PRESERVAÇÃO DO HISTÓRICO
// ============================================

@Composable
private fun AvisoHistoricoPreservado(
    yoga: Boolean
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCampo,

        color = VerdeSucessoClaro

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = VerdeSucesso,
                modifier = Modifier.size(23.dp)
            )

            Text(

                text = if (yoga) {

                    "Suas práticas realizadas e avaliações " +
                            "continuarão salvas."

                } else {

                    "Seus treinos realizados e seu histórico " +
                            "serão preservados."
                },

                style = MaterialTheme.typography.bodyMedium,

                color = TextoPrincipal
            )
        }
    }
}