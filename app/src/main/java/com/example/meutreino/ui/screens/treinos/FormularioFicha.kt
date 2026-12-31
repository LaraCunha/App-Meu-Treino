package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.ExercicioFormulario
import com.example.meutreino.ui.viewmodel.FichaViewModel
import com.example.meutreino.utils.correspondePesquisa

@Composable
fun FormularioFicha(
    vm: FichaViewModel,
    exercicios: List<Exercicio>
) {

    var abrirBiblioteca by remember {
        mutableStateOf(false)
    }

    var confirmarSaida by remember {
        mutableStateOf(false)
    }

    val yoga = vm.modalidade == "YOGA"

    BackHandler {

        if (!vm.salvando) {
            confirmarSaida = true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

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
                    text = if (vm.fichaEmEdicao == null) {
                        "Nova ficha"
                    } else {
                        "Editar ficha"
                    },

                    style = MaterialTheme
                        .typography.headlineLarge,

                    color = TextoPrincipal
                )

                IconButton(
                    enabled = !vm.salvando,

                    onClick = {
                        confirmarSaida = true
                    }
                ) {

                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar",
                        tint = RoxoPrincipal
                    )
                }
            }
        }

        // ====================================
        // MODALIDADE
        // ====================================

        item {

            Text(
                text = "Modalidade",
                style = MaterialTheme.typography.titleMedium,
                color = TextoPrincipal
            )

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                FilterChip(
                    selected = !yoga,

                    onClick = {
                        if (yoga) {
                            vm.alterarModalidade("MUSCULACAO")
                        }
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
                    }
                )

                FilterChip(
                    selected = yoga,

                    onClick = {
                        if (!yoga) {
                            vm.alterarModalidade("YOGA")
                        }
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
                    }
                )
            }
        }

        // ====================================
        // IDENTIFICAÇÃO
        // ====================================

        item {

            CardApp {

                Text(
                    text = "Identificação",

                    style = MaterialTheme
                        .typography.titleMedium,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(14.dp))

                CampoFicha(
                    valor = vm.nomeFicha,

                    aoAlterar = {
                        vm.nomeFicha = it
                    },

                    titulo = "Nome da ficha",

                    exemplo = if (yoga) {
                        "Y1, Y2..."
                    } else {
                        "A, B, C..."
                    }
                )

                Spacer(Modifier.height(12.dp))

                CampoFicha(
                    valor = vm.tituloFicha,

                    aoAlterar = {
                        vm.tituloFicha = it
                    },

                    titulo = "Título",

                    exemplo = if (yoga) {
                        "Ashtanga iniciante"
                    } else {
                        "Quadríceps e glúteos"
                    }
                )
            }
        }

        // ====================================
        // QUANTIDADE DE EXERCÍCIOS
        // ====================================

        item {

            val quantidade =
                vm.exerciciosSelecionados.size

            TituloSecao(
                titulo = if (yoga) {
                    "Posturas ($quantidade)"
                } else {
                    "Exercícios ($quantidade)"
                }
            )
        }

        // ====================================
        // ESTADO VAZIO
        // ====================================

        if (vm.exerciciosSelecionados.isEmpty()) {

            item {

                EstadoVazio(
                    titulo = if (yoga) {
                        "Monte sua prática"
                    } else {
                        "Monte seu treino"
                    },

                    descricao = if (yoga) {
                        "Adicione saudações e posturas de yoga."
                    } else {
                        "Adicione os exercícios da sua ficha."
                    },

                    icone = if (yoga) {
                        Icons.Outlined.SelfImprovement
                    } else {
                        Icons.Outlined.FitnessCenter
                    }
                )
            }
        }

        // ====================================
        // EXERCÍCIOS SELECIONADOS
        // ====================================

        itemsIndexed(
            items = vm.exerciciosSelecionados
        ) { indice, item ->

            CardExercicioFormulario(
                item = item,

                yoga = yoga,

                aoAlterar = { atualizado ->
                    vm.atualizarExercicio(
                        indice,
                        atualizado
                    )
                },

                aoRemover = {
                    vm.removerExercicio(indice)
                }
            )
        }

        // ====================================
        // ADICIONAR EXERCÍCIO
        // ====================================

        item {

            OutlinedButton(

                onClick = {
                    abrirBiblioteca = true
                },

                enabled = !vm.salvando,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = FormatoBotao
            ) {

                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    if (yoga) {
                        "Adicionar postura"
                    } else {
                        "Adicionar exercício"
                    }
                )
            }
        }

        // ====================================
        // SALVAR
        // ====================================

        item {

            BotaoPrincipal(

                texto = if (vm.salvando) {
                    "Salvando..."
                } else {
                    "Salvar ficha"
                },

                habilitado = !vm.salvando,

                onClick = {
                    vm.salvarFicha()
                }
            )
        }
    }

    // ========================================
    // BIBLIOTECA
    // ========================================

    if (abrirBiblioteca) {

        SeletorExercicios(

            exercicios = exercicios.filter {
                it.modalidade == vm.modalidade
            },

            yoga = yoga,

            aoSelecionar = { exercicio ->

                vm.adicionarExercicio(exercicio)

                abrirBiblioteca = false
            },

            aoFechar = {
                abrirBiblioteca = false
            }
        )
    }

    // ========================================
    // CONFIRMAÇÃO DE SAÍDA
    // ========================================

    if (confirmarSaida) {

        AlertDialog(

            onDismissRequest = {
                confirmarSaida = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Descartar alterações?")
            },

            text = {
                Text("As alterações não salvas serão perdidas.")
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarSaida = false
                        vm.fecharFormulario()
                    }
                ) {

                    Text(
                        text = "Descartar",
                        color = VermelhoErro
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarSaida = false
                    }
                ) {

                    Text("Continuar editando")
                }
            }
        )
    }
}

