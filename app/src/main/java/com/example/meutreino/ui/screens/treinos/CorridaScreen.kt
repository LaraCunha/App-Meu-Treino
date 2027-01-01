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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.CorridaViewModel
import com.example.meutreino.ui.viewmodel.FichaCorrida
import com.example.meutreino.ui.viewmodel.IntervaloFormularioCorrida
import com.example.meutreino.ui.viewmodel.TelaCorrida
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

// ============================================
// CORES DA CORRIDA
// ============================================

private val AzulCorrida = Color(0xFF527FAE)
private val AzulCorridaClaro = Color(0xFFEAF3FA)
private val AzulCorridaBorda = Color(0xFFD9E7F2)

// ============================================
// FUNÇÕES DE FORMATAÇÃO
// ============================================

private fun tempoCorrida(segundos: Int): String {
    val minutos = segundos / 60
    val restante = segundos % 60

    return when {
        segundos <= 0 -> "0 min"
        minutos == 0 -> "${restante}s"
        restante == 0 -> "$minutos min"
        else -> "$minutos min ${restante}s"
    }
}

private fun decimalCorrida(valor: Double): String {
    return String.format(
        Locale.forLanguageTag("pt-BR"),
        "%.2f",
        valor
    )
}

private fun nomeTipoCorrida(tipo: String): String {
    return when (tipo) {
        "AQUECIMENTO" -> "Aquecimento"
        "CAMINHADA" -> "Caminhada"
        "CORRIDA" -> "Corrida"
        "DESACELERACAO" -> "Desaceleração"
        else -> tipo
    }
}

private val tiposCorrida = listOf(
    "AQUECIMENTO",
    "CAMINHADA",
    "CORRIDA",
    "DESACELERACAO"
)

