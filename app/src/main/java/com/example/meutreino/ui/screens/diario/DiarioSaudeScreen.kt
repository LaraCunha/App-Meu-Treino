package com.example.meutreino.ui.screens.diario

import android.app.DatePickerDialog

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.entity.Diario
import com.example.meutreino.data.local.entity.RegistroRespiratorio
import com.example.meutreino.data.local.entity.SessaoTreino
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.DiarioSaudeViewModel
import com.example.meutreino.ui.viewmodel.HistoricoViewModel

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

import kotlin.math.roundToInt

// ============================================
// FORMATAÇÃO
// ============================================

private val localeSaude =
    Locale.forLanguageTag("pt-BR")

private val formatoHoraSaude =
    DateTimeFormatter.ofPattern("HH:mm")

private fun nomeMomento(
    momento: String
): String {

    return when (momento) {

        "ANTES" -> "Antes do treino"

        "DURANTE" -> "Durante o treino"

        "APOS" -> "Após o treino"

        else -> "Fora do treino"
    }
}

private fun nomeSessaoSaude(
    sessao: SessaoTreino
): String {

    return sessao.tituloFicha
        ?.takeIf { it.isNotBlank() }
        ?: sessao.nomeFicha
        ?: "Treino ${sessao.id}"
}

private fun possuiBemEstar(
    diario: Diario?
): Boolean {

    if (diario == null) return false

    return listOfNotNull(

        diario.humor,
        diario.motivacao,
        diario.disposicao,
        diario.cansaco,
        diario.estresse,
        diario.sonoMinutos,
        diario.qualidadeSono,
        diario.estadoSaude,
        diario.faseCiclo,
        diario.motivoDescanso,
        diario.observacoesDescanso

    ).isNotEmpty()
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun DiarioSaudeScreen(
    container: AppContainer
) {

    val vm: DiarioSaudeViewModel = viewModel {

        DiarioSaudeViewModel(container)
    }

    val historicoVm: HistoricoViewModel = viewModel {

        HistoricoViewModel(container)
    }

    var aba by rememberSaveable {
        mutableIntStateOf(0)
    }

    val abas = listOf(
        "Histórico",
        "Bem-estar",
        "Respiratório"
    )

    val estadoAbas = rememberSaveableStateHolder()

    var confirmarSaida by remember {
        mutableStateOf(false)
    }

    val snackbar = remember {
        SnackbarHostState()
    }

    val editando =
        vm.editandoBemEstar ||
                vm.editandoRespiratorio

    LaunchedEffect(vm.mensagem) {

        vm.mensagem?.let { mensagem ->

            historicoVm.sessaoExpandida?.let {
                historicoVm.alternarDetalhes(it)
            }

            snackbar.showSnackbar(mensagem)

            vm.limparMensagem()
        }
    }

    BackHandler(
        enabled = editando
    ) {

        if (!vm.salvando) {
            confirmarSaida = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // ====================================
            // ABAS
            // ====================================

            if (!editando) {

                Spacer(Modifier.height(16.dp))

                Surface(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),

                    shape = FormatoCard,

                    color = LilasPrincipal
                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {

                        abas.forEachIndexed {
                                indice, titulo ->

                            val selecionada =
                                aba == indice

                            Surface(

                                onClick = {
                                    aba = indice
                                },

                                modifier = Modifier.weight(
                                    if (indice == 2) {
                                        1.25f
                                    } else {
                                        1f
                                    }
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
                                        .padding(horizontal = 3.dp),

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
            }

            // ====================================
            // CONTEÚDO
            // ====================================

            Box(
                modifier = Modifier.weight(1f)
            ) {

                when {

                    vm.editandoBemEstar -> {

                        FormularioBemEstarScreen(

                            vm = vm,

                            aoFechar = {
                                confirmarSaida = true
                            }
                        )
                    }

                    vm.editandoRespiratorio -> {

                        FormularioRespiratorioScreen(

                            vm = vm,

                            aoFechar = {
                                confirmarSaida = true
                            }
                        )
                    }

                    else -> {

                        estadoAbas.SaveableStateProvider(
                            key = aba
                        ) {

                            when (aba) {

                                0 -> DiarioScreen()

                                1 -> BemEstarScreen(vm)

                                2 -> RespiratorioScreen(vm)
                            }
                        }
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

    // ========================================
    // DESCARTAR ALTERAÇÕES
    // ========================================

    if (confirmarSaida) {

        ConfirmacaoSaude(

            titulo = "Descartar alterações?",

            descricao =
                "As alterações que ainda não foram salvas serão perdidas.",

            textoConfirmar = "Descartar",

            confirmar = {

                confirmarSaida = false

                if (vm.editandoBemEstar) {

                    vm.fecharBemEstar()

                } else {

                    vm.fecharRespiratorio()
                }
            },

            cancelar = {
                confirmarSaida = false
            }
        )
    }

    // ========================================
    // ERROS
    // ========================================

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
// SELETOR DE DATA
// ============================================

@Composable
private fun SeletorDataSaude(
    vm: DiarioSaudeViewModel
) {

    val context = LocalContext.current

    val data = vm.dataSelecionada

    val formato = DateTimeFormatter.ofPattern(
        "dd 'de' MMMM 'de' yyyy",
        localeSaude
    )

    val diaSemana = data.format(
        DateTimeFormatter.ofPattern(
            "EEEE",
            localeSaude
        )
    ).replaceFirstChar {
        it.uppercase()
    }

    Surface(

        modifier = Modifier.fillMaxWidth(),

        color = LilasPrincipal,

        shape = FormatoCard
    ) {

        Column(
            modifier = Modifier.padding(10.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = vm::diaAnterior
                ) {

                    Icon(
                        Icons.Outlined.ChevronLeft,

                        contentDescription = "Dia anterior",

                        tint = RoxoPrincipal
                    )
                }

                Column(

                    modifier = Modifier.weight(1f),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(

                        text = when (data) {

                            LocalDate.now() -> "Hoje"

                            LocalDate.now().minusDays(1) ->
                                "Ontem"

                            else -> diaSemana
                        },

                        style = MaterialTheme
                            .typography.titleLarge,

                        color = RoxoEscuro,

                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = data.format(formato),

                        color = TextoSecundario,

                        style = MaterialTheme
                            .typography.bodySmall
                    )
                }

                IconButton(

                    enabled = data.isBefore(
                        LocalDate.now()
                    ),

                    onClick = vm::proximoDia
                ) {

                    Icon(

                        Icons.Outlined.ChevronRight,

                        contentDescription = "Próximo dia",

                        tint = if (
                            data.isBefore(LocalDate.now())
                        ) {
                            RoxoPrincipal
                        } else {
                            LilasBorda
                        }
                    )
                }
            }

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.Center
            ) {

                TextButton(
                    onClick = vm::hoje
                ) {

                    Icon(
                        Icons.Outlined.Today,

                        contentDescription = null,

                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Hoje")
                }

                TextButton(

                    onClick = {

                        val dialog = DatePickerDialog(

                            context,

                            { _, ano, mes, dia ->

                                vm.selecionarData(
                                    LocalDate.of(
                                        ano,
                                        mes + 1,
                                        dia
                                    )
                                )
                            },

                            data.year,

                            data.monthValue - 1,

                            data.dayOfMonth
                        )

                        dialog.datePicker.maxDate =
                            System.currentTimeMillis()

                        dialog.show()
                    }
                ) {

                    Icon(
                        Icons.Outlined.CalendarMonth,

                        contentDescription = null,

                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Calendário")
                }
            }
        }
    }
}

// ============================================
// BEM-ESTAR
// ============================================

@Composable
private fun BemEstarScreen(
    vm: DiarioSaudeViewModel
) {

    val data = vm.dataSelecionada

    val fluxo = remember(data) {
        vm.observarDiario(data)
    }

    val diario by key(data) {
        fluxo.collectAsStateWithLifecycle(
            initialValue = null
        )
    }

    var excluir by remember(data) {
        mutableStateOf(false)
    }

    val registro = diario

    val preenchido = possuiBemEstar(registro)

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            CabecalhoApp(
                titulo = "Bem-estar",
                icone = Icons.Outlined.Spa
            )
        }

        item {

            SeletorDataSaude(vm)
        }

        item {

            BotaoPrincipal(

                texto = if (preenchido) {
                    "Editar avaliação"
                } else {
                    "Registrar meu dia"
                },

                icone = if (preenchido) {
                    Icons.Outlined.Edit
                } else {
                    Icons.Outlined.Add
                },

                habilitado = !vm.salvando,

                onClick = {
                    vm.abrirBemEstar(registro)
                }
            )
        }

        if (!preenchido || registro == null) {

            item {

                EstadoVazio(

                    titulo = "Como você está hoje?",

                    descricao =
                        "Registre seu sono, humor, disposição " +
                                "e outras informações do seu dia.",

                    icone = Icons.Outlined.Spa
                )
            }

        } else {

            // ====================================
            // SONO
            // ====================================

            item {

                CardApp {

                    TituloSaude(
                        "Meu sono",
                        Icons.Outlined.Bedtime
                    )

                    Spacer(Modifier.height(14.dp))

                    LinhaSaude(

                        "Tempo dormido",

                        registro.sonoMinutos?.let {

                            "${it / 60}h ${it % 60}min"

                        } ?: "—"
                    )

                    IndicadorEscalaSaude(
                        "Qualidade do sono",
                        registro.qualidadeSono
                    )
                }
            }

            // ====================================
            // CONDIÇÕES PESSOAIS
            // ====================================

            item {

                CardApp {

                    TituloSaude(
                        "Como me senti",
                        Icons.Outlined.Mood
                    )

                    Spacer(Modifier.height(12.dp))

                    IndicadorEscalaSaude(
                        "Humor",
                        registro.humor
                    )

                    IndicadorEscalaSaude(
                        "Motivação",
                        registro.motivacao
                    )

                    IndicadorEscalaSaude(
                        "Disposição",
                        registro.disposicao
                    )

                    IndicadorEscalaSaude(
                        "Cansaço",
                        registro.cansaco
                    )

                    IndicadorEscalaSaude(
                        "Estresse",
                        registro.estresse
                    )
                }
            }

            // ====================================
            // SAÚDE
            // ====================================

            item {

                CardApp {

                    TituloSaude(
                        "Saúde",
                        Icons.Outlined.FavoriteBorder
                    )

                    Spacer(Modifier.height(12.dp))

                    LinhaSaude(
                        "Estado de saúde",
                        registro.estadoSaude ?: "—"
                    )

                    LinhaSaude(
                        "Fase do ciclo",
                        registro.faseCiclo ?: "—"
                    )
                }
            }

            // ====================================
            // DESCANSO
            // ====================================

            if (
                registro.motivoDescanso != null ||
                registro.observacoesDescanso != null
            ) {

                item {

                    CardApp {

                        TituloSaude(
                            "Descanso",
                            Icons.Outlined.SelfImprovement
                        )

                        Spacer(Modifier.height(12.dp))

                        registro.motivoDescanso?.let {

                            LinhaSaude(
                                "Motivo",
                                it
                            )
                        }

                        registro.observacoesDescanso
                            ?.let {

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = it,

                                    color = TextoSecundario,

                                    style = MaterialTheme
                                        .typography.bodyMedium
                                )
                            }
                    }
                }
            }

            item {

                TextButton(

                    modifier = Modifier.fillMaxWidth(),

                    enabled = !vm.salvando,

                    onClick = {
                        excluir = true
                    }
                ) {

                    Icon(
                        Icons.Outlined.DeleteOutline,

                        contentDescription = null,

                        tint = VermelhoErro
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        "Excluir avaliação do dia",

                        color = VermelhoErro
                    )
                }
            }
        }
    }

    if (excluir) {

        ConfirmacaoSaude(

            titulo = "Excluir avaliação?",

            descricao =
                "Somente os dados de bem-estar deste dia " +
                        "serão removidos. Seus treinos, dores e " +
                        "registros respiratórios serão preservados.",

            textoConfirmar = "Excluir",

            confirmar = {

                excluir = false

                vm.limparBemEstar()
            },

            cancelar = {
                excluir = false
            }
        )
    }
}

// ============================================
// FORMULÁRIO DE BEM-ESTAR
// ============================================

@Composable
private fun FormularioBemEstarScreen(
    vm: DiarioSaudeViewModel,
    aoFechar: () -> Unit
) {

    val f = vm.bemEstar

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            CabecalhoFormularioSaude(
                titulo = "Meu dia",
                data = vm.dataSelecionada,
                habilitado = !vm.salvando,
                aoFechar = aoFechar
            )
        }

        // ====================================
        // SONO
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Meu sono",
                    Icons.Outlined.Bedtime
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Quanto você dormiu na noite anterior?",

                    style = MaterialTheme
                        .typography.bodySmall,

                    color = TextoSecundario
                )

                Spacer(Modifier.height(14.dp))

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    CampoSaude(

                        valor = f.horasSono,

                        titulo = "Horas",

                        teclado = KeyboardType.Number,

                        modifier = Modifier.weight(1f),

                        alterar = {

                            vm.bemEstar =
                                vm.bemEstar.copy(
                                    horasSono = it
                                )
                        }
                    )

                    CampoSaude(

                        valor = f.minutosSono,

                        titulo = "Minutos",

                        teclado = KeyboardType.Number,

                        modifier = Modifier.weight(1f),

                        alterar = {

                            vm.bemEstar =
                                vm.bemEstar.copy(
                                    minutosSono = it
                                )
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                EscalaSaude(

                    titulo = "Qualidade do sono",

                    valor = f.qualidadeSono,

                    alterar = {

                        vm.bemEstar =
                            vm.bemEstar.copy(
                                qualidadeSono = it
                            )
                    }
                )
            }
        }

        // ====================================
        // CONDIÇÕES PESSOAIS
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Como estou me sentindo",
                    Icons.Outlined.Mood
                )

                Spacer(Modifier.height(12.dp))

                EscalaSaude(
                    "Humor",
                    f.humor
                ) {

                    vm.bemEstar =
                        vm.bemEstar.copy(humor = it)
                }

                EscalaSaude(
                    "Motivação",
                    f.motivacao
                ) {

                    vm.bemEstar =
                        vm.bemEstar.copy(motivacao = it)
                }

                EscalaSaude(
                    "Disposição",
                    f.disposicao
                ) {

                    vm.bemEstar =
                        vm.bemEstar.copy(disposicao = it)
                }

                EscalaSaude(
                    "Cansaço",
                    f.cansaco
                ) {

                    vm.bemEstar =
                        vm.bemEstar.copy(cansaco = it)
                }

                EscalaSaude(
                    "Estresse",
                    f.estresse
                ) {

                    vm.bemEstar =
                        vm.bemEstar.copy(estresse = it)
                }
            }
        }

        // ====================================
        // ESTADO DE SAÚDE
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Saúde",
                    Icons.Outlined.FavoriteBorder
                )

                Spacer(Modifier.height(14.dp))

                SelecaoSaude(

                    titulo = "Estado de saúde",

                    selecionado = f.estadoSaude,

                    opcoes = listOf(
                        "Bem",
                        "Indisposta",
                        "Resfriada",
                        "Gripada",
                        "Com sintomas respiratórios",
                        "Com dor de cabeça",
                        "Com cólica",
                        "Em recuperação",
                        "Outro"
                    ),

                    alterar = {

                        vm.bemEstar =
                            vm.bemEstar.copy(
                                estadoSaude = it
                            )
                    }
                )

                Spacer(Modifier.height(18.dp))

                SelecaoSaude(

                    titulo = "Fase do ciclo menstrual",

                    selecionado = f.faseCiclo,

                    opcoes = listOf(
                        "Menstrual",
                        "Folicular",
                        "Ovulatória",
                        "Lútea",
                        "Não sei",
                        "Não se aplica"
                    ),

                    alterar = {

                        vm.bemEstar =
                            vm.bemEstar.copy(
                                faseCiclo = it
                            )
                    }
                )
            }
        }

        // ====================================
        // DESCANSO
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Dia de descanso",
                    Icons.Outlined.SelfImprovement
                )

                Spacer(Modifier.height(8.dp))

                Text(

                    "Preencha caso tenha decidido descansar.",

                    style = MaterialTheme
                        .typography.bodySmall,

                    color = TextoSecundario
                )

                Spacer(Modifier.height(14.dp))

                SelecaoSaude(

                    titulo = "Motivo do descanso",

                    selecionado = f.motivoDescanso,

                    opcoes = listOf(
                        "Descanso planejado",
                        "Dor muscular",
                        "Cansaço",
                        "Doença",
                        "Sintomas respiratórios",
                        "Falta de tempo",
                        "Falta de motivação",
                        "Viagem",
                        "Outro"
                    ),

                    alterar = {

                        vm.bemEstar =
                            vm.bemEstar.copy(
                                motivoDescanso = it
                            )
                    }
                )

                Spacer(Modifier.height(14.dp))

                CampoSaude(

                    valor = f.observacoesDescanso,

                    titulo = "Observações do descanso",

                    multiline = true,

                    alterar = {

                        vm.bemEstar =
                            vm.bemEstar.copy(
                                observacoesDescanso = it
                            )
                    }
                )
            }
        }

        item {

            BotaoPrincipal(

                texto = if (vm.salvando) {
                    "Salvando..."
                } else {
                    "Salvar meu dia"
                },

                icone = Icons.Outlined.CheckCircle,

                habilitado = !vm.salvando,

                onClick = vm::salvarBemEstar
            )
        }
    }
}

