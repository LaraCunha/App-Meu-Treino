package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query

import com.example.meutreino.data.local.entity.AvaliacaoTreino
import com.example.meutreino.data.local.entity.Corrida
import com.example.meutreino.data.local.entity.PraticaYoga
import com.example.meutreino.data.local.entity.RegistroRespiratorio
import com.example.meutreino.data.local.entity.SessaoTreino
import com.example.meutreino.data.local.entity.SerieRealizada

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

// ============================================
// MODELO DO HISTÓRICO
// ============================================

data class ItemHistorico(

    @Embedded
    val sessao: SessaoTreino,

    val dia: LocalDate,

    val modalidade: String
)

// ============================================
// DAO DO HISTÓRICO
// ============================================

@Dao
interface HistoricoDao {

    // ========================================
    // HISTÓRICO COMPLETO
    // ========================================

    @Query("""
        SELECT
            s.*,
            d.data AS dia,

            CASE

                WHEN EXISTS (
                    SELECT 1
                    FROM corridas c
                    WHERE c.sessaoId = s.id
                ) THEN 'Corrida'

                WHEN EXISTS (
                    SELECT 1
                    FROM praticas_yoga p
                    WHERE p.sessaoId = s.id
                ) THEN 'Yoga'

                ELSE 'Musculação'

            END AS modalidade

        FROM sessoes_treino s

        INNER JOIN diario d
            ON d.id = s.diarioId

        WHERE s.status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )

        ORDER BY
            d.data DESC,
            s.dataHoraInicio DESC,
            s.id DESC
    """)
    fun listarHistorico(): Flow<List<ItemHistorico>>

    // ========================================
    // AVALIAÇÃO DO TREINO
    // ========================================

    @Query("""
        SELECT *
        FROM avaliacoes_treino
        WHERE sessaoId = :sessaoId
        LIMIT 1
    """)
    suspend fun buscarAvaliacao(
        sessaoId: Long
    ): AvaliacaoTreino?

    // ========================================
    // SÉRIES DA SESSÃO
    // ========================================

    @Query("""
        SELECT sr.*

        FROM series_realizadas sr

        INNER JOIN exercicios_realizados er
            ON er.id = sr.exercicioRealizadoId

        WHERE er.sessaoId = :sessaoId

        ORDER BY
            er.ordemExibicao,
            er.id,
            sr.numeroSerie,
            sr.lado
    """)
    suspend fun buscarSeriesDaSessao(
        sessaoId: Long
    ): List<SerieRealizada>

    // ========================================
    // CORRIDAS
    // ========================================

    @Query("""
        SELECT *
        FROM corridas
        WHERE sessaoId = :sessaoId
        ORDER BY id
    """)
    suspend fun buscarCorridas(
        sessaoId: Long
    ): List<Corrida>

    // ========================================
    // YOGA
    // ========================================

    @Query("""
        SELECT *
        FROM praticas_yoga
        WHERE sessaoId = :sessaoId
        ORDER BY id
    """)
    suspend fun buscarPraticasYoga(
        sessaoId: Long
    ): List<PraticaYoga>

    // ========================================
    // REGISTROS RESPIRATÓRIOS
    // ========================================

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE sessaoId = :sessaoId
        ORDER BY id
    """)
    suspend fun buscarRegistrosRespiratorios(
        sessaoId: Long
    ): List<RegistroRespiratorio>

    // ========================================
    // EXCLUSÃO DE TREINO REALIZADO
    // ========================================

    @Query("""
        DELETE FROM sessoes_treino

        WHERE id = :sessaoId

        AND status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )
    """)
    suspend fun excluirTreinoRealizado(
        sessaoId: Long
    ): Int
}
