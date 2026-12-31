package com.example.meutreino.ui.viewmodel

import android.content.Context

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import androidx.room.withTransaction

import com.example.meutreino.data.local.entity.Corrida
import com.example.meutreino.data.local.entity.IntervaloCorrida
import com.example.meutreino.data.local.entity.RegistroRespiratorio
import com.example.meutreino.data.local.entity.SessaoTreino
import com.example.meutreino.data.repository.ResumoCorrida
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import org.json.JSONArray
import org.json.JSONObject

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.UUID

// ============================================
// TELAS DE CORRIDA
// ============================================

enum class TelaCorrida {
    LISTA,
    FORMULARIO,
    REGISTRO
}

// ============================================
// INTERVALO DO FORMULÁRIO
// ============================================

data class IntervaloFormularioCorrida(

    val id: String = UUID.randomUUID().toString(),

    val tipo: String = "CORRIDA",

    val minutos: String = "",

    val segundos: String = "",

    val velocidade: String = "",

    val realizado: Boolean = false,

    val duracaoPlanejada: Int? = null,

    val velocidadePlanejada: Double? = null

) {

    // ========================================
    // DURAÇÃO TOTAL EM SEGUNDOS
    // ========================================

    fun duracaoTotal(): Int? {

        val min = if (minutos.isBlank()) {
            0
        } else {
            minutos.toIntOrNull() ?: return null
        }

        val seg = if (segundos.isBlank()) {
            0
        } else {
            segundos.toIntOrNull() ?: return null
        }

        if (min !in 0..1440) return null

        if (seg !in 0..59) return null

        val total = min * 60 + seg

        return total.takeIf {
            it in 1..86400
        }
    }

    // ========================================
    // VELOCIDADE
    // ========================================

    fun velocidadeNumerica(): Double? {

        return velocidade
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()
            ?.takeIf {
                it.isFinite() && it >= 0
            }
    }

    // ========================================
    // VALIDAÇÃO DO INTERVALO
    // ========================================

    fun validar() {

        require(
            tipo in setOf(
                "AQUECIMENTO",
                "CAMINHADA",
                "CORRIDA",
                "DESACELERACAO"
            )
        ) {
            "Tipo de intervalo inválido."
        }

        require(duracaoTotal() != null) {
            "Informe uma duração válida. " +
                    "Os segundos devem estar entre 0 e 59."
        }

        if (velocidade.isNotBlank()) {

            require(
                velocidadeNumerica() != null
            ) {
                "Informe uma velocidade válida."
            }
        }
    }

    // ========================================
    // CONVERTER PARA REGISTRO
    // ========================================

    fun paraRegistro(): IntervaloFormularioCorrida {

        return copy(
            realizado = false,

            duracaoPlanejada = duracaoTotal(),

            velocidadePlanejada = velocidadeNumerica()
        )
    }

    // ========================================
    // CONVERTER PARA ENTIDADE DO BANCO
    // ========================================

    fun paraEntidade(
        ordem: Int
    ): IntervaloCorrida {

        return IntervaloCorrida(

            corridaId = 0,

            ordem = ordem,

            tipo = tipo,

            duracaoPlanejadaSegundos =
                duracaoPlanejada,

            velocidadePlanejadaKmh =
                velocidadePlanejada,

            duracaoSegundos = if (realizado) {
                duracaoTotal()
            } else {
                null
            },

            velocidadeKmh = if (realizado) {
                velocidadeNumerica()
            } else {
                null
            },

            concluido = realizado,

            observacoes = null
        )
    }

    // ========================================
    // SALVAR INTERVALO EM JSON
    // ========================================

    fun paraJson(): JSONObject {

        return JSONObject().apply {

            put("tipo", tipo)

            put("minutos", minutos)

            put("segundos", segundos)

            put("velocidade", velocidade)
        }
    }

    // ========================================
    // CARREGAR INTERVALO DO JSON
    // ========================================

    companion object {

        fun deJson(
            json: JSONObject
        ): IntervaloFormularioCorrida {

            return IntervaloFormularioCorrida(

                tipo = json.getString("tipo"),

                minutos = json.optString("minutos"),

                segundos = json.optString("segundos"),

                velocidade = json.optString("velocidade")
            )
        }
    }
}

// ============================================
// FICHA DE CORRIDA
// ============================================