// ============================================
// SAÚDE RESPIRATÓRIA
// ============================================

@Composable
private fun RespiratorioScreen(
    vm: DiarioSaudeViewModel
) {

    val data = vm.dataSelecionada

    val fluxo = remember(data) {
        vm.observarRespiratorios(data)
    }

    val fluxoTreinos = remember(data) {
        vm.observarTreinos(data)
    }

    val registros by key(data) {
        fluxo.collectAsStateWithLifecycle(
            initialValue = emptyList()
        )
    }

    val treinos by key(data) {
        fluxoTreinos.collectAsStateWithLifecycle(
            initialValue = emptyList()
        )
    }

    var excluir by remember(data) {
        mutableStateOf<RegistroRespiratorio?>(null)
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            CabecalhoApp(
                titulo = "Respiração",
                icone = Icons.Outlined.Air
            )
        }

        item {

            SeletorDataSaude(vm)
        }

        item {

            BotaoPrincipal(

                texto = "Novo registro",

                icone = Icons.Outlined.Add,

                habilitado = !vm.salvando,

                onClick = vm::novoRespiratorio
            )
        }

        if (registros.isEmpty()) {

            item {

                EstadoVazio(

                    titulo = "Nenhum registro respiratório",

                    descricao =
                        "Registre sintomas, condições ambientais " +
                                "e uso de bombinha ao longo do dia.",

                    icone = Icons.Outlined.Air
                )
            }

        } else {

            item {

                CardApp(
                    corFundo = LilasPrincipal
                ) {

                    TituloSaude(
                        "Resumo do dia",
                        Icons.Outlined.MonitorHeart
                    )

                    Spacer(Modifier.height(12.dp))

                    LinhaSaude(
                        "Registros",
                        registros.size.toString()
                    )

                    LinhaSaude(

                        "Com sintomas",

                        registros.count {

                            it.faltaDeAr == true ||
                                    it.chiado == true ||
                                    it.tosse == true ||
                                    it.apertoNoPeito == true ||
                                    (it.intensidadeSintomas ?: 0) > 0

                        }.toString()
                    )

                    LinhaSaude(

                        "Registros com bombinha",

                        registros.count {
                            it.usoBombinha == true
                        }.toString()
                    )

                    val maxima = registros
                        .mapNotNull {
                            it.intensidadeSintomas
                        }
                        .maxOrNull()

                    LinhaSaude(
                        "Intensidade máxima",
                        maxima?.let { "$it/10" } ?: "—"
                    )
                }
            }

            item {

                TituloSecao(
                    titulo = "Registros do dia"
                )
            }

            items(

                items = registros,

                key = { it.id }

            ) { registro ->

                val treino = treinos.firstOrNull {
                    it.id == registro.sessaoId
                }

                CardRegistroRespiratorio(

                    registro = registro,

                    treino = treino,

                    editar = {
                        vm.editarRespiratorio(registro)
                    },

                    excluir = {
                        excluir = registro
                    }
                )
            }
        }
    }

    excluir?.let { registro ->

        ConfirmacaoSaude(

            titulo = "Excluir registro?",

            descricao =
                "Somente este registro respiratório será " +
                        "removido. Os treinos e os outros registros " +
                        "do dia serão preservados.",

            textoConfirmar = "Excluir",

            confirmar = {

                vm.excluirRespiratorio(registro.id)

                excluir = null
            },

            cancelar = {
                excluir = null
            }
        )
    }
}

