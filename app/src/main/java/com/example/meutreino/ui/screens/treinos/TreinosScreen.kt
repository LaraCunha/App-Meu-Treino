package com.example.meutreino.ui.screens.treinos

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.FichaViewModel
import com.example.meutreino.utils.correspondePesquisa

// ============================================
// CATEGORIAS
// ============================================

private data class CategoriaTreino(
    val titulo: String,
    val icone: ImageVector,
    val fundo: Color,
    val cor: Color
)

private val categoriasTreino = listOf(

    CategoriaTreino(
        titulo = "Musculação",
        icone = Icons.Outlined.FitnessCenter,
        fundo = MusculacaoFundo,
        cor = MusculacaoIcone
    ),

    CategoriaTreino(
        titulo = "Yoga",
        icone = Icons.Outlined.SelfImprovement,
        fundo = YogaFundo,
        cor = YogaIcone
    ),

    CategoriaTreino(
        titulo = "Corrida",
        icone = Icons.Outlined.DirectionsRun,
        fundo = CorridaFundo,
        cor = CorridaIcone
    ),

    CategoriaTreino(
        titulo = "Biblioteca",
        icone = Icons.Outlined.MenuBook,
        fundo = PessegoPastel,
        cor = Color(0xFFAA693D)
    )
)

// ============================================
// TELA PRINCIPAL
// ============================================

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

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val estadosAbas = rememberSaveableStateHolder()

    // MENSAGENS DE SUCESSO

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let { texto ->

            snackbarHostState.showSnackbar(texto)

            vm.limparMensagem()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoPrincipal)
    ) {

        // FORMULÁRIO DE CADASTRO E EDIÇÃO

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

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "Treinos",

                    style = MaterialTheme.typography
                        .displaySmall,

                    fontWeight = FontWeight.ExtraBold,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(18.dp))

                SeletorCategoriasTreino(

                    selecionada = aba,

                    aoSelecionar = {
                        aba = it
                    }
                )

                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {

                    estadosAbas.SaveableStateProvider(
                        key = aba
                    ) {

                        when (aba) {

                            // MUSCULAÇÃO

                            0 -> {

                                ListaFichas(
                                    vm = vm,
                                    modalidade = "MUSCULACAO",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // YOGA

                            1 -> {

                                ListaFichas(
                                    vm = vm,
                                    modalidade = "YOGA",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // CORRIDA

                            2 -> {

                                CorridaScreen(
                                    container = container,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // BIBLIOTECA

                            3 -> {

                                BibliotecaExercicios(
                                    exercicios = exercicios,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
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

    // ========================================
    // MENSAGEM DE ERRO
    // ========================================

    vm.erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = vm::limparErro,

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = VermelhoErro
                )
            },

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
// SELETOR DE CATEGORIAS
// ============================================

@Composable
private fun SeletorCategoriasTreino(
    selecionada: Int,
    aoSelecionar: (Int) -> Unit
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),

        horizontalArrangement = Arrangement.spacedBy(10.dp)

    ) {

        categoriasTreino.forEachIndexed { indice, categoria ->

            val ativa = selecionada == indice

            val fundoAnimado by animateColorAsState(

                targetValue = if (ativa) {
                    categoria.fundo
                } else {
                    FundoCard
                },

                animationSpec = tween(220),

                label = "Fundo da categoria"
            )

            val bordaAnimada by animateColorAsState(

                targetValue = if (ativa) {
                    categoria.cor.copy(alpha = 0.55f)
                } else {
                    LilasBorda
                },

                animationSpec = tween(220),

                label = "Borda da categoria"
            )

            Surface(

                onClick = {
                    aoSelecionar(indice)
                },

                modifier = Modifier
                    .widthIn(min = 78.dp)
                    .semantics {
                        selected = ativa
                    },

                color = fundoAnimado,

                shape = FormatoCard,

                border = BorderStroke(
                    width = 1.dp,
                    color = bordaAnimada
                )

            ) {

                Column(

                    modifier = Modifier.padding(
                        horizontal = 11.dp,
                        vertical = 13.dp
                    ),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(7.dp)

                ) {

                    Icon(

                        imageVector = categoria.icone,

                        contentDescription = null,

                        tint = categoria.cor,

                        modifier = Modifier.size(26.dp)
                    )

                    Text(

                        text = categoria.titulo,

                        fontSize = 12.sp,

                        fontWeight = if (ativa) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },

                        color = if (ativa) {
                            TextoPrincipal
                        } else {
                            TextoSecundario
                        },

                        maxLines = 1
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

    val yoga = modalidade == "YOGA"

    val filtrados = remember(
        exercicios,
        modalidade,
        pesquisa
    ) {

        exercicios.filter { exercicio ->

            exercicio.modalidade == modalidade &&
                    (
                            exercicio.nome
                                .correspondePesquisa(pesquisa.trim()) ||

                                    exercicio.equipamento.orEmpty()
                                        .correspondePesquisa(pesquisa.trim())
                            )
        }
    }

    LazyColumn(

        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            bottom = 30.dp
        ),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        // CAMPO DE PESQUISA

        item {

            OutlinedTextField(

                value = pesquisa,

                onValueChange = {
                    pesquisa = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        text = if (yoga) {
                            "Pesquisar postura..."
                        } else {
                            "Pesquisar exercício..."
                        },

                        color = TextoDiscreto
                    )
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = TextoSecundario
                    )
                },

                trailingIcon = {

                    if (pesquisa.isNotEmpty()) {

                        IconButton(
                            onClick = {
                                pesquisa = ""
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Limpar pesquisa",
                                tint = TextoSecundario
                            )
                        }
                    }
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

        // FILTROS

        item {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                FiltroBiblioteca(

                    titulo = "Musculação",

                    icone = Icons.Outlined.FitnessCenter,

                    selecionado = !yoga,

                    fundo = MusculacaoFundo,

                    cor = MusculacaoIcone,

                    aoSelecionar = {

                        if (yoga) {
                            pesquisa = ""
                        }

                        modalidade = "MUSCULACAO"
                    }
                )

                FiltroBiblioteca(

                    titulo = "Yoga",

                    icone = Icons.Outlined.SelfImprovement,

                    selecionado = yoga,

                    fundo = YogaFundo,

                    cor = YogaIcone,

                    aoSelecionar = {

                        if (!yoga) {
                            pesquisa = ""
                        }

                        modalidade = "YOGA"
                    }
                )
            }
        }

        // CABEÇALHO DOS RESULTADOS

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = if (yoga) {
                        "Posturas"
                    } else {
                        "Exercícios"
                    },

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography.titleLarge,

                    color = TextoPrincipal
                )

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
        }

        // ESTADO VAZIO

        if (filtrados.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = if (yoga) {
                        "Nenhuma postura encontrada"
                    } else {
                        "Nenhum exercício encontrado"
                    },

                    descricao = "Tente outra pesquisa.",

                    icone = Icons.Outlined.Search
                )
            }
        }

        // LISTAGEM

        items(
            items = filtrados,
            key = { it.id }
        ) { exercicio ->

            CardExercicioBiblioteca(
                exercicio = exercicio
            )
        }
    }
}

// ============================================
// FILTRO DA BIBLIOTECA
// ============================================

@Composable
private fun FiltroBiblioteca(
    titulo: String,
    icone: ImageVector,
    selecionado: Boolean,
    fundo: Color,
    cor: Color,
    aoSelecionar: () -> Unit
) {

    FilterChip(

        selected = selecionado,

        onClick = aoSelecionar,

        label = {

            Text(
                text = titulo,

                fontWeight = if (selecionado) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                }
            )
        },

        leadingIcon = {

            Icon(
                imageVector = icone,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },

        shape = FormatoBotao,

        colors = FilterChipDefaults.filterChipColors(

            containerColor = FundoCard,

            labelColor = TextoSecundario,

            iconColor = cor,

            selectedContainerColor = fundo,

            selectedLabelColor = TextoPrincipal,

            selectedLeadingIconColor = cor
        )
    )
}

// ============================================
// CARD DA BIBLIOTECA
// ============================================

@Composable
private fun CardExercicioBiblioteca(
    exercicio: Exercicio
) {

    val yoga = exercicio.modalidade == "YOGA"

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

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        color = FundoCard,

        border = BorderStroke(
            1.dp,
            LilasBorda
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(
                color = fundo,
                shape = FormatoIcone
            ) {

                Box(

                    modifier = Modifier.size(46.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(

                        imageVector = if (yoga) {
                            Icons.Outlined.SelfImprovement
                        } else {
                            Icons.Outlined.FitnessCenter
                        },

                        contentDescription = null,

                        tint = cor,

                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = exercicio.nome,

                    style = MaterialTheme.typography.titleSmall,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(

                    text = exercicio.equipamento
                        ?.takeIf { it.isNotBlank() }
                        ?: "Sem equipamento",

                    style = MaterialTheme.typography.bodyMedium,

                    color = TextoSecundario
                )

                if (exercicio.unilateral) {

                    Spacer(Modifier.height(7.dp))

                    Surface(
                        color = fundo,
                        shape = FormatoIndicador
                    ) {

                        Text(

                            text = "Unilateral",

                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            ),

                            style = MaterialTheme.typography
                                .labelSmall,

                            color = TextoPrincipal
                        )
                    }
                }
            }
        }
    }
}