data class FichaCorrida(

    val id: String = UUID.randomUUID().toString(),

    val nome: String,

    val intervalos: List<IntervaloFormularioCorrida>

) {

    // ========================================
    // TEMPO TOTAL DA FICHA
    // ========================================

    fun tempoTotal(): Int {

        return intervalos.sumOf {
            it.duracaoTotal() ?: 0
        }
    }

    // ========================================
    // TEMPO TOTAL CORRENDO
    // ========================================

    fun tempoCorrendo(): Int {

        return intervalos
            .filter {
                it.tipo == "CORRIDA"
            }
            .sumOf {
                it.duracaoTotal() ?: 0
            }
    }

    // ========================================
    // SALVAR FICHA EM JSON
    // ========================================

    fun paraJson(): JSONObject {

        val lista = JSONArray()

        intervalos.forEach {
            lista.put(it.paraJson())
        }

        return JSONObject().apply {

            put("id", id)

            put("nome", nome)

            put("intervalos", lista)
        }
    }

    // ========================================
    // CARREGAR FICHA DO JSON
    // ========================================

    companion object {

        fun deJson(
            json: JSONObject
        ): FichaCorrida {

            val lista = json.getJSONArray("intervalos")

            val intervalos = List(lista.length()) { indice ->

                IntervaloFormularioCorrida.deJson(
                    lista.getJSONObject(indice)
                )
            }

            return FichaCorrida(

                id = json.getString("id"),

                nome = json.getString("nome"),

                intervalos = intervalos
            )
        }
    }
}

// ============================================
// VIEWMODEL DE CORRIDA
// ============================================