// ============================================
// CARD RESPIRATÓRIO
// ============================================

@Composable
private fun CardRegistroRespiratorio(
    registro: RegistroRespiratorio,
    treino: SessaoTreino?,
    editar: () -> Unit,
    excluir: () -> Unit
) {

    val sintomas = buildList<String> {

        if (registro.faltaDeAr == true) {
            add("Falta de ar")
        }

        if (registro.chiado == true) {
            add("Chiado")
        }

        if (registro.tosse == true) {
            add("Tosse")
        }

        if (registro.apertoNoPeito == true) {
            add("Aperto no peito")
        }
    }

    val avaliados = listOf(
        registro.faltaDeAr,
        registro.chiado,
        registro.tosse,
        registro.apertoNoPeito
    )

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
                        Icons.Outlined.Air,

                        contentDescription = null,

                        tint = RoxoPrincipal
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = nomeMomento(registro.momento),

                    style = MaterialTheme
                        .typography.titleSmall,

                    color = TextoPrincipal
                )

                Text(

                    text = registro.horario
                        ?.format(formatoHoraSaude)
                        ?: "Horário não informado",

                    style = MaterialTheme
                        .typography.bodySmall,

                    color = TextoSecundario
                )
            }

            IconButton(
                onClick = editar
            ) {

                Icon(
                    Icons.Outlined.Edit,

                    contentDescription = "Editar",

                    tint = RoxoPrincipal,

                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = excluir
            ) {

                Icon(
                    Icons.Outlined.DeleteOutline,

                    contentDescription = "Excluir",

                    tint = VermelhoErro,

                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(
            color = LilasBorda
        )

        Spacer(Modifier.height(10.dp))

        treino?.let {

            LinhaSaude(
                "Treino",
                nomeSessaoSaude(it)
            )
        }

        LinhaSaude(

            "Sintomas",

            when {

                sintomas.isNotEmpty() ->
                    sintomas.joinToString(", ")

                avaliados.all { it == false } ->
                    "Nenhum"

                else ->
                    "Não informado"
            }
        )

        registro.intensidadeSintomas?.let {

            IndicadorEscalaSaude(
                "Intensidade",
                it
            )
        }

        registro.usoBombinha?.let {

            LinhaSaude(
                "Uso de bombinha",
                if (it) "Sim" else "Não"
            )
        }

        registro.horarioBombinha?.let {

            LinhaSaude(
                "Horário da bombinha",
                it.format(formatoHoraSaude)
            )
        }

        registro.recuperacaoMinutos?.let {

            LinhaSaude(
                "Recuperação",
                "$it min"
            )
        }

        registro.condicaoAmbiental?.let {

            LinhaSaude(
                "Ambiente",
                it
            )
        }

        registro.observacoes?.let {

            Spacer(Modifier.height(10.dp))

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = LilasPrincipal,

                shape = FormatoCampo
            ) {

                Text(
                    text = it,

                    modifier = Modifier.padding(12.dp),

                    style = MaterialTheme
                        .typography.bodyMedium,

                    color = TextoPrincipal
                )
            }
        }
    }
}

