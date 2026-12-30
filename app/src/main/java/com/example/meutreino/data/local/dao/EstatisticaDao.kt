package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Query

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

// ========================================
// RESULTADOS DAS CONSULTAS ESTATÍSTICAS
// ========================================

data class FrequenciaDia(
    val data: LocalDate,
    val quantidadeTreinos: Int
)

data class EvolucaoExercicio(
    val data: LocalDate,
    val exercicioRealizadoId: Long,
    val nomeExercicio: String,
    val tipoCarga: String,
    val cargaMaxima: Double?,
    val totalRepeticoes: Long?,
    val quantidadeSeries: Int,
    val esforco: Int?
)

data class EstatisticaMusculo(
    val grupoMuscularId: Long,
    val nome: String,
    val quantidadeSeries: Int,
    val diasTreinados: Int
)

data class EvolucaoCorrida(
    val corridaId: Long,
    val data: LocalDate,
    val tempoTotal: Long,
    val tempoCorrendo: Long,
    val maiorIntervalo: Int?,
    val distanciaMetros: Double?,
    val esforcoFisico: Int?,
    val esforcoRespiratorio: Int?
)

data class EvolucaoYoga(
    val praticaId: Long,
    val data: LocalDate,
    val duracaoMinutos: Int?,
    val flexibilidade: Int?,
    val equilibrio: Int?,
    val concentracao: Int?,
    val relaxamento: Int?,
    val posturasConcluidas: Int,
    val totalSaudacoes: Long
)

data class EstatisticaDor(
    val grupoMuscularId: Long,
    val nome: String,
    val quantidadeEpisodios: Int,
    val episodiosEncerrados: Int,
    val duracaoMediaDias: Double?,
    val intensidadeMaxima: Int?
)

data class EstatisticaSaudeTreino(
    val sessaoId: Long,
    val data: LocalDate,
    val nomeFicha: String?,
    val sonoMinutos: Int?,
    val qualidadeSono: Int?,
    val disposicao: Int?,
    val cansaco: Int?,
    val estresse: Int?,
    val estadoSaude: String?,
    val faseCiclo: String?,
    val esforcoFisico: Int?,
    val esforcoRespiratorio: Int?,
    val satisfacao: Int?
)

data class EstatisticaRespiratoria(
    val data: LocalDate,
    val quantidadeRegistros: Int,
    val intensidadeMaxima: Int?,
    val teveSintomas: Int?,
    val usoBombinha: Int?
)

data class RecordeExercicio(
    val exercicioId: Long,
    val nome: String,
    val tipoCarga: String,
    val cargaMaxima: Double
)

// ========================================
// DAO DE ESTATÍSTICAS
// ========================================

@Dao
interface EstatisticaDao {

    // ========================================
    // FREQUÊNCIA GERAL
    // ========================================

