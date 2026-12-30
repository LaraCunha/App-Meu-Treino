package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.Diario
import com.example.meutreino.data.local.entity.AvaliacaoTreino

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface DiarioDao {

    // ========================================
    // DIÁRIO PESSOAL
    // ========================================

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirDiario(
        diario: Diario
    ): Long

    @Update
    suspend fun atualizarDiario(
        diario: Diario
    ): Int

    @Query("""
        SELECT *
        FROM diario
        WHERE id = :id
    """)
    suspend fun buscarDiarioPorId(
        id: Long
    ): Diario?

    @Query("""
        SELECT *
        FROM diario
        WHERE data = :data
        LIMIT 1
    """)
    suspend fun buscarDiarioPorData(
        data: LocalDate
    ): Diario?

    @Query("""
        SELECT *
        FROM diario
        WHERE data = :data
        LIMIT 1
    """)
    fun observarDiarioPorData(
        data: LocalDate
    ): Flow<Diario?>

    @Query("""
        SELECT *
        FROM diario
        ORDER BY data DESC
    """)
    fun listarDiarios(): Flow<List<Diario>>

    @Query("""
        SELECT *
        FROM diario
        WHERE data BETWEEN :inicio AND :fim
        ORDER BY data DESC
    """)
    fun listarDiariosPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<Diario>>

    // ========================================
    // CRIAR OU RECUPERAR DIÁRIO
    // ========================================

    @Transaction
    suspend fun obterOuCriarDiario(
        data: LocalDate
    ): Diario {

        val existente = buscarDiarioPorData(data)

        if (existente != null) {
            return existente
        }

        inserirDiario(
            Diario(data = data)
        )

        return requireNotNull(
            buscarDiarioPorData(data)
        ) {
            "Não foi possível criar o diário."
        }
    }

    // ========================================
    // HUMOR E DISPOSIÇÃO
    // ========================================

    @Query("""
        UPDATE diario
        SET humor = :humor,
            motivacao = :motivacao,
            disposicao = :disposicao,
            cansaco = :cansaco,
            estresse = :estresse
        WHERE id = :diarioId
    """)
    suspend fun atualizarCondicoesPessoais(
        diarioId: Long,
        humor: Int?,
        motivacao: Int?,
        disposicao: Int?,
        cansaco: Int?,
        estresse: Int?
    ): Int

    // ========================================
    // SONO
    // ========================================

    @Query("""
        UPDATE diario
        SET sonoMinutos = :sonoMinutos,
            qualidadeSono = :qualidadeSono
        WHERE id = :diarioId
    """)
    suspend fun atualizarSono(
        diarioId: Long,
        sonoMinutos: Int?,
        qualidadeSono: Int?
    ): Int

    // ========================================
    // SAÚDE E CICLO MENSTRUAL
    // ========================================

    @Query("""
        UPDATE diario
        SET estadoSaude = :estadoSaude,
            faseCiclo = :faseCiclo
        WHERE id = :diarioId
    """)
    suspend fun atualizarSaude(
        diarioId: Long,
        estadoSaude: String?,
        faseCiclo: String?
    ): Int

    @Query("""
        SELECT *
        FROM diario
        WHERE estadoSaude = :estadoSaude
        ORDER BY data DESC
    """)
    fun listarPorEstadoSaude(
        estadoSaude: String
    ): Flow<List<Diario>>

    @Query("""
        SELECT *
        FROM diario
        WHERE faseCiclo = :faseCiclo
        ORDER BY data DESC
    """)
    fun listarPorFaseCiclo(
        faseCiclo: String
    ): Flow<List<Diario>>

    // ========================================
    // DESCANSO E FALTAS
    // ========================================

    @Query("""
        UPDATE diario
        SET motivoDescanso = :motivo,
            observacoesDescanso = :observacoes
        WHERE id = :diarioId
    """)
    suspend fun atualizarDescanso(
        diarioId: Long,
        motivo: String?,
        observacoes: String?
    ): Int

    @Query("""
        SELECT *
        FROM diario
        WHERE motivoDescanso IS NOT NULL
        ORDER BY data DESC
    """)
    fun listarDiasDescanso(): Flow<List<Diario>>

    @Query("""
        SELECT *
        FROM diario
        WHERE motivoDescanso IS NOT NULL
        AND data BETWEEN :inicio AND :fim
        ORDER BY data DESC
    """)
    fun listarDescansosPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<Diario>>

    // ========================================
    // AVALIAÇÕES DOS TREINOS
    // ========================================

    @Insert
    suspend fun inserirAvaliacao(
        avaliacao: AvaliacaoTreino
    ): Long

    @Update
    suspend fun atualizarAvaliacao(
        avaliacao: AvaliacaoTreino
    ): Int

    @Query("""
        SELECT *
        FROM avaliacoes_treino
        WHERE sessaoId = :sessaoId
        LIMIT 1
    """)
    suspend fun buscarAvaliacaoDaSessao(
        sessaoId: Long
    ): AvaliacaoTreino?

    @Query("""
        SELECT *
        FROM avaliacoes_treino
        WHERE sessaoId = :sessaoId
        LIMIT 1
    """)
    fun observarAvaliacaoDaSessao(
        sessaoId: Long
    ): Flow<AvaliacaoTreino?>

    @Query("""
        SELECT av.*
        FROM avaliacoes_treino av
        INNER JOIN sessoes_treino st
            ON st.id = av.sessaoId
        WHERE st.diarioId = :diarioId
        ORDER BY st.dataHoraInicio DESC
    """)
    fun listarAvaliacoesDoDia(
        diarioId: Long
    ): Flow<List<AvaliacaoTreino>>

    @Query("""
        SELECT av.*
        FROM avaliacoes_treino av
        INNER JOIN sessoes_treino st
            ON st.id = av.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        ORDER BY st.dataHoraInicio DESC
    """)
    fun listarAvaliacoesPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<AvaliacaoTreino>>

    // ========================================
    // SALVAR AVALIAÇÃO
    // ========================================

    @Transaction
    suspend fun salvarAvaliacao(
        avaliacao: AvaliacaoTreino
    ): Long {

        val existente = buscarAvaliacaoDaSessao(
            avaliacao.sessaoId
        )

        return if (existente != null) {

            atualizarAvaliacao(
                avaliacao.copy(id = existente.id)
            )

            existente.id

        } else {

            inserirAvaliacao(
                avaliacao.copy(id = 0)
            )
        }
    }

    @Query("""
        DELETE FROM avaliacoes_treino
        WHERE sessaoId = :sessaoId
    """)
    suspend fun excluirAvaliacao(
        sessaoId: Long
    ): Int
}