// ============================================
// FORMULÁRIO RESPIRATÓRIO
// ============================================

@Composable
private fun FormularioRespiratorioScreen(
    vm: DiarioSaudeViewModel,
    aoFechar: () -> Unit
) {

    val f = vm.respiratorio

    val fluxoTreinos = remember(
        vm.dataSelecionada
    ) {

        vm.observarTreinos(
            vm.dataSelecionada
        )
    }

    val treinos by fluxoTreinos
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val momentos = listOf(
        "ANTES",
        "DURANTE",
        "APOS",
        "FORA_TREINO"
    )

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        item {

            CabecalhoFormularioSaude(

                titulo = if (f.id == 0L) {
                    "Novo registro"
                } else {
                    "Editar registro"
                },

                data = vm.dataSelecionada,

                habilitado = !vm.salvando,

                aoFechar = aoFechar
            )
        }

        // ====================================
        // MOMENTO
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Quando aconteceu?",
                    Icons.Outlined.Schedule
                )

                Spacer(Modifier.height(12.dp))

                CampoSaude(

                    valor = f.horario,

                    titulo = "Horário (HH:mm)",

                    alterar = {

                        vm.respiratorio =
                            vm.respiratorio.copy(
                                horario = it
                            )
                    }
                )

                Spacer(Modifier.height(12.dp))

                momentos.forEach { momento ->

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        RadioButton(

                            selected = f.momento == momento,

                            onClick = {

                                vm.respiratorio =
                                    vm.respiratorio.copy(

                                        momento = momento,

                                        sessaoId = if (
                                            momento == "FORA_TREINO"
                                        ) {
                                            null
                                        } else {
                                            vm.respiratorio.sessaoId
                                        }
                                    )
                            },

                            colors = RadioButtonDefaults.colors(
                                selectedColor = RoxoPrincipal
                            )
                        )

                        Text(
                            text = nomeMomento(momento),

                            color = TextoPrincipal
                        )
                    }
                }

                if (f.momento != "FORA_TREINO") {

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Vincular a um treino",

                        style = MaterialTheme
                            .typography.titleSmall,

                        color = TextoPrincipal
                    )

                    if (treinos.isEmpty()) {

                        Spacer(Modifier.height(8.dp))

                        Text(

                            text =
                                "Nenhum treino encontrado nesta data.",

                            style = MaterialTheme
                                .typography.bodySmall,

                            color = TextoSecundario
                        )
                    }

                    treinos.forEach { treino ->

                        FilterChip(

                            selected = f.sessaoId == treino.id,

                            onClick = {

                                vm.respiratorio =
                                    vm.respiratorio.copy(

                                        sessaoId = if (
                                            f.sessaoId == treino.id
                                        ) {
                                            null
                                        } else {
                                            treino.id
                                        }
                                    )
                            },

                            label = {

                                Text(
                                    nomeSessaoSaude(treino)
                                )
                            },

                            modifier = Modifier.fillMaxWidth(),

                            colors = FilterChipDefaults
                                .filterChipColors(

                                    selectedContainerColor =
                                        LilasPrincipal,

                                    selectedLabelColor =
                                        RoxoPrincipal
                                )
                        )
                    }
                }
            }
        }

        // ====================================
        // SINTOMAS
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Sintomas respiratórios",
                    Icons.Outlined.Air
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text =
                        "Selecione Sim ou Não para cada sintoma. " +
                                "Toque novamente para remover a resposta.",

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.bodySmall
                )

                Spacer(Modifier.height(12.dp))

                OutlinedButton(

                    modifier = Modifier.fillMaxWidth(),

                    shape = FormatoBotao,

                    onClick = {

                        vm.respiratorio =
                            vm.respiratorio.copy(

                                faltaDeAr = false,

                                chiado = false,

                                tosse = false,

                                apertoNoPeito = false,

                                intensidade = 0
                            )
                    }
                ) {

                    Icon(
                        Icons.Outlined.CheckCircle,

                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Não tive sintomas")
                }

                Spacer(Modifier.height(10.dp))

                SimNaoSaude(
                    "Falta de ar",
                    f.faltaDeAr
                ) {

                    vm.respiratorio =
                        vm.respiratorio.copy(
                            faltaDeAr = it
                        )
                }

                SimNaoSaude(
                    "Chiado",
                    f.chiado
                ) {

                    vm.respiratorio =
                        vm.respiratorio.copy(
                            chiado = it
                        )
                }

                SimNaoSaude(
                    "Tosse",
                    f.tosse
                ) {

                    vm.respiratorio =
                        vm.respiratorio.copy(
                            tosse = it
                        )
                }

                SimNaoSaude(
                    "Aperto no peito",
                    f.apertoNoPeito
                ) {

                    vm.respiratorio =
                        vm.respiratorio.copy(
                            apertoNoPeito = it
                        )
                }

                Spacer(Modifier.height(10.dp))

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(10.dp))

                EscalaSaude(

                    titulo = "Intensidade dos sintomas",

                    valor = f.intensidade,

                    alterar = {

                        vm.respiratorio =
                            vm.respiratorio.copy(
                                intensidade = it
                            )
                    }
                )
            }
        }

        // ====================================
        // BOMBINHA
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Uso de bombinha",
                    Icons.Outlined.Medication
                )

                Spacer(Modifier.height(12.dp))

                SimNaoSaude(
                    "Utilizei bombinha",
                    f.usoBombinha
                ) {

                    vm.respiratorio =
                        vm.respiratorio.copy(
                            usoBombinha = it
                        )
                }

                if (f.usoBombinha == true) {

                    Spacer(Modifier.height(12.dp))

                    CampoSaude(

                        valor = f.horarioBombinha,

                        titulo = "Horário de uso (HH:mm)",

                        alterar = {

                            vm.respiratorio =
                                vm.respiratorio.copy(
                                    horarioBombinha = it
                                )
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))

                CampoSaude(

                    valor = f.recuperacao,

                    titulo = "Tempo de recuperação (min)",

                    teclado = KeyboardType.Number,

                    alterar = {

                        vm.respiratorio =
                            vm.respiratorio.copy(
                                recuperacao = it
                            )
                    }
                )
            }
        }

        // ====================================
        // AMBIENTE E OBSERVAÇÕES
        // ====================================

        item {

            CardApp {

                TituloSaude(
                    "Ambiente e observações",
                    Icons.Outlined.Cloud
                )

                Spacer(Modifier.height(14.dp))

                CampoSaude(

                    valor = f.ambiente,

                    titulo = "Condições ambientais",

                    exemplo =
                        "Frio, calor, poeira, ar-condicionado...",

                    multiline = true,

                    alterar = {

                        vm.respiratorio =
                            vm.respiratorio.copy(
                                ambiente = it
                            )
                    }
                )

                Spacer(Modifier.height(14.dp))

                CampoSaude(

                    valor = f.observacoes,

                    titulo = "Observações",

                    exemplo =
                        "O que aconteceu e como me senti?",

                    multiline = true,

                    alterar = {

                        vm.respiratorio =
                            vm.respiratorio.copy(
                                observacoes = it
                            )
                    }
                )
            }
        }

        item {

            BotaoPrincipal(

                texto = if (vm.salvando) {
                    "Salvando..."
                } else {
                    "Salvar registro"
                },

                icone = Icons.Outlined.CheckCircle,

                habilitado = !vm.salvando,

                onClick = vm::salvarRespiratorio
            )
        }
    }
}