private fun iconeIntervalo(tipo: String) = when (tipo) {
    "AQUECIMENTO" -> Icons.Outlined.LocalFireDepartment
    "CAMINHADA" -> Icons.Outlined.DirectionsWalk
    "CORRIDA" -> Icons.Outlined.DirectionsRun
    "DESACELERACAO" -> Icons.Outlined.SelfImprovement
    else -> Icons.Outlined.Timer
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun CorridaScreen(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val vm: CorridaViewModel = viewModel {
        CorridaViewModel(
            container = container,
            context = context.applicationContext
        )
    }

    val snackbar = remember {
        SnackbarHostState()
    }

    var confirmarSaida by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(vm.mensagem) {
        vm.mensagem?.let {
            snackbar.showSnackbar(it)
            vm.limparMensagem()
        }
    }

    BackHandler(
        enabled = vm.tela != TelaCorrida.LISTA
    ) {
        if (!vm.salvando) {
            confirmarSaida = true
        }
    }

    val esquema = MaterialTheme.colorScheme.copy(
        primary = AzulCorrida,
        primaryContainer = AzulCorridaClaro,
        onPrimary = Color.White,
        onPrimaryContainer = AzulCorrida
    )

    MaterialTheme(
        colorScheme = esquema,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes
    ) {
        Box(
            modifier = modifier.fillMaxSize()
        ) {
            when (vm.tela) {
                TelaCorrida.LISTA -> {
                    ListaCorridas(vm)
                }

                TelaCorrida.FORMULARIO -> {
                    FormularioCorrida(
                        vm = vm,
                        registro = false,
                        aoFechar = {
                            confirmarSaida = true
                        }
                    )
                }

                TelaCorrida.REGISTRO -> {
                    FormularioCorrida(
                        vm = vm,
                        registro = true,
                        aoFechar = {
                            confirmarSaida = true
                        }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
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
                    Text(
                        "Os dados que ainda não foram salvos serão perdidos."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            confirmarSaida = false
                            vm.voltar()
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
}

// ============================================
// BOTÃO PRINCIPAL DA CORRIDA
// ============================================

@Composable
private fun BotaoAzulCorrida(
    texto: String,
    icone: androidx.compose.ui.graphics.vector.ImageVector,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = FormatoBotao,
        colors = ButtonDefaults.buttonColors(
            containerColor = AzulCorrida,
            contentColor = Color.White
        )
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(texto)
    }
}

// ============================================
// LISTAGEM DAS CORRIDAS
// ============================================

@Composable
private fun ListaCorridas(
    vm: CorridaViewModel
) {
    val historico by vm.historico
        .collectAsStateWithLifecycle()

    var excluir by remember {
        mutableStateOf<FichaCorrida?>(null)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(
            bottom = 32.dp
        )
    ) {
        item {
            CardApp(
                corFundo = AzulCorridaClaro
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White,
                        shape = FormatoIcone
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.DirectionsRun,
                                contentDescription = null,
                                tint = AzulCorrida,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Minhas corridas",
                            style = MaterialTheme.typography.titleLarge,
                            color = AzulCorrida
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "Organize seus intervalos e acompanhe sua evolução.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario
                        )
                    }
                }
            }
        }

        item {
            BotaoAzulCorrida(
                texto = "Nova ficha de corrida",
                icone = Icons.Outlined.Add,
                onClick = vm::novaFicha
            )
        }

        item {
            OutlinedButton(
                onClick = vm::corridaLivre,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = FormatoBotao
            ) {
                Icon(
                    Icons.Outlined.DirectionsRun,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Registrar corrida livre")
            }
        }

        item {
            TituloSecao(
                titulo = "Fichas de corrida"
            )
        }

        if (vm.fichas.isEmpty()) {
            item {
                EstadoVazio(
                    titulo = "Nenhuma ficha de corrida",
                    descricao =
                        "Monte seus intervalos de caminhada e corrida.",
                    icone = Icons.Outlined.DirectionsRun
                )
            }
        }

        items(
            items = vm.fichas,
            key = { it.id }
        ) { ficha ->
            CardFichaCorrida(
                ficha = ficha,
                aoRegistrar = {
                    vm.registrarCorrida(ficha)
                },
                aoEditar = {
                    vm.editarFicha(ficha)
                },
                aoDuplicar = {
                    vm.duplicarFicha(ficha)
                },
                aoExcluir = {
                    excluir = ficha
                }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))

            TituloSecao(
                titulo = "Histórico de corridas"
            )
        }

        if (historico.isEmpty()) {
            item {
                EstadoVazio(
                    titulo = "Nenhuma corrida registrada",
                    descricao =
                        "Suas corridas realizadas aparecerão aqui.",
                    icone = Icons.Outlined.History
                )
            }
        }

        items(
            items = historico.asReversed(),
            key = { "historico_${it.corridaId}" }
        ) { corrida ->
            CardApp {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = AzulCorridaClaro,
                        shape = FormatoIcone
                    ) {
                        Box(
                            modifier = Modifier.size(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.DirectionsRun,
                                contentDescription = null,
                                tint = AzulCorrida
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = corrida.data.format(
                            DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                            )
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = tempoCorrida(
                            corrida.tempoTotal.toInt()
                        ),
                        color = AzulCorrida,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinhaResumoCorrida(
                    "Tempo correndo",
                    tempoCorrida(
                        corrida.tempoCorrendo.toInt()
                    )
                )

                corrida.distanciaMetros?.let {
                    LinhaResumoCorrida(
                        "Distância",
                        "${decimalCorrida(it / 1000)} km"
                    )
                }

                corrida.esforcoFisico?.let {
                    LinhaResumoCorrida(
                        "Esforço físico",
                        "$it/10"
                    )
                }

                corrida.esforcoRespiratorio?.let {
                    LinhaResumoCorrida(
                        "Esforço respiratório",
                        "$it/10"
                    )
                }
            }
        }
    }

    excluir?.let { ficha ->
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
                Text("Excluir ficha de corrida?")
            },
            text = {
                Text(
                    "A ficha ${ficha.nome} será excluída " +
                            "permanentemente. As corridas realizadas " +
                            "continuarão salvas no histórico."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.excluirFicha(ficha)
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
// CARD DA FICHA DE CORRIDA
// ============================================

@Composable
private fun CardFichaCorrida(
    ficha: FichaCorrida,
    aoRegistrar: () -> Unit,
    aoEditar: () -> Unit,
    aoDuplicar: () -> Unit,
    aoExcluir: () -> Unit
) {
    var menu by remember {
        mutableStateOf(false)
    }

    var expandido by remember {
        mutableStateOf(false)
    }

    CardApp {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = AzulCorridaClaro,
                shape = FormatoIcone
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.DirectionsRun,
                        contentDescription = null,
                        tint = AzulCorrida,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = ficha.nome,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextoPrincipal
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "${ficha.intervalos.size} intervalos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }

            Box {
                IconButton(
                    onClick = {
                        menu = true
                    }
                ) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = "Opções",
                        tint = AzulCorrida
                    )
                }

                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = {
                        menu = false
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
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menu = false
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
                                contentDescription = null
                            )
                        },
                        onClick = {
                            menu = false
                            aoDuplicar()
                        }
                    )

                    HorizontalDivider(
                        color = AzulCorridaBorda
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
                            menu = false
                            aoExcluir()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IndicadorCorrida(
                titulo = "Tempo total",
                valor = tempoCorrida(ficha.tempoTotal()),
                modifier = Modifier.weight(1f)
            )

            IndicadorCorrida(
                titulo = "Correndo",
                valor = tempoCorrida(ficha.tempoCorrendo()),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        GraficoCorrida(
            intervalos = ficha.intervalos
        )

        TextButton(
            onClick = {
                expandido = !expandido
            }
        ) {
            Icon(
                imageVector = if (expandido) {
                    Icons.Outlined.ExpandLess
                } else {
                    Icons.Outlined.ExpandMore
                },
                contentDescription = null
            )

            Text(
                if (expandido) {
                    "Ocultar intervalos"
                } else {
                    "Ver intervalos"
                }
            )
        }

        if (expandido) {
            ficha.intervalos.forEachIndexed { indice, item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = corIntervaloCorrida(
                        item.tipo
                    ).copy(alpha = 0.20f),
                    shape = FormatoCampo
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconeIntervalo(item.tipo),
                            contentDescription = null,
                            tint = corTextoIntervaloCorrida(item.tipo),
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${indice + 1}. ${nomeTipoCorrida(item.tipo)}",
                                color = TextoPrincipal,
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                text = buildString {
                                    append(
                                        tempoCorrida(
                                            item.duracaoTotal() ?: 0
                                        )
                                    )

                                    if (item.velocidade.isNotBlank()) {
                                        append(" · ${item.velocidade} km/h")
                                    }
                                },
                                color = corTextoIntervaloCorrida(
                                    item.tipo
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
            }

            Spacer(Modifier.height(6.dp))
        }

        BotaoAzulCorrida(
            texto = "Registrar corrida",
            icone = Icons.Outlined.Edit,
            onClick = aoRegistrar
        )
    }
}

// ============================================
// FORMULÁRIO E REGISTRO
// ============================================

@Composable
private fun FormularioCorrida(
    vm: CorridaViewModel,
    registro: Boolean,
    aoFechar: () -> Unit
) {
    var adicionar by remember {
        mutableStateOf(false)
    }

    var confirmar by remember {
        mutableStateOf(false)
    }

    val realizados = vm.intervalos.count {
        it.realizado
    }

    val total = vm.intervalos.size

    val completa = total > 0 && realizados == total

    val tempoTotal = vm.intervalos.sumOf {
        it.duracaoTotal() ?: 0
    }

    val tempoCorrendo = vm.intervalos
        .filter {
            it.tipo == "CORRIDA"
        }
        .sumOf {
            it.duracaoTotal() ?: 0
        }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(
            bottom = 32.dp
        )
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = AzulCorridaClaro,
                    shape = FormatoIcone
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.DirectionsRun,
                            contentDescription = null,
                            tint = AzulCorrida
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = when {
                        registro -> "Registrar corrida"
                        vm.fichaAtual != null -> "Editar corrida"
                        else -> "Nova corrida"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextoPrincipal
                )

                IconButton(
                    enabled = !vm.salvando,
                    onClick = aoFechar
                ) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Fechar",
                        tint = AzulCorrida
                    )
                }
            }
        }

        item {
            CardApp {
                CampoCorrida(
                    valor = vm.nome,
                    titulo = "Nome do treino",
                    teclado = KeyboardType.Text,
                    aoAlterar = {
                        vm.nome = it
                    }
                )

                if (registro) {
                    Spacer(Modifier.height(12.dp))

                    CampoCorrida(
                        valor = vm.data,
                        titulo = "Data (dd/mm/aaaa)",
                        teclado = KeyboardType.Text,
                        aoAlterar = {
                            vm.data = it
                        }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IndicadorCorrida(
                    titulo = "Tempo dos intervalos",
                    valor = tempoCorrida(tempoTotal),
                    modifier = Modifier.weight(1f)
                )

                IndicadorCorrida(
                    titulo = "Correndo",
                    valor = tempoCorrida(tempoCorrendo),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GraficoCorrida(
                intervalos = vm.intervalos
            )
        }

        if (registro) {
            item {
                CardApp(
                    corFundo = AzulCorridaClaro
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Progresso do treino",
                                style = MaterialTheme.typography.titleMedium,
                                color = AzulCorrida
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text = "$realizados de $total intervalos realizados",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundario
                            )
                        }

                        Text(
                            text = if (total > 0) {
                                "${(realizados.toFloat() / total * 100).roundToInt()}%"
                            } else {
                                "0%"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = AzulCorrida
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = {
                            if (total > 0) {
                                realizados.toFloat() / total
                            } else {
                                0f
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = AzulCorrida,
                        trackColor = FundoCard
                    )

                    Spacer(Modifier.height(8.dp))

                    TextButton(
                        enabled = !vm.salvando && total > 0,
                        onClick = {
                            vm.marcarTodos(!completa)
                        }
                    ) {
                        Icon(
                            Icons.Outlined.DoneAll,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            if (completa) {
                                "Desmarcar todos"
                            } else {
                                "Marcar todos como realizados"
                            }
                        )
                    }
                }
            }
        }

        item {
            TituloSecao(
                titulo = "Intervalos ($total)"
            )
        }

        if (vm.intervalos.isEmpty()) {
            item {
                EstadoVazio(
                    titulo = "Nenhum intervalo",
                    descricao =
                        "Adicione os intervalos da sua corrida.",
                    icone = Icons.Outlined.Timer
                )
            }
        }

        itemsIndexed(
            items = vm.intervalos,
            key = { _, item ->
                item.id
            }
        ) { indice, item ->
            CardIntervaloCorrida(
                item = item,
                indice = indice,
                total = total,
                registro = registro,
                aoAlterar = vm::atualizarIntervalo,
                aoRemover = {
                    vm.removerIntervalo(item.id)
                },
                aoDuplicar = {
                    vm.duplicarIntervalo(indice)
                },
                aoSubir = {
                    vm.moverIntervalo(indice, -1)
                },
                aoDescer = {
                    vm.moverIntervalo(indice, 1)
                }
            )
        }

        item {
            OutlinedButton(
                enabled = !vm.salvando,
                onClick = {
                    adicionar = true
                },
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

                Text("Adicionar intervalo")
            }
        }

        if (registro) {
            item {
                CardApp {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Straighten,
                            contentDescription = null,
                            tint = AzulCorrida
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "Distância da esteira",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextoPrincipal
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    CampoCorrida(
                        valor = vm.distanciaKm,
                        titulo = "Distância em km (opcional)",
                        teclado = KeyboardType.Decimal,
                        aoAlterar = {
                            vm.distanciaKm = it
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text =
                            "Se deixar em branco, a distância " +
                                    "será estimada pelas velocidades " +
                                    "e tempos informados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                }
            }

            item {
                ResumoRegistroCorrida(vm)
            }

            item {
                AvaliacaoRegistroCorrida(vm)
            }
        }

        item {
            BotaoAzulCorrida(
                texto = when {
                    vm.salvando -> "Salvando..."
                    !registro -> "Salvar ficha"
                    completa -> "Salvar corrida"
                    else -> "Salvar corrida incompleta"
                },
                habilitado =
                    !vm.salvando && (!registro || realizados > 0),
                icone = Icons.Outlined.CheckCircle,
                onClick = {
                    if (registro) {
                        confirmar = true
                    } else {
                        vm.salvarFicha()
                    }
                }
            )
        }
    }

    if (adicionar) {
        AlertDialog(
            onDismissRequest = {
                adicionar = false
            },
            containerColor = FundoCard,
            shape = FormatoModal,
            title = {
                Text("Adicionar intervalo")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    tiposCorrida.forEach { tipo ->
                        Surface(
                            onClick = {
                                vm.adicionarIntervalo(tipo)
                                adicionar = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = corIntervaloCorrida(tipo)
                                .copy(alpha = 0.25f),
                            shape = FormatoCampo
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = iconeIntervalo(tipo),
                                    contentDescription = null,
                                    tint = corTextoIntervaloCorrida(tipo)
                                )

                                Spacer(Modifier.width(12.dp))

                                Text(
                                    text = nomeTipoCorrida(tipo),
                                    color = corTextoIntervaloCorrida(tipo),
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleSmall
                                )

                                Icon(
                                    Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = corTextoIntervaloCorrida(tipo)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adicionar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = {
                confirmar = false
            },
            containerColor = FundoCard,
            shape = FormatoModal,
            icon = {
                Icon(
                    Icons.Outlined.DirectionsRun,
                    contentDescription = null,
                    tint = AzulCorrida
                )
            },
            title = {
                Text(
                    if (completa) {
                        "Salvar corrida?"
                    } else {
                        "Salvar corrida incompleta?"
                    }
                )
            },
            text = {
                Text(
                    if (completa) {
                        "A corrida será registrada no histórico " +
                                "e contabilizada na meta semanal."
                    } else {
                        "Você marcou $realizados de $total " +
                                "intervalos. A corrida será salva " +
                                "como incompleta e não contará " +
                                "para a meta semanal."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !vm.salvando,
                    onClick = {
                        confirmar = false

                        vm.salvarCorrida(
                            incompleta = !completa
                        )
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmar = false
                    }
                ) {
                    Text("Revisar")
                }
            }
        )
    }
}

// ============================================
// CARD DE INTERVALO
// ============================================

@Composable
private fun CardIntervaloCorrida(
    item: IntervaloFormularioCorrida,
    indice: Int,
    total: Int,
    registro: Boolean,
    aoAlterar: (IntervaloFormularioCorrida) -> Unit,
    aoRemover: () -> Unit,
    aoDuplicar: () -> Unit,
    aoSubir: () -> Unit,
    aoDescer: () -> Unit
) {
    var menuTipo by remember {
        mutableStateOf(false)
    }

    var expandido by remember {
        mutableStateOf(
            !registro || item.duracaoPlanejada == null
        )
    }

    val corIntervalo = corIntervaloCorrida(item.tipo)

    val corTextoIntervalo =
        corTextoIntervaloCorrida(item.tipo)

    CardApp {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = corIntervalo.copy(alpha = 0.23f),
            shape = FormatoCampo
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (registro) {
                    Checkbox(
                        checked = item.realizado,
                        onCheckedChange = {
                            aoAlterar(
                                item.copy(realizado = it)
                            )
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = corTextoIntervalo,
                            uncheckedColor = corTextoIntervalo
                        )
                    )
                } else {
                    Surface(
                        color = corIntervalo.copy(alpha = 0.55f),
                        shape = FormatoIcone
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${indice + 1}",
                                color = corTextoIntervalo,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Intervalo ${indice + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = corTextoIntervalo
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = nomeTipoCorrida(item.tipo),
                        style = MaterialTheme.typography.titleMedium,
                        color = corTextoIntervalo
                    )

                    val duracao = item.duracaoTotal()

                    if (duracao != null) {
                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = buildString {
                                append(tempoCorrida(duracao))

                                if (item.velocidade.isNotBlank()) {
                                    append(" · ${item.velocidade} km/h")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = corTextoIntervalo
                        )
                    }
                }

                Icon(
                    imageVector = iconeIntervalo(item.tipo),
                    contentDescription = null,
                    tint = corTextoIntervalo,
                    modifier = Modifier.size(25.dp)
                )

                IconButton(
                    onClick = {
                        expandido = !expandido
                    }
                ) {
                    Icon(
                        imageVector = if (expandido) {
                            Icons.Outlined.ExpandLess
                        } else {
                            Icons.Outlined.ExpandMore
                        },
                        contentDescription = "Detalhes",
                        tint = corTextoIntervalo
                    )
                }
            }
        }

        if (expandido) {
            Spacer(Modifier.height(12.dp))

            if (registro && item.duracaoPlanejada != null) {
                Surface(
                    color = AzulCorridaClaro,
                    shape = FormatoCampo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildString {
                            append("Planejado · ")

                            append(
                                tempoCorrida(
                                    item.duracaoPlanejada
                                )
                            )

                            item.velocidadePlanejada?.let {
                                append(" · $it km/h")
                            }
                        },
                        modifier = Modifier.padding(10.dp),
                        color = AzulCorrida,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(12.dp))
            }

            if (!registro || item.duracaoPlanejada == null) {
                Box {
                    OutlinedButton(
                        onClick = {
                            menuTipo = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = FormatoCampo,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = corTextoIntervalo
                        )
                    ) {
                        Icon(
                            imageVector = iconeIntervalo(item.tipo),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(nomeTipoCorrida(item.tipo))

                        Spacer(Modifier.width(8.dp))

                        Icon(
                            Icons.Outlined.ArrowDropDown,
                            contentDescription = null
                        )
                    }

                    DropdownMenu(
                        expanded = menuTipo,
                        onDismissRequest = {
                            menuTipo = false
                        },
                        containerColor = FundoCard
                    ) {
                        tiposCorrida.forEach { tipo ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = nomeTipoCorrida(tipo),
                                        color = corTextoIntervaloCorrida(tipo)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconeIntervalo(tipo),
                                        contentDescription = null,
                                        tint = corTextoIntervaloCorrida(tipo)
                                    )
                                },
                                onClick = {
                                    aoAlterar(
                                        item.copy(tipo = tipo)
                                    )

                                    menuTipo = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CampoCorrida(
                    valor = item.minutos,
                    titulo = "Minutos",
                    modifier = Modifier.weight(1f),
                    corDestaque = corTextoIntervalo,
                    aoAlterar = {
                        aoAlterar(
                            item.copy(minutos = it)
                        )
                    }
                )

                CampoCorrida(
                    valor = item.segundos,
                    titulo = "Segundos",
                    modifier = Modifier.weight(1f),
                    corDestaque = corTextoIntervalo,
                    aoAlterar = {
                        aoAlterar(
                            item.copy(segundos = it)
                        )
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            CampoCorrida(
                valor = item.velocidade,
                titulo = "Velocidade (km/h)",
                teclado = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth(),
                corDestaque = corTextoIntervalo,
                aoAlterar = {
                    aoAlterar(
                        item.copy(velocidade = it)
                    )
                }
            )

            if (registro && item.duracaoPlanejada != null) {
                TextButton(
                    onClick = {
                        val segundos = item.duracaoPlanejada

                        aoAlterar(
                            item.copy(
                                minutos =
                                    (segundos / 60).toString(),
                                segundos =
                                    (segundos % 60).toString(),
                                velocidade =
                                    item.velocidadePlanejada
                                        ?.toString()
                                        .orEmpty(),
                                realizado = true
                            )
                        )
                    }
                ) {
                    Text(
                        text = "Usar valores planejados",
                        color = corTextoIntervalo
                    )
                }
            }

            if (!registro || item.duracaoPlanejada == null) {
                Spacer(Modifier.height(8.dp))

                HorizontalDivider(
                    color = corIntervalo.copy(alpha = 0.4f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!registro) {
                        IconButton(
                            enabled = indice > 0,
                            onClick = aoSubir
                        ) {
                            Icon(
                                Icons.Outlined.KeyboardArrowUp,
                                contentDescription = "Mover para cima",
                                tint = if (indice > 0) {
                                    corTextoIntervalo
                                } else {
                                    TextoSecundario.copy(alpha = 0.35f)
                                }
                            )
                        }

                        IconButton(
                            enabled = indice < total - 1,
                            onClick = aoDescer
                        ) {
                            Icon(
                                Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Mover para baixo",
                                tint = if (indice < total - 1) {
                                    corTextoIntervalo
                                } else {
                                    TextoSecundario.copy(alpha = 0.35f)
                                }
                            )
                        }

                        IconButton(
                            onClick = aoDuplicar
                        ) {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = "Duplicar",
                                tint = corTextoIntervalo
                            )
                        }
                    }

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
            }
        }
    }
}

// ============================================
// RESUMO DA CORRIDA
// ============================================

@Composable
private fun ResumoRegistroCorrida(
    vm: CorridaViewModel
) {
    val resumo = vm.calcularResumo()

    CardApp {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.BarChart,
                contentDescription = null,
                tint = AzulCorrida
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = "Resumo da corrida",
                style = MaterialTheme.typography.titleLarge,
                color = TextoPrincipal
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IndicadorCorrida(
                titulo = "Tempo total",
                valor = tempoCorrida(
                    resumo.tempoTotalSegundos
                ),
                modifier = Modifier.weight(1f)
            )

            IndicadorCorrida(
                titulo = "Correndo",
                valor = tempoCorrida(
                    resumo.tempoCorrendoSegundos
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        LinhaTempoIntervalo(
            tipo = "AQUECIMENTO",
            titulo = "Aquecimento",
            segundos = resumo.tempoAquecimentoSegundos
        )

        LinhaTempoIntervalo(
            tipo = "CAMINHADA",
            titulo = "Caminhando",
            segundos = resumo.tempoCaminhandoSegundos
        )

        LinhaTempoIntervalo(
            tipo = "CORRIDA",
            titulo = "Correndo",
            segundos = resumo.tempoCorrendoSegundos
        )

        LinhaTempoIntervalo(
            tipo = "DESACELERACAO",
            titulo = "Desaceleração",
            segundos = resumo.tempoDesaceleracaoSegundos
        )

        Spacer(Modifier.height(8.dp))

        LinhaResumoCorrida(
            "Maior corrida contínua",
            tempoCorrida(resumo.maiorCorridaContinuaSegundos)
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 10.dp),
            color = AzulCorridaBorda
        )

        LinhaResumoCorrida(
            titulo = if (vm.distanciaKm.isBlank()) {
                "Distância estimada"
            } else {
                "Distância informada"
            },
            valor = resumo.distanciaMetros?.let {
                "${decimalCorrida(it / 1000)} km"
            } ?: "—"
        )

        LinhaResumoCorrida(
            "Velocidade média",
            resumo.velocidadeMediaKmh?.let {
                "${decimalCorrida(it)} km/h"
            } ?: "—"
        )

        LinhaResumoCorrida(
            "Velocidade máxima",
            resumo.velocidadeMaximaKmh?.let {
                "${decimalCorrida(it)} km/h"
            } ?: "—"
        )

        LinhaResumoCorrida(
            "Tempo correndo (%)",
            "${decimalCorrida(resumo.percentualCorrendo)}%"
        )

        resumo.paceSegundosKm?.let { pace ->
            val segundos = pace.roundToInt()

            LinhaResumoCorrida(
                "Pace médio",
                "${segundos / 60}:" +
                        "${(segundos % 60).toString().padStart(2, '0')} min/km"
            )
        }
    }
}

// ============================================
// TEMPO POR TIPO DE INTERVALO
// ============================================

@Composable
private fun LinhaTempoIntervalo(
    tipo: String,
    titulo: String,
    segundos: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = corIntervaloCorrida(tipo)
                .copy(alpha = 0.35f),
            shape = FormatoIcone
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconeIntervalo(tipo),
                    contentDescription = null,
                    tint = corTextoIntervaloCorrida(tipo),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = tempoCorrida(segundos),
            color = corTextoIntervaloCorrida(tipo),
            style = MaterialTheme.typography.titleSmall
        )
    }
}

// ============================================
// AVALIAÇÃO DA CORRIDA
// ============================================

@Composable
private fun AvaliacaoRegistroCorrida(
    vm: CorridaViewModel
) {
    CardApp {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = AzulCorrida
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = "Como foi a corrida?",
                style = MaterialTheme.typography.titleLarge,
                color = TextoPrincipal
            )
        }

        Spacer(Modifier.height(16.dp))

        EscalaCorrida(
            titulo = "Esforço físico",
            valor = vm.esforcoFisico,
            alterar = {
                vm.esforcoFisico = it
            }
        )

        EscalaCorrida(
            titulo = "Esforço respiratório",
            valor = vm.esforcoRespiratorio,
            alterar = {
                vm.esforcoRespiratorio = it
            }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = AzulCorridaBorda
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registrar sintomas respiratórios",
                modifier = Modifier.weight(1f),
                color = TextoPrincipal,
                style = MaterialTheme.typography.titleSmall
            )

            Switch(
                checked = vm.registrarRespiracao,
                onCheckedChange = {
                    vm.registrarRespiracao = it
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AzulCorrida,
                    checkedThumbColor = TextoBranco
                )
            )
        }

        if (vm.registrarRespiracao) {
            Text(
                text =
                    "Marque os sintomas que ocorreram " +
                            "durante o treino. Deixe todos desmarcados " +
                            "se não apresentou sintomas.",
                color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall
            )

            OpcaoCorrida(
                "Falta de ar",
                vm.faltaDeAr
            ) {
                vm.faltaDeAr = it
            }

            OpcaoCorrida(
                "Chiado",
                vm.chiado
            ) {
                vm.chiado = it
            }

            OpcaoCorrida(
                "Tosse",
                vm.tosse
            ) {
                vm.tosse = it
            }

            OpcaoCorrida(
                "Aperto no peito",
                vm.apertoNoPeito
            ) {
                vm.apertoNoPeito = it
            }

            OpcaoCorrida(
                "Usei a bombinha",
                vm.usoBombinha
            ) {
                vm.usoBombinha = it
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.observacoes,
            onValueChange = {
                vm.observacoes = it
            },
            label = {
                Text("Observações")
            },
            placeholder = {
                Text("Como me senti durante a corrida?")
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            shape = FormatoCampo,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulCorrida,
                unfocusedBorderColor = AzulCorridaBorda,
                focusedContainerColor = FundoCard,
                unfocusedContainerColor = FundoCard,
                cursorColor = AzulCorrida
            )
        )
    }
}

// ============================================
// ESCALA DE ESFORÇO
// ============================================

@Composable
private fun EscalaCorrida(
    titulo: String,
    valor: Int?,
    alterar: (Int?) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = TextoPrincipal
        )

        Surface(
            color = AzulCorridaClaro,
            shape = FormatoCampo
        ) {
            Text(
                text = valor?.let { "$it/10" } ?: "—",
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 6.dp
                ),
                color = AzulCorrida,
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (valor != null) {
            IconButton(
                onClick = {
                    alterar(null)
                }
            ) {
                Icon(
                    Icons.Outlined.Clear,
                    contentDescription = "Limpar",
                    tint = TextoSecundario,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            TextButton(
                onClick = {
                    alterar(0)
                }
            ) {
                Text("Zero")
            }
        }
    }

    Slider(
        value = (valor ?: 0).toFloat(),
        onValueChange = {
            alterar(it.roundToInt())
        },
        valueRange = 0f..10f,
        steps = 9,
        colors = SliderDefaults.colors(
            thumbColor = AzulCorrida,
            activeTrackColor = AzulCorrida,
            inactiveTrackColor = AzulCorridaBorda
        )
    )
}

// ============================================
// CHECKBOX
// ============================================

@Composable
private fun OpcaoCorrida(
    titulo: String,
    marcado: Boolean,
    alterar: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = marcado,
            onCheckedChange = alterar,
            colors = CheckboxDefaults.colors(
                checkedColor = AzulCorrida
            )
        )

        Text(
            text = titulo,
            color = TextoPrincipal
        )
    }
}

// ============================================
// INDICADOR DE RESUMO
// ============================================

@Composable
private fun IndicadorCorrida(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = AzulCorridaClaro,
        shape = FormatoCampo
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = titulo,
                color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = valor,
                color = AzulCorrida,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

// ============================================
// LINHA DE RESUMO
// ============================================

@Composable
private fun LinhaResumoCorrida(
    titulo: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = valor,
            color = AzulCorrida,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

// ============================================
// CAMPO PADRÃO
// ============================================

@Composable
private fun CampoCorrida(
    valor: String,
    titulo: String,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Number,
    corDestaque: Color = AzulCorrida,
    aoAlterar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoAlterar,
        modifier = modifier.fillMaxWidth(),
        label = {
            Text(titulo)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado
        ),
        singleLine = true,
        shape = FormatoCampo,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = corDestaque,
            unfocusedBorderColor = AzulCorridaBorda,
            focusedContainerColor = FundoCard,
            unfocusedContainerColor = FundoCard,
            focusedLabelColor = corDestaque,
            cursorColor = corDestaque
        )
    )
}