    @Query("""
        SELECT COUNT(DISTINCT st.diarioId)
        FROM sessoes_treino st
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE st.status = 'CONCLUIDO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun contarDiasTreinados(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    @Query("""
        SELECT COUNT(*)
        FROM sessoes_treino st
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE st.status = 'CONCLUIDO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun contarTreinosConcluidos(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(st.duracaoMinutos), 0)
        FROM sessoes_treino st
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE st.status = 'CONCLUIDO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun calcularTempoTotalTreinado(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Long>

    @Query("""
        SELECT AVG(st.duracaoMinutos)
        FROM sessoes_treino st
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE st.status = 'CONCLUIDO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun calcularDuracaoMedia(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Double?>

    @Query("""
        SELECT
            d.data AS data,
            COUNT(st.id) AS quantidadeTreinos
        FROM sessoes_treino st
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE st.status = 'CONCLUIDO'
        AND d.data BETWEEN :inicio AND :fim
        GROUP BY d.data
        ORDER BY d.data ASC
    """)
    fun buscarFrequenciaDiaria(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<FrequenciaDia>>

    // ========================================
    // MUSCULAÇÃO
    // ========================================

    @Query("""
        SELECT
            d.data AS data,
            er.id AS exercicioRealizadoId,
            er.nomeExercicio AS nomeExercicio,
            er.tipoCarga AS tipoCarga,
            MAX(sr.cargaKg) AS cargaMaxima,
            SUM(sr.repeticoes) AS totalRepeticoes,
            COUNT(sr.id) AS quantidadeSeries,
            er.esforco AS esforco
        FROM exercicios_realizados er
        INNER JOIN series_realizadas sr
            ON sr.exercicioRealizadoId = er.id
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE er.exercicioId = :exercicioId
        AND sr.concluida = 1
        AND sr.tipoSerie = 'EFETIVA'
        AND st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim
        GROUP BY er.id, d.data,
                 er.nomeExercicio, er.tipoCarga, er.esforco
        ORDER BY d.data ASC, er.id ASC
    """)
    fun buscarEvolucaoExercicio(
        exercicioId: Long,
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoExercicio>>

    @Query("""
        SELECT
            er.exercicioId AS exercicioId,
            e.nome AS nome,
            er.tipoCarga AS tipoCarga,
            MAX(sr.cargaKg) AS cargaMaxima
        FROM exercicios_realizados er
        INNER JOIN exercicios e
            ON e.id = er.exercicioId
        INNER JOIN series_realizadas sr
            ON sr.exercicioRealizadoId = er.id
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        WHERE sr.concluida = 1
        AND sr.tipoSerie = 'EFETIVA'
        AND sr.cargaKg IS NOT NULL
        AND st.status != 'EM_ANDAMENTO'
        GROUP BY er.exercicioId, e.nome, er.tipoCarga
        ORDER BY e.nome
    """)
    fun listarRecordesCarga():
            Flow<List<RecordeExercicio>>

    @Query("""
        SELECT
            gm.id AS grupoMuscularId,
            gm.nome AS nome,
            COUNT(sr.id) AS quantidadeSeries,
            COUNT(DISTINCT d.id) AS diasTreinados
        FROM grupos_musculares gm
        INNER JOIN exercicio_musculos em
            ON em.grupoMuscularId = gm.id
        INNER JOIN exercicios_realizados er
            ON er.exercicioId = em.exercicioId
        INNER JOIN series_realizadas sr
            ON sr.exercicioRealizadoId = er.id
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE sr.concluida = 1
        AND sr.tipoSerie = 'EFETIVA'
        AND em.principal = 1
        AND st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim
        GROUP BY gm.id, gm.nome
        ORDER BY quantidadeSeries DESC
    """)
    fun buscarEstatisticasMusculares(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaMusculo>>

    @Query("""
        SELECT COUNT(sr.id)
        FROM series_realizadas sr
        INNER JOIN exercicios_realizados er
            ON er.id = sr.exercicioRealizadoId
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE sr.concluida = 1
        AND sr.tipoSerie = 'EFETIVA'
        AND st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun contarSeriesEfetivas(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    @Query("""
        SELECT COALESCE(SUM(sr.repeticoes), 0)
        FROM series_realizadas sr
        INNER JOIN exercicios_realizados er
            ON er.id = sr.exercicioRealizadoId
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE sr.concluida = 1
        AND sr.tipoSerie = 'EFETIVA'
        AND st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun contarRepeticoes(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Long>

    // ========================================
    // CORRIDA
    // ========================================

    @Query("""
        SELECT
            c.id AS corridaId,
            d.data AS data,

            COALESCE(
                SUM(ic.duracaoSegundos), 0
            ) AS tempoTotal,

            COALESCE(
                SUM(
                    CASE
                        WHEN ic.tipo = 'CORRIDA'
                        THEN ic.duracaoSegundos
                        ELSE 0
                    END
                ), 0
            ) AS tempoCorrendo,

            MAX(
                CASE
                    WHEN ic.tipo = 'CORRIDA'
                    THEN ic.duracaoSegundos
                END
            ) AS maiorIntervalo,

            c.distanciaMetros AS distanciaMetros,
            c.esforcoFisico AS esforcoFisico,
            c.esforcoRespiratorio AS esforcoRespiratorio

        FROM corridas c

        INNER JOIN sessoes_treino st
            ON st.id = c.sessaoId

        INNER JOIN diario d
            ON d.id = st.diarioId

        LEFT JOIN intervalos_corrida ic
            ON ic.corridaId = c.id
            AND ic.concluido = 1

        WHERE st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim

        GROUP BY c.id, d.data, c.distanciaMetros,
                 c.esforcoFisico, c.esforcoRespiratorio

        ORDER BY d.data ASC, c.id ASC
    """)
    fun buscarEvolucaoCorrida(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoCorrida>>

    // ========================================
    // YOGA
    // ========================================

    @Query("""
        SELECT
            p.id AS praticaId,
            d.data AS data,
            p.duracaoMinutos AS duracaoMinutos,
            p.flexibilidadePercebida AS flexibilidade,
            p.equilibrioPercebido AS equilibrio,
            p.concentracao AS concentracao,
            p.relaxamento AS relaxamento,

            COUNT(py.id) AS posturasConcluidas,

            COALESCE(
                SUM(
                    CASE
                        WHEN py.categoria = 'SAUDACAO'
                        THEN py.repeticoesRealizadas
                        ELSE 0
                    END
                ), 0
            ) AS totalSaudacoes

        FROM praticas_yoga p

        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId

        INNER JOIN diario d
            ON d.id = st.diarioId

        LEFT JOIN posturas_yoga py
            ON py.praticaYogaId = p.id
            AND py.concluida = 1

        WHERE st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim

        GROUP BY p.id, d.data, p.duracaoMinutos,
                 p.flexibilidadePercebida,
                 p.equilibrioPercebido,
                 p.concentracao, p.relaxamento

        ORDER BY d.data ASC, p.id ASC
    """)
    fun buscarEvolucaoYoga(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoYoga>>

    // ========================================
    // DORES MUSCULARES
    // ========================================

    @Query("""
        SELECT
            gm.id AS grupoMuscularId,
            gm.nome AS nome,

            COUNT(dm.id) AS quantidadeEpisodios,

            COUNT(dm.dataFim) AS episodiosEncerrados,

            AVG(
                julianday(dm.dataFim)
                - julianday(dm.dataInicio)
            ) AS duracaoMediaDias,

            MAX(
                (
                    SELECT MAX(ed.intensidade)
                    FROM evolucao_dor ed
                    WHERE ed.dorMuscularId = dm.id
                )
            ) AS intensidadeMaxima

        FROM dores_musculares dm

        INNER JOIN grupos_musculares gm
            ON gm.id = dm.grupoMuscularId

        WHERE dm.dataInicio BETWEEN :inicio AND :fim

        GROUP BY gm.id, gm.nome

        ORDER BY quantidadeEpisodios DESC
    """)
    fun buscarEstatisticasDor(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaDor>>

    // ========================================
    // SAÚDE E DESEMPENHO
    // ========================================

    @Query("""
        SELECT
            st.id AS sessaoId,
            d.data AS data,
            st.nomeFicha AS nomeFicha,

            d.sonoMinutos AS sonoMinutos,
            d.qualidadeSono AS qualidadeSono,
            d.disposicao AS disposicao,
            d.cansaco AS cansaco,
            d.estresse AS estresse,
            d.estadoSaude AS estadoSaude,
            d.faseCiclo AS faseCiclo,

            av.esforcoFisico AS esforcoFisico,
            av.esforcoRespiratorio AS esforcoRespiratorio,
            av.satisfacao AS satisfacao

        FROM sessoes_treino st

        INNER JOIN diario d
            ON d.id = st.diarioId

        LEFT JOIN avaliacoes_treino av
            ON av.sessaoId = st.id

        WHERE st.status != 'EM_ANDAMENTO'
        AND d.data BETWEEN :inicio AND :fim

        ORDER BY d.data ASC, st.id ASC
    """)
    fun buscarSaudeDesempenho(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaSaudeTreino>>

    // ========================================
    // SAÚDE RESPIRATÓRIA
    // ========================================

    @Query("""
        SELECT
            d.data AS data,

            COUNT(r.id) AS quantidadeRegistros,

            MAX(r.intensidadeSintomas)
                AS intensidadeMaxima,

            MAX(
                CASE
                    WHEN r.faltaDeAr = 1
                      OR r.chiado = 1
                      OR r.tosse = 1
                      OR r.apertoNoPeito = 1
                      OR r.intensidadeSintomas > 0
                    THEN 1

                    WHEN r.faltaDeAr = 0
                     AND r.chiado = 0
                     AND r.tosse = 0
                     AND r.apertoNoPeito = 0
                    THEN 0

                    ELSE NULL
                END
            ) AS teveSintomas,

            MAX(r.usoBombinha) AS usoBombinha

        FROM registros_respiratorios r

        INNER JOIN diario d
            ON d.id = r.diarioId

        WHERE d.data BETWEEN :inicio AND :fim

        GROUP BY d.id, d.data

        ORDER BY d.data ASC
    """)
    fun buscarEstatisticasRespiratorias(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EstatisticaRespiratoria>>
}