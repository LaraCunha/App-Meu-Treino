package com.example.meutreino.ui.screens.diario

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.meutreino.MeuTreinoApplication
import com.example.meutreino.data.local.dao.ItemHistorico
import com.example.meutreino.data.local.entity.RecuperacaoTreino
import com.example.meutreino.ui.theme.*

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

import java.time.LocalDate
import java.time.format.DateTimeFormatter

import kotlin.math.roundToInt

// ============================================
// CORES DA INTENSIDADE
// ============================================

private fun corDor(
    intensidade: Int
): Color {

    return when (intensidade) {

        0 -> Color(0xFF388E65)

        in 1..3 -> Color(0xFF62984B)

        in 4..6 -> Color(0xFFAD7800)

        in 7..8 -> Color(0xFFD96A28)

        else -> Color(0xFFC53D57)
    }
}

private fun descricaoDor(
    intensidade: Int
): String {

    return when (intensidade) {

        0 -> "Sem dor"

        in 1..3 -> "Leve"

        in 4..6 -> "Moderada"

        in 7..8 -> "Intensa"

        else -> "Muito intensa"
    }
}

private data class SelecaoRecuperacao(

    val musculo: String,

    val data: LocalDate,

    val registro: RecuperacaoTreino?
)

// ============================================
// COMPONENTE PRINCIPAL
// ============================================

