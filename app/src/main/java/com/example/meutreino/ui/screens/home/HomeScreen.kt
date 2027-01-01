package com.example.meutreino.ui.screens.home

import android.content.Context
import android.content.SharedPreferences

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.meutreino.data.local.dao.ItemHistorico
import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.data.repository.iniciarYoga
import com.example.meutreino.di.AppContainer
import com.example.meutreino.ui.components.*
import com.example.meutreino.ui.screens.diario.RecuperacaoMuscular
import com.example.meutreino.ui.screens.treinos.CorridaScreen
import com.example.meutreino.ui.theme.*
import com.example.meutreino.ui.viewmodel.CorridaViewModel
import com.example.meutreino.ui.viewmodel.FichaCorrida
import com.example.meutreino.ui.viewmodel.TelaCorrida

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

import org.json.JSONArray

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

import kotlin.math.roundToInt

// ============================================
// DATA ATUAL
// ============================================

@Composable
private fun lembrarDataAtualHome(): LocalDate {

    val fluxo = remember {
        flow {
            while (true) {
                emit(LocalDate.now())
                delay(30000L)
            }
        }.distinctUntilChanged()
    }

    val hoje by fluxo.collectAsStateWithLifecycle(
        initialValue = LocalDate.now()
    )

    return hoje
}

// ============================================
// FORMATAÇÃO DA DATA
// ============================================

private fun formatarDataHome(
    data: LocalDate
): String {

    val locale = Locale.forLanguageTag("pt-BR")

    val formato = DateTimeFormatter.ofPattern(
        "EEEE, d 'de' MMMM",
        locale
    )

    return data.format(formato)
        .replaceFirstChar {
            it.titlecase(locale)
        }
}

// ============================================
// FORMATAÇÃO DO TEMPO DE CORRIDA
// ============================================

private fun formatarTempoHome(
    segundos: Int
): String {

    val minutos = segundos / 60
    val restante = segundos % 60

    return when {
        segundos <= 0 -> "0 min"
        minutos == 0 -> "${restante}s"
        restante == 0 -> "$minutos min"
        else -> "$minutos min ${restante}s"
    }
}

// ============================================
// OBSERVAR FICHAS DE CORRIDA
// ============================================

@Composable
private fun lembrarFichasCorridaHome(
    vm: CorridaViewModel
): List<FichaCorrida> {

    val context = LocalContext.current.applicationContext

    val preferencias = remember(context) {

        context.getSharedPreferences(
            "fichas_corrida",
            Context.MODE_PRIVATE
        )
    }

    var fichas by remember(preferencias, vm) {
        mutableStateOf(vm.fichas)
    }

    DisposableEffect(preferencias, vm) {

        fun atualizar() {

            val resultado = runCatching {

                val conteudo = preferencias.getString(
                    "lista",
                    null
                )

                if (conteudo == null) {

                    vm.fichas

                } else {

                    val json = JSONArray(conteudo)

                    List(json.length()) { indice ->

                        FichaCorrida.deJson(
                            json.getJSONObject(indice)
                        )
                    }
                }
            }

            resultado.onSuccess {
                fichas = it
            }
        }

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener {
                    _, chave ->

                if (chave == "lista" || chave == null) {
                    atualizar()
                }
            }

        preferencias.registerOnSharedPreferenceChangeListener(
            listener
        )

        atualizar()

        onDispose {

            preferencias
                .unregisterOnSharedPreferenceChangeListener(
                    listener
                )
        }
    }

    return fichas
}

// ============================================
// TELA PRINCIPAL
// ============================================

