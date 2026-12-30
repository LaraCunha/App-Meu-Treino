package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.Corrida
import com.example.meutreino.data.local.entity.IntervaloCorrida

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface CorridaDao {

    // ========================================
    // CORRIDAS
    // ========================================

    @Insert
    suspend fun inserirCorrida(
        corrida: Corrida
    ): Long

    @Update
    suspend fun atualizarCorrida(
        corrida: Corrida
    ): Int

    @Query("""
        DELETE FROM corridas
        WHERE id = :id
    """)
    suspend fun excluirCorrida(id: Long): Int

    @Query("""
        SELECT *
        FROM corridas
        WHERE id = :id
    """)
    suspend fun buscarCorridaPorId(id: Long): Corrida?

    @Query("""
        SELECT *
        FROM corridas
        WHERE id = :id
    """)
    fun observarCorrida(id: Long): Flow<Corrida?>

    @Query("""
        SELECT *
        FROM corridas
        WHERE sessaoId = :sessaoId
        ORDER BY id
    """)
    fun listarCorridasDaSessao(
        sessaoId: Long
    ): Flow<List<Corrida>>

    // ========================================
    // HISTÓRICO
    // ========================================

    @Query("""
        SELECT c.*
        FROM corridas c
        INNER JOIN sessoes_treino st
            ON st.id = c.sessaoId
        WHERE st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC, c.id DESC
    """)
    fun listarHistorico(): Flow<List<Corrida>>

    @Query("""
        SELECT c.*
        FROM corridas c
        INNER JOIN sessoes_treino st
            ON st.id = c.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        AND st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC
    """)
    fun listarPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<Corrida>>

    @Query("""
        SELECT c.*
        FROM corridas c
        INNER JOIN sessoes_treino st
            ON st.id = c.sessaoId
        WHERE st.status = 'CONCLUIDO'
        ORDER BY st.dataHoraInicio DESC, c.id DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaCorrida(): Corrida?

    // ========================================
    // INTERVALOS
    // ========================================

    @Insert
    suspend fun inserirIntervalo(
        intervalo: IntervaloCorrida
    ): Long

    @Insert
    suspend fun inserirIntervalos(
        intervalos: List<IntervaloCorrida>
    )

    @Update
    suspend fun atualizarIntervalo(
        intervalo: IntervaloCorrida
    ): Int

    @Query("""
        DELETE FROM intervalos_corrida
        WHERE id = :id
    """)
    suspend fun excluirIntervalo(id: Long): Int

    @Query("""
        DELETE FROM intervalos_corrida
        WHERE corridaId = :corridaId
    """)
    suspend fun removerTodosIntervalos(
        corridaId: Long
    )

    @Query("""
        SELECT *
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        ORDER BY ordem
    """)
    fun listarIntervalos(
        corridaId: Long
    ): Flow<List<IntervaloCorrida>>

    @Query("""
        SELECT *
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        ORDER BY ordem
    """)
    suspend fun buscarIntervalos(
        corridaId: Long
    ): List<IntervaloCorrida>

    // ========================================
    // ESTATÍSTICAS DA CORRIDA
    // ========================================

    @Query("""
        SELECT COALESCE(SUM(duracaoSegundos), 0)
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND concluido = 1
    """)
    fun calcularTempoTotal(
        corridaId: Long
    ): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(duracaoSegundos), 0)
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND tipo = 'CORRIDA'
        AND concluido = 1
    """)
    fun calcularTempoCorrendo(
        corridaId: Long
    ): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(duracaoSegundos), 0)
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND tipo = 'CAMINHADA'
        AND concluido = 1
    """)
    fun calcularTempoCaminhando(
        corridaId: Long
    ): Flow<Long>

    @Query("""
        SELECT MAX(duracaoSegundos)
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND tipo = 'CORRIDA'
        AND concluido = 1
    """)
    fun buscarMaiorIntervaloCorrida(
        corridaId: Long
    ): Flow<Int?>

    @Query("""
        SELECT MAX(velocidadeKmh)
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND concluido = 1
    """)
    fun buscarVelocidadeMaxima(
        corridaId: Long
    ): Flow<Double?>

    @Query("""
        SELECT CASE
            WHEN COUNT(*) = 0 THEN NULL
            WHEN COUNT(velocidadeKmh) < COUNT(*) THEN NULL
            WHEN COUNT(duracaoSegundos) < COUNT(*) THEN NULL
            ELSE SUM(
                velocidadeKmh * duracaoSegundos / 3.6
            )
        END
        FROM intervalos_corrida
        WHERE corridaId = :corridaId
        AND concluido = 1
    """)
    fun calcularDistanciaEstimadaMetros(
        corridaId: Long
    ): Flow<Double?>

    // ========================================
    // CORRIDA COMPLETA
    // ========================================

    @Transaction
    suspend fun inserirCorridaCompleta(
        corrida: Corrida,
        intervalos: List<IntervaloCorrida>
    ): Long {

        val corridaId = inserirCorrida(corrida)

        val lista = intervalos.mapIndexed { index, item ->

            item.copy(
                id = 0,
                corridaId = corridaId,
                ordem = index + 1
            )
        }

        inserirIntervalos(lista)

        return corridaId
    }

    @Transaction
    suspend fun atualizarCorridaCompleta(
        corrida: Corrida,
        intervalos: List<IntervaloCorrida>
    ) {

        check(atualizarCorrida(corrida) == 1) {
            "Corrida não encontrada."
        }

        removerTodosIntervalos(corrida.id)

        val lista = intervalos.mapIndexed { index, item ->

            item.copy(
                id = 0,
                corridaId = corrida.id,
                ordem = index + 1
            )
        }

        inserirIntervalos(lista)
    }

    // ========================================
    // COPIAR PLANEJAMENTO ANTERIOR
    // ========================================

    @Transaction
    suspend fun copiarPlanejamento(
        corridaAnteriorId: Long,
        novaCorridaId: Long
    ) {

        require(corridaAnteriorId != novaCorridaId)

        require(buscarIntervalos(novaCorridaId).isEmpty()) {
            "A nova corrida já possui intervalos."
        }

        val anteriores = buscarIntervalos(
            corridaAnteriorId
        )

        val novos = anteriores.map { item ->

            IntervaloCorrida(
                corridaId = novaCorridaId,
                ordem = item.ordem,
                tipo = item.tipo,

                duracaoPlanejadaSegundos =
                    item.duracaoSegundos
                        ?: item.duracaoPlanejadaSegundos,

                velocidadePlanejadaKmh =
                    item.velocidadeKmh
                        ?: item.velocidadePlanejadaKmh
            )
        }

        inserirIntervalos(novos)
    }
}