// ============================================
// CABEÇALHO DOS FORMULÁRIOS
// ============================================

@Composable
private fun CabecalhoFormularioSaude(
    titulo: String,
    data: LocalDate,
    habilitado: Boolean,
    aoFechar: () -> Unit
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

                text = titulo,

                style = MaterialTheme
                    .typography.headlineSmall,

                color = TextoPrincipal,

                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(

                text = data.format(
                    DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy"
                    )
                ),

                style = MaterialTheme
                    .typography.bodyMedium,

                color = TextoSecundario
            )
        }

        IconButton(

            enabled = habilitado,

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

// ============================================
// TÍTULO COM ÍCONE
// ============================================

@Composable
private fun TituloSaude(
    titulo: String,
    icone: ImageVector
) {

    Row(

        verticalAlignment =
            Alignment.CenterVertically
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
                    imageVector = icone,

                    contentDescription = null,

                    tint = RoxoPrincipal,

                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = titulo,

            style = MaterialTheme
                .typography.titleMedium,

            color = TextoPrincipal,

            fontWeight = FontWeight.Bold
        )
    }
}

// ============================================
// ESCALA DE AVALIAÇÃO
// ============================================

@Composable
private fun EscalaSaude(
    titulo: String,
    valor: Int?,
    alterar: (Int?) -> Unit
) {

    Column {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(

                text = titulo,

                modifier = Modifier.weight(1f),

                style = MaterialTheme
                    .typography.titleSmall,

                color = TextoPrincipal
            )

            Text(

                text = valor?.let {
                    "$it/10"
                } ?: "—",

                color = RoxoPrincipal,

                style = MaterialTheme
                    .typography.titleMedium,

                fontWeight = FontWeight.Bold
            )

            if (valor != null) {

                IconButton(
                    onClick = {
                        alterar(null)
                    }
                ) {

                    Icon(
                        Icons.Outlined.Clear,

                        contentDescription = "Limpar avaliação",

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
                thumbColor = RoxoPrincipal,
                activeTrackColor = RoxoPrincipal,
                inactiveTrackColor = LilasBorda
            )
        )
    }
}

// ============================================
// INDICADOR DA AVALIAÇÃO
// ============================================

@Composable
private fun IndicadorEscalaSaude(
    titulo: String,
    valor: Int?
) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        LinhaSaude(
            titulo,
            valor?.let { "$it/10" } ?: "—"
        )

        if (valor != null) {

            Spacer(Modifier.height(6.dp))

            LinearProgressIndicator(

                progress = {
                    valor / 10f
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),

                color = RoxoPrincipal,

                trackColor = LilasPrincipal
            )
        }
    }
}

