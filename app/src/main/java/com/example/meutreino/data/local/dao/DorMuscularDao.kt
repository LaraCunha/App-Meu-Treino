package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.DorMuscular
import com.example.meutreino.data.local.entity.EvolucaoDor

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface DorMuscularDao {

    // ========================================
    // EPISÓDIOS DE DOR
    // ========================================

    @Insert
    suspend fun inserirDor(
        dor: DorMuscular
    ): Long

    @Update
    suspend fun atualizarDor(
        dor: DorMuscular
    ): Int

    @Query("""
        DELETE FROM dores_musculares
        WHERE id = :id
    """)
    suspend fun excluirDor(
        id: Long
    ): Int

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE id = :id
    """)
    suspend fun buscarDorPorId(
        id: Long
    ): DorMuscular?

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE id = :id
    """)
    fun observarDorPorId(
        id: Long
    ): Flow<DorMuscular?>

    // ========================================
    // DORES ATIVAS
    // ========================================

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE dataFim IS NULL
        ORDER BY dataInicio DESC, id DESC
    """)
    fun listarDoresAtivas():
            Flow<List<DorMuscular>>

    @Query("""
        SELECT COUNT(*)
        FROM dores_musculares
        WHERE dataFim IS NULL
    """)
    fun contarDoresAtivas(): Flow<Int>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE grupoMuscularId = :grupoMuscularId
        AND dataFim IS NULL
        ORDER BY dataInicio DESC
    """)
    fun listarDoresAtivasPorMusculo(
        grupoMuscularId: Long
    ): Flow<List<DorMuscular>>

    // ========================================
    // HISTÓRICO DE DORES
    // ========================================

    @Query("""
        SELECT *
        FROM dores_musculares
        ORDER BY dataInicio DESC, id DESC
    """)
    fun listarHistorico():
            Flow<List<DorMuscular>>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE dataFim IS NOT NULL
        ORDER BY dataFim DESC
    """)
    fun listarDoresEncerradas():
            Flow<List<DorMuscular>>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE grupoMuscularId = :grupoMuscularId
        ORDER BY dataInicio DESC
    """)
    fun listarHistoricoPorMusculo(
        grupoMuscularId: Long
    ): Flow<List<DorMuscular>>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE exercicioRealizadoId = :exercicioRealizadoId
        ORDER BY dataInicio DESC
    """)
    fun listarDoresPorExercicio(
        exercicioRealizadoId: Long
    ): Flow<List<DorMuscular>>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE dataInicio <= :fim
        AND (
            dataFim IS NULL
            OR dataFim >= :inicio
        )
        ORDER BY dataInicio DESC
    """)
    fun listarDoresPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<DorMuscular>>

    @Query("""
        SELECT *
        FROM dores_musculares
        WHERE dataInicio <= :data
        AND (
            dataFim IS NULL
            OR dataFim >= :data
        )
        ORDER BY dataInicio DESC
    """)
    fun listarDoresPorData(
        data: LocalDate
    ): Flow<List<DorMuscular>>

    // ========================================
    // ENCERRAMENTO DE EPISÓDIOS
    // ========================================

    @Query("""
        UPDATE dores_musculares
        SET dataFim = :dataFim
        WHERE id = :dorId
    """)
    suspend fun atualizarDataFim(
        dorId: Long,
        dataFim: LocalDate?
    ): Int

    // ========================================
    // EVOLUÇÃO DA DOR
    // ========================================

    @Insert
    suspend fun inserirEvolucao(
        evolucao: EvolucaoDor
    ): Long

    @Update
    suspend fun atualizarEvolucao(
        evolucao: EvolucaoDor
    ): Int

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
        ORDER BY data ASC
    """)
    fun listarEvolucaoDaDor(
        dorId: Long
    ): Flow<List<EvolucaoDor>>

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
        AND data = :data
        LIMIT 1
    """)
    suspend fun buscarEvolucaoPorData(
        dorId: Long,
        data: LocalDate
    ): EvolucaoDor?

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
        ORDER BY data DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaEvolucao(
        dorId: Long
    ): EvolucaoDor?

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
        ORDER BY data DESC
        LIMIT 1
    """)
    fun observarUltimaEvolucao(
        dorId: Long
    ): Flow<EvolucaoDor?>

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE data = :data
        ORDER BY intensidade DESC
    """)
    fun listarEvolucoesDoDia(
        data: LocalDate
    ): Flow<List<EvolucaoDor>>

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE data BETWEEN :inicio AND :fim
        ORDER BY data ASC
    """)
    fun listarEvolucoesPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<EvolucaoDor>>

    // ========================================
    // ESTATÍSTICAS INDIVIDUAIS
    // ========================================

    @Query("""
        SELECT MAX(intensidade)
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
    """)
    fun buscarIntensidadeMaxima(
        dorId: Long
    ): Flow<Int?>

    @Query("""
        SELECT AVG(intensidade)
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
    """)
    fun calcularIntensidadeMedia(
        dorId: Long
    ): Flow<Double?>

    @Query("""
        SELECT *
        FROM evolucao_dor
        WHERE dorMuscularId = :dorId
        ORDER BY intensidade DESC, data ASC
        LIMIT 1
    """)
    fun buscarPicoDor(
        dorId: Long
    ): Flow<EvolucaoDor?>

    @Query("""
        SELECT AVG(
            julianday(dataFim) - julianday(dataInicio)
        )
        FROM dores_musculares
        WHERE grupoMuscularId = :grupoMuscularId
        AND dataFim IS NOT NULL
    """)
    fun calcularDuracaoMediaPorMusculo(
        grupoMuscularId: Long
    ): Flow<Double?>

    @Query("""
        SELECT COUNT(*)
        FROM dores_musculares
        WHERE grupoMuscularId = :grupoMuscularId
        AND dataInicio BETWEEN :inicio AND :fim
    """)
    fun contarEpisodiosPorMusculo(
        grupoMuscularId: Long,
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    // ========================================
    // REGISTRAR NOVO EPISÓDIO
    // ========================================

    @Transaction
    suspend fun registrarNovaDor(
        dor: DorMuscular,
        intensidadeInicial: Int,
        observacoesIniciais: String?
    ): Long {

        require(intensidadeInicial in 1..10) {
            "A intensidade inicial deve estar entre 1 e 10."
        }

        val dorId = inserirDor(
            dor.copy(
                id = 0,
                dataFim = null
            )
        )

        inserirEvolucao(
            EvolucaoDor(
                dorMuscularId = dorId,
                data = dor.dataInicio,
                intensidade = intensidadeInicial,
                observacoes = observacoesIniciais
            )
        )

        return dorId
    }

    // ========================================
    // REGISTRAR EVOLUÇÃO DIÁRIA
    // ========================================

    @Transaction
    suspend fun registrarEvolucao(
        dorId: Long,
        data: LocalDate,
        intensidade: Int,
        observacoes: String?
    ) {

        require(intensidade in 0..10) {
            "A intensidade deve estar entre 0 e 10."
        }

        val dor = requireNotNull(
            buscarDorPorId(dorId)
        ) {
            "Episódio de dor não encontrado."
        }

        require(!data.isBefore(dor.dataInicio)) {
            "A data não pode ser anterior ao início da dor."
        }

        val existente = buscarEvolucaoPorData(
            dorId = dorId,
            data = data
        )

        if (existente != null) {

            atualizarEvolucao(
                existente.copy(
                    intensidade = intensidade,
                    observacoes = observacoes
                )
            )

        } else {

            inserirEvolucao(
                EvolucaoDor(
                    dorMuscularId = dorId,
                    data = data,
                    intensidade = intensidade,
                    observacoes = observacoes
                )
            )
        }

        val ultimaEvolucao = requireNotNull(
            buscarUltimaEvolucao(dorId)
        )

        val dataEncerramento =
            if (ultimaEvolucao.intensidade == 0) {
                ultimaEvolucao.data
            } else {
                null
            }

        atualizarDataFim(
            dorId = dorId,
            dataFim = dataEncerramento
        )
    }

    // ========================================
    // ENCERRAR DOR MANUALMENTE
    // ========================================

    @Transaction
    suspend fun encerrarDor(
        dorId: Long,
        data: LocalDate,
        observacoes: String?
    ) {

        val ultimaEvolucao = buscarUltimaEvolucao(dorId)

        require(
            ultimaEvolucao == null ||
                    !data.isBefore(ultimaEvolucao.data)
        ) {
            "Existem registros posteriores à data informada."
        }

        registrarEvolucao(
            dorId = dorId,
            data = data,
            intensidade = 0,
            observacoes = observacoes
        )
    }
}