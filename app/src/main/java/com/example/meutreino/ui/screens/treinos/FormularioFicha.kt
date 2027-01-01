package com.example.meutreino.ui.screens.treinos

import androidx.activity.compose.BackHandler

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.ExercicioFormulario
import com.example.meutreino.ui.viewmodel.FichaViewModel
import com.example.meutreino.utils.correspondePesquisa

// ============================================
// FORMULÁRIO PRINCIPAL
// ============================================

@Composable
fun FormularioFicha(
    vm: FichaViewModel,
    exercicios: List<Exercicio>
) {

    var abrirBiblioteca by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmarSaida by rememberSaveable {
        mutableStateOf(false)
    }

    var indiceExpandido by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var indiceRemocao by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val yoga = vm.modalidade == "YOGA"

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

    val quantidade = vm.exerciciosSelecionados.size

    val editando = vm.fichaEmEdicao != null

    // ========================================
    // REORGANIZAR EXERCÍCIOS
    // ========================================

    fun moverExercicio(
        indice: Int,
        direcao: Int
    ) {

        if (vm.salvando) return

        val destino = indice + direcao

        val lista = vm.exerciciosSelecionados

        if (indice !in lista.indices) return

        if (destino !in lista.indices) return

        val atual = lista[indice]

        val outro = lista[destino]

        vm.atualizarExercicio(
            indice,
            outro
        )

        vm.atualizarExercicio(
            destino,
            atual
        )

        indiceExpandido = when (indiceExpandido) {

            indice -> destino

            destino -> indice

            else -> indiceExpandido
        }
    }

    // ========================================
    // VOLTAR
    // ========================================

    BackHandler(
        enabled = !abrirBiblioteca &&
                !confirmarSaida &&
                indiceRemocao == null
    ) {

        if (!vm.salvando) {
            confirmarSaida = true
        }
    }

    // ========================================
    // CONTEÚDO
    // ========================================

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(FundoPrincipal)
            .imePadding(),

        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 32.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)

    ) {

        // CABEÇALHO

        item(
            key = "cabecalho"
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Surface(
                    color = fundo,
                    shape = FormatoIcone
                ) {

                    Box(
                        modifier = Modifier.size(48.dp),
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

                            modifier = Modifier.size(27.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = when {

                            yoga && editando ->
                                "Editar prática"

                            yoga ->
                                "Nova prática"

                            editando ->
                                "Editar ficha"

                            else ->
                                "Nova ficha"
                        },

                        style = MaterialTheme.typography
                            .headlineMedium,

                        color = TextoPrincipal,

                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(

                        text = if (yoga) {
                            "Yoga Ashtanga"
                        } else {
                            "Musculação"
                        },

                        style = MaterialTheme.typography
                            .bodyMedium,

                        color = TextoSecundario
                    )
                }

                IconButton(

                    enabled = !vm.salvando,

                    onClick = {
                        confirmarSaida = true
                    }

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar",
                        tint = TextoSecundario
                    )
                }
            }
        }

        // ====================================
        // SELEÇÃO DA MODALIDADE
        // ====================================

        item(
            key = "modalidade"
        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                FilterChip(

                    selected = !yoga,

                    enabled = !vm.salvando,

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
                            imageVector = Icons.Outlined.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },

                    shape = FormatoBotao,

                    colors = FilterChipDefaults.filterChipColors(

                        containerColor = FundoCard,

                        selectedContainerColor = MusculacaoFundo,

                        selectedLabelColor = TextoPrincipal,

                        selectedLeadingIconColor = MusculacaoIcone
                    )
                )

                FilterChip(

                    selected = yoga,

                    enabled = !vm.salvando,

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
                            imageVector =
                                Icons.Outlined.SelfImprovement,

                            contentDescription = null,

                            modifier = Modifier.size(18.dp)
                        )
                    },

                    shape = FormatoBotao,

                    colors = FilterChipDefaults.filterChipColors(

                        containerColor = FundoCard,

                        selectedContainerColor = YogaFundo,

                        selectedLabelColor = TextoPrincipal,

                        selectedLeadingIconColor = YogaIcone
                    )
                )
            }
        }

        // ====================================
        // IDENTIFICAÇÃO
        // ====================================

        item(
            key = "identificacao"
        ) {

            CardApp {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = cor,
                        modifier = Modifier.size(23.dp)
                    )

                    Text(
                        text = "Identificação",

                        style = MaterialTheme.typography
                            .titleMedium,

                        fontWeight = FontWeight.Bold,

                        color = TextoPrincipal
                    )
                }

                Spacer(Modifier.height(14.dp))

                CampoFicha(

                    valor = vm.nomeFicha,

                    aoAlterar = {
                        vm.nomeFicha = it
                    },

                    titulo = if (yoga) {
                        "Nome da prática"
                    } else {
                        "Nome da ficha"
                    },

                    exemplo = if (yoga) {
                        "Y1, Y2..."
                    } else {
                        "A, B, C..."
                    },

                    cor = cor,

                    habilitado = !vm.salvando
                )

                Spacer(Modifier.height(10.dp))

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
                    },

                    cor = cor,

                    habilitado = !vm.salvando
                )
            }
        }

        // ====================================
        // RESUMO DA FICHA
        // ====================================

        if (quantidade > 0) {

            item(
                key = "resumo"
            ) {

                ResumoFormularioFicha(

                    itens = vm.exerciciosSelecionados,

                    yoga = yoga,

                    fundo = fundo,

                    cor = cor
                )
            }
        }

        // ====================================
        // TÍTULO DOS EXERCÍCIOS
        // ====================================

        item(
            key = "titulo_exercicios"
        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),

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

                    style = MaterialTheme.typography
                        .headlineSmall,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Surface(
                    color = fundo,
                    shape = FormatoIndicador
                ) {

                    Text(

                        text = quantidade.toString(),

                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),

                        style = MaterialTheme.typography
                            .labelLarge,

                        fontWeight = FontWeight.Bold,

                        color = cor
                    )
                }
            }
        }

        // ====================================
        // BOTÃO ADICIONAR
        // ====================================

        item(
            key = "adicionar_exercicios"
        ) {

            BotaoAdicionarItensFicha(

                yoga = yoga,

                fundo = fundo,

                cor = cor,

                habilitado = !vm.salvando,

                aoClicar = {
                    abrirBiblioteca = true
                }
            )
        }

        // ====================================
        // ESTADO VAZIO
        // ====================================

        if (vm.exerciciosSelecionados.isEmpty()) {

            item(
                key = "estado_vazio"
            ) {

                EstadoVazio(

                    titulo = if (yoga) {
                        "Monte sua prática"
                    } else {
                        "Monte seu treino"
                    },

                    descricao = if (yoga) {
                        "Escolha suas saudações e posturas " +
                                "na ordem em que deseja praticar."
                    } else {
                        "Selecione os exercícios e configure " +
                                "as séries, repetições e cargas."
                    },

                    icone = if (yoga) {
                        Icons.Outlined.SelfImprovement
                    } else {
                        Icons.Outlined.FitnessCenter
                    }
                )
            }

        } else {

            item(
                key = "orientacao"
            ) {

                Text(

                    text = if (yoga) {
                        "Toque em uma postura para configurar."
                    } else {
                        "Toque em um exercício para configurar."
                    },

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = TextoSecundario
                )
            }
        }

        // ====================================
        // LISTA DE EXERCÍCIOS
        // ====================================

        itemsIndexed(

            items = vm.exerciciosSelecionados,

            key = { indice, item ->
                "item_${indice}_${item.exercicio.id}"
            }

        ) { indice, item ->

            CardExercicioFormulario(

                item = item,

                indice = indice,

                total = quantidade,

                yoga = yoga,

                fundo = fundo,

                cor = cor,

                expandido = indiceExpandido == indice,

                habilitado = !vm.salvando,

                aoExpandir = {

                    indiceExpandido =
                        if (indiceExpandido == indice) {
                            null
                        } else {
                            indice
                        }
                },

                aoAlterar = { atualizado ->

                    vm.atualizarExercicio(
                        indice,
                        atualizado
                    )
                },

                aoRemover = {
                    indiceRemocao = indice
                },

                aoSubir = {
                    moverExercicio(indice, -1)
                },

                aoDescer = {
                    moverExercicio(indice, 1)
                }
            )
        }

        // ====================================
        // ADICIONAR MAIS EXERCÍCIOS
        // ====================================

        if (quantidade >= 3) {

            item(
                key = "adicionar_mais"
            ) {

                OutlinedButton(

                    onClick = {
                        abrirBiblioteca = true
                    },

                    enabled = !vm.salvando,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = FormatoBotao,

                    border = BorderStroke(
                        1.dp,
                        cor.copy(alpha = 0.45f)
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = FundoCard,
                        contentColor = cor
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        if (yoga) {
                            "Adicionar mais posturas"
                        } else {
                            "Adicionar mais exercícios"
                        }
                    )
                }
            }
        }

        // ====================================
        // SALVAR
        // ====================================

        item(
            key = "salvar"
        ) {

            Spacer(Modifier.height(6.dp))

            BotaoPrincipal(

                texto = when {

                    vm.salvando ->
                        "Salvando..."

                    editando ->
                        "Salvar alterações"

                    yoga ->
                        "Salvar prática"

                    else ->
                        "Salvar ficha"
                },

                icone = Icons.Outlined.CheckCircle,

                habilitado = !vm.salvando,

                onClick = {
                    vm.salvarFicha()
                }
            )
        }
    }

    // ========================================
    // BIBLIOTECA COM SELEÇÃO MÚLTIPLA
    // ========================================

    if (abrirBiblioteca) {

        val disponiveis = remember(
            exercicios,
            vm.modalidade
        ) {

            exercicios.filter {

                it.modalidade == vm.modalidade &&
                        it.ativo
            }
        }

        SeletorExercicios(

            exercicios = disponiveis,

            yoga = yoga,

            fundo = fundo,

            cor = cor,

            jaAdicionados = vm.exerciciosSelecionados
                .map {
                    it.exercicio.id
                }
                .toSet(),

            aoSelecionar = { selecionados ->

                val primeiroNovo =
                    vm.exerciciosSelecionados.size

                selecionados.forEach { exercicio ->

                    vm.adicionarExercicio(exercicio)
                }

                if (selecionados.isNotEmpty()) {
                    indiceExpandido = primeiroNovo
                }

                abrirBiblioteca = false
            },

            aoFechar = {
                abrirBiblioteca = false
            }
        )
    }

    // ========================================
    // CONFIRMAR REMOÇÃO
    // ========================================

    indiceRemocao?.let { indice ->

        val item = vm.exerciciosSelecionados
            .getOrNull(indice)

        if (item != null) {

            AlertDialog(

                onDismissRequest = {
                    indiceRemocao = null
                },

                containerColor = FundoCard,

                shape = FormatoModal,

                icon = {

                    Surface(
                        color = VermelhoErroClaro,
                        shape = FormatoIcone
                    ) {

                        Box(
                            modifier = Modifier.size(50.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Outlined.DeleteOutline,

                                contentDescription = null,

                                tint = VermelhoErro,

                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                },

                title = {

                    Text(
                        if (yoga) {
                            "Remover postura?"
                        } else {
                            "Remover exercício?"
                        }
                    )
                },

                text = {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(

                            text = item.exercicio.nome,

                            style = MaterialTheme.typography
                                .titleMedium,

                            color = TextoPrincipal
                        )

                        Text(

                            text =
                                "O item será removido somente desta ficha. " +
                                        "Os registros anteriores serão preservados.",

                            color = TextoSecundario
                        )
                    }
                },

                confirmButton = {

                    TextButton(

                        enabled = !vm.salvando,

                        onClick = {

                            vm.removerExercicio(indice)

                            val aberto = indiceExpandido

                            indiceExpandido = when {

                                aberto == null -> null

                                aberto == indice -> null

                                aberto > indice -> aberto - 1

                                else -> aberto
                            }

                            indiceRemocao = null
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
                            indiceRemocao = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }

    // ========================================
    // CONFIRMAR SAÍDA
    // ========================================

    if (confirmarSaida) {

        AlertDialog(

            onDismissRequest = {
                confirmarSaida = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = RoxoPrincipal
                )
            },

            title = {
                Text("Descartar alterações?")
            },

            text = {
                Text(
                    "As alterações que ainda não foram salvas serão perdidas."
                )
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
// RESUMO DA FICHA
// ============================================

@Composable
private fun ResumoFormularioFicha(
    itens: List<ExercicioFormulario>,
    yoga: Boolean,
    fundo: Color,
    cor: Color
) {

    val totalSeries = itens.sumOf {

        it.series.toIntOrNull()
            ?.coerceAtLeast(0) ?: 0
    }

    val totalRepeticoesYoga = itens.sumOf {

        it.repeticoesMinimas.toIntOrNull()
            ?.coerceAtLeast(0) ?: 0
    }

    val possuiRepeticoesYoga = itens.any {
        it.repeticoesMinimas.isNotBlank()
    }

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = fundo,

        shape = FormatoCard

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = if (yoga) {
                        "Posturas"
                    } else {
                        "Exercícios"
                    },

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = TextoSecundario
                )

                Spacer(Modifier.height(5.dp))

                Text(

                    text = itens.size.toString(),

                    style = MaterialTheme.typography
                        .headlineMedium,

                    color = cor,

                    fontWeight = FontWeight.ExtraBold
                )
            }

            VerticalDivider(

                modifier = Modifier.height(42.dp),

                color = cor.copy(alpha = 0.2f)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = if (yoga) {
                        "Repetições"
                    } else {
                        "Séries"
                    },

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = TextoSecundario
                )

                Spacer(Modifier.height(5.dp))

                Text(

                    text = if (yoga) {

                        if (possuiRepeticoesYoga) {
                            totalRepeticoesYoga.toString()
                        } else {
                            "—"
                        }

                    } else {

                        totalSeries.toString()
                    },

                    style = MaterialTheme.typography
                        .headlineMedium,

                    color = cor,

                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// ============================================
// BOTÃO ADICIONAR
// ============================================

@Composable
private fun BotaoAdicionarItensFicha(
    yoga: Boolean,
    fundo: Color,
    cor: Color,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {

    Surface(

        onClick = aoClicar,

        enabled = habilitado,

        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),

        color = fundo,

        shape = FormatoBotao

    ) {

        Row(

            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 14.dp
            ),

            horizontalArrangement = Arrangement.Center,

            verticalAlignment = Alignment.CenterVertically

        ) {

            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                tint = cor,
                modifier = Modifier.size(22.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(

                text = if (yoga) {
                    "Adicionar posturas"
                } else {
                    "Adicionar exercícios"
                },

                style = MaterialTheme.typography.labelLarge,

                color = TextoPrincipal,

                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ============================================
// CARD DO EXERCÍCIO
// ============================================

@Composable
private fun CardExercicioFormulario(
    item: ExercicioFormulario,
    indice: Int,
    total: Int,
    yoga: Boolean,
    fundo: Color,
    cor: Color,
    expandido: Boolean,
    habilitado: Boolean,
    aoExpandir: () -> Unit,
    aoAlterar: (ExercicioFormulario) -> Unit,
    aoRemover: () -> Unit,
    aoSubir: () -> Unit,
    aoDescer: () -> Unit
) {

    val rotacao by animateFloatAsState(

        targetValue = if (expandido) {
            180f
        } else {
            0f
        },

        animationSpec = tween(220),

        label = "Expandir planejamento"
    )

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        border = BorderStroke(

            width = if (expandido) {
                1.5.dp
            } else {
                1.dp
            },

            color = if (expandido) {
                cor.copy(alpha = 0.5f)
            } else {
                LilasBorda
            }
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )

    ) {

        // CABEÇALHO

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = habilitado,
                    onClick = aoExpandir
                )
                .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Surface(
                color = fundo,
                shape = FormatoIcone
            ) {

                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Text(

                        text = "${indice + 1}",

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = cor,

                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = item.exercicio.nome,

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(

                    text = resumoItemFormulario(
                        item = item,
                        yoga = yoga
                    ),

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = TextoSecundario
                )
            }

            Icon(

                imageVector = Icons.Outlined.ExpandMore,

                contentDescription = if (expandido) {
                    "Recolher"
                } else {
                    "Configurar"
                },

                tint = TextoSecundario,

                modifier = Modifier.rotate(rotacao)
            )
        }

        // CONTEÚDO EXPANSÍVEL

        AnimatedVisibility(
            visible = expandido
        ) {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 14.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                HorizontalDivider(
                    color = LilasBorda
                )

                // EQUIPAMENTO

                item.exercicio.equipamento
                    ?.takeIf {
                        it.isNotBlank()
                    }
                    ?.let { equipamento ->

                        Text(

                            text = equipamento,

                            style = MaterialTheme.typography
                                .bodyMedium,

                            color = TextoSecundario
                        )
                    }

                // CONFIGURAÇÃO DA YOGA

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

                        teclado = KeyboardType.Number,

                        habilitado = habilitado,

                        cor = cor
                    )

                } else {

                    // CONFIGURAÇÃO DA MUSCULAÇÃO

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        CampoFicha(

                            valor = item.series,

                            aoAlterar = {

                                aoAlterar(
                                    item.copy(series = it)
                                )
                            },

                            titulo = "Séries",

                            modifier = Modifier.weight(1f),

                            teclado = KeyboardType.Number,

                            habilitado = habilitado,

                            cor = cor
                        )

                        CampoFicha(

                            valor = item.carga,

                            aoAlterar = {

                                aoAlterar(
                                    item.copy(carga = it)
                                )
                            },

                            titulo = "Carga (kg)",

                            modifier = Modifier.weight(1f),

                            teclado = KeyboardType.Decimal,

                            habilitado = habilitado,

                            cor = cor
                        )
                    }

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

                            teclado = KeyboardType.Number,

                            habilitado = habilitado,

                            cor = cor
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

                            teclado = KeyboardType.Number,

                            habilitado = habilitado,

                            cor = cor
                        )
                    }

                    // ATALHOS DE PLANEJAMENTO

                    Text(

                        text = "Preenchimento rápido",

                        style = MaterialTheme.typography
                            .labelMedium,

                        color = TextoSecundario
                    )

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(
                                rememberScrollState()
                            ),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)

                    ) {

                        val atalhos = listOf(
                            Triple("2", "8", "12"),
                            Triple("3", "8", "12"),
                            Triple("3", "10", "10"),
                            Triple("3", "12", "12"),
                            Triple("3", "15", "15"),
                            Triple("4", "10", "12")
                        )

                        atalhos.forEach { atalho ->

                            val series = atalho.first

                            val minimo = atalho.second

                            val maximo = atalho.third

                            val texto = if (minimo == maximo) {

                                "$series × $minimo"

                            } else {

                                "$series × $minimo–$maximo"
                            }

                            val selecionado =
                                item.series == series &&
                                        item.repeticoesMinimas == minimo &&
                                        item.repeticoesMaximas == maximo

                            FilterChip(

                                selected = selecionado,

                                enabled = habilitado,

                                onClick = {

                                    aoAlterar(
                                        item.copy(
                                            series = series,
                                            repeticoesMinimas = minimo,
                                            repeticoesMaximas = maximo
                                        )
                                    )
                                },

                                label = {
                                    Text(texto)
                                },

                                shape = FormatoBotao,

                                colors =
                                    FilterChipDefaults.filterChipColors(

                                        containerColor = FundoCard,

                                        selectedContainerColor = fundo,

                                        selectedLabelColor =
                                            TextoPrincipal
                                    )
                            )
                        }
                    }

                    if (
                        item.exercicio.tipoCarga == "POR_HALTER"
                    ) {

                        AvisoFormularioFicha(

                            texto = "Informe o peso de cada halter.",

                            fundo = fundo,

                            cor = cor
                        )
                    }
                }

                // EXERCÍCIO UNILATERAL

                if (item.exercicio.unilateral) {

                    AvisoFormularioFicha(

                        texto = "Exercício unilateral",

                        fundo = fundo,

                        cor = cor
                    )
                }

                // OBSERVAÇÕES

                CampoFicha(

                    valor = item.observacoes,

                    aoAlterar = {

                        aoAlterar(
                            item.copy(observacoes = it)
                        )
                    },

                    titulo = "Observações (opcional)",

                    exemplo = if (yoga) {
                        "Adaptações, execução..."
                    } else {
                        "Regulagem, execução..."
                    },

                    linhaUnica = false,

                    habilitado = habilitado,

                    cor = cor
                )

                HorizontalDivider(
                    color = LilasBorda
                )

                // AÇÕES

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    IconButton(

                        enabled = habilitado && indice > 0,

                        onClick = aoSubir

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.KeyboardArrowUp,

                            contentDescription =
                                "Mover para cima"
                        )
                    }

                    IconButton(

                        enabled =
                            habilitado && indice < total - 1,

                        onClick = aoDescer

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.KeyboardArrowDown,

                            contentDescription =
                                "Mover para baixo"
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    TextButton(

                        enabled = habilitado,

                        onClick = aoRemover

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.DeleteOutline,

                            contentDescription = null,

                            tint = VermelhoErro,

                            modifier = Modifier.size(19.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            text = "Remover",
                            color = VermelhoErro
                        )
                    }
                }

                Button(

                    onClick = aoExpandir,

                    enabled = habilitado,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp),

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = fundo,
                        contentColor = TextoPrincipal
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = cor,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Pronto")
                }
            }
        }
    }
}

// ============================================
// RESUMO DO ITEM RECOLHIDO
// ============================================

private fun resumoItemFormulario(
    item: ExercicioFormulario,
    yoga: Boolean
): String {

    val partes = mutableListOf<String>()

    if (yoga) {

        val repeticoes = item.repeticoesMinimas

        if (repeticoes.isNotBlank()) {

            partes.add(
                if (repeticoes == "1") {
                    "1 repetição"
                } else {
                    "$repeticoes repetições"
                }
            )
        }

    } else {

        if (item.series.isNotBlank()) {

            partes.add(
                if (item.series == "1") {
                    "1 série"
                } else {
                    "${item.series} séries"
                }
            )
        }

        val minimo = item.repeticoesMinimas

        val maximo = item.repeticoesMaximas

        when {

            minimo.isNotBlank() &&
                    maximo.isNotBlank() &&
                    minimo != maximo -> {

                partes.add("$minimo–$maximo reps")
            }

            minimo.isNotBlank() -> {
                partes.add("$minimo reps")
            }

            maximo.isNotBlank() -> {
                partes.add("$maximo reps")
            }
        }

        if (item.carga.isNotBlank()) {

            val carga = item.carga
                .removeSuffix(".0")
                .replace(".", ",")

            partes.add(

                if (item.exercicio.tipoCarga == "POR_HALTER") {
                    "$carga kg/halter"
                } else {
                    "$carga kg"
                }
            )
        }
    }

    if (item.observacoes.isNotBlank()) {
        partes.add("Com observações")
    }

    return partes.joinToString(" • ")
        .ifBlank {

            if (yoga) {
                "Configurar postura"
            } else {
                "Configurar exercício"
            }
        }
}

// ============================================
// AVISOS
// ============================================

@Composable
private fun AvisoFormularioFicha(
    texto: String,
    fundo: Color,
    cor: Color
) {

    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoIcone,

        color = fundo

    ) {

        Row(

            modifier = Modifier.padding(11.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = cor,
                modifier = Modifier.size(17.dp)
            )

            Text(

                text = texto,

                style = MaterialTheme.typography.bodySmall,

                color = TextoPrincipal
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
    linhaUnica: Boolean = true,
    habilitado: Boolean = true,
    cor: Color = RoxoPrincipal
) {

    OutlinedTextField(

        value = valor,

        onValueChange = { novoValor ->

            when (teclado) {

                KeyboardType.Number -> {

                    if (novoValor.all { it.isDigit() }) {
                        aoAlterar(novoValor)
                    }
                }

                KeyboardType.Decimal -> {

                    if (
                        novoValor.matches(
                            Regex("^\\d*([.,]\\d*)?$")
                        )
                    ) {
                        aoAlterar(novoValor)
                    }
                }

                else -> {
                    aoAlterar(novoValor)
                }
            }
        },

        enabled = habilitado,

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

            focusedBorderColor = cor,

            unfocusedBorderColor = LilasBorda,

            focusedContainerColor = FundoCard,

            unfocusedContainerColor = FundoCard,

            cursorColor = cor
        )
    )
}

// ============================================
// BIBLIOTECA COM SELEÇÃO MÚLTIPLA
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorExercicios(
    exercicios: List<Exercicio>,
    yoga: Boolean,
    fundo: Color,
    cor: Color,
    jaAdicionados: Set<Long>,
    aoSelecionar: (List<Exercicio>) -> Unit,
    aoFechar: () -> Unit
) {

    var pesquisa by rememberSaveable {
        mutableStateOf("")
    }

    var selecionados by rememberSaveable {
        mutableStateOf(longArrayOf())
    }

    val filtrados = remember(
        exercicios,
        pesquisa
    ) {

        exercicios.filter { exercicio ->

            exercicio.nome
                .correspondePesquisa(pesquisa.trim()) ||

                    exercicio.equipamento.orEmpty()
                        .correspondePesquisa(pesquisa.trim())
        }
    }

    val quantidade = selecionados.size

    // ATUALIZAR SELEÇÃO

    fun alternarSelecao(id: Long) {

        selecionados = if (id in selecionados) {

            selecionados
                .filterNot { it == id }
                .toLongArray()

        } else {

            selecionados + id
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
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
                .imePadding()

        ) {

            // CABEÇALHO

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = if (yoga) {
                        "Adicionar posturas"
                    } else {
                        "Adicionar exercícios"
                    },

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography
                        .titleLarge,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = aoFechar
                ) {

                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Fechar",
                        tint = TextoSecundario
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // PESQUISA

            OutlinedTextField(

                value = pesquisa,

                onValueChange = {
                    pesquisa = it
                },

                modifier = Modifier.fillMaxWidth(),

                placeholder = {

                    Text(
                        if (yoga) {
                            "Pesquisar postura..."
                        } else {
                            "Exercício ou equipamento..."
                        }
                    )
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = cor
                    )
                },

                trailingIcon = {

                    if (pesquisa.isNotBlank()) {

                        IconButton(
                            onClick = {
                                pesquisa = ""
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Limpar pesquisa"
                            )
                        }
                    }
                },

                singleLine = true,

                shape = FormatoCampo,

                colors = OutlinedTextFieldDefaults.colors(

                    focusedBorderColor = cor,

                    unfocusedBorderColor = LilasBorda,

                    focusedContainerColor = FundoCard,

                    unfocusedContainerColor = FundoCard,

                    cursorColor = cor
                )
            )

            Spacer(Modifier.height(10.dp))

            // CONTADOR

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = if (filtrados.size == 1) {
                        "1 resultado"
                    } else {
                        "${filtrados.size} resultados"
                    },

                    modifier = Modifier.weight(1f),

                    color = TextoSecundario,

                    style = MaterialTheme.typography
                        .bodyMedium
                )

                if (quantidade > 0) {

                    TextButton(
                        onClick = {
                            selecionados = longArrayOf()
                        }
                    ) {

                        Text(
                            text = "Limpar seleção",
                            color = cor
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // LISTA DE RESULTADOS

            LazyColumn(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(10.dp),

                contentPadding = PaddingValues(
                    bottom = 16.dp
                )

            ) {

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

                items(
                    items = filtrados,
                    key = { it.id }
                ) { exercicio ->

                    val selecionado =
                        exercicio.id in selecionados

                    val ordem =
                        selecionados.indexOf(exercicio.id) + 1

                    val jaExiste =
                        exercicio.id in jaAdicionados

                    Card(

                        onClick = {
                            alternarSelecao(exercicio.id)
                        },

                        modifier = Modifier.fillMaxWidth(),

                        shape = FormatoCard,

                        colors = CardDefaults.cardColors(

                            containerColor = if (selecionado) {
                                fundo
                            } else {
                                FundoCard
                            }
                        ),

                        border = BorderStroke(

                            width = 1.dp,

                            color = if (selecionado) {
                                cor.copy(alpha = 0.55f)
                            } else {
                                LilasBorda
                            }
                        ),

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 0.dp
                        )

                    ) {

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)

                        ) {

                            // ÍCONE OU ORDEM

                            Surface(

                                color = if (selecionado) {
                                    cor
                                } else {
                                    fundo
                                },

                                shape = FormatoIcone

                            ) {

                                Box(

                                    modifier = Modifier.size(42.dp),

                                    contentAlignment =
                                        Alignment.Center

                                ) {

                                    if (selecionado) {

                                        Text(

                                            text = ordem.toString(),

                                            color = TextoBranco,

                                            fontWeight =
                                                FontWeight.Bold,

                                            style = MaterialTheme
                                                .typography.titleSmall
                                        )

                                    } else {

                                        Icon(

                                            imageVector = if (yoga) {
                                                Icons.Outlined
                                                    .SelfImprovement
                                            } else {
                                                Icons.Outlined
                                                    .FitnessCenter
                                            },

                                            contentDescription = null,

                                            tint = cor,

                                            modifier =
                                                Modifier.size(23.dp)
                                        )
                                    }
                                }
                            }

                            // INFORMAÇÕES

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(

                                    text = exercicio.nome,

                                    style = MaterialTheme.typography
                                        .titleSmall,

                                    color = TextoPrincipal,

                                    fontWeight = FontWeight.Bold
                                )

                                exercicio.equipamento
                                    ?.takeIf {
                                        it.isNotBlank()
                                    }
                                    ?.let {

                                        Spacer(
                                            Modifier.height(4.dp)
                                        )

                                        Text(

                                            text = it,

                                            style = MaterialTheme
                                                .typography.bodySmall,

                                            color = TextoSecundario
                                        )
                                    }

                                if (jaExiste) {

                                    Spacer(Modifier.height(4.dp))

                                    Text(

                                        text = "Já está na ficha",

                                        style = MaterialTheme
                                            .typography.labelSmall,

                                        color = cor
                                    )
                                }
                            }

                            Checkbox(

                                checked = selecionado,

                                onCheckedChange = {
                                    alternarSelecao(exercicio.id)
                                },

                                colors = CheckboxDefaults.colors(

                                    checkedColor = cor,

                                    uncheckedColor = RoxoClaro,

                                    checkmarkColor = TextoBranco
                                )
                            )
                        }
                    }
                }
            }

            // BOTÃO DE CONFIRMAÇÃO

            HorizontalDivider(
                color = LilasBorda
            )

            Spacer(Modifier.height(12.dp))

            Button(

                enabled = quantidade > 0,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = FormatoBotao,

                colors = ButtonDefaults.buttonColors(

                    containerColor = RoxoPrincipal,

                    contentColor = TextoBranco,

                    disabledContainerColor = LilasDesabilitado,

                    disabledContentColor = TextoDesabilitado
                ),

                onClick = {

                    val porId = exercicios.associateBy {
                        it.id
                    }

                    val escolhidos = selecionados
                        .toList()
                        .mapNotNull { id ->
                            porId[id]
                        }

                    aoSelecionar(escolhidos)
                }

            ) {

                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(

                    text = when {

                        quantidade == 0 ->
                            "Selecione os itens"

                        yoga && quantidade == 1 ->
                            "Adicionar 1 postura"

                        yoga ->
                            "Adicionar $quantidade posturas"

                        quantidade == 1 ->
                            "Adicionar 1 exercício"

                        else ->
                            "Adicionar $quantidade exercícios"
                    },

                    style = MaterialTheme.typography
                        .labelLarge
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}