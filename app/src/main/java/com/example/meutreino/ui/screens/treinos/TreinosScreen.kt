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
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.FichaViewModel
import com.example.meutreino.utils.correspondePesquisa

@Composable
fun TreinosScreen(
    container: AppContainer
) {

    val vm: FichaViewModel = viewModel {
        FichaViewModel(container)
    }

    val exercicios by vm.exercicios
        .collectAsStateWithLifecycle()

    var aba by rememberSaveable {
        mutableIntStateOf(0)
    }

    val categorias = listOf(
        "Fichas",
        "Corrida",
        "Yoga",
        "Biblioteca"
    )

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let { texto ->

            snackbarHostState.showSnackbar(texto)

            vm.limparMensagem()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        if (vm.formularioAberto) {

            FormularioFicha(
                vm = vm,
                exercicios = exercicios
            )

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(Modifier.height(20.dp))

                CabecalhoApp(
                    titulo = "Treinos",
                    icone = Icons.Outlined.FitnessCenter
                )

                Spacer(Modifier.height(18.dp))

                // ====================================
                // CATEGORIAS
                // ====================================

                Surface(
                    color = LilasPrincipal,
                    shape = FormatoCard,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {

                        categorias.forEachIndexed {
                                indice, titulo ->

                            val selecionada = aba == indice

                            Surface(

                                onClick = {
                                    aba = indice
                                },

                                modifier = Modifier.weight(
                                    if (indice == 3) 1.35f else 1f
                                ),

                                shape = FormatoCampo,

                                color = if (selecionada) {
                                    RoxoPrincipal
                                } else {
                                    LilasPrincipal
                                }
                            ) {

                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .padding(horizontal = 2.dp),

                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Text(
                                        text = titulo,

                                        maxLines = 1,

                                        style = MaterialTheme
                                            .typography.labelMedium,

                                        color = if (selecionada) {
                                            TextoBranco
                                        } else {
                                            RoxoEscuro
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // ====================================
                // ABAS
                // ====================================

                when (aba) {

                    0 -> {

                        ListaFichas(
                            vm = vm,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    1 -> {

                        CorridaScreen(
                            container = container,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    2 -> {

                        ListaPraticasYoga(
                            vm = vm,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    3 -> {

                        BibliotecaExercicios(
                            exercicios = exercicios,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    vm.erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = vm::limparErro,

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Ops!")
            },

            text = {
                Text(mensagem)
            },

            confirmButton = {

                TextButton(
                    onClick = vm::limparErro
                ) {

                    Text("Entendi")
                }
            }
        )
    }
}

// ============================================
// PRÁTICAS DE YOGA
// ============================================

@Composable
private fun ListaPraticasYoga(
    vm: FichaViewModel,
    modifier: Modifier = Modifier
) {

    val fichas by vm.fichasAtivas
        .collectAsStateWithLifecycle()

    val praticas = remember(fichas) {

        fichas.filter {
            it.modalidade == "YOGA"
        }
    }

    var praticaParaExcluir by remember {
        mutableStateOf<Ficha?>(null)
    }

    var praticaParaArquivar by remember {
        mutableStateOf<Ficha?>(null)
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
                texto = "Nova prática",
                icone = Icons.Outlined.Add,
                habilitado = !vm.salvando,
                onClick = {
                    vm.novaFicha("YOGA")
                }
            )
        }

        item {

            Text(
                text = "Minhas práticas",

                style = MaterialTheme
                    .typography.titleLarge,

                color = TextoPrincipal
            )
        }

        if (praticas.isEmpty()) {

            item {

                EstadoVazio(
                    titulo = "Yoga Ashtanga",

                    descricao =
                        "Monte sua primeira sequência de posturas e saudações.",

                    icone = Icons.Outlined.SelfImprovement
                )
            }

        } else {

            items(
                items = praticas,
                key = { it.id }
            ) { ficha ->

                CardPraticaYoga(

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
                        praticaParaArquivar = ficha
                    },

                    aoExcluir = {
                        praticaParaExcluir = ficha
                    }
                )
            }
        }
    }

    // ========================================
    // ARQUIVAR YOGA
    // ========================================

    praticaParaArquivar?.let { ficha ->

        AlertDialog(

            onDismissRequest = {
                praticaParaArquivar = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    Icons.Outlined.Archive,
                    contentDescription = null,
                    tint = RoxoPrincipal
                )
            },

            title = {
                Text("Arquivar prática?")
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
                        "A prática será removida da sua lista " +
                                "de yoga. Você poderá recuperá-la " +
                                "em Fichas arquivadas."
                    )

                    Text(
                        "Seu histórico será preservado.",
                        color = RoxoPrincipal
                    )
                }
            },

            confirmButton = {

                TextButton(

                    enabled = !vm.salvando,

                    onClick = {

                        vm.arquivarFicha(ficha.id)

                        praticaParaArquivar = null
                    }
                ) {

                    Text("Arquivar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        praticaParaArquivar = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // ========================================
    // EXCLUIR YOGA
    // ========================================

    praticaParaExcluir?.let { ficha ->

        AlertDialog(

            onDismissRequest = {
                praticaParaExcluir = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = VermelhoErro,
                    modifier = Modifier.size(34.dp)
                )
            },

            title = {
                Text("Excluir prática?")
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
                        "A ficha ${ficha.nome} e sua sequência " +
                                "de posturas serão excluídas permanentemente."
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
                                Icons.Outlined.History,
                                contentDescription = null,
                                tint = RoxoPrincipal
                            )

                            Text(
                                text =
                                    "Suas práticas realizadas e " +
                                            "avaliações continuarão salvas.",

                                color = RoxoEscuro
                            )
                        }
                    }

                    Text(
                        text = "Essa ação não poderá ser desfeita.",

                        color = VermelhoErro,

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled = !vm.salvando,

                    onClick = {

                        vm.excluirFicha(ficha.id)

                        praticaParaExcluir = null
                    },

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = VermelhoErro,
                        contentColor = TextoBranco
                    )
                ) {

                    Text("Excluir")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        praticaParaExcluir = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// ============================================
// CARD DE YOGA
// ============================================

@Composable
private fun CardPraticaYoga(
    ficha: Ficha,
    habilitado: Boolean,
    aoEditar: () -> Unit,
    aoDuplicar: () -> Unit,
    aoArquivar: () -> Unit,
    aoExcluir: () -> Unit
) {

    var menuAberto by remember {
        mutableStateOf(false)
    }

    Card(

        onClick = aoEditar,

        enabled = habilitado,

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = Dimens.elevacaoCard
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Surface(
                color = LilasPrincipal,
                shape = FormatoIcone
            ) {

                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Outlined.SelfImprovement,
                        contentDescription = null,
                        tint = RoxoPrincipal,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = ficha.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoPrincipal
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Ficha ${ficha.nome}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }

            Box {

                IconButton(
                    enabled = habilitado,

                    onClick = {
                        menuAberto = true
                    }
                ) {

                    Icon(
                        Icons.Outlined.MoreVert,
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

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    DropdownMenuItem(

                        text = {
                            Text(
                                "Excluir",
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

// ============================================
// BIBLIOTECA DE EXERCÍCIOS
// ============================================

@Composable
private fun BibliotecaExercicios(
    exercicios: List<Exercicio>,
    modifier: Modifier = Modifier
) {

    var pesquisa by rememberSaveable {
        mutableStateOf("")
    }

    var modalidade by rememberSaveable {
        mutableStateOf("MUSCULACAO")
    }

    val filtrados = remember(
        exercicios,
        modalidade,
        pesquisa
    ) {

        exercicios.filter { exercicio ->

            exercicio.modalidade == modalidade &&
                    (
                            exercicio.nome.correspondePesquisa(pesquisa) ||
                                    exercicio.equipamento.orEmpty()
                                        .correspondePesquisa(pesquisa)
                            )
        }
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            bottom = 24.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item {

            OutlinedTextField(

                value = pesquisa,

                onValueChange = {
                    pesquisa = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        if (modalidade == "YOGA") {
                            "Pesquisar postura..."
                        } else {
                            "Pesquisar exercício..."
                        }
                    )
                },

                leadingIcon = {

                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null,
                        tint = RoxoSecundario
                    )
                },

                singleLine = true,

                shape = FormatoCampo,

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoxoPrincipal,
                    unfocusedBorderColor = LilasBorda,
                    focusedContainerColor = FundoCard,
                    unfocusedContainerColor = FundoCard,
                    cursorColor = RoxoPrincipal
                )
            )
        }

        item {

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                FilterChip(

                    selected = modalidade == "MUSCULACAO",

                    onClick = {

                        if (modalidade != "MUSCULACAO") {
                            pesquisa = ""
                        }

                        modalidade = "MUSCULACAO"
                    },

                    label = {
                        Text("Musculação")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Outlined.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },

                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LilasPrincipal,
                        selectedLabelColor = RoxoEscuro,
                        selectedLeadingIconColor = RoxoPrincipal
                    )
                )

                FilterChip(

                    selected = modalidade == "YOGA",

                    onClick = {

                        if (modalidade != "YOGA") {
                            pesquisa = ""
                        }

                        modalidade = "YOGA"
                    },

                    label = {
                        Text("Yoga")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },

                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LilasPrincipal,
                        selectedLabelColor = RoxoEscuro,
                        selectedLeadingIconColor = RoxoPrincipal
                    )
                )
            }
        }

        item {

            Text(
                text = if (filtrados.size == 1) {
                    "1 resultado"
                } else {
                    "${filtrados.size} resultados"
                },

                style = MaterialTheme.typography.bodyMedium,

                color = TextoSecundario
            )
        }

        if (filtrados.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = if (modalidade == "YOGA") {
                        "Nenhuma postura encontrada"
                    } else {
                        "Nenhum exercício encontrado"
                    },

                    descricao = "Tente outra pesquisa.",

                    icone = Icons.Outlined.Search
                )
            }
        }

        items(
            items = filtrados,
            key = { it.id }
        ) { exercicio ->

            CardApp {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Surface(
                        color = LilasPrincipal,
                        shape = FormatoIcone
                    ) {

                        Box(
                            modifier = Modifier.size(46.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector =
                                    if (exercicio.modalidade == "YOGA") {
                                        Icons.Outlined.SelfImprovement
                                    } else {
                                        Icons.Outlined.FitnessCenter
                                    },

                                contentDescription = null,

                                tint = RoxoPrincipal
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = exercicio.nome,

                            style = MaterialTheme
                                .typography.titleSmall,

                            color = TextoPrincipal
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = exercicio.equipamento
                                ?: "Sem equipamento",

                            style = MaterialTheme
                                .typography.bodyMedium,

                            color = TextoSecundario
                        )

                        if (exercicio.unilateral) {

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = "Unilateral",

                                style = MaterialTheme
                                    .typography.labelSmall,

                                color = RoxoPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}