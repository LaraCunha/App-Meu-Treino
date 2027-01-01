package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Query

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

// ============================================
// SÉRIES EFETIVAMENTE REALIZADAS
// ============================================

data class SerieEstatistica(

    val dia: LocalDate,

    val sessao: Long,

    val exercicio: Long,

    val nome: String,

    val tipo: String,

    val kg: Double?,

    val reps: Int?
)

// ============================================
// POSTURAS DE YOGA
// ============================================

data class PosturaEstatistica(

    val dia: LocalDate,

    val pratica: Long,

    val nome: String,

    val dificuldade: Int?,

    val desconforto: Int?
)


data class IntervaloRecordeCorrida(
    val corridaId: Long,
    val ordem: Int,
    val tipo: String,
    val concluido: Boolean,
    val duracaoSegundos: Int?,
    val velocidadeKmh: Double?
)

// ============================================
// DAO
// ============================================

@Dao
interface PainelEstatisticaDao {

    // ========================================
    // MUSCULAÇÃO
    // ========================================

    @Query("""
        SELECT

            d.data AS dia,

            e.sessaoId AS sessao,

            e.exercicioId AS exercicio,

            e.nomeExercicio AS nome,

            e.tipoCarga AS tipo,

            s.cargaKg AS kg,

            s.repeticoes AS reps

        FROM series_realizadas s

        INNER JOIN exercicios_realizados e
            ON e.id = s.exercicioRealizadoId

        INNER JOIN sessoes_treino t
            ON t.id = e.sessaoId

        INNER JOIN diario d
            ON d.id = t.diarioId

        WHERE t.status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )

        AND s.concluida = 1

        AND s.tipoSerie = 'EFETIVA'

        AND d.data BETWEEN :inicio AND :fim

        ORDER BY
            d.data,
            t.id,
            s.id
    """)
    fun listarSeries(

        inicio: LocalDate,

        fim: LocalDate

    ): Flow<List<SerieEstatistica>>

    // ========================================
    // YOGA
    // ========================================

    @Query("""
        SELECT

            d.data AS dia,

            p.id AS pratica,

            y.nomePostura AS nome,

            y.dificuldade AS dificuldade,

            y.desconforto AS desconforto

        FROM posturas_yoga y

        INNER JOIN praticas_yoga p
            ON p.id = y.praticaYogaId

        INNER JOIN sessoes_treino t
            ON t.id = p.sessaoId

        INNER JOIN diario d
            ON d.id = t.diarioId

        WHERE t.status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )

        AND y.concluida = 1

        AND d.data BETWEEN :inicio AND :fim

        ORDER BY
            d.data,
            p.id,
            y.ordem
    """)
    fun listarPosturas(

        inicio: LocalDate,

        fim: LocalDate

    ): Flow<List<PosturaEstatistica>>

    // ========================================
    // INTERVALOS PARA RECORDES DE CORRIDA
    // ========================================

    @Query("""
        SELECT
            i.corridaId,
            i.ordem,
            i.tipo,
            i.concluido,
            i.duracaoSegundos,
            i.velocidadeKmh
        FROM intervalos_corrida i
        INNER JOIN corridas c
            ON c.id = i.corridaId
        INNER JOIN sessoes_treino t
            ON t.id = c.sessaoId
        INNER JOIN diario d
            ON d.id = t.diarioId
        WHERE t.status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )
        AND d.data BETWEEN :inicio AND :fim
        ORDER BY i.corridaId, i.ordem
    """)
    fun listarIntervalosRecordes(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<IntervaloRecordeCorrida>>
}