@Composable
fun HomeScreen(
    container: AppContainer,
    onAbrirTreinos: () -> Unit,
    onAbrirSessao: (Long) -> Unit
) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val hoje = lembrarDataAtualHome()

    val estadoLista = rememberLazyListState()

    val snackbar = remember {
        SnackbarHostState()
    }

    // ========================================
    // VIEWMODEL DE CORRIDA
    // ========================================

    val corridaVm: CorridaViewModel = viewModel {

        CorridaViewModel(
            container = container,
            context = context.applicationContext
        )
    }

    val fichasCorrida = lembrarFichasCorridaHome(
        vm = corridaVm
    )

    // ========================================
    // FLUXOS DE DADOS
    // ========================================

    val fluxoMeta = remember(container, hoje) {

        container.progressoRepository
            .observarMetaSemanal(hoje)
    }

    val fluxoFichas = remember(container) {

        container.fichaRepository
            .listarFichasAtivas()
    }

    val fluxoSessoes = remember(container) {

        container.treinoRepository
            .listarSessoesEmAndamento()
    }

    val fluxoHistorico = remember(container) {

        container.database
            .historicoDao()
            .listarHistorico()
    }

    // ========================================
    // ESTADOS OBSERVADOS
    // ========================================

    val resumo by fluxoMeta.collectAsStateWithLifecycle(
        initialValue = null
    )

    val fichas by fluxoFichas.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val sessoes by fluxoSessoes.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val historico by fluxoHistorico.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    // ========================================
    // ESTADOS DA INTERFACE
    // ========================================

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    var iniciando by remember {
        mutableStateOf(false)
    }

    var editandoMeta by rememberSaveable {
        mutableStateOf(false)
    }

    var diasMetaSelecionados by rememberSaveable {
        mutableIntStateOf(5)
    }

    var salvandoMeta by remember {
        mutableStateOf(false)
    }

    var erroMeta by remember {
        mutableStateOf<String?>(null)
    }

    var fichaSelecionada by remember {
        mutableStateOf<Ficha?>(null)
    }

    var corridaSelecionadaId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var sessaoRecuperacaoId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val corridaSelecionada = fichasCorrida.firstOrNull {
        it.id == corridaSelecionadaId
    }

    val sessoesComFicha = remember(sessoes) {

        sessoes.filter {
            it.fichaId != null
        }
    }

    val quantidadeFichas =
        fichas.size + fichasCorrida.size

    // ========================================
    // RECUPERAÇÃO MUSCULAR
    // ========================================

    val treinosRecuperacao = remember(historico, hoje) {

        historico
            .filter {

                ChronoUnit.DAYS.between(
                    it.dia,
                    hoje
                ) in 1L..3L
            }
            .sortedByDescending {
                it.dia
            }
    }

    val treinoRecuperacao =
        treinosRecuperacao.firstOrNull {

            it.sessao.id == sessaoRecuperacaoId
        }

    // ========================================
    // INICIAR MUSCULAÇÃO OU YOGA
    // ========================================

    fun iniciarTreino(ficha: Ficha) {

        if (iniciando) return

        iniciando = true

        scope.launch {

            try {

                val sessaoId = if (
                    ficha.modalidade == "YOGA"
                ) {

                    container.iniciarYoga(ficha.id)

                } else {

                    container.treinoRepository
                        .iniciarTreino(ficha.id)
                }

                onAbrirSessao(sessaoId)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível iniciar o treino."

            } finally {

                iniciando = false
            }
        }
    }

    // ========================================
    // REGISTRO DE CORRIDA PELA HOME
    // ========================================

    if (corridaVm.tela == TelaCorrida.REGISTRO) {

        CorridaScreen(

            container = container,

            modifier = Modifier
                .fillMaxSize()
                .background(FundoPrincipal)
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
        )

        return
    }

    // ========================================
    // MENSAGENS DA CORRIDA
    // ========================================

    LaunchedEffect(corridaVm.mensagem) {

        corridaVm.mensagem?.let { mensagem ->

            corridaVm.limparMensagem()

            scope.launch {
                snackbar.showSnackbar(mensagem)
            }
        }
    }

    // ========================================
    // CONTEÚDO DA HOME
    // ========================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FundoPrincipal)
    ) {

        LazyColumn(

            state = estadoLista,

            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 22.dp,
                bottom = 32.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)

        ) {

            // CABEÇALHO

            item(
                key = "cabecalho_home"
            ) {

                CabecalhoHome(
                    hoje = hoje
                )
            }

            // PROGRESSO SEMANAL

            item(
                key = "progresso_semanal"
            ) {

                CardMetaSemanalHome(

                    diasTreinados =
                        resumo?.diasTreinados ?: 0,

                    objetivo = resumo?.objetivo,

                    carregando = resumo == null,

                    aoEditar = {

                        diasMetaSelecionados =
                            (resumo?.objetivo ?: 5)
                                .coerceIn(1, 7)

                        erroMeta = null

                        editandoMeta = true
                    }
                )
            }

            // TREINOS EM ANDAMENTO

            if (sessoesComFicha.isNotEmpty()) {

                item(
                    key = "titulo_continuar"
                ) {

                    TituloHome(
                        titulo = "Continuar treino"
                    )
                }

                items(
                    items = sessoesComFicha,
                    key = { "sessao_${it.id}" }
                ) { sessao ->

                    CardContinuarTreinoHome(

                        nome = sessao.nomeFicha
                            ?: "Treino em andamento",

                        titulo = sessao.tituloFicha.orEmpty(),

                        habilitado = !iniciando,

                        aoContinuar = {
                            onAbrirSessao(sessao.id)
                        }
                    )
                }
            }

            // MINHAS FICHAS

            item(
                key = "titulo_fichas"
            ) {

                TituloHome(

                    titulo = "Minhas fichas",

                    complemento = when (quantidadeFichas) {

                        0 -> null

                        1 -> "1 ficha"

                        else -> "$quantidadeFichas fichas"
                    }
                )
            }

            // ESTADO VAZIO

            if (
                fichas.isEmpty() &&
                fichasCorrida.isEmpty()
            ) {

                item(
                    key = "fichas_vazias"
                ) {

                    EstadoVazio(

                        titulo = "Nenhuma ficha cadastrada",

                        descricao =
                            "Crie sua primeira ficha de treino.",

                        icone = Icons.Outlined.FitnessCenter
                    )
                }
            }

            // MUSCULAÇÃO E YOGA

            items(
                items = fichas,
                key = { "ficha_${it.id}" }
            ) { ficha ->

                CardFichaHome(

                    ficha = ficha,

                    habilitado = !iniciando,

                    aoClicar = {
                        fichaSelecionada = ficha
                    }
                )
            }

            // CORRIDAS

            items(
                items = fichasCorrida,
                key = { "corrida_${it.id}" }
            ) { corrida ->

                CardCorridaHome(

                    ficha = corrida,

                    habilitado =
                        !iniciando && !corridaVm.salvando,

                    aoClicar = {
                        corridaSelecionadaId = corrida.id
                    }
                )
            }

            // GERENCIAR FICHAS

            item(
                key = "gerenciar_fichas"
            ) {

                OutlinedButton(

                    onClick = onAbrirTreinos,

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = FormatoBotao,

                    border = BorderStroke(
                        width = 1.dp,
                        color = RoxoClaro
                    ),

                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = FundoCard,
                        contentColor = RoxoPrincipal
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Gerenciar fichas",

                        style = MaterialTheme.typography
                            .labelLarge,

                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // RECUPERAÇÃO MUSCULAR

            if (treinosRecuperacao.isNotEmpty()) {

                item(
                    key = "recuperacao_muscular"
                ) {

                    Column {

                        Spacer(Modifier.height(6.dp))

                        CardRecuperacaoHome(

                            container = container,

                            treinos = treinosRecuperacao,

                            hoje = hoje,

                            aoAbrir = {
                                sessaoRecuperacaoId =
                                    it.sessao.id
                            }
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

    if (editandoMeta) {

        DialogEditarMetaSemanalHome(

            dias = diasMetaSelecionados,

            salvando = salvandoMeta,

            erro = erroMeta,

            aoAlterar = { quantidade ->

                diasMetaSelecionados =
                    quantidade.coerceIn(1, 7)

                erroMeta = null
            },

            aoCancelar = {

                if (!salvandoMeta) {

                    editandoMeta = false

                    erroMeta = null
                }
            },

            aoSalvar = {

                if (!salvandoMeta) {

                    salvandoMeta = true

                    erroMeta = null

                    scope.launch {

                        try {

                            container.progressoRepository
                                .alterarMetaSemanal(
                                    diasMetaSelecionados
                                )

                            editandoMeta = false

                            scope.launch {

                                snackbar.showSnackbar(
                                    "Meta semanal atualizada!"
                                )
                            }

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            erroMeta = e.message
                                ?: "Não foi possível salvar a meta."

                        } finally {

                            salvandoMeta = false
                        }
                    }
                }
            }
        )
    }

    // ========================================
    // CONFIRMAÇÃO DE MUSCULAÇÃO E YOGA
    // ========================================

    fichaSelecionada?.let { ficha ->

        val yoga = ficha.modalidade == "YOGA"

        AlertDialog(

            onDismissRequest = {
                fichaSelecionada = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                IconeModalidadeHome(
                    modalidade = ficha.modalidade
                )
            },

            title = {

                Text(

                    text = if (yoga) {
                        "Abrir prática de yoga?"
                    } else {
                        "Iniciar treino ${ficha.nome}?"
                    },

                    color = TextoPrincipal,

                    style = MaterialTheme.typography
                        .headlineSmall
                )
            },

            text = {

                Text(
                    text = ficha.titulo,

                    color = TextoSecundario,

                    style = MaterialTheme.typography
                        .bodyLarge
                )
            },

            confirmButton = {

                Button(

                    enabled = !iniciando,

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoxoPrincipal,
                        contentColor = TextoBranco
                    ),

                    onClick = {

                        fichaSelecionada = null

                        iniciarTreino(ficha)
                    }

                ) {

                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        if (yoga) "Abrir" else "Iniciar"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        fichaSelecionada = null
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
    // CONFIRMAÇÃO DA CORRIDA
    // ========================================

    corridaSelecionada?.let { corrida ->

        AlertDialog(

            onDismissRequest = {
                corridaSelecionadaId = null
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            icon = {

                IconeModalidadeHome(
                    modalidade = "CORRIDA"
                )
            },

            title = {

                Text(
                    text = "Registrar corrida?",

                    style = MaterialTheme.typography
                        .headlineSmall,

                    color = TextoPrincipal
                )
            },

            text = {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Text(
                        text = corrida.nome,

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = TextoPrincipal
                    )

                    Surface(

                        modifier = Modifier.fillMaxWidth(),

                        color = CorridaFundo,

                        shape = FormatoCampo

                    ) {

                        Column(

                            modifier = Modifier.padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)

                        ) {

                            LinhaCorridaHome(
                                titulo = "Tempo total",

                                valor = formatarTempoHome(
                                    corrida.tempoTotal()
                                )
                            )

                            LinhaCorridaHome(
                                titulo = "Correndo",

                                valor = formatarTempoHome(
                                    corrida.tempoCorrendo()
                                )
                            )

                            LinhaCorridaHome(
                                titulo = "Intervalos",

                                valor =
                                    corrida.intervalos.size
                                        .toString()
                            )
                        }
                    }

                    Text(
                        text =
                            "Você poderá ajustar os tempos " +
                                    "e as velocidades realizadas.",

                        style = MaterialTheme.typography
                            .bodyMedium,

                        color = TextoSecundario
                    )
                }
            },

            confirmButton = {

                Button(

                    enabled = !corridaVm.salvando,

                    onClick = {

                        corridaSelecionadaId = null

                        corridaVm.registrarCorrida(corrida)
                    },

                    shape = FormatoBotao,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoxoPrincipal,
                        contentColor = TextoBranco
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Registrar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        corridaSelecionadaId = null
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
    // MODAL DE RECUPERAÇÃO
    // ========================================

    treinoRecuperacao?.let { treino ->

        ModalRecuperacaoHome(

            treino = treino,

            hoje = hoje,

            aoFechar = {
                sessaoRecuperacaoId = null
            }
        )
    }

    // ========================================
    // ERROS
    // ========================================

    val mensagemErro = erro ?: corridaVm.erro

    mensagemErro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = {

                erro = null

                corridaVm.limparErro()
            },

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
                Text("Meu Treino")
            },

            text = {
                Text(mensagem)
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        erro = null

                        corridaVm.limparErro()
                    }
                ) {
                    Text("Entendi")
                }
            }
        )
    }
}

// ============================================
// CABEÇALHO
// ============================================

@Composable
private fun CabecalhoHome(
    hoje: LocalDate
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Oi, Lara!",

            style = MaterialTheme.typography.displaySmall,

            color = TextoPrincipal,

            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = formatarDataHome(hoje),

            style = MaterialTheme.typography.bodyLarge,

            color = TextoSecundario,

            fontWeight = FontWeight.Normal
        )

        Spacer(Modifier.height(6.dp))
    }
}

// ============================================
// TÍTULOS DAS SEÇÕES
// ============================================

@Composable
private fun TituloHome(
    titulo: String,
    complemento: String? = null
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(8.dp)

    ) {

        Text(
            text = titulo,

            modifier = Modifier.weight(1f),

            style = MaterialTheme.typography.headlineSmall,

            fontWeight = FontWeight.Bold,

            color = TextoPrincipal
        )

        complemento?.let {

            Text(
                text = it,

                style = MaterialTheme.typography.bodyMedium,

                color = TextoSecundario
            )
        }
    }
}

// ============================================
// CARD DA META SEMANAL
// ============================================

@Composable
private fun CardMetaSemanalHome(
    diasTreinados: Int,
    objetivo: Int?,
    carregando: Boolean,
    aoEditar: () -> Unit
) {

    val possuiMeta = objetivo != null && objetivo > 0

    val progresso = if (objetivo != null && objetivo > 0) {

        (diasTreinados.toFloat() / objetivo)
            .coerceIn(0f, 1f)

    } else {

        0f
    }

    val restantes = if (objetivo != null) {

        (objetivo - diasTreinados)
            .coerceAtLeast(0)

    } else {

        0
    }

    val metaAtingida = possuiMeta && restantes == 0

    val diasExtras = if (objetivo != null && objetivo > 0) {

        (diasTreinados - objetivo)
            .coerceAtLeast(0)

    } else {

        0
    }

    val gradiente = Brush.linearGradient(
        colors = listOf(
            GradienteLavanda,
            GradienteRosa
        )
    )

    BoxWithConstraints(

        modifier = Modifier
            .fillMaxWidth()
            .clip(FormatoCardDestaque)
            .background(gradiente)
            .padding(
                horizontal = 22.dp,
                vertical = 16.dp
            )

    ) {

        val compacto = maxWidth < 260.dp

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Esta semana",

                    style = MaterialTheme.typography.titleSmall,

                    fontWeight = FontWeight.SemiBold,

                    color = RoxoPrincipal
                )

                Spacer(Modifier.height(10.dp))

                Text(

                    text = when {

                        carregando -> "—"

                        possuiMeta ->
                            "$diasTreinados de $objetivo"

                        diasTreinados == 1 ->
                            "1 dia"

                        else ->
                            "$diasTreinados dias"
                    },

                    style = MaterialTheme.typography
                        .displaySmall,

                    fontSize = if (compacto) {
                        26.sp
                    } else {
                        32.sp
                    },

                    fontWeight = FontWeight.ExtraBold,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(6.dp))

                Text(

                    text = when {

                        carregando ->
                            "Carregando..."

                        !possuiMeta ->
                            "Dias de treino"

                        diasExtras == 1 ->
                            "1 dia extra de treino!"

                        diasExtras > 1 ->
                            "$diasExtras dias extras!"

                        metaAtingida ->
                            "Meta concluída!"

                        restantes == 1 ->
                            "Falta 1 dia"

                        else ->
                            "Faltam $restantes dias"
                    },

                    style = MaterialTheme.typography.bodyMedium,

                    color = TextoPrincipal
                )

                TextButton(

                    enabled = !carregando,

                    onClick = aoEditar,

                    contentPadding = PaddingValues(
                        horizontal = 0.dp,
                        vertical = 0.dp
                    )

                ) {

                    Icon(

                        Icons.Outlined.Edit,

                        contentDescription = null,

                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        "Editar meta",
                        style = MaterialTheme
                            .typography.labelMedium
                    )
                }
            }

            if (possuiMeta && !carregando) {

                CirculoProgressoHome(
                    progresso = progresso,
                    compacto = compacto
                )

            } else {

                Box(
                    modifier = Modifier.size(
                        if (compacto) 70.dp else 88.dp
                    ),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.FitnessCenter,

                        contentDescription = null,

                        tint = RoxoPrincipal,

                        modifier = Modifier
                            .size(48.dp)
                            .rotate(-15f)
                    )

                    Icon(
                        imageVector =
                            Icons.Outlined.AutoAwesome,

                        contentDescription = null,

                        tint = RoxoMedio,

                        modifier = Modifier
                            .size(19.dp)
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }
    }
}

// ============================================
// EDITAR META SEMANAL
// ============================================

@Composable
private fun DialogEditarMetaSemanalHome(

    dias: Int,

    salvando: Boolean,

    erro: String?,

    aoAlterar: (Int) -> Unit,

    aoCancelar: () -> Unit,

    aoSalvar: () -> Unit

) {

    AlertDialog(

        onDismissRequest = {

            if (!salvando) {

                aoCancelar()
            }
        },

        containerColor = FundoCard,

        shape = FormatoModal,

        icon = {

            Icon(

                Icons.Outlined.CalendarMonth,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(32.dp)
            )
        },

        title = {

            Text(

                "Meta semanal",

                color = TextoPrincipal,

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(

                modifier = Modifier.fillMaxWidth(),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)

            ) {

                Text(

                    "Quantos dias você quer treinar por semana?",

                    style = MaterialTheme.typography.bodyMedium,

                    color = TextoSecundario
                )

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    color = LilasPrincipal,

                    shape = FormatoCard

                ) {

                    Row(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        OutlinedIconButton(

                            enabled =
                                !salvando && dias > 1,

                            onClick = {

                                aoAlterar(dias - 1)
                            }

                        ) {

                            Icon(

                                Icons.Outlined.Remove,

                                contentDescription =
                                    "Diminuir meta",

                                tint = if (
                                    !salvando && dias > 1
                                ) {
                                    RoxoPrincipal
                                } else {
                                    TextoDesabilitado
                                }
                            )
                        }

                        Column(

                            modifier = Modifier.weight(1f),

                            horizontalAlignment =
                                Alignment.CenterHorizontally

                        ) {

                            Text(

                                text = dias.toString(),

                                style = MaterialTheme
                                    .typography.displayMedium,

                                fontWeight = FontWeight.ExtraBold,

                                color = RoxoPrincipal
                            )

                            Text(

                                text = if (dias == 1) {

                                    "dia por semana"

                                } else {

                                    "dias por semana"
                                },

                                style = MaterialTheme
                                    .typography.bodySmall,

                                color = TextoSecundario
                            )
                        }

                        OutlinedIconButton(

                            enabled =
                                !salvando && dias < 7,

                            onClick = {

                                aoAlterar(dias + 1)
                            }

                        ) {

                            Icon(

                                Icons.Outlined.Add,

                                contentDescription =
                                    "Aumentar meta",

                                tint = if (
                                    !salvando && dias < 7
                                ) {
                                    RoxoPrincipal
                                } else {
                                    TextoDesabilitado
                                }
                            )
                        }
                    }
                }

                Text(

                    "Cada dia com pelo menos um treino concluído " +
                            "conta uma vez. Você pode alterar sua meta " +
                            "quando quiser.",

                    style = MaterialTheme.typography.bodySmall,

                    color = TextoSecundario
                )

                erro?.let {

                    Text(

                        text = it,

                        style = MaterialTheme
                            .typography.bodySmall,

                        color = VermelhoErro
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                enabled = !salvando,

                onClick = aoSalvar

            ) {

                Text(

                    if (salvando) {

                        "Salvando..."

                    } else {

                        "Salvar meta"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(

                enabled = !salvando,

                onClick = aoCancelar

            ) {

                Text("Cancelar")
            }
        }
    )
}

// ============================================
// GRÁFICO CIRCULAR
// ============================================

@Composable
private fun CirculoProgressoHome(
    progresso: Float,
    compacto: Boolean
) {

    var iniciarAnimacao by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        iniciarAnimacao = true
    }

    val progressoAnimado by animateFloatAsState(

        targetValue = if (iniciarAnimacao) {
            progresso.coerceIn(0f, 1f)
        } else {
            0f
        },

        animationSpec = tween(
            durationMillis = 850
        ),

        label = "Progresso semanal"
    )

    val percentual = (progressoAnimado * 100)
        .roundToInt()

    val tamanho = if (compacto) {
        76.dp
    } else {
        96.dp
    }

    Box(
        modifier = Modifier.size(tamanho),
        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator(

            progress = {
                progressoAnimado
            },

            modifier = Modifier.fillMaxSize(),

            color = RoxoPrincipal,

            trackColor = Color.White.copy(
                alpha = 0.62f
            ),

            strokeWidth = if (compacto) {
                7.dp
            } else {
                8.dp
            },

            strokeCap = StrokeCap.Round
        )

        Text(
            text = "$percentual%",

            color = TextoPrincipal,

            fontSize = if (compacto) {
                16.sp
            } else {
                21.sp
            },

            fontWeight = FontWeight.Bold,

            style = MaterialTheme.typography.titleLarge,

            maxLines = 1
        )
    }
}

// ============================================
// TREINO EM ANDAMENTO
// ============================================

@Composable
private fun CardContinuarTreinoHome(
    nome: String,
    titulo: String,
    habilitado: Boolean,
    aoContinuar: () -> Unit
) {

    Card(

        onClick = aoContinuar,

        enabled = habilitado,

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = LilasClaro
        ),

        border = BorderStroke(
            1.dp,
            LilasMedio
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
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
                color = LilasMedio,
                shape = FormatoIcone
            ) {

                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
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
                    text = titulo.ifBlank { nome },

                    style = MaterialTheme.typography.titleMedium,

                    color = TextoPrincipal,

                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = if (
                        titulo.isNotBlank() &&
                        nome.isNotBlank()
                    ) {
                        "$nome · Em andamento"
                    } else {
                        "Em andamento"
                    },

                    style = MaterialTheme.typography.bodySmall,

                    color = RoxoPrincipal
                )
            }

            Icon(
                imageVector =
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,

                contentDescription = "Continuar treino",

                tint = RoxoPrincipal,

                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ============================================
// FICHA DE MUSCULAÇÃO OU YOGA
// ============================================

@Composable
private fun CardFichaHome(
    ficha: Ficha,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {

    val yoga = ficha.modalidade == "YOGA"

    val subtitulo = when {

        yoga ->
            "Yoga Ashtanga"

        ficha.nome.isNotBlank() ->
            "Treino ${ficha.nome} · Musculação"

        else ->
            "Musculação"
    }

    CardModalidadeHome(

        titulo = ficha.titulo.ifBlank {
            ficha.nome
        },

        subtitulo = subtitulo,

        modalidade = ficha.modalidade,

        habilitado = habilitado,

        aoClicar = aoClicar
    )
}

// ============================================
// FICHA DE CORRIDA
// ============================================

@Composable
private fun CardCorridaHome(
    ficha: FichaCorrida,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {

    val tempo = formatarTempoHome(
        ficha.tempoTotal()
    )

    val quantidade = ficha.intervalos.size

    val intervalos = if (quantidade == 1) {
        "1 intervalo"
    } else {
        "$quantidade intervalos"
    }

    CardModalidadeHome(

        titulo = ficha.nome,

        subtitulo = "Corrida · $tempo · $intervalos",

        modalidade = "CORRIDA",

        habilitado = habilitado,

        aoClicar = aoClicar
    )
}

// ============================================
// CARD PADRÃO DAS MODALIDADES
// ============================================

@Composable
private fun CardModalidadeHome(
    titulo: String,
    subtitulo: String,
    modalidade: String,
    habilitado: Boolean,
    aoClicar: () -> Unit
) {

    Card(

        onClick = aoClicar,

        enabled = habilitado,

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCard,

        colors = CardDefaults.cardColors(
            containerColor = FundoCard
        ),

        border = BorderStroke(
            width = 1.dp,
            color = LilasBorda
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
                    horizontal = 14.dp,
                    vertical = 14.dp
                ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            IconeModalidadeHome(
                modalidade = modalidade
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = TextoPrincipal,

                    maxLines = 2,

                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = subtitulo,

                    style = MaterialTheme.typography.bodyMedium,

                    color = TextoSecundario
                )
            }

            Icon(
                imageVector =
                    Icons.AutoMirrored.Outlined.KeyboardArrowRight,

                contentDescription = "Abrir ficha",

                tint = TextoDiscreto,

                modifier = Modifier.size(23.dp)
            )
        }
    }
}

// ============================================
// LINHA DE RESUMO DA CORRIDA
// ============================================

@Composable
private fun LinhaCorridaHome(
    titulo: String,
    valor: String
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(8.dp)

    ) {

        Text(
            text = titulo,

            modifier = Modifier.weight(1f),

            color = TextoSecundario,

            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = valor,

            color = TextoPrincipal,

            style = MaterialTheme.typography.titleSmall,

            fontWeight = FontWeight.Bold
        )
    }
}

// ============================================
// ÍCONES POR MODALIDADE
// ============================================

@Composable
private fun IconeModalidadeHome(
    modalidade: String,
    pequeno: Boolean = false
) {

    val fundo: Color

    val cor: Color

    val icone: ImageVector

    when (modalidade.uppercase(Locale.ROOT)) {

        "YOGA" -> {

            fundo = YogaFundo
            cor = YogaIcone
            icone = Icons.Outlined.SelfImprovement
        }

        "CORRIDA" -> {

            fundo = CorridaFundo
            cor = CorridaIcone
            icone = Icons.Outlined.DirectionsRun
        }

        "RECUPERACAO" -> {

            fundo = RecuperacaoFundo
            cor = RecuperacaoIcone
            icone = Icons.Outlined.MonitorHeart
        }

        else -> {

            fundo = MusculacaoFundo
            cor = MusculacaoIcone
            icone = Icons.Outlined.FitnessCenter
        }
    }

    Surface(
        color = fundo,
        shape = FormatoIcone
    ) {

        Box(

            modifier = Modifier.size(
                if (pequeno) 40.dp else 48.dp
            ),

            contentAlignment = Alignment.Center

        ) {

            Icon(

                imageVector = icone,

                contentDescription = null,

                tint = cor,

                modifier = Modifier
                    .size(
                        if (pequeno) 23.dp else 27.dp
                    )
                    .rotate(
                        if (
                            icone == Icons.Outlined.FitnessCenter
                        ) {
                            -12f
                        } else {
                            0f
                        }
                    )
            )
        }
    }
}

// ============================================
// RECUPERAÇÃO MUSCULAR
// ============================================

@Composable
private fun CardRecuperacaoHome(
    container: AppContainer,
    treinos: List<ItemHistorico>,
    hoje: LocalDate,
    aoAbrir: (ItemHistorico) -> Unit
) {

    var expandido by rememberSaveable {
        mutableStateOf(true)
    }

    val fluxo = remember(container, hoje) {

        container.database
            .recuperacaoDao()
            .listarPorData(hoje)
    }

    val avaliacoes by fluxo.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val registrosPorTreino = remember(
        avaliacoes,
        hoje
    ) {

        avaliacoes
            .filter {
                it.sessaoId != null &&
                        it.data == hoje
            }
            .groupBy {
                it.sessaoId
            }
    }

    val semRegistro = treinos.count {

        registrosPorTreino[it.sessao.id]
            .isNullOrEmpty()
    }

    val rotacao by animateFloatAsState(

        targetValue = if (expandido) {
            180f
        } else {
            0f
        },

        animationSpec = tween(250),

        label = "Expandir recuperação"
    )

    Card(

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
            defaultElevation = 0.dp
        )

    ) {

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expandido = !expandido
                    }
                    .padding(14.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                IconeModalidadeHome(
                    modalidade = "RECUPERACAO"
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Recuperação muscular",

                        style = MaterialTheme.typography
                            .titleMedium,

                        color = TextoPrincipal,

                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(

                        text = when (semRegistro) {

                            0 ->
                                "Tudo avaliado por hoje!"

                            1 ->
                                "1 treino sem avaliação"

                            else ->
                                "$semRegistro treinos sem avaliação"
                        },

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = if (semRegistro == 0) {
                            VerdeSucesso
                        } else {
                            TextoSecundario
                        }
                    )
                }

                Icon(

                    imageVector = Icons.Outlined.ExpandMore,

                    contentDescription = if (expandido) {
                        "Recolher recuperação"
                    } else {
                        "Expandir recuperação"
                    },

                    tint = TextoDiscreto,

                    modifier = Modifier.rotate(rotacao)
                )
            }

            AnimatedVisibility(

                visible = expandido,

                enter = expandVertically(
                    animationSpec = tween(250)
                ) + fadeIn(
                    animationSpec = tween(200)
                ),

                exit = shrinkVertically(
                    animationSpec = tween(250)
                ) + fadeOut(
                    animationSpec = tween(150)
                )

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 14.dp,
                            end = 14.dp,
                            bottom = 16.dp
                        ),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    Text(
                        text = "Como você está se sentindo hoje?",

                        style = MaterialTheme.typography
                            .bodyMedium,

                        color = TextoSecundario
                    )

                    treinos.forEach { treino ->

                        val registros =
                            registrosPorTreino[treino.sessao.id]
                                .orEmpty()

                        ItemRecuperacaoHome(

                            treino = treino,

                            hoje = hoje,

                            quantidadeRegistros = registros.size,

                            intensidadeMaxima =
                                registros.maxOfOrNull {
                                    it.intensidade
                                },

                            aoClicar = {
                                aoAbrir(treino)
                            }
                        )
                    }

                    Row(

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)

                    ) {

                        Icon(
                            imageVector = Icons.Outlined.Info,

                            contentDescription = null,

                            tint = TextoDiscreto,

                            modifier = Modifier.size(15.dp)
                        )

                        Text(
                            text =
                                "Acompanhe os três dias após cada treino.",

                            style = MaterialTheme.typography
                                .labelSmall,

                            color = TextoSecundario
                        )
                    }
                }
            }
        }
    }
}

// ============================================
// TÍTULO DO TREINO REALIZADO
// ============================================

private fun tituloRecuperacaoHome(
    treino: ItemHistorico
): String {

    return treino.sessao.tituloFicha
        ?.takeIf {
            it.isNotBlank()
        }
        ?: treino.sessao.nomeFicha
            ?.takeIf {
                it.isNotBlank()
            }
        ?: treino.modalidade
}

// ============================================
// ITEM DE RECUPERAÇÃO
// ============================================

@Composable
private fun ItemRecuperacaoHome(
    treino: ItemHistorico,
    hoje: LocalDate,
    quantidadeRegistros: Int,
    intensidadeMaxima: Int?,
    aoClicar: () -> Unit
) {

    val diasDepois = ChronoUnit.DAYS.between(
        treino.dia,
        hoje
    )

    val dataTreino = treino.dia.format(
        DateTimeFormatter.ofPattern("dd/MM")
    )

    val possuiRegistro = quantidadeRegistros > 0

    Surface(

        onClick = aoClicar,

        modifier = Modifier.fillMaxWidth(),

        shape = FormatoCampo,

        color = if (possuiRegistro) {
            RecuperacaoFundo.copy(alpha = 0.5f)
        } else {
            FundoPrincipal
        }

    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                IconeModalidadeHome(

                    modalidade = treino.modalidade,

                    pequeno = true
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        text = tituloRecuperacaoHome(treino),

                        style = MaterialTheme.typography
                            .titleSmall,

                        color = TextoPrincipal,

                        fontWeight = FontWeight.SemiBold,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(

                        text =
                            "${treino.modalidade} · $dataTreino",

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = TextoSecundario
                    )
                }

                Surface(

                    color = if (possuiRegistro) {
                        RecuperacaoFundo
                    } else {
                        LilasPrincipal
                    },

                    shape = FormatoIndicador

                ) {

                    Text(

                        text = "D+$diasDepois",

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        ),

                        style = MaterialTheme.typography
                            .labelMedium,

                        fontWeight = FontWeight.Bold,

                        color = if (possuiRegistro) {
                            RecuperacaoIcone
                        } else {
                            RoxoPrincipal
                        }
                    )
                }

                Icon(

                    imageVector =
                        Icons.AutoMirrored.Outlined
                            .KeyboardArrowRight,

                    contentDescription = "Avaliar recuperação",

                    tint = TextoDiscreto,

                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Icon(

                    imageVector = if (possuiRegistro) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.Edit
                    },

                    contentDescription = null,

                    tint = if (possuiRegistro) {
                        VerdeSucesso
                    } else {
                        RoxoPrincipal
                    },

                    modifier = Modifier.size(16.dp)
                )

                Text(

                    text = when (quantidadeRegistros) {

                        0 ->
                            "Avaliar hoje"

                        1 ->
                            "1 músculo avaliado"

                        else ->
                            "$quantidadeRegistros músculos avaliados"
                    },

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography
                        .labelMedium,

                    color = if (possuiRegistro) {
                        VerdeSucesso
                    } else {
                        RoxoPrincipal
                    }
                )

                intensidadeMaxima?.let { intensidade ->

                    Text(

                        text = if (intensidade == 0) {
                            "Sem dor"
                        } else {
                            "Máx. $intensidade/10"
                        },

                        style = MaterialTheme.typography
                            .labelSmall,

                        color = TextoSecundario
                    )
                }
            }
        }
    }
}