// ============================================
// CAMPO PADRÃO
// ============================================

@Composable
private fun CampoSaude(
    valor: String,
    titulo: String,
    modifier: Modifier = Modifier,
    exemplo: String = "",
    teclado: KeyboardType = KeyboardType.Text,
    multiline: Boolean = false,
    alterar: (String) -> Unit
) {

    OutlinedTextField(

        value = valor,

        onValueChange = alterar,

        modifier = modifier.fillMaxWidth(),

        label = {
            Text(titulo)
        },

        placeholder = {
            Text(exemplo)
        },

        singleLine = !multiline,

        minLines = if (multiline) 3 else 1,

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
// SELETOR DE OPÇÕES
// ============================================

@Composable
private fun SelecaoSaude(
    titulo: String,
    selecionado: String?,
    opcoes: List<String>,
    alterar: (String?) -> Unit
) {

    var aberto by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            text = titulo,

            style = MaterialTheme
                .typography.titleSmall,

            color = TextoPrincipal
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(

                onClick = {
                    aberto = true
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),

                shape = FormatoCampo
            ) {

                Text(

                    text = selecionado
                        ?: "Não informado",

                    modifier = Modifier.weight(1f),

                    color = if (selecionado == null) {
                        TextoSecundario
                    } else {
                        RoxoPrincipal
                    }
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

                containerColor = FundoCard
            ) {

                DropdownMenuItem(

                    text = {
                        Text("Não informado")
                    },

                    onClick = {

                        alterar(null)

                        aberto = false
                    }
                )

                HorizontalDivider(
                    color = LilasBorda
                )

                opcoes.forEach { opcao ->

                    DropdownMenuItem(

                        text = {
                            Text(opcao)
                        },

                        onClick = {

                            alterar(opcao)

                            aberto = false
                        }
                    )
                }
            }
        }
    }
}

// ============================================
// SELETOR SIM OU NÃO
// ============================================

@Composable
private fun SimNaoSaude(
    titulo: String,
    valor: Boolean?,
    alterar: (Boolean?) -> Unit
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {

        Text(

            text = titulo,

            modifier = Modifier.weight(1f),

            style = MaterialTheme
                .typography.bodyMedium,

            color = TextoPrincipal
        )

        listOf(true, false).forEach { opcao ->

            FilterChip(

                selected = valor == opcao,

                onClick = {

                    alterar(
                        if (valor == opcao) {
                            null
                        } else {
                            opcao
                        }
                    )
                },

                label = {

                    Text(
                        if (opcao) "Sim" else "Não"
                    )
                },

                colors = FilterChipDefaults
                    .filterChipColors(

                        selectedContainerColor =
                            RoxoPrincipal,

                        selectedLabelColor =
                            TextoBranco
                    )
            )
        }
    }
}

// ============================================
// LINHA DE INFORMAÇÕES
// ============================================

@Composable
private fun LinhaSaude(
    titulo: String,
    valor: String
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        Text(

            text = titulo,

            modifier = Modifier.weight(1f),

            color = TextoSecundario,

            style = MaterialTheme
                .typography.bodyMedium
        )

        Text(

            text = valor,

            modifier = Modifier.weight(
                weight = 1f,
                fill = false
            ),

            color = TextoPrincipal,

            style = MaterialTheme
                .typography.titleSmall
        )
    }
}

// ============================================
// MODAL DE CONFIRMAÇÃO
// ============================================

@Composable
private fun ConfirmacaoSaude(
    titulo: String,
    descricao: String,
    textoConfirmar: String,
    confirmar: () -> Unit,
    cancelar: () -> Unit
) {

    AlertDialog(

        onDismissRequest = cancelar,

        containerColor = FundoCard,

        shape = FormatoModal,

        icon = {

            Icon(

                Icons.Outlined.WarningAmber,

                contentDescription = null,

                tint = VermelhoErro,

                modifier = Modifier.size(32.dp)
            )
        },

        title = {
            Text(titulo)
        },

        text = {
            Text(descricao)
        },

        confirmButton = {

            TextButton(
                onClick = confirmar
            ) {

                Text(
                    textoConfirmar,

                    color = VermelhoErro
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = cancelar
            ) {

                Text("Cancelar")
            }
        }
    )
}