// ============================================
// CARD DO EXERCÍCIO
// ============================================

@Composable
private fun CardExercicioFormulario(
    item: ExercicioFormulario,
    yoga: Boolean,
    aoAlterar: (ExercicioFormulario) -> Unit,
    aoRemover: () -> Unit
) {

    CardApp {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = item.exercicio.nome,

                modifier = Modifier.weight(1f),

                style = MaterialTheme
                    .typography.titleMedium,

                color = TextoPrincipal
            )

            IconButton(
                onClick = aoRemover
            ) {

                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Remover",
                    tint = VermelhoErro
                )
            }
        }

        Text(
            text = item.exercicio.equipamento.orEmpty(),

            style = MaterialTheme.typography.bodyMedium,

            color = TextoSecundario
        )

        Spacer(Modifier.height(14.dp))

        // ====================================
        // CAMPOS DE YOGA
        // ====================================

        if (yoga) {

            CampoFicha(

                valor = item.repeticoesMinimas,

                aoAlterar = {

                    aoAlterar(
                        item.copy(
                            repeticoesMinimas = it
                        )
                    )
                },

                titulo = "Repetições",

                exemplo = "Ex.: 2",

                teclado = KeyboardType.Number
            )

        } else {

            // ====================================
            // CAMPOS DE MUSCULAÇÃO
            // ====================================

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                CampoFicha(

                    valor = item.series,

                    aoAlterar = {
                        aoAlterar(item.copy(series = it))
                    },

                    titulo = "Séries",

                    modifier = Modifier.weight(1f),

                    teclado = KeyboardType.Number
                )

                CampoFicha(

                    valor = item.carga,

                    aoAlterar = {
                        aoAlterar(item.copy(carga = it))
                    },

                    titulo = "Carga (kg)",

                    modifier = Modifier.weight(1f),

                    teclado = KeyboardType.Decimal
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                CampoFicha(

                    valor = item.repeticoesMinimas,

                    aoAlterar = {
                        aoAlterar(
                            item.copy(
                                repeticoesMinimas = it
                            )
                        )
                    },

                    titulo = "Reps. mín.",

                    modifier = Modifier.weight(1f),

                    teclado = KeyboardType.Number
                )

                CampoFicha(

                    valor = item.repeticoesMaximas,

                    aoAlterar = {
                        aoAlterar(
                            item.copy(
                                repeticoesMaximas = it
                            )
                        )
                    },

                    titulo = "Reps. máx.",

                    modifier = Modifier.weight(1f),

                    teclado = KeyboardType.Number
                )
            }
        }

        // ====================================
        // OBSERVAÇÕES
        // ====================================

        Spacer(Modifier.height(12.dp))

        CampoFicha(

            valor = item.observacoes,

            aoAlterar = {
                aoAlterar(item.copy(observacoes = it))
            },

            titulo = "Observações (opcional)",

            exemplo = if (yoga) {
                "Adaptações, execução..."
            } else {
                "Regulagem, execução..."
            },

            linhaUnica = false
        )

        if (
            !yoga &&
            item.exercicio.tipoCarga == "POR_HALTER"
        ) {

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Informe o peso de cada halter.",

                color = RoxoPrincipal,

                style = MaterialTheme.typography.bodySmall
            )
        }

        if (item.exercicio.unilateral) {

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Exercício unilateral",

                color = RoxoPrincipal,

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ============================================
// CAMPO PADRÃO
// ============================================

@Composable
private fun CampoFicha(
    valor: String,
    aoAlterar: (String) -> Unit,
    titulo: String,
    modifier: Modifier = Modifier,
    exemplo: String = "",
    teclado: KeyboardType = KeyboardType.Text,
    linhaUnica: Boolean = true
) {

    OutlinedTextField(

        value = valor,

        onValueChange = aoAlterar,

        modifier = modifier.fillMaxWidth(),

        label = {
            Text(titulo)
        },

        placeholder = {
            Text(exemplo)
        },

        singleLine = linhaUnica,

        minLines = if (linhaUnica) 1 else 2,

        keyboardOptions = KeyboardOptions(
            keyboardType = teclado
        ),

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

// ============================================
// SELETOR DE EXERCÍCIOS
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorExercicios(
    exercicios: List<Exercicio>,
    yoga: Boolean,
    aoSelecionar: (Exercicio) -> Unit,
    aoFechar: () -> Unit
) {

    var pesquisa by remember {
        mutableStateOf("")
    }

    val filtrados = remember(exercicios, pesquisa) {

        exercicios.filter {
            it.nome.correspondePesquisa(pesquisa)
        }
    }

    ModalBottomSheet(

        onDismissRequest = aoFechar,

        containerColor = FundoPrincipal,

        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp)
                .imePadding()
        ) {

            TituloSecao(
                titulo = if (yoga) {
                    "Adicionar postura"
                } else {
                    "Adicionar exercício"
                }
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(

                value = pesquisa,

                onValueChange = {
                    pesquisa = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {
                    Text("Pesquisar...")
                },

                leadingIcon = {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null
                    )
                },

                shape = FormatoCampo,

                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "${filtrados.size} resultados",

                color = TextoSecundario,

                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp),

                contentPadding = PaddingValues(
                    bottom = 30.dp
                )
            ) {

                items(
                    items = filtrados,
                    key = { it.id }
                ) { exercicio ->

                    Card(

                        onClick = {
                            aoSelecionar(exercicio)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = FormatoCard,

                        colors = CardDefaults.cardColors(
                            containerColor = FundoCard
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = exercicio.nome,

                                    style = MaterialTheme
                                        .typography.titleSmall,

                                    color = TextoPrincipal
                                )

                                Text(
                                    text = exercicio.equipamento
                                        .orEmpty(),

                                    style = MaterialTheme
                                        .typography.bodySmall,

                                    color = TextoSecundario
                                )
                            }

                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = "Adicionar",
                                tint = RoxoPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}