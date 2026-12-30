package com.example.meutreino.data.repository

import androidx.room.withTransaction

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.local.entity.*

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

import java.time.LocalDate

class AtividadeRepository(
    private val database: AppDatabase
) {

    private val corridaDao = database.corridaDao()
    private val yogaDao = database.yogaDao()

    // ========================================
    // CORRIDA
    // ========================================

    suspend fun cadastrarCorrida(
        corrida: Corrida,
        intervalos: List<IntervaloCorrida>
    ): Long {

        validarCorrida(corrida)

        intervalos.forEach {
            validarIntervalo(it)
        }

        return corridaDao.inserirCorridaCompleta(
            corrida = corrida.copy(id = 0),
            intervalos = intervalos
        )
    }

    suspend fun atualizarCorrida(
        corrida: Corrida,
        intervalos: List<IntervaloCorrida>
    ) {

        validarCorrida(corrida)

        intervalos.forEach {
            validarIntervalo(it)
        }

        corridaDao.atualizarCorridaCompleta(
            corrida,
            intervalos
        )
    }

    suspend fun buscarCorrida(
        id: Long
    ): Corrida? {

        return corridaDao.buscarCorridaPorId(id)
    }

    fun observarCorrida(
        id: Long
    ): Flow<Corrida?> {

        return corridaDao.observarCorrida(id)
    }

    fun listarCorridasDaSessao(
        sessaoId: Long
    ): Flow<List<Corrida>> {

        return corridaDao.listarCorridasDaSessao(
            sessaoId
        )
    }

    fun listarHistoricoCorridas():
            Flow<List<Corrida>> {

        return corridaDao.listarHistorico()
    }

    fun listarCorridasPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<Corrida>> {

        return corridaDao.listarPorPeriodo(
            inicio,
            fim
        )
    }

    suspend fun buscarUltimaCorrida(): Corrida? {

        return corridaDao.buscarUltimaCorrida()
    }

    suspend fun excluirCorrida(id: Long) {

        corridaDao.excluirCorrida(id)
    }

    // ========================================
    // INTERVALOS
    // ========================================

    fun listarIntervalos(
        corridaId: Long
    ): Flow<List<IntervaloCorrida>> {

        return corridaDao.listarIntervalos(corridaId)
    }

    suspend fun atualizarIntervalo(
        intervalo: IntervaloCorrida
    ) {

        validarIntervalo(intervalo)

        check(
            corridaDao.atualizarIntervalo(intervalo) == 1
        ) {
            "Intervalo não encontrado."
        }
    }

    suspend fun copiarCorridaAnterior(
        novaCorridaId: Long
    ) {

        database.withTransaction {

            val anterior = requireNotNull(
                corridaDao.buscarUltimaCorrida()
            ) {
                "Nenhuma corrida anterior encontrada."
            }

            corridaDao.copiarPlanejamento(
                corridaAnteriorId = anterior.id,
                novaCorridaId = novaCorridaId
            )
        }
    }

    // ========================================
    // RESUMO DA CORRIDA
    // ========================================

    fun observarResumoCorrida(
        corridaId: Long
    ): Flow<ResumoCorrida> {

        return combine(
            corridaDao.observarCorrida(corridaId),
            corridaDao.listarIntervalos(corridaId)
        ) { corrida, intervalos ->

            calcularResumoCorrida(
                corrida = corrida,
                intervalos = intervalos
            )
        }
    }

    fun calcularResumoCorrida(
        corrida: Corrida?,
        intervalos: List<IntervaloCorrida>
    ): ResumoCorrida {

        val ordenados = intervalos.sortedBy { it.ordem }

        var tempoTotal = 0
        var tempoCorrendo = 0
        var tempoCaminhando = 0
        var tempoAquecimento = 0
        var tempoDesaceleracao = 0

        var corridaContinuaAtual = 0
        var maiorCorridaContinua = 0

        var distanciaEstimada = 0.0

        var dadosCompletos = true

        val realizados = ordenados.filter {
            it.concluido
        }

        ordenados.forEach { intervalo ->

            if (!intervalo.concluido) {

                corridaContinuaAtual = 0

                return@forEach
            }

            val duracao = intervalo.duracaoSegundos

            if (duracao == null) {

                dadosCompletos = false
                corridaContinuaAtual = 0

                return@forEach
            }

            tempoTotal += duracao

            when (intervalo.tipo) {

                "CORRIDA" -> {

                    tempoCorrendo += duracao

                    corridaContinuaAtual += duracao

                    maiorCorridaContinua = maxOf(
                        maiorCorridaContinua,
                        corridaContinuaAtual
                    )
                }

                "CAMINHADA" -> {

                    tempoCaminhando += duracao
                    corridaContinuaAtual = 0
                }

                "AQUECIMENTO" -> {

                    tempoAquecimento += duracao
                    corridaContinuaAtual = 0
                }

                "DESACELERACAO" -> {

                    tempoDesaceleracao += duracao
                    corridaContinuaAtual = 0
                }

                else -> {
                    corridaContinuaAtual = 0
                }
            }

            val velocidade = intervalo.velocidadeKmh

            if (velocidade != null) {

                distanciaEstimada +=
                    velocidade * duracao / 3.6

            } else {

                dadosCompletos = false
            }
        }

        val distanciaCalculada =
            if (dadosCompletos && realizados.isNotEmpty()) {
                distanciaEstimada
            } else {
                null
            }

        val distanciaFinal =
            corrida?.distanciaMetros ?: distanciaCalculada

        val velocidadeMedia =
            if (tempoTotal > 0 && distanciaFinal != null) {

                distanciaFinal / tempoTotal * 3.6

            } else {
                null
            }

        val paceSegundosKm =
            if (
                tempoTotal > 0 &&
                distanciaFinal != null &&
                distanciaFinal > 0
            ) {

                tempoTotal / (distanciaFinal / 1000.0)

            } else {
                null
            }

        val percentualCorrendo =
            if (tempoTotal > 0) {

                tempoCorrendo.toDouble() /
                        tempoTotal * 100.0

            } else {
                0.0
            }

        return ResumoCorrida(
            tempoTotalSegundos = tempoTotal,
            tempoCorrendoSegundos = tempoCorrendo,
            tempoCaminhandoSegundos = tempoCaminhando,
            tempoAquecimentoSegundos = tempoAquecimento,
            tempoDesaceleracaoSegundos = tempoDesaceleracao,
            maiorCorridaContinuaSegundos = maiorCorridaContinua,
            distanciaMetros = distanciaFinal,
            velocidadeMediaKmh = velocidadeMedia,
            velocidadeMaximaKmh = realizados
                .mapNotNull { it.velocidadeKmh }
                .maxOrNull(),
            paceSegundosKm = paceSegundosKm,
            percentualCorrendo = percentualCorrendo
        )
    }

    // ========================================
    // YOGA
    // ========================================

    suspend fun cadastrarPraticaYoga(
        pratica: PraticaYoga,
        posturas: List<PosturaYoga>
    ): Long {

        validarPraticaYoga(pratica)

        posturas.forEach {
            validarPostura(it)
        }

        return yogaDao.inserirPraticaCompleta(
            pratica = pratica.copy(id = 0),
            posturas = posturas
        )
    }

    suspend fun atualizarPraticaYoga(
        pratica: PraticaYoga,
        posturas: List<PosturaYoga>
    ) {

        validarPraticaYoga(pratica)

        posturas.forEach {
            validarPostura(it)
        }

        yogaDao.atualizarPraticaCompleta(
            pratica,
            posturas
        )
    }

    suspend fun buscarPraticaYoga(
        id: Long
    ): PraticaYoga? {

        return yogaDao.buscarPraticaPorId(id)
    }

    fun observarPraticaYoga(
        id: Long
    ): Flow<PraticaYoga?> {

        return yogaDao.observarPratica(id)
    }

    fun listarHistoricoYoga():
            Flow<List<PraticaYoga>> {

        return yogaDao.listarHistorico()
    }

    fun listarYogaPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<PraticaYoga>> {

        return yogaDao.listarPorPeriodo(
            inicio,
            fim
        )
    }

    fun listarPraticasDaSessao(
        sessaoId: Long
    ): Flow<List<PraticaYoga>> {

        return yogaDao.listarPraticasDaSessao(
            sessaoId
        )
    }

    suspend fun excluirPraticaYoga(id: Long) {

        yogaDao.excluirPratica(id)
    }

    // ========================================
    // POSTURAS DE YOGA
    // ========================================

    fun listarPosturas(
        praticaId: Long
    ): Flow<List<PosturaYoga>> {

        return yogaDao.listarPosturas(praticaId)
    }

    suspend fun atualizarPostura(
        postura: PosturaYoga
    ) {

        validarPostura(postura)

        check(
            yogaDao.atualizarPostura(postura) == 1
        ) {
            "Postura não encontrada."
        }
    }

    fun listarHistoricoPostura(
        exercicioId: Long
    ): Flow<List<PosturaYoga>> {

        return yogaDao.listarHistoricoPostura(
            exercicioId
        )
    }

    suspend fun copiarPraticaAnterior(
        novaPraticaId: Long
    ) {

        database.withTransaction {

            val anterior = requireNotNull(
                yogaDao.buscarUltimaPratica()
            ) {
                "Nenhuma prática anterior encontrada."
            }

            yogaDao.copiarSequencia(
                praticaAnteriorId = anterior.id,
                novaPraticaId = novaPraticaId
            )
        }
    }

    // ========================================
    // RESUMO DE YOGA
    // ========================================

    fun observarResumoYoga(
        praticaId: Long
    ): Flow<ResumoYoga> {

        return yogaDao.listarPosturas(
            praticaId
        ).map { posturas ->

            val concluidas = posturas.filter {
                it.concluida
            }

            val saudacoes = concluidas.filter {
                it.categoria == "SAUDACAO"
            }

            val dificuldades = concluidas.mapNotNull {
                it.dificuldade
            }

            ResumoYoga(
                totalPosturas = posturas.size,

                posturasConcluidas = concluidas.size,

                totalSaudacoes = saudacoes.sumOf {
                    it.repeticoesRealizadas ?: 0
                },

                posturasAdaptadas = concluidas.count {
                    it.adaptada == true
                },

                dificuldadeMedia =
                    if (dificuldades.isNotEmpty()) {
                        dificuldades.average()
                    } else {
                        null
                    }
            )
        }
    }

    // ========================================
    // VALIDAÇÕES DE CORRIDA
    // ========================================

    private fun validarCorrida(
        corrida: Corrida
    ) {

        require(
            corrida.modalidade in setOf(
                "ESTEIRA",
                "CORRIDA_EXTERNA",
                "CAMINHADA"
            )
        ) {
            "Modalidade de corrida inválida."
        }

        validarEscala(corrida.esforcoFisico)
        validarEscala(corrida.esforcoRespiratorio)

        corrida.distanciaMetros?.let {

            require(it >= 0 && it.isFinite()) {
                "Distância inválida."
            }
        }
    }

    private fun validarIntervalo(
        intervalo: IntervaloCorrida
    ) {

        require(
            intervalo.tipo in setOf(
                "AQUECIMENTO",
                "CAMINHADA",
                "CORRIDA",
                "DESACELERACAO"
            )
        ) {
            "Tipo de intervalo inválido."
        }

        listOfNotNull(
            intervalo.duracaoSegundos,
            intervalo.duracaoPlanejadaSegundos
        ).forEach {

            require(it > 0) {
                "A duração deve ser positiva."
            }
        }

        listOfNotNull(
            intervalo.velocidadeKmh,
            intervalo.velocidadePlanejadaKmh
        ).forEach {

            require(it >= 0 && it.isFinite()) {
                "Velocidade inválida."
            }
        }

        if (intervalo.concluido) {

            require(intervalo.duracaoSegundos != null) {
                "Informe a duração realizada."
            }
        }
    }

    // ========================================
    // VALIDAÇÕES DE YOGA
    // ========================================

    private fun validarPraticaYoga(
        pratica: PraticaYoga
    ) {

        validarEscala(pratica.esforcoFisico)
        validarEscala(pratica.esforcoRespiratorio)
        validarEscala(pratica.flexibilidadePercebida)
        validarEscala(pratica.equilibrioPercebido)
        validarEscala(pratica.concentracao)
        validarEscala(pratica.relaxamento)

        pratica.duracaoMinutos?.let {

            require(it > 0) {
                "Duração inválida."
            }
        }
    }

    private fun validarPostura(
        postura: PosturaYoga
    ) {

        require(postura.nomePostura.isNotBlank()) {
            "Informe o nome da postura."
        }

        validarEscala(postura.dificuldade)
        validarEscala(postura.desconforto)

        listOfNotNull(
            postura.repeticoesPlanejadas,
            postura.repeticoesRealizadas,
            postura.respiracoesPlanejadas,
            postura.respiracoesRealizadas,
            postura.duracaoSegundos
        ).forEach {

            require(it >= 0) {
                "Os valores não podem ser negativos."
            }
        }
    }

    private fun validarEscala(valor: Int?) {

        require(valor == null || valor in 0..10) {
            "O valor deve estar entre 0 e 10."
        }
    }
}

// ============================================
// MODELOS DE RESULTADO
// ============================================

data class ResumoCorrida(
    val tempoTotalSegundos: Int,
    val tempoCorrendoSegundos: Int,
    val tempoCaminhandoSegundos: Int,
    val tempoAquecimentoSegundos: Int,
    val tempoDesaceleracaoSegundos: Int,
    val maiorCorridaContinuaSegundos: Int,
    val distanciaMetros: Double?,
    val velocidadeMediaKmh: Double?,
    val velocidadeMaximaKmh: Double?,
    val paceSegundosKm: Double?,
    val percentualCorrendo: Double
)

data class ResumoYoga(
    val totalPosturas: Int,
    val posturasConcluidas: Int,
    val totalSaudacoes: Int,
    val posturasAdaptadas: Int,
    val dificuldadeMedia: Double?
)