// ============================================
// MODAL DE RECUPERAÇÃO MUSCULAR
// ============================================

@Composable
private fun ModalRecuperacaoHome(
    treino: ItemHistorico,
    hoje: LocalDate,
    aoFechar: () -> Unit
) {

    val diasDepois = ChronoUnit.DAYS.between(
        treino.dia,
        hoje
    )

    val formato = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy"
    )

    Dialog(

        onDismissRequest = aoFechar,

        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )

    ) {

        Surface(

            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f),

            shape = FormatoModal,

            color = FundoCard,

            tonalElevation = 0.dp

        ) {

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)

            ) {

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    IconeModalidadeHome(
                        modalidade = treino.modalidade
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(

                            text = tituloRecuperacaoHome(treino),

                            style = MaterialTheme.typography
                                .titleMedium,

                            color = TextoPrincipal,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(

                            text =
                                "${treino.modalidade} · " +
                                        treino.dia.format(formato),

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = TextoSecundario
                        )
                    }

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

                Spacer(Modifier.height(16.dp))

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = FormatoCampo,

                    color = RecuperacaoFundo

                ) {

                    Row(

                        modifier = Modifier.padding(14.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Icon(

                            imageVector =
                                Icons.Outlined.CalendarToday,

                            contentDescription = null,

                            tint = RecuperacaoIcone
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = when (diasDepois) {

                                    1L ->
                                        "Primeiro dia após o treino"

                                    2L ->
                                        "Segundo dia após o treino"

                                    3L ->
                                        "Terceiro dia após o treino"

                                    else ->
                                        "Recuperação muscular"
                                },

                                style = MaterialTheme.typography
                                    .titleSmall,

                                color = TextoPrincipal
                            )

                            Spacer(Modifier.height(3.dp))

                            Text(

                                text = hoje.format(formato),

                                style = MaterialTheme.typography
                                    .bodySmall,

                                color = TextoSecundario
                            )
                        }

                        Text(

                            text = "D+$diasDepois",

                            color = RecuperacaoIcone,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Column(

                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(
                            rememberScrollState()
                        )

                ) {

                    RecuperacaoMuscular(
                        item = treino
                    )

                    Spacer(Modifier.height(16.dp))
                }

                HorizontalDivider(
                    color = LilasBorda
                )

                Spacer(Modifier.height(12.dp))

                Text(

                    text =
                        "As avaliações salvas também ficam " +
                                "disponíveis no Diário.",

                    style = MaterialTheme.typography
                        .bodySmall,

                    color = TextoSecundario
                )

                Spacer(Modifier.height(12.dp))

                BotaoPrincipal(
                    texto = "Fechar",

                    icone = Icons.Outlined.Check,

                    onClick = aoFechar
                )
            }
        }
    }
}