class CorridaViewModel(

    private val container: AppContainer,

    context: Context

) : ViewModel() {

    // ========================================
    // ARMAZENAMENTO DAS FICHAS
    // ========================================

    private val preferencias =
        context.applicationContext.getSharedPreferences(
            "fichas_corrida",
            Context.MODE_PRIVATE
        )

    private val formatoData =
        DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT)

    private var falhaCarregamento = false

    // ========================================
    // ESTADOS DA TELA
    // ========================================

    var tela by mutableStateOf(TelaCorrida.LISTA)
        private set

    var fichas by mutableStateOf(
        emptyList<FichaCorrida>()
    )
        private set

    var fichaAtual by mutableStateOf<FichaCorrida?>(null)
        private set

    var nome by mutableStateOf("")

    var intervalos by mutableStateOf(
        emptyList<IntervaloFormularioCorrida>()
    )
        private set

    var salvando by mutableStateOf(false)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var mensagem by mutableStateOf<String?>(null)
        private set

    // ========================================
    // DADOS DO REGISTRO
    // ========================================

    var data by mutableStateOf(
        LocalDate.now().format(formatoData)
    )

    var distanciaKm by mutableStateOf("")

    var esforcoFisico by mutableStateOf<Int?>(null)

    var esforcoRespiratorio by mutableStateOf<Int?>(null)

    var observacoes by mutableStateOf("")

    // ========================================
    // DADOS RESPIRATÓRIOS
    // ========================================

    var registrarRespiracao by mutableStateOf(false)

    var faltaDeAr by mutableStateOf(false)

    var chiado by mutableStateOf(false)

    var tosse by mutableStateOf(false)

    var apertoNoPeito by mutableStateOf(false)

    var usoBombinha by mutableStateOf(false)

    // ========================================
    // HISTÓRICO DE CORRIDAS
    // ========================================

    val historico = container.estatisticaRepository
        .buscarEvolucaoCorrida(
            inicio = LocalDate.of(1900, 1, 1),
            fim = LocalDate.of(9999, 12, 31)
        )
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // ========================================
    // INICIALIZAÇÃO
    // ========================================

    init {
        carregarFichas()
    }

    // ========================================
    // CARREGAR FICHAS
    // ========================================

    private fun carregarFichas() {

        try {

            val conteudo = preferencias.getString(
                "lista",
                null
            )

            if (conteudo == null) {

                fichas = listOf(
                    criarFichaInicial()
                )

                persistirFichas(fichas)

                return
            }

            val json = JSONArray(conteudo)

            fichas = List(json.length()) { indice ->

                FichaCorrida.deJson(
                    json.getJSONObject(indice)
                )
            }

        } catch (e: Exception) {

            erro = "Não foi possível carregar as fichas de corrida."

            falhaCarregamento = true
        }
    }

    // ========================================
    // PERSISTIR FICHAS
    // ========================================

    private fun persistirFichas(
        lista: List<FichaCorrida>
    ) {

        check(!falhaCarregamento) {
            "As fichas não foram carregadas corretamente."
        }

        val json = JSONArray()

        lista.forEach {
            json.put(it.paraJson())
        }

        preferencias.edit()
            .putString("lista", json.toString())
            .apply()

        fichas = lista
    }

    // ========================================
    // FICHA INICIAL DE CORRIDA
    // ========================================

    private fun criarFichaInicial(): FichaCorrida {

        fun etapa(
            tipo: String,
            minutos: Int,
            velocidade: Int
        ): IntervaloFormularioCorrida {

            return IntervaloFormularioCorrida(

                tipo = tipo,

                minutos = minutos.toString(),

                segundos = "0",

                velocidade = velocidade.toString()
            )
        }

        return FichaCorrida(

            nome = "Corrida iniciante",

            intervalos = listOf(

                etapa("AQUECIMENTO", 5, 4),

                etapa("CAMINHADA", 1, 5),

                etapa("CORRIDA", 2, 8),

                etapa("CAMINHADA", 3, 5),

                etapa("CORRIDA", 2, 8),

                etapa("CAMINHADA", 3, 5),

                etapa("CORRIDA", 2, 8),

                etapa("CAMINHADA", 3, 5),

                etapa("DESACELERACAO", 1, 4)
            )
        )
    }

    // ========================================
    // NOVA FICHA
    // ========================================

    fun novaFicha() {

        if (salvando) return

        limparFormulario()

        intervalos = listOf(
            IntervaloFormularioCorrida(
                tipo = "AQUECIMENTO"
            )
        )

        tela = TelaCorrida.FORMULARIO
    }

    // ========================================
    // EDITAR FICHA
    // ========================================

    fun editarFicha(
        ficha: FichaCorrida
    ) {

        if (salvando) return

        limparFormulario()

        fichaAtual = ficha

        nome = ficha.nome

        intervalos = ficha.intervalos

        tela = TelaCorrida.FORMULARIO
    }

    // ========================================
    // DUPLICAR FICHA
    // ========================================

    fun duplicarFicha(
        ficha: FichaCorrida
    ) {

        if (salvando) return

        limparFormulario()

        nome = "${ficha.nome} (cópia)"

        intervalos = ficha.intervalos.map {

            it.copy(
                id = UUID.randomUUID().toString()
            )
        }

        tela = TelaCorrida.FORMULARIO
    }

    // ========================================
    // SALVAR FICHA
    // ========================================

    fun salvarFicha() {

        if (salvando) return

        try {

            require(nome.isNotBlank()) {
                "Informe o nome da ficha."
            }

            require(intervalos.isNotEmpty()) {
                "Adicione pelo menos um intervalo."
            }

            intervalos.forEachIndexed { indice, item ->

                try {

                    item.validar()

                } catch (e: IllegalArgumentException) {

                    error(
                        "Intervalo ${indice + 1}: ${e.message}"
                    )
                }
            }

            require(
                intervalos.sumOf {
                    (it.duracaoTotal() ?: 0).toLong()
                } <= 86400L
            ) {
                "A duração total deve ser de até 24 horas."
            }

            val atual = fichaAtual

            val ficha = FichaCorrida(

                id = atual?.id
                    ?: UUID.randomUUID().toString(),

                nome = nome.trim(),

                intervalos = intervalos
            )

            val novasFichas = if (atual == null) {

                fichas + ficha

            } else {

                fichas.map {
                    if (it.id == atual.id) {
                        ficha
                    } else {
                        it
                    }
                }
            }

            persistirFichas(novasFichas)

            mensagem = if (atual == null) {
                "Ficha de corrida criada!"
            } else {
                "Ficha de corrida atualizada!"
            }

            voltar()

        } catch (e: Exception) {

            erro = e.message
                ?: "Erro ao salvar ficha."
        }
    }

    // ========================================
    // EXCLUIR FICHA
    // ========================================

    fun excluirFicha(
        ficha: FichaCorrida
    ) {

        if (salvando) return

        try {

            persistirFichas(
                fichas.filterNot {
                    it.id == ficha.id
                }
            )

            mensagem =
                "Ficha excluída! Histórico preservado."

        } catch (e: Exception) {

            erro = e.message
                ?: "Erro ao excluir ficha."
        }
    }

    // ========================================
    // ADICIONAR INTERVALO
    // ========================================

    fun adicionarIntervalo(
        tipo: String
    ) {

        if (salvando) return

        intervalos = intervalos +
                IntervaloFormularioCorrida(

                    tipo = tipo,

                    realizado =
                        tela == TelaCorrida.REGISTRO
                )
    }

    // ========================================
    // ATUALIZAR INTERVALO
    // ========================================

    fun atualizarIntervalo(
        item: IntervaloFormularioCorrida
    ) {

        if (salvando) return

        intervalos = intervalos.map {

            if (it.id == item.id) {
                item
            } else {
                it
            }
        }
    }

    // ========================================
    // REMOVER INTERVALO
    // ========================================

    fun removerIntervalo(
        id: String
    ) {

        if (salvando) return

        intervalos = intervalos.filterNot {
            it.id == id
        }
    }

    // ========================================
    // DUPLICAR INTERVALO
    // ========================================

    fun duplicarIntervalo(
        indice: Int
    ) {

        if (salvando) return

        val original = intervalos.getOrNull(indice)
            ?: return

        val copia = original.copy(
            id = UUID.randomUUID().toString()
        )

        intervalos = intervalos
            .toMutableList()
            .apply {
                add(indice + 1, copia)
            }
    }

    // ========================================
    // REORDENAR INTERVALOS
    // ========================================

    fun moverIntervalo(
        indice: Int,
        direcao: Int
    ) {

        if (salvando) return

        val destino = indice + direcao

        if (indice !in intervalos.indices) return

        if (destino !in intervalos.indices) return

        intervalos = intervalos
            .toMutableList()
            .apply {

                val item = removeAt(indice)

                add(destino, item)
            }
    }

    // ========================================
    // REGISTRAR CORRIDA DE UMA FICHA
    // ========================================

    fun registrarCorrida(
        ficha: FichaCorrida
    ) {

        if (salvando) return

        limparFormulario()

        fichaAtual = ficha

        nome = ficha.nome

        intervalos = ficha.intervalos.map {
            it.paraRegistro()
        }

        tela = TelaCorrida.REGISTRO
    }

    // ========================================
    // CORRIDA LIVRE
    // ========================================

    fun corridaLivre() {

        if (salvando) return

        limparFormulario()

        nome = "Corrida livre"

        intervalos = listOf(

            IntervaloFormularioCorrida(
                tipo = "CORRIDA",
                realizado = true
            )
        )

        tela = TelaCorrida.REGISTRO
    }

    // ========================================
    // MARCAR TODOS OS INTERVALOS
    // ========================================

    fun marcarTodos(
        realizado: Boolean
    ) {

        if (salvando) return

        intervalos = intervalos.map {

            it.copy(
                realizado = realizado
            )
        }
    }

    // ========================================
    // CONVERTER DISTÂNCIA PARA METROS
    // ========================================

    private fun distanciaMetros(): Double? {

        if (distanciaKm.isBlank()) return null

        val km = distanciaKm
            .trim()
            .replace(",", ".")
            .toDoubleOrNull()

        require(
            km != null &&
                    km.isFinite() &&
                    km > 0 &&
                    (km * 1000).isFinite()
        ) {
            "Informe uma distância válida em quilômetros."
        }

        return km * 1000
    }

    // ========================================
    // CALCULAR RESUMO DA CORRIDA
    // ========================================

    fun calcularResumo(): ResumoCorrida {

        val lista = intervalos.mapIndexed { indice, item ->

            item.paraEntidade(indice + 1)
        }

        val metros = runCatching {
            distanciaMetros()
        }.getOrNull()

        return container.atividadeRepository
            .calcularResumoCorrida(

                corrida = Corrida(
                    sessaoId = 0,
                    distanciaMetros = metros
                ),

                intervalos = lista
            )
    }

    // ========================================
    // SALVAR CORRIDA REALIZADA
    // ========================================

    fun salvarCorrida(
        incompleta: Boolean
    ) {

        if (salvando) return

        salvando = true

        erro = null

        viewModelScope.launch {

            try {

                // VALIDAR DATA

                val dataRegistro = runCatching {

                    LocalDate.parse(
                        data.trim(),
                        formatoData
                    )

                }.getOrNull()

                require(dataRegistro != null) {
                    "Informe uma data válida no formato dd/mm/aaaa."
                }

                require(!dataRegistro.isAfter(LocalDate.now())) {
                    "Não é possível registrar uma corrida futura."
                }

                // VALIDAR INTERVALOS REALIZADOS

                require(intervalos.any { it.realizado }) {
                    "Marque pelo menos um intervalo realizado."
                }

                if (!incompleta) {

                    require(intervalos.all { it.realizado }) {
                        "Existem intervalos pendentes."
                    }
                }

                intervalos.forEachIndexed { indice, item ->

                    if (item.realizado) {

                        try {

                            item.validar()

                        } catch (e: IllegalArgumentException) {

                            error(
                                "Intervalo ${indice + 1}: ${e.message}"
                            )
                        }
                    }
                }

                // VALIDAR DURAÇÃO TOTAL

                val totalSegundos = intervalos
                    .filter { it.realizado }
                    .sumOf {
                        (it.duracaoTotal() ?: 0).toLong()
                    }

                require(totalSegundos in 1L..86400L) {
                    "Revise a duração total da corrida."
                }

                // CALCULAR DISTÂNCIA

                val distanciaInformada = distanciaMetros()

                val resumo = calcularResumo()

                val distanciaFinal =
                    distanciaInformada
                        ?: resumo.distanciaMetros

                // PREPARAR INTERVALOS

                val lista = intervalos.mapIndexed { indice, item ->

                    item.paraEntidade(indice + 1)
                }

                // PREPARAR DADOS DA CORRIDA

                val tituloRegistro =
                    nome.trim().ifBlank {
                        "Corrida livre"
                    }

                val fisico = esforcoFisico

                val respiratorio = esforcoRespiratorio

                val textoObservacoes =
                    observacoes.trim().ifBlank { null }

                // PREPARAR DADOS RESPIRATÓRIOS

                val avaliarRespiracao = registrarRespiracao

                val sintomas = RegistroRespiratorio(

                    diarioId = 0,

                    momento = "DURANTE",

                    faltaDeAr = faltaDeAr,

                    chiado = chiado,

                    tosse = tosse,

                    apertoNoPeito = apertoNoPeito,

                    usoBombinha = usoBombinha
                )

                // DURAÇÃO EM MINUTOS PARA A SESSÃO

                val duracaoMinutos =
                    ((totalSegundos + 30L) / 60L)
                        .toInt()
                        .coerceAtLeast(1)

                // SALVAR NO BANCO DE DADOS

                val banco = container.database

                banco.withTransaction {

                    val treinoDao = banco.treinoDao()

                    val diarioId =
                        treinoDao.obterOuCriarDiario(
                            dataRegistro
                        )

                    // CRIAR SESSÃO

                    val sessaoId = treinoDao.inserirSessao(

                        SessaoTreino(

                            diarioId = diarioId,

                            fichaId = null,

                            nomeFicha = "Corrida",

                            tituloFicha = tituloRegistro,

                            dataHoraInicio =
                                LocalDateTime.of(
                                    dataRegistro,
                                    LocalTime.now()
                                ),

                            status = "EM_ANDAMENTO"
                        )
                    )

                    // CADASTRAR CORRIDA E INTERVALOS

                    container.atividadeRepository
                        .cadastrarCorrida(

                            corrida = Corrida(

                                sessaoId = sessaoId,

                                modalidade = "ESTEIRA",

                                distanciaMetros =
                                    distanciaFinal,

                                esforcoFisico = fisico,

                                esforcoRespiratorio =
                                    respiratorio,

                                observacoes =
                                    textoObservacoes
                            ),

                            intervalos = lista
                        )

                    // REGISTRAR SINTOMAS RESPIRATÓRIOS

                    if (avaliarRespiracao) {

                        container.saudeRepository
                            .salvarRegistroRespiratorio(

                                sintomas.copy(

                                    diarioId = diarioId,

                                    sessaoId = sessaoId
                                )
                            )
                    }

                    // FINALIZAR SESSÃO

                    if (incompleta) {

                        container.treinoRepository
                            .finalizarTreinoIncompleto(

                                sessaoId = sessaoId,

                                duracaoMinutos = duracaoMinutos,

                                motivo = "Corrida incompleta"
                            )

                    } else {

                        container.treinoRepository
                            .finalizarTreino(

                                sessaoId = sessaoId,

                                duracaoMinutos = duracaoMinutos
                            )
                    }
                }

                // CONFIRMAÇÃO

                mensagem = if (incompleta) {
                    "Corrida incompleta registrada!"
                } else {
                    "Corrida registrada com sucesso!"
                }

                limparFormulario()

                tela = TelaCorrida.LISTA

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível registrar a corrida."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // VOLTAR PARA A LISTA
    // ========================================

    fun voltar() {

        if (salvando) return

        limparFormulario()

        tela = TelaCorrida.LISTA
    }

    // ========================================
    // LIMPAR ERRO
    // ========================================

    fun limparErro() {
        erro = null
    }

    // ========================================
    // LIMPAR MENSAGEM
    // ========================================

    fun limparMensagem() {
        mensagem = null
    }

    // ========================================
    // LIMPAR FORMULÁRIO
    // ========================================

    private fun limparFormulario() {

        fichaAtual = null

        nome = ""

        intervalos = emptyList()

        data = LocalDate.now().format(formatoData)

        distanciaKm = ""

        esforcoFisico = null

        esforcoRespiratorio = null

        observacoes = ""

        registrarRespiracao = false

        faltaDeAr = false

        chiado = false

        tosse = false

        apertoNoPeito = false

        usoBombinha = false

        erro = null
    }
}