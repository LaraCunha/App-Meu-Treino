package com.example.meutreino.ui.screens.evolucao

import android.app.DatePickerDialog

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.MeuTreinoApplication
import com.example.meutreino.data.local.entity.MedidaCorporal
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.*

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

import kotlin.math.abs

// ============================================
// FORMATAÇÃO
// ============================================

private val localeMedidas =
    Locale.forLanguageTag("pt-BR")

private val formatoDataMedida =
    DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun numeroMedida(
    valor: Double?
): String {

    if (valor == null) return "—"

    return String.format(
        localeMedidas,
        "%.2f",
        valor
    )
        .trimEnd('0')
        .trimEnd(',')
}

private fun diferencaMedida(
    valor: Double?
): String {

    if (valor == null) return "—"

    return when {

        abs(valor) < 0.005 -> "0"

        valor > 0 -> "+${numeroMedida(valor)}"

        else -> numeroMedida(valor)
    }
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun EvolucaoScreen() {

    val context = LocalContext.current

    val app = context.applicationContext
            as MeuTreinoApplication

    val vm: MedidasViewModel = viewModel {
        MedidasViewModel(app.container)
    }

    val historico by vm.historico
        .collectAsStateWithLifecycle()

    var aba by rememberSaveable {
        mutableIntStateOf(0)
    }

    var confirmarSaida by remember {
        mutableStateOf(false)
    }

    val snackbar = remember {
        SnackbarHostState()
    }

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let {

            snackbar.showSnackbar(it)

            vm.limparMensagem()
        }
    }

    BackHandler(
        enabled = vm.formularioAberto
    ) {

        if (!vm.salvando) {
            confirmarSaida = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        if (vm.formularioAberto) {

            FormularioMedidas(

                vm = vm,

                aoFechar = {
                    confirmarSaida = true
                }
            )

        } else {

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(Modifier.height(20.dp))

                CabecalhoApp(
                    titulo = "Evolução",
                    icone = Icons.Outlined.BarChart
                )

                Spacer(Modifier.height(18.dp))

                // ====================================
                // ABAS
                // ====================================

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = FormatoCard,

                    color = LilasPrincipal
                ) {

                    Row(
                        modifier = Modifier.padding(4.dp)
                    ) {

                        listOf(
                            "Medidas",
                            "Comparar"
                        ).forEachIndexed { indice, titulo ->

                            val selecionada = aba == indice

                            Surface(

                                onClick = {
                                    aba = indice
                                },

                                modifier = Modifier.weight(1f),

                                shape = FormatoCampo,

                                color = if (selecionada) {
                                    RoxoPrincipal
                                } else {
                                    LilasPrincipal
                                }
                            ) {

                                Row(

                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .padding(horizontal = 6.dp),

                                    horizontalArrangement =
                                        Arrangement.Center,

                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Icon(

                                        imageVector = if (indice == 0) {
                                            Icons.Outlined.Straighten
                                        } else {
                                            Icons.Outlined.CompareArrows
                                        },

                                        contentDescription = null,

                                        tint = if (selecionada) {
                                            TextoBranco
                                        } else {
                                            RoxoPrincipal
                                        },

                                        modifier = Modifier.size(19.dp)
                                    )

                                    Spacer(Modifier.width(6.dp))

                                    Text(

                                        text = titulo,

                                        color = if (selecionada) {
                                            TextoBranco
                                        } else {
                                            RoxoEscuro
                                        },

                                        style = MaterialTheme
                                            .typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier.weight(1f)
                ) {

                    when (aba) {

                        0 -> ListaMedidas(
                            vm = vm,
                            historico = historico
                        )

                        1 -> CompararMedidas(
                            vm = vm,
                            historico = historico
                        )
                    }
                }
            }
        }

        SnackbarHost(

            hostState = snackbar,

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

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
                Text("As medidas não salvas serão perdidas.")
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        confirmarSaida = false
                        vm.fecharFormulario()
                    }
                ) {

                    Text(
                        "Descartar",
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
// LISTAGEM DE MEDIDAS
// ============================================

@Composable
private fun ListaMedidas(
    vm: MedidasViewModel,
    historico: List<MedidaCorporal>
) {

    val context = LocalContext.current

    var excluir by remember {
        mutableStateOf<MedidaCorporal?>(null)
    }

    val pesos = remember(historico) {

        historico.filter {
            it.pesoKg != null
        }
    }

    val pesoAtual = pesos.firstOrNull()

    val pesoInicial = pesos.lastOrNull()

    val diferenca = if (pesos.size >= 2) {

        requireNotNull(pesoAtual?.pesoKg) -
                requireNotNull(pesoInicial?.pesoKg)

    } else {

        null
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        verticalArrangement =
            Arrangement.spacedBy(14.dp),

        contentPadding = PaddingValues(
            bottom = 32.dp
        )
    ) {

        // ====================================
        // PESO ATUAL
        // ====================================

        item {

            Card(

                modifier = Modifier.fillMaxWidth(),

                shape = FormatoCardDestaque,

                colors = CardDefaults.cardColors(
                    containerColor = LilasPrincipal
                )
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {

                    Row(

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                "Último peso registrado",

                                color = RoxoPrincipal,

                                style = MaterialTheme
                                    .typography.titleMedium
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(

                                text = pesoAtual?.pesoKg?.let {
                                    "${numeroMedida(it)} kg"
                                } ?: "— kg",

                                style = MaterialTheme
                                    .typography.displaySmall,

                                fontWeight = FontWeight.ExtraBold,

                                color = TextoPrincipal
                            )

                            pesoAtual?.let {

                                Text(
                                    it.data.format(formatoDataMedida),

                                    color = TextoSecundario,

                                    style = MaterialTheme
                                        .typography.bodySmall
                                )
                            }
                        }

                        Icon(
                            Icons.Outlined.MonitorWeight,

                            contentDescription = null,

                            tint = RoxoPrincipal,

                            modifier = Modifier.size(54.dp)
                        )
                    }

                    if (diferenca != null) {

                        Spacer(Modifier.height(16.dp))

                        HorizontalDivider(
                            color = LilasBorda
                        )

                        Spacer(Modifier.height(14.dp))

                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Column(Modifier.weight(1f)) {

                                Text(
                                    "Peso inicial",

                                    color = TextoSecundario,

                                    style = MaterialTheme
                                        .typography.bodySmall
                                )

                                Text(
                                    "${numeroMedida(pesoInicial?.pesoKg)} kg",

                                    color = RoxoEscuro,

                                    style = MaterialTheme
                                        .typography.titleMedium
                                )
                            }

                            Column(Modifier.weight(1f)) {

                                Text(
                                    "Variação total",

                                    color = TextoSecundario,

                                    style = MaterialTheme
                                        .typography.bodySmall
                                )

                                Text(
                                    "${diferencaMedida(diferenca)} kg",

                                    color = RoxoEscuro,

                                    style = MaterialTheme
                                        .typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // ====================================
        // NOVA AVALIAÇÃO
        // ====================================

        item {

            BotaoPrincipal(

                texto = "Registrar medidas de hoje",

                icone = Icons.Outlined.Add,

                habilitado = !vm.salvando,

                onClick = {
                    vm.novaAvaliacao()
                }
            )
        }

        item {

            OutlinedButton(

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),

                shape = FormatoBotao,

                enabled = !vm.salvando,

                onClick = {

                    val hoje = LocalDate.now()

                    val dialog = DatePickerDialog(

                        context,

                        { _, ano, mes, dia ->

                            vm.novaAvaliacao(
                                LocalDate.of(
                                    ano,
                                    mes + 1,
                                    dia
                                )
                            )
                        },

                        hoje.year,

                        hoje.monthValue - 1,

                        hoje.dayOfMonth
                    )

                    dialog.datePicker.maxDate =
                        System.currentTimeMillis()

                    dialog.show()
                }
            ) {

                Icon(
                    Icons.Outlined.CalendarMonth,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Registrar em outra data")
            }
        }

        // ====================================
        // HISTÓRICO
        // ====================================

        item {

            Spacer(Modifier.height(6.dp))

            TituloSecao(
                titulo = "Minhas avaliações"
            )
        }

        if (historico.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = "Nenhuma avaliação registrada",

                    descricao =
                        "Registre seu peso e suas medidas " +
                                "para acompanhar sua evolução.",

                    icone = Icons.Outlined.Straighten
                )
            }
        }

        items(

            items = historico,

            key = { it.id }

        ) { medida ->

            CardAvaliacaoMedida(

                medida = medida,

                editar = {
                    vm.editar(medida)
                },

                excluir = {
                    excluir = medida
                }
            )
        }
    }

    excluir?.let { medida ->

        AlertDialog(

            onDismissRequest = {
                excluir = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = VermelhoErro
                )
            },

            title = {
                Text("Excluir avaliação?")
            },

            text = {

                Text(
                    "As medidas de " +
                            "${medida.data.format(formatoDataMedida)} " +
                            "serão removidas permanentemente. " +
                            "Os treinos e demais avaliações serão preservados."
                )
            },

            confirmButton = {

                TextButton(

                    enabled = !vm.salvando,

                    onClick = {

                        vm.excluir(medida)

                        excluir = null
                    }
                ) {

                    Text(
                        "Excluir",
                        color = VermelhoErro
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        excluir = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// ============================================
// CARD INDIVIDUAL
// ============================================

@Composable
private fun CardAvaliacaoMedida(
    medida: MedidaCorporal,
    editar: () -> Unit,
    excluir: () -> Unit
) {

    var expandido by rememberSaveable(medida.id) {
        mutableStateOf(false)
    }

    val preenchidas = TipoMedida.entries.filter {
        it.obterValor(medida) != null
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
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Outlined.Straighten,
                        contentDescription = null,
                        tint = RoxoPrincipal
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {

                Text(
                    medida.data.format(formatoDataMedida),

                    style = MaterialTheme.typography.titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (preenchidas.size == 1) {
                        "1 medida"
                    } else {
                        "${preenchidas.size} medidas"
                    },

                    style = MaterialTheme.typography.bodySmall,

                    color = TextoSecundario
                )
            }

            IconButton(onClick = editar) {

                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = "Editar",
                    tint = RoxoPrincipal,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = excluir) {

                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Excluir",
                    tint = VermelhoErro,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        medida.pesoKg?.let {

            Spacer(Modifier.height(12.dp))

            Text(
                "${numeroMedida(it)} kg",

                style = MaterialTheme.typography.headlineSmall,

                color = RoxoPrincipal,

                fontWeight = FontWeight.Bold
            )
        }

        if (expandido) {

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = LilasBorda)

            Spacer(Modifier.height(12.dp))

            preenchidas.forEach { tipo ->

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        tipo.titulo,

                        modifier = Modifier.weight(1f),

                        color = TextoSecundario,

                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        "${numeroMedida(tipo.obterValor(medida))} ${tipo.unidade}",

                        color = RoxoPrincipal,

                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            medida.observacoes?.let {

                Spacer(Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = LilasPrincipal,
                    shape = FormatoCampo
                ) {

                    Column(Modifier.padding(12.dp)) {

                        Text(
                            "Observações",

                            color = RoxoPrincipal,

                            style = MaterialTheme
                                .typography.labelMedium
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            it,

                            color = TextoPrincipal,

                            style = MaterialTheme
                                .typography.bodyMedium
                        )
                    }
                }
            }
        }

        TextButton(

            modifier = Modifier.fillMaxWidth(),

            onClick = {
                expandido = !expandido
            }
        ) {

            Text(
                if (expandido) {
                    "Ocultar medidas"
                } else {
                    "Ver medidas"
                }
            )

            Icon(
                imageVector = if (expandido) {
                    Icons.Outlined.ExpandLess
                } else {
                    Icons.Outlined.ExpandMore
                },

                contentDescription = null
            )
        }
    }
}

// ============================================
// FORMULÁRIO
// ============================================

@Composable
private fun FormularioMedidas(
    vm: MedidasViewModel,
    aoFechar: () -> Unit
) {

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(Modifier.weight(1f)) {

                    Text(

                        text = if (vm.medidaOriginal == null) {
                            "Nova avaliação"
                        } else {
                            "Editar avaliação"
                        },

                        style = MaterialTheme
                            .typography.headlineSmall,

                        fontWeight = FontWeight.Bold,

                        color = TextoPrincipal
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        vm.dataSelecionada.format(
                            formatoDataMedida
                        ),

                        color = TextoSecundario
                    )
                }

                IconButton(
                    enabled = !vm.salvando,
                    onClick = aoFechar
                ) {

                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Fechar",
                        tint = RoxoPrincipal
                    )
                }
            }
        }

        item {

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = LilasPrincipal,

                shape = FormatoCampo
            ) {

                Text(

                    text =
                        "Preencha somente as medidas que deseja " +
                                "registrar. Você pode completar a avaliação depois.",

                    modifier = Modifier.padding(14.dp),

                    color = RoxoEscuro,

                    style = MaterialTheme
                        .typography.bodyMedium
                )
            }
        }

        // ====================================
        // PESO
        // ====================================

        item {

            CardApp {

                TituloGrupoMedidas(
                    "Peso corporal",
                    Icons.Outlined.MonitorWeight
                )

                Spacer(Modifier.height(14.dp))

                CampoMedida(
                    vm = vm,
                    tipo = TipoMedida.PESO
                )
            }
        }

        // ====================================
        // TRONCO
        // ====================================

        item {

            CardApp {

                TituloGrupoMedidas(
                    "Tronco",
                    Icons.Outlined.Straighten
                )

                Spacer(Modifier.height(14.dp))

                CampoMedida(vm, TipoMedida.CINTURA)

                Spacer(Modifier.height(12.dp))

                CampoMedida(vm, TipoMedida.ABDOMEN)

                Spacer(Modifier.height(12.dp))

                CampoMedida(vm, TipoMedida.QUADRIL)
            }
        }

        // ====================================
        // BRAÇOS
        // ====================================

        item {

            GrupoMedidasLaterais(

                vm = vm,

                titulo = "Braços",

                direito = TipoMedida.BRACO_DIREITO,

                esquerdo = TipoMedida.BRACO_ESQUERDO
            )
        }

        // ====================================
        // COXAS
        // ====================================

        item {

            GrupoMedidasLaterais(

                vm = vm,

                titulo = "Coxas",

                direito = TipoMedida.COXA_DIREITA,

                esquerdo = TipoMedida.COXA_ESQUERDA
            )
        }

        // ====================================
        // PANTURRILHAS
        // ====================================

        item {

            GrupoMedidasLaterais(

                vm = vm,

                titulo = "Panturrilhas",

                direito = TipoMedida.PANTURRILHA_DIREITA,

                esquerdo = TipoMedida.PANTURRILHA_ESQUERDA
            )
        }

        // ====================================
        // OBSERVAÇÕES
        // ====================================

        item {

            CardApp {

                TituloGrupoMedidas(
                    "Observações",
                    Icons.Outlined.EditNote
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(

                    value = vm.observacoes,

                    onValueChange = {
                        vm.observacoes = it
                    },

                    enabled = !vm.salvando,

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {

                        Text(
                            "Horário, condições da avaliação, observações..."
                        )
                    },

                    minLines = 3,

                    shape = FormatoCampo,

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoxoPrincipal,
                        unfocusedBorderColor = LilasBorda,
                        cursorColor = RoxoPrincipal
                    )
                )
            }
        }

        item {

            BotaoPrincipal(

                texto = if (vm.salvando) {
                    "Salvando..."
                } else {
                    "Salvar avaliação"
                },

                icone = Icons.Outlined.CheckCircle,

                habilitado = !vm.salvando,

                onClick = vm::salvar
            )
        }
    }
}

// ============================================
// GRUPOS DE MEDIDAS
// ============================================

@Composable
private fun GrupoMedidasLaterais(
    vm: MedidasViewModel,
    titulo: String,
    direito: TipoMedida,
    esquerdo: TipoMedida
) {

    CardApp {

        TituloGrupoMedidas(
            titulo,
            Icons.Outlined.Straighten
        )

        Spacer(Modifier.height(14.dp))

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            CampoMedida(

                vm = vm,

                tipo = direito,

                rotulo = "Direita",

                modifier = Modifier.weight(1f)
            )

            CampoMedida(

                vm = vm,

                tipo = esquerdo,

                rotulo = "Esquerda",

                modifier = Modifier.weight(1f)
            )
        }

        val valorDireito = vm.valores[direito]
            ?.replace(",", ".")
            ?.toDoubleOrNull()

        val valorEsquerdo = vm.valores[esquerdo]
            ?.replace(",", ".")
            ?.toDoubleOrNull()

        if (
            valorDireito != null &&
            valorEsquerdo != null
        ) {

            Spacer(Modifier.height(12.dp))

            Text(

                text = "Diferença entre os lados: " +
                        "${numeroMedida(abs(valorDireito - valorEsquerdo))} cm",

                color = RoxoPrincipal,

                style = MaterialTheme
                    .typography.bodySmall
            )
        }
    }
}

@Composable
private fun TituloGrupoMedidas(
    titulo: String,
    icone: ImageVector
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Surface(
            color = LilasPrincipal,
            shape = FormatoIcone
        ) {

            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    icone,
                    contentDescription = null,
                    tint = RoxoPrincipal,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            titulo,

            style = MaterialTheme.typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CampoMedida(
    vm: MedidasViewModel,
    tipo: TipoMedida,
    modifier: Modifier = Modifier,
    rotulo: String = tipo.titulo
) {

    OutlinedTextField(

        value = vm.valores[tipo].orEmpty(),

        onValueChange = {
            vm.alterarValor(tipo, it)
        },

        modifier = modifier.fillMaxWidth(),

        enabled = !vm.salvando,

        label = {
            Text(rotulo)
        },

        suffix = {

            Text(
                tipo.unidade,
                color = RoxoPrincipal
            )
        },

        singleLine = true,

        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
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
// COMPARAÇÃO ENTRE AVALIAÇÕES
// ============================================

@Composable
private fun CompararMedidas(
    vm: MedidasViewModel,
    historico: List<MedidaCorporal>
) {

    if (historico.size < 2) {

        EstadoVazio(

            titulo = "Vamos acompanhar sua evolução?",

            descricao =
                "Registre pelo menos duas avaliações " +
                        "em datas diferentes para comparar suas medidas.",

            icone = Icons.Outlined.CompareArrows
        )

        return
    }

    var primeiraId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var segundaId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val primeira = historico.firstOrNull {
        it.id == primeiraId
    } ?: historico.last()

    val segunda = historico.firstOrNull {
        it.id == segundaId && it.id != primeira.id
    } ?: historico.first {
        it.id != primeira.id
    }

    val anterior = if (primeira.data < segunda.data) {
        primeira
    } else {
        segunda
    }

    val atual = if (primeira.data < segunda.data) {
        segunda
    } else {
        primeira
    }

    val comparacoes = remember(anterior, atual) {

        vm.comparar(
            anterior,
            atual
        )
    }

    val dias = ChronoUnit.DAYS.between(
        anterior.data,
        atual.data
    )

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        verticalArrangement =
            Arrangement.spacedBy(14.dp),

        contentPadding = PaddingValues(
            bottom = 32.dp
        )
    ) {

        item {

            CardApp {

                TituloGrupoMedidas(
                    "Comparar avaliações",
                    Icons.Outlined.CompareArrows
                )

                Spacer(Modifier.height(14.dp))

                SeletorAvaliacao(

                    titulo = "Primeira avaliação",

                    selecionada = primeira,

                    opcoes = historico,

                    selecionar = { medida ->

                        primeiraId = medida.id

                        if (medida.id == segunda.id) {
                            segundaId = primeira.id
                        }
                    }
                )

                Spacer(Modifier.height(12.dp))

                SeletorAvaliacao(

                    titulo = "Segunda avaliação",

                    selecionada = segunda,

                    opcoes = historico.filter {
                        it.id != primeira.id
                    },

                    selecionar = {
                        segundaId = it.id
                    }
                )

                Spacer(Modifier.height(14.dp))

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    color = LilasPrincipal,

                    shape = FormatoCampo
                ) {

                    Text(

                        text = if (dias == 1L) {
                            "1 dia entre as avaliações"
                        } else {
                            "$dias dias entre as avaliações"
                        },

                        modifier = Modifier.padding(12.dp),

                        textAlign = TextAlign.Center,

                        color = RoxoPrincipal,

                        style = MaterialTheme
                            .typography.titleSmall
                    )
                }
            }
        }

        // ====================================
        // RESUMO DA COMPARAÇÃO
        // ====================================

        item {

            TituloSecao(
                titulo = "Comparação"
            )
        }

        item {

            CardApp {

                Text(

                    text =
                        "${anterior.data.format(formatoDataMedida)}" +
                                " → ${atual.data.format(formatoDataMedida)}",

                    color = RoxoPrincipal,

                    style = MaterialTheme
                        .typography.titleMedium,

                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        "Medida",

                        modifier = Modifier.weight(1.6f),

                        style = MaterialTheme
                            .typography.labelMedium,

                        color = TextoSecundario
                    )

                    listOf(
                        "Antes",
                        "Depois",
                        "Dif."
                    ).forEach { titulo ->

                        Text(
                            titulo,

                            modifier = Modifier.weight(1f),

                            textAlign = TextAlign.End,

                            style = MaterialTheme
                                .typography.labelMedium,

                            color = TextoSecundario
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                HorizontalDivider(
                    color = LilasBorda
                )

                comparacoes.forEach { comparacao ->

                    if (
                        comparacao.anterior != null ||
                        comparacao.atual != null
                    ) {

                        LinhaComparacao(
                            comparacao
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(

                    text =
                        "Peso em kg e demais medidas em cm. " +
                                "O traço indica uma medida não registrada.",

                    style = MaterialTheme
                        .typography.bodySmall,

                    color = TextoSecundario
                )
            }
        }

        // ====================================
        // VARIAÇÃO DO PESO
        // ====================================

        val peso = comparacoes.first {
            it.tipo == TipoMedida.PESO
        }

        val pesoAnterior = peso.anterior

        val diferencaPeso = peso.diferenca

        if (
            pesoAnterior != null &&
            pesoAnterior > 0 &&
            diferencaPeso != null
        ) {

            item {

                CardApp(
                    corFundo = LilasPrincipal
                ) {

                    Text(
                        "Variação de peso",

                        color = RoxoPrincipal,

                        style = MaterialTheme
                            .typography.titleMedium
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "${diferencaMedida(diferencaPeso)} kg",

                        color = RoxoEscuro,

                        style = MaterialTheme
                            .typography.headlineMedium,

                        fontWeight = FontWeight.ExtraBold
                    )

                    val percentual =
                        diferencaPeso / pesoAnterior * 100

                    Text(
                        "${diferencaMedida(percentual)}% em $dias dias",

                        color = TextoSecundario,

                        style = MaterialTheme
                            .typography.bodyMedium
                    )
                }
            }
        }
    }
}

// ============================================
// SELETOR DE AVALIAÇÕES
// ============================================

@Composable
private fun SeletorAvaliacao(
    titulo: String,
    selecionada: MedidaCorporal,
    opcoes: List<MedidaCorporal>,
    selecionar: (MedidaCorporal) -> Unit
) {

    var aberto by remember {
        mutableStateOf(false)
    }

    Text(
        titulo,

        color = TextoPrincipal,

        style = MaterialTheme.typography.titleSmall
    )

    Spacer(Modifier.height(6.dp))

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),

            shape = FormatoCampo,

            onClick = {
                aberto = true
            }
        ) {

            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                selecionada.data.format(formatoDataMedida),

                modifier = Modifier.weight(1f),

                color = RoxoPrincipal
            )

            Icon(
                Icons.Outlined.ArrowDropDown,
                contentDescription = null
            )
        }

        DropdownMenu(

            expanded = aberto,

            onDismissRequest = {
                aberto = false
            },

            modifier = Modifier.heightIn(max = 320.dp),

            containerColor = FundoCard
        ) {

            opcoes.forEach { medida ->

                DropdownMenuItem(

                    text = {

                        Text(

                            text = buildString {

                                append(
                                    medida.data.format(
                                        formatoDataMedida
                                    )
                                )

                                medida.pesoKg?.let {

                                    append(
                                        " · ${numeroMedida(it)} kg"
                                    )
                                }
                            }
                        )
                    },

                    onClick = {

                        selecionar(medida)

                        aberto = false
                    }
                )
            }
        }
    }
}

// ============================================
// LINHA DE COMPARAÇÃO
// ============================================

@Composable
private fun LinhaComparacao(
    comparacao: ComparacaoMedida
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(

            text = comparacao.tipo.titulo,

            modifier = Modifier.weight(1.6f),

            color = TextoPrincipal,

            style = MaterialTheme
                .typography.bodySmall
        )

        Text(

            text = numeroMedida(
                comparacao.anterior
            ),

            modifier = Modifier.weight(1f),

            textAlign = TextAlign.End,

            color = TextoSecundario,

            style = MaterialTheme
                .typography.bodySmall
        )

        Text(

            text = numeroMedida(
                comparacao.atual
            ),

            modifier = Modifier.weight(1f),

            textAlign = TextAlign.End,

            color = TextoPrincipal,

            style = MaterialTheme
                .typography.bodySmall
        )

        Text(

            text = diferencaMedida(
                comparacao.diferenca
            ),

            modifier = Modifier.weight(1f),

            textAlign = TextAlign.End,

            color = RoxoPrincipal,

            fontWeight = FontWeight.Bold,

            style = MaterialTheme
                .typography.bodySmall
        )
    }

    HorizontalDivider(
        color = LilasBorda.copy(alpha = 0.55f)
    )
}