package com.example.meutreino.data.repository

import androidx.room.withTransaction

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.local.entity.MedidaCorporal
import com.example.meutreino.data.local.entity.Meta

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

import java.time.DayOfWeek
import java.time.LocalDate

class ProgressoRepository(
    private val database: AppDatabase
) {

    private val medidaDao = database.medidaCorporalDao()
    private val metaDao = database.metaDao()
    private val estatisticaDao = database.estatisticaDao()

    // ========================================
    // MEDIDAS CORPORAIS
    // ========================================

    suspend fun salvarMedida(
        medida: MedidaCorporal
    ): Long {

        require(!medida.data.isAfter(LocalDate.now())) {
            "Não é possível registrar medidas futuras."
        }

        val valores = listOfNotNull(
            medida.pesoKg,
            medida.cinturaCm,
            medida.abdomenCm,
            medida.quadrilCm,
            medida.bracoDireitoCm,
            medida.bracoEsquerdoCm,
            medida.coxaDireitaCm,
            medida.coxaEsquerdaCm,
            medida.panturrilhaDireitaCm,
            medida.panturrilhaEsquerdaCm
        )

        require(valores.isNotEmpty()) {
            "Informe pelo menos uma medida."
        }

        valores.forEach {

            require(it > 0 && it.isFinite()) {
                "As medidas devem ser positivas."
            }
        }

        return medidaDao.salvarMedida(medida)
    }

    suspend fun registrarPeso(
        peso: Double,
        data: LocalDate = LocalDate.now()
    ) {

        require(!data.isAfter(LocalDate.now())) {
            "Data inválida."
        }

        medidaDao.registrarPeso(
            data = data,
            peso = peso
        )
    }

    fun observarMedida(
        data: LocalDate
    ): Flow<MedidaCorporal?> {

        return medidaDao.observarPorData(data)
    }

    fun listarHistoricoMedidas():
            Flow<List<MedidaCorporal>> {

        return medidaDao.listarHistorico()
    }

    fun listarMedidasPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<MedidaCorporal>> {

        return medidaDao.listarPorPeriodo(
            inicio,
            fim
        )
    }

    fun observarUltimaMedida():
            Flow<MedidaCorporal?> {

        return medidaDao.observarUltimaMedida()
    }

    fun listarHistoricoPeso():
            Flow<List<MedidaCorporal>> {

        return medidaDao.listarHistoricoPeso()
    }

    fun observarUltimoPeso(): Flow<Double?> {

        return medidaDao.observarUltimoPeso()
    }

    suspend fun excluirMedida(id: Long) {

        medidaDao.excluirMedida(id)
    }

    // ========================================
    // EVOLUÇÃO DO PESO
    // ========================================

    fun observarEvolucaoPeso(): Flow<ResumoPeso> {

        return combine(
            medidaDao.observarPesoInicial(),
            medidaDao.observarUltimoPeso(),
            medidaDao.observarMenorPeso(),
            medidaDao.observarMaiorPeso()
        ) { inicial, atual, menor, maior ->

            val diferenca =
                if (inicial != null && atual != null) {
                    atual - inicial
                } else {
                    null
                }

            val percentual =
                if (
                    inicial != null &&
                    inicial > 0 &&
                    diferenca != null
                ) {

                    diferenca / inicial * 100.0

                } else {
                    null
                }

            ResumoPeso(
                pesoInicial = inicial,
                pesoAtual = atual,
                menorPeso = menor,
                maiorPeso = maior,
                diferencaKg = diferenca,
                variacaoPercentual = percentual
            )
        }
    }

    // ========================================
    // METAS
    // ========================================

    suspend fun cadastrarMeta(
        meta: Meta
    ): Long {

        validarMeta(meta)

        return metaDao.inserirMeta(
            meta.copy(
                id = 0,
                titulo = meta.titulo.trim(),
                status = "ATIVA",
                dataConclusao = null
            )
        )
    }

    suspend fun atualizarMeta(
        meta: Meta
    ) {

        validarMeta(meta)

        check(metaDao.atualizarMeta(meta) == 1) {
            "Meta não encontrada."
        }
    }

    fun listarMetasAtivas(): Flow<List<Meta>> {

        return metaDao.listarMetasAtivas()
    }

    fun listarTodasMetas(): Flow<List<Meta>> {

        return metaDao.listarTodasMetas()
    }

    fun listarMetasConcluidas(): Flow<List<Meta>> {

        return metaDao.listarMetasConcluidas()
    }

    fun listarMetasPausadas(): Flow<List<Meta>> {

        return metaDao.listarMetasPausadas()
    }

    fun listarMetasPorModalidade(
        modalidade: String
    ): Flow<List<Meta>> {

        return metaDao.listarMetasPorModalidade(
            modalidade
        )
    }

    fun observarMeta(
        id: Long
    ): Flow<Meta?> {

        return metaDao.observarMetaPorId(id)
    }

    suspend fun concluirMeta(
        id: Long,
        data: LocalDate = LocalDate.now()
    ) {

        require(!data.isAfter(LocalDate.now())) {
            "Data de conclusão inválida."
        }

        check(metaDao.concluirMeta(id, data) == 1) {
            "Não foi possível concluir a meta."
        }
    }

    suspend fun pausarMeta(id: Long) {

        metaDao.pausarMeta(id)
    }

    suspend fun reativarMeta(id: Long) {

        metaDao.reativarMeta(id)
    }

    suspend fun arquivarMeta(id: Long) {

        metaDao.arquivarMeta(id)
    }

    suspend fun excluirMeta(id: Long) {

        metaDao.excluirMeta(id)
    }

    // ========================================
    // META SEMANAL
    // ========================================

    suspend fun alterarMetaSemanal(
        dias: Int
    ) {

        require(dias in 1..7) {
            "Escolha de 1 a 7 dias por semana."
        }

        val hoje = LocalDate.now()

        val titulo = if (dias == 1) {
            "Treinar 1 dia por semana"
        } else {
            "Treinar $dias dias por semana"
        }

        database.withTransaction {

            val existente = metaDao.buscarMetaSemanalAtiva(
                hoje
            )

            if (existente == null) {

                metaDao.inserirMeta(
                    Meta(
                        titulo = titulo,
                        tipo = "FREQUENCIA_SEMANAL",
                        modalidade = "GERAL",
                        valorObjetivo = dias.toDouble(),
                        unidade = "dias",
                        dataInicio = hoje.with(DayOfWeek.MONDAY)
                    )
                )

            } else {

                check(
                    metaDao.atualizarMeta(
                        existente.copy(
                            titulo = titulo,
                            valorObjetivo = dias.toDouble(),
                            unidade = "dias",
                            dataLimite = null
                        )
                    ) == 1
                ) {
                    "Não foi possível atualizar a meta semanal."
                }
            }
        }
    }

    fun observarMetaSemanal(
        data: LocalDate = LocalDate.now()
    ): Flow<ResumoMetaSemanal> {

        val inicio = data.with(DayOfWeek.MONDAY)
        val fim = inicio.plusDays(6)

        return combine(

            estatisticaDao.contarDiasTreinados(
                inicio,
                fim
            ),

            metaDao.listarMetasPorTipo(
                "FREQUENCIA_SEMANAL"
            )

        ) { dias, metas ->

            val meta = metas.firstOrNull {

                it.modalidade == "GERAL" &&
                        !it.dataInicio.isAfter(data) &&
                        it.dataLimite?.isBefore(data) != true
            }

            val objetivo = meta?.valorObjetivo
                ?.takeIf {
                    it in 1.0..7.0 && it % 1.0 == 0.0
                }
                ?.toInt()
                ?: 5

            ResumoMetaSemanal(
                diasTreinados = dias,
                objetivo = objetivo,
                inicioSemana = inicio,
                fimSemana = fim
            )
        }
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private fun validarMeta(meta: Meta) {

        require(meta.titulo.isNotBlank()) {
            "Informe o título da meta."
        }

        require(
            meta.valorObjetivo > 0 &&
                    meta.valorObjetivo.isFinite()
        ) {
            "O objetivo deve ser positivo."
        }

        meta.dataLimite?.let {

            require(!it.isBefore(meta.dataInicio)) {
                "A data limite não pode ser anterior ao início."
            }
        }

        if (meta.tipo == "FREQUENCIA_SEMANAL") {

            require(
                meta.valorObjetivo in 1.0..7.0 &&
                        meta.valorObjetivo % 1.0 == 0.0
            ) {
                "A frequência deve estar entre 1 e 7 dias."
            }
        }
    }
}

// ============================================
// MODELOS DE RESULTADO
// ============================================

data class ResumoPeso(
    val pesoInicial: Double?,
    val pesoAtual: Double?,
    val menorPeso: Double?,
    val maiorPeso: Double?,
    val diferencaKg: Double?,
    val variacaoPercentual: Double?
)

data class ResumoMetaSemanal(
    val diasTreinados: Int,
    val objetivo: Int?,
    val inicioSemana: LocalDate,
    val fimSemana: LocalDate
) {

    val progresso: Float
        get() = if (objetivo != null && objetivo > 0) {

            (diasTreinados.toFloat() / objetivo)
                .coerceIn(0f, 1f)

        } else {
            0f
        }

    val metaAtingida: Boolean
        get() = objetivo != null &&
                diasTreinados >= objetivo

    val diasRestantes: Int?
        get() = objetivo?.let {

            (it - diasTreinados).coerceAtLeast(0)
        }
}