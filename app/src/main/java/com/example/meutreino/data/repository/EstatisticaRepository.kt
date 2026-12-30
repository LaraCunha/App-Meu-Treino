package com.example.meutreino.data.repository

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.local.dao.*

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

import java.time.LocalDate

class EstatisticaRepository(
    database: AppDatabase
) {

    private val dao = database.estatisticaDao()

    private val respiratorioDao =
        database.respiratorioDao()

    // ========================================
    // RESUMO GERAL
    // ========================================

    fun observarResumoGeral(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<ResumoGeral> {

        validarPeriodo(inicio, fim)

        return combine(

            dao.contarDiasTreinados(inicio, fim),

            dao.contarTreinosConcluidos(inicio, fim),

            dao.calcularTempoTotalTreinado(inicio, fim),

            dao.calcularDuracaoMedia(inicio, fim),

            dao.contarSeriesEfetivas(inicio, fim)

        ) { dias, treinos, tempo, media, series ->

            ResumoGeral(
                diasTreinados = dias,
                treinosConcluidos = treinos,
                tempoTotalMinutos = tempo,
                duracaoMediaMinutos = media,
                seriesEfetivas = series
            )
        }
    }

    fun buscarFrequenciaDiaria(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<FrequenciaDia>> {

        validarPeriodo(inicio, fim)

        return dao.buscarFrequenciaDiaria(
            inicio,
            fim
        )
    }

    // ========================================
    // MUSCULAÇÃO
    // ========================================

    fun buscarEvolucaoExercicio(
        exercicioId: Long,
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoExercicio>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoExercicio(
            exercicioId,
            inicio,
            fim
        )
    }

    fun listarRecordesCarga():
            Flow<List<RecordeExercicio>> {

        return dao.listarRecordesCarga()
    }

    fun buscarEstatisticasMusculares(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaMusculo>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEstatisticasMusculares(
            inicio,
            fim
        )
    }

    fun contarRepeticoes(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Long> {

        validarPeriodo(inicio, fim)

        return dao.contarRepeticoes(
            inicio,
            fim
        )
    }

    // ========================================
    // EVOLUÇÃO DE CARGA
    // ========================================

    fun observarProgressoExercicio(
        exercicioId: Long,
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<ResumoExercicio> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoExercicio(
            exercicioId,
            inicio,
            fim
        ).map { registros ->

            val tipoCargaAtual =
                registros.lastOrNull()?.tipoCarga

            val compativeis = registros.filter {
                it.tipoCarga == tipoCargaAtual
            }

            val cargas = compativeis.mapNotNull {
                it.cargaMaxima
            }

            val esforcos = compativeis.mapNotNull {
                it.esforco
            }

            val inicial = cargas.firstOrNull()
            val atual = cargas.lastOrNull()
            val maxima = cargas.maxOrNull()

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

            ResumoExercicio(
                quantidadeExecucoes = compativeis.size,
                cargaInicial = inicial,
                cargaAtual = atual,
                cargaMaxima = maxima,
                diferencaKg = diferenca,
                variacaoPercentual = percentual,
                esforcoMedio =
                    if (esforcos.isNotEmpty()) {
                        esforcos.average()
                    } else {
                        null
                    }
            )
        }
    }

    // ========================================
    // CORRIDA
    // ========================================

    fun buscarEvolucaoCorrida(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoCorrida>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoCorrida(
            inicio,
            fim
        )
    }

    fun observarResumoCorridas(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<ResumoCorridasPeriodo> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoCorrida(
            inicio,
            fim
        ).map { corridas ->

            val distancias = corridas.mapNotNull {
                it.distanciaMetros
            }

            val fisicos = corridas.mapNotNull {
                it.esforcoFisico
            }

            val respiratorios = corridas.mapNotNull {
                it.esforcoRespiratorio
            }

            ResumoCorridasPeriodo(

                quantidadeCorridas = corridas.size,

                tempoTotalSegundos = corridas.sumOf {
                    it.tempoTotal
                },

                tempoCorrendoSegundos = corridas.sumOf {
                    it.tempoCorrendo
                },

                distanciaRegistradaMetros =
                    if (distancias.isNotEmpty()) {
                        distancias.sum()
                    } else {
                        null
                    },

                corridasComDistancia = distancias.size,

                maiorIntervaloSegundos =
                    corridas.mapNotNull {
                        it.maiorIntervalo
                    }.maxOrNull(),

                esforcoFisicoMedio =
                    if (fisicos.isNotEmpty()) {
                        fisicos.average()
                    } else {
                        null
                    },

                esforcoRespiratorioMedio =
                    if (respiratorios.isNotEmpty()) {
                        respiratorios.average()
                    } else {
                        null
                    }
            )
        }
    }

    // ========================================
    // YOGA
    // ========================================

    fun buscarEvolucaoYoga(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoYoga>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoYoga(
            inicio,
            fim
        )
    }

    fun observarResumoYoga(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<ResumoYogaPeriodo> {

        validarPeriodo(inicio, fim)

        return dao.buscarEvolucaoYoga(
            inicio,
            fim
        ).map { praticas ->

            val flexibilidade = praticas.mapNotNull {
                it.flexibilidade
            }

            val equilibrio = praticas.mapNotNull {
                it.equilibrio
            }

            val concentracao = praticas.mapNotNull {
                it.concentracao
            }

            val relaxamento = praticas.mapNotNull {
                it.relaxamento
            }

            ResumoYogaPeriodo(

                quantidadePraticas = praticas.size,

                tempoTotalMinutos = praticas.sumOf {
                    it.duracaoMinutos ?: 0
                },

                totalSaudacoes = praticas.sumOf {
                    it.totalSaudacoes
                },

                totalPosturas = praticas.sumOf {
                    it.posturasConcluidas
                },

                flexibilidadeMedia =
                    mediaOuNulo(flexibilidade),

                equilibrioMedio =
                    mediaOuNulo(equilibrio),

                concentracaoMedia =
                    mediaOuNulo(concentracao),

                relaxamentoMedio =
                    mediaOuNulo(relaxamento)
            )
        }
    }

    // ========================================
    // DORES MUSCULARES
    // ========================================

    fun buscarEstatisticasDor(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaDor>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEstatisticasDor(
            inicio,
            fim
        )
    }

    // ========================================
    // SAÚDE E DESEMPENHO
    // ========================================

    fun buscarSaudeDesempenho(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaSaudeTreino>> {

        validarPeriodo(inicio, fim)

        return dao.buscarSaudeDesempenho(
            inicio,
            fim
        )
    }

    fun buscarEstatisticasRespiratorias(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaRespiratoria>> {

        validarPeriodo(inicio, fim)

        return dao.buscarEstatisticasRespiratorias(
            inicio,
            fim
        )
    }

    // ========================================
    // RESUMO RESPIRATÓRIO
    // ========================================

    fun observarResumoRespiratorio(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<ResumoRespiratorio> {

        validarPeriodo(inicio, fim)

        return combine(

            respiratorioDao.contarDiasComSintomas(
                inicio,
                fim
            ),

            respiratorioDao.contarDiasUsoBombinha(
                inicio,
                fim
            ),

            respiratorioDao.calcularMediaRecuperacao(
                inicio,
                fim
            ),

            respiratorioDao.calcularMediaIntensidade(
                inicio,
                fim
            ),

            dao.buscarEstatisticasRespiratorias(
                inicio,
                fim
            )

        ) { sintomas, bombinha, recuperacao, intensidade, registros ->

            ResumoRespiratorio(

                diasComRegistro = registros.size,

                diasComSintomas = sintomas,

                diasComUsoBombinha = bombinha,

                recuperacaoMediaMinutos = recuperacao,

                intensidadeMedia = intensidade,

                diasComAvaliacaoSintomas =
                    registros.count {
                        it.teveSintomas != null
                    }
            )
        }
    }

    // ========================================
    // FUNÇÕES AUXILIARES
    // ========================================

    private fun validarPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ) {

        require(!fim.isBefore(inicio)) {
            "A data final deve ser igual ou posterior à inicial."
        }
    }

    private fun mediaOuNulo(
        valores: List<Int>
    ): Double? {

        return if (valores.isNotEmpty()) {

            valores.average()

        } else {
            null
        }
    }
}

// ============================================
// MODELOS DE RESULTADO
// ============================================

data class ResumoGeral(
    val diasTreinados: Int,
    val treinosConcluidos: Int,
    val tempoTotalMinutos: Long,
    val duracaoMediaMinutos: Double?,
    val seriesEfetivas: Int
)

data class ResumoExercicio(
    val quantidadeExecucoes: Int,
    val cargaInicial: Double?,
    val cargaAtual: Double?,
    val cargaMaxima: Double?,
    val diferencaKg: Double?,
    val variacaoPercentual: Double?,
    val esforcoMedio: Double?
)

data class ResumoCorridasPeriodo(
    val quantidadeCorridas: Int,
    val tempoTotalSegundos: Long,
    val tempoCorrendoSegundos: Long,
    val distanciaRegistradaMetros: Double?,
    val corridasComDistancia: Int,
    val maiorIntervaloSegundos: Int?,
    val esforcoFisicoMedio: Double?,
    val esforcoRespiratorioMedio: Double?
)

data class ResumoYogaPeriodo(
    val quantidadePraticas: Int,
    val tempoTotalMinutos: Int,
    val totalSaudacoes: Long,
    val totalPosturas: Int,
    val flexibilidadeMedia: Double?,
    val equilibrioMedio: Double?,
    val concentracaoMedia: Double?,
    val relaxamentoMedio: Double?
)

data class ResumoRespiratorio(
    val diasComRegistro: Int,
    val diasComSintomas: Int,
    val diasComUsoBombinha: Int,
    val recuperacaoMediaMinutos: Double?,
    val intensidadeMedia: Double?,
    val diasComAvaliacaoSintomas: Int
)