@Composable
fun RecuperacaoMuscular(
    item: ItemHistorico
) {

    val context = LocalContext.current

    val app = context.applicationContext
            as MeuTreinoApplication

    val dao = remember(app) {
        app.container.database.recuperacaoDao()
    }

    val sessaoId = item.sessao.id

    val scope = rememberCoroutineScope()

    val fluxoRegistros = remember(sessaoId) {
        dao.listarPorTreino(sessaoId)
    }

    val registros by fluxoRegistros
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val fluxoMusculos = remember(sessaoId, item.modalidade) {

        if (item.modalidade == "Musculação") {

            dao.listarMusculosTrabalhados(sessaoId)

        } else {

            flowOf(emptyList<String>())
        }
    }

    val sugeridos by fluxoMusculos
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val fluxoBiblioteca = remember(dao) {
        dao.listarMusculosDisponiveis()
    }

    val biblioteca by fluxoBiblioteca
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val musculos = remember(
        sugeridos,
        registros
    ) {

        (
                sugeridos +
                        registros.map {
                            it.musculo
                        }
                )
            .distinct()
            .sorted()
    }

    val dias = remember(item.dia) {

        listOf(
            item.dia.plusDays(1),
            item.dia.plusDays(2),
            item.dia.plusDays(3)
        )
    }

    var hoje by remember {
        mutableStateOf(LocalDate.now())
    }

    LaunchedEffect(Unit) {

        while (true) {

            hoje = LocalDate.now()

            kotlinx.coroutines.delay(60000)
        }
    }

    var selecionarMusculo by remember(sessaoId) {
        mutableStateOf(false)
    }

    var selecao by remember(sessaoId) {
        mutableStateOf<SelecaoRecuperacao?>(null)
    }

    var salvando by remember {
        mutableStateOf(false)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    val formato = DateTimeFormatter.ofPattern(
        "dd/MM"
    )

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        HorizontalDivider(
            color = LilasBorda
        )

        // ====================================
        // TÍTULO
        // ====================================

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                Icons.Outlined.MonitorHeart,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(23.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Recuperação muscular",

                style = MaterialTheme
                    .typography.titleMedium,

                fontWeight = FontWeight.Bold,

                color = RoxoPrincipal
            )
        }

        Text(
            text = if (item.modalidade == "Musculação") {

                "Os músculos trabalhados são sugeridos " +
                        "automaticamente. Toque em um dia para avaliar."

            } else {

                "Adicione os músculos que deseja acompanhar " +
                        "nos três dias após o treino."
            },

            style = MaterialTheme
                .typography.bodySmall,

            color = TextoSecundario
        )

        // ====================================
        // TABELA DE RECUPERAÇÃO
        // ====================================

        if (musculos.isNotEmpty()) {

            Surface(

                modifier = Modifier.fillMaxWidth(),

                shape = FormatoCard,

                color = LilasPrincipal.copy(
                    alpha = 0.45f
                )
            ) {

                Column(
                    modifier = Modifier.padding(10.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    // CABEÇALHO

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            text = "Músculo",

                            modifier = Modifier.weight(1f),

                            style = MaterialTheme
                                .typography.labelMedium,

                            color = RoxoEscuro
                        )

                        dias.forEachIndexed { indice, data ->

                            Column(

                                modifier = Modifier.width(48.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = "D+${indice + 1}",

                                    color = RoxoPrincipal,

                                    fontWeight = FontWeight.Bold,

                                    style = MaterialTheme
                                        .typography.labelMedium
                                )

                                Text(
                                    text = data.format(formato),

                                    color = TextoSecundario,

                                    style = MaterialTheme
                                        .typography.labelSmall
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = LilasBorda
                    )

                    // LINHAS

                    musculos.forEach { musculo ->

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(5.dp)
                        ) {

                            Text(
                                text = musculo,

                                modifier = Modifier.weight(1f),

                                style = MaterialTheme
                                    .typography.bodySmall,

                                color = TextoPrincipal,

                                fontWeight = FontWeight.Medium
                            )

                            dias.forEach { data ->

                                val registro =
                                    registros.firstOrNull {

                                        it.musculo == musculo &&
                                                it.data == data
                                    }

                                CelulaRecuperacao(

                                    registro = registro,

                                    futuro = data.isAfter(hoje),

                                    aoClicar = {

                                        selecao =
                                            SelecaoRecuperacao(
                                                musculo = musculo,
                                                data = data,
                                                registro = registro
                                            )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text =
                    "0 = sem dor   •   — = não registrado",

                color = TextoSecundario,

                style = MaterialTheme
                    .typography.labelSmall
            )
        }

        // ====================================
        // ADICIONAR MÚSCULO
        // ====================================

        OutlinedButton(

            modifier = Modifier.fillMaxWidth(),

            shape = FormatoBotao,

            enabled = !salvando &&
                    dias.any { !it.isAfter(hoje) },

            onClick = {
                selecionarMusculo = true
            }
        ) {

            Icon(
                Icons.Outlined.Add,

                contentDescription = null,

                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.width(6.dp))

            Text("Adicionar músculo")
        }

        if (dias.first().isAfter(hoje)) {

            Text(
                text =
                    "A primeira avaliação estará disponível " +
                            "em ${dias.first().format(formato)}.",

                style = MaterialTheme
                    .typography.bodySmall,

                color = TextoSecundario
            )
        }

        // ====================================
        // OBSERVAÇÕES REGISTRADAS
        // ====================================

        val comNotas = registros.filter {
            !it.nota.isNullOrBlank()
        }

        if (comNotas.isNotEmpty()) {

            Text(
                text = "Minhas anotações",

                color = TextoPrincipal,

                style = MaterialTheme
                    .typography.titleSmall
            )

            comNotas.sortedBy {
                it.data
            }.forEach { registro ->

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    color = LilasPrincipal,

                    shape = FormatoCampo
                ) {

                    Column(
                        modifier = Modifier
                            .clickable {

                                selecao = SelecaoRecuperacao(
                                    musculo = registro.musculo,
                                    data = registro.data,
                                    registro = registro
                                )
                            }
                            .padding(12.dp)
                    ) {

                        Text(
                            text =
                                "${registro.musculo} · " +
                                        "${registro.data.format(formato)} " +
                                        "· ${registro.intensidade}/10",

                            style = MaterialTheme
                                .typography.labelMedium,

                            color = RoxoPrincipal
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = registro.nota.orEmpty(),

                            color = TextoPrincipal,

                            style = MaterialTheme
                                .typography.bodyMedium
                        )
                    }
                }
            }
        }
    }

    // ========================================
    // SELECIONAR MÚSCULO
    // ========================================

    if (selecionarMusculo) {

        SeletorMusculoRecuperacao(

            musculos = biblioteca,

            dias = dias.filter {
                !it.isAfter(hoje)
            },

            aoSelecionar = { musculo, data ->

                val existente =
                    registros.firstOrNull {

                        it.musculo == musculo &&
                                it.data == data
                    }

                selecionarMusculo = false

                selecao = SelecaoRecuperacao(

                    musculo = musculo,

                    data = data,

                    registro = existente
                )
            },

            aoFechar = {
                selecionarMusculo = false
            }
        )
    }

    // ========================================
    // EDITAR AVALIAÇÃO
    // ========================================

    selecao?.let { atual ->

        key(
            atual.musculo,
            atual.data
        ) {

            ModalRecuperacao(

                selecao = atual,

                salvando = salvando,

                aoFechar = {

                    if (!salvando) {
                        selecao = null
                    }
                },

                aoSalvar = { intensidade, nota ->

                    if (!salvando) {

                        salvando = true

                        scope.launch {

                            try {

                                dao.salvar(

                                    RecuperacaoTreino(

                                        sessaoId = sessaoId,

                                        diaTreino = item.dia,

                                        titulo =
                                            item.sessao.tituloFicha
                                                ?: item.modalidade,

                                        data = atual.data,

                                        musculo = atual.musculo,

                                        intensidade = intensidade,

                                        nota = nota
                                    )
                                )

                                selecao = null

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                erro = e.message
                                    ?: "Erro ao salvar avaliação."

                            } finally {

                                salvando = false
                            }
                        }
                    }
                },

                aoExcluir = {

                    val registro = atual.registro

                    if (registro != null && !salvando) {

                        salvando = true

                        scope.launch {

                            try {

                                check(
                                    dao.excluir(registro.id) == 1
                                ) {
                                    "Avaliação não encontrada."
                                }

                                selecao = null

                            } catch (e: CancellationException) {

                                throw e

                            } catch (e: Exception) {

                                erro = e.message
                                    ?: "Erro ao excluir avaliação."

                            } finally {

                                salvando = false
                            }
                        }
                    }
                }
            )
        }
    }

    // ========================================
    // ERRO
    // ========================================

    erro?.let { mensagem ->

        AlertDialog(

            onDismissRequest = {
                erro = null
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
                        erro = null
                    }
                ) {

                    Text("Entendi")
                }
            }
        )
    }
}

// ============================================
// CÉLULA DA TABELA
// ============================================

@Composable
private fun CelulaRecuperacao(
    registro: RecuperacaoTreino?,
    futuro: Boolean,
    aoClicar: () -> Unit
) {

    val cor = registro?.let {
        corDor(it.intensidade)
    }

    Box(

        modifier = Modifier
            .size(48.dp)
            .clip(
                RoundedCornerShape(13.dp)
            )
            .background(
                when {

                    futuro ->
                        LilasBorda.copy(alpha = 0.45f)

                    cor != null ->
                        cor.copy(alpha = 0.15f)

                    else ->
                        FundoCard
                }
            )
            .clickable(
                enabled = !futuro,
                onClick = aoClicar
            ),

        contentAlignment = Alignment.Center
    ) {

        when {

            futuro -> {

                Icon(
                    Icons.Outlined.LockClock,

                    contentDescription = "Dia futuro",

                    tint = TextoSecundario,

                    modifier = Modifier.size(17.dp)
                )
            }

            registro != null -> {

                Text(
                    text = registro.intensidade.toString(),

                    style = MaterialTheme
                        .typography.titleMedium,

                    fontWeight = FontWeight.Bold,

                    color = cor ?: RoxoPrincipal
                )
            }

            else -> {

                Text(
                    text = "—",

                    color = TextoSecundario,

                    style = MaterialTheme
                        .typography.titleMedium
                )
            }
        }
    }
}

// ============================================
// SELETOR DE GRUPOS MUSCULARES
// ============================================

@Composable
private fun SeletorMusculoRecuperacao(
    musculos: List<String>,
    dias: List<LocalDate>,
    aoSelecionar: (String, LocalDate) -> Unit,
    aoFechar: () -> Unit
) {

    var dataSelecionada by remember(dias) {
        mutableStateOf(dias.lastOrNull())
    }

    var pesquisa by remember {
        mutableStateOf("")
    }

    val formato = DateTimeFormatter.ofPattern(
        "dd/MM"
    )

    val filtrados = remember(
        pesquisa,
        musculos
    ) {

        val normalizar: (String) -> String = { texto ->

            java.text.Normalizer.normalize(
                texto,
                java.text.Normalizer.Form.NFD
            )
                .replace(
                    "\\p{Mn}+".toRegex(),
                    ""
                )
                .lowercase()
        }

        musculos.filter {

            normalizar(it).contains(
                normalizar(pesquisa.trim())
            )
        }
    }

    AlertDialog(

        onDismissRequest = aoFechar,

        containerColor = FundoCard,

        shape = FormatoModal,

        title = {
            Text("Adicionar músculo")
        },

        text = {

            Column {

                Text(
                    text = "Dia da avaliação",

                    style = MaterialTheme
                        .typography.titleSmall,

                    color = TextoPrincipal
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    dias.forEach { data ->

                        FilterChip(

                            selected = dataSelecionada == data,

                            onClick = {
                                dataSelecionada = data
                            },

                            label = {

                                Text(
                                    text = data.format(formato),

                                    style = MaterialTheme
                                        .typography.labelMedium
                                )
                            },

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

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(

                    value = pesquisa,

                    onValueChange = {
                        pesquisa = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    placeholder = {
                        Text("Pesquisar músculo...")
                    },

                    leadingIcon = {

                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null
                        )
                    },

                    singleLine = true,

                    shape = FormatoCampo
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    items(
                        items = filtrados,
                        key = { it }
                    ) { musculo ->

                        Surface(

                            modifier = Modifier.fillMaxWidth(),

                            shape = FormatoCampo,

                            color = LilasPrincipal.copy(
                                alpha = 0.55f
                            ),

                            onClick = {

                                dataSelecionada?.let {

                                    aoSelecionar(
                                        musculo,
                                        it
                                    )
                                }
                            }
                        ) {

                            Row(

                                modifier = Modifier.padding(12.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = musculo,

                                    modifier = Modifier.weight(1f),

                                    color = TextoPrincipal
                                )

                                Icon(
                                    Icons.Outlined.Add,

                                    contentDescription = null,

                                    tint = RoxoPrincipal,

                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    if (filtrados.isEmpty()) {

                        item {

                            Text(
                                text = "Nenhum músculo encontrado.",

                                color = TextoSecundario
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = aoFechar
            ) {

                Text("Cancelar")
            }
        }
    )
}

// ============================================
// MODAL DE AVALIAÇÃO
// ============================================

@Composable
private fun ModalRecuperacao(
    selecao: SelecaoRecuperacao,
    salvando: Boolean,
    aoFechar: () -> Unit,
    aoSalvar: (Int, String) -> Unit,
    aoExcluir: () -> Unit
) {

    var intensidade by remember {
        mutableStateOf(
            selecao.registro?.intensidade
        )
    }

    var nota by remember {
        mutableStateOf(
            selecao.registro?.nota.orEmpty()
        )
    }

    var confirmarExclusao by remember {
        mutableStateOf(false)
    }

    val formato = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy"
    )

    val cor = intensidade?.let {
        corDor(it)
    } ?: RoxoPrincipal

    AlertDialog(

        onDismissRequest = aoFechar,

        containerColor = FundoCard,

        shape = FormatoModal,

        icon = {

            Icon(
                Icons.Outlined.MonitorHeart,

                contentDescription = null,

                tint = RoxoPrincipal,

                modifier = Modifier.size(34.dp)
            )
        },

        title = {

            Text(
                text = selecao.musculo,

                color = TextoPrincipal
            )
        },

        text = {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = selecao.data.format(formato),

                    color = TextoSecundario
                )

                Text(
                    text = "Quanto esse músculo doeu?",

                    color = TextoPrincipal,

                    textAlign = TextAlign.Center,

                    style = MaterialTheme
                        .typography.titleMedium
                )

                Surface(

                    color = cor.copy(alpha = 0.12f),

                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(

                        modifier = Modifier.padding(
                            horizontal = 32.dp,
                            vertical = 16.dp
                        ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = intensidade?.let {
                                "$it/10"
                            } ?: "—",

                            style = MaterialTheme
                                .typography.headlineLarge,

                            fontWeight = FontWeight.Bold,

                            color = cor
                        )

                        Text(
                            text = intensidade?.let {
                                descricaoDor(it)
                            } ?: "Não avaliado",

                            color = cor,

                            style = MaterialTheme
                                .typography.bodyMedium
                        )
                    }
                }

                Slider(

                    value = (intensidade ?: 0).toFloat(),

                    onValueChange = {
                        intensidade = it.roundToInt()
                    },

                    valueRange = 0f..10f,

                    steps = 9,

                    enabled = !salvando,

                    colors = SliderDefaults.colors(
                        thumbColor = cor,
                        activeTrackColor = cor,
                        inactiveTrackColor = LilasBorda
                    )
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        "0 · Sem dor",

                        style = MaterialTheme
                            .typography.labelSmall,

                        color = TextoSecundario
                    )

                    Text(
                        "10 · Muito intensa",

                        style = MaterialTheme
                            .typography.labelSmall,

                        color = TextoSecundario
                    )
                }

                OutlinedButton(

                    enabled = !salvando,

                    onClick = {
                        intensidade = 0
                    },

                    modifier = Modifier.fillMaxWidth(),

                    shape = FormatoBotao
                ) {

                    Icon(
                        Icons.Outlined.CheckCircle,

                        contentDescription = null,

                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Não senti dor")
                }

                OutlinedTextField(

                    value = nota,

                    onValueChange = {
                        nota = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Observações")
                    },

                    placeholder = {
                        Text("Como me senti nesse dia?")
                    },

                    minLines = 3,

                    shape = FormatoCampo,

                    enabled = !salvando,

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoxoPrincipal,
                        unfocusedBorderColor = LilasBorda,
                        cursorColor = RoxoPrincipal
                    )
                )

                if (selecao.registro != null) {

                    TextButton(

                        enabled = !salvando,

                        onClick = {
                            confirmarExclusao = true
                        }
                    ) {

                        Icon(
                            Icons.Outlined.DeleteOutline,

                            contentDescription = null,

                            tint = VermelhoErro,

                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            "Excluir avaliação",

                            color = VermelhoErro
                        )
                    }
                }
            }
        },

        confirmButton = {

            Button(

                enabled = intensidade != null &&
                        !salvando,

                onClick = {

                    intensidade?.let {

                        aoSalvar(
                            it,
                            nota
                        )
                    }
                },

                shape = FormatoBotao,

                colors = ButtonDefaults.buttonColors(
                    containerColor = RoxoPrincipal
                )
            ) {

                Text(
                    if (salvando) {
                        "Salvando..."
                    } else {
                        "Salvar"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(

                enabled = !salvando,

                onClick = aoFechar
            ) {

                Text("Cancelar")
            }
        }
    )

    // ========================================
    // CONFIRMAÇÃO DE EXCLUSÃO
    // ========================================

    if (confirmarExclusao) {

        AlertDialog(

            onDismissRequest = {
                confirmarExclusao = false
            },

            containerColor = FundoCard,

            shape = FormatoModal,

            title = {
                Text("Excluir avaliação?")
            },

            text = {

                Text(
                    "Somente a avaliação de " +
                            "${selecao.musculo} do dia " +
                            "${selecao.data.format(formato)} " +
                            "será removida."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        confirmarExclusao = false

                        aoExcluir()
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
                        confirmarExclusao = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}