package com.example.meutreino.ui.screens.treinos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelfImprovement

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.Exercicio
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

    // ========================================
    // MENSAGENS DE SUCESSO
    // ========================================

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let { texto ->

            snackbarHostState.showSnackbar(texto)

            vm.limparMensagem()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // ====================================
        // FORMULÁRIO DE CADASTRO E EDIÇÃO
        // ====================================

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
                // CONTEÚDO DAS ABAS
                // ====================================

                when (aba) {

                    // FICHAS

                    0 -> {

                        ListaFichas(
                            vm = vm,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // CORRIDA

                    1 -> {

                        EstadoVazio(

                            titulo = "Minhas corridas",

                            descricao =
                                "Em breve você poderá montar e registrar seus treinos intervalados.",

                            icone = Icons.Outlined.DirectionsRun
                        )
                    }

                    // YOGA

                    2 -> {

                        ListaPraticasYoga(
                            vm = vm,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // BIBLIOTECA

                    3 -> {

                        BibliotecaExercicios(
                            exercicios = exercicios,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ====================================
        // SNACKBAR
        // ====================================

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

            onDismissRequest = {
                vm.limparErro()
            },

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
                    onClick = {
                        vm.limparErro()
                    }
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
        // NOVA PRÁTICA
        // ====================================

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

        // ====================================
        // CABEÇALHO
        // ====================================

        item {

            Text(

                text = "Minhas práticas",

                style = MaterialTheme.typography.titleLarge,

                color = TextoPrincipal
            )
        }

        // ====================================
        // ESTADO VAZIO
        // ====================================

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

            // ====================================
            // LISTAGEM DAS PRÁTICAS
            // ====================================

            items(
                items = praticas,
                key = { it.id }
            ) { ficha ->

                Card(

                    onClick = {
                        vm.abrirFicha(ficha)
                    },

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

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Icon(

                                    imageVector =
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

                                style = MaterialTheme.typography
                                    .titleMedium,

                                color = TextoPrincipal
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(

                                text = "Ficha ${ficha.nome}",

                                style = MaterialTheme.typography
                                    .bodyMedium,

                                color = TextoSecundario
                            )
                        }

                        Icon(

                            imageVector = Icons.Outlined.Edit,

                            contentDescription = "Editar prática",

                            tint = RoxoPrincipal,

                            modifier = Modifier.size(21.dp)
                        )
                    }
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

    // ========================================
    // PESQUISA SEM ACENTOS
    // ========================================

    val filtrados = remember(
        exercicios,
        modalidade,
        pesquisa
    ) {

        exercicios.filter { exercicio ->

            exercicio.modalidade == modalidade &&

                    (
                            exercicio.nome
                                .correspondePesquisa(pesquisa) ||

                                    exercicio.equipamento
                                        .orEmpty()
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

        // ====================================
        // CAMPO DE PESQUISA
        // ====================================

        item {

            OutlinedTextField(

                value = pesquisa,

                onValueChange = {
                    pesquisa = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        text = if (modalidade == "YOGA") {
                            "Pesquisar postura..."
                        } else {
                            "Pesquisar exercício..."
                        }
                    )
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Outlined.Search,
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

        // ====================================
        // FILTROS DE MODALIDADE
        // ====================================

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

                            imageVector =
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

                            imageVector =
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

        // ====================================
        // QUANTIDADE DE RESULTADOS
        // ====================================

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

        // ====================================
        // NENHUM RESULTADO
        // ====================================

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

        // ====================================
        // LISTAGEM DOS EXERCÍCIOS
        // ====================================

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

                            contentAlignment =
                                Alignment.Center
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

                            style = MaterialTheme.typography
                                .titleSmall,

                            color = TextoPrincipal
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(

                            text = exercicio.equipamento
                                ?: "Sem equipamento",

                            style = MaterialTheme.typography
                                .bodyMedium,

                            color = TextoSecundario
                        )

                        if (exercicio.unilateral) {

                            Spacer(Modifier.height(4.dp))

                            Text(

                                text = "Unilateral",

                                style = MaterialTheme.typography
                                    .labelSmall,

                                color = RoxoPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}