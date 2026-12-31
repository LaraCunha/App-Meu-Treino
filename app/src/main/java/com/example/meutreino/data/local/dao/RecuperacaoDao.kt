package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.RecuperacaoTreino

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface RecuperacaoDao {

    // ========================================
    // CONSULTAS
    // ========================================

    @Query("""
        SELECT *
        FROM recuperacao_treino
        WHERE sessaoId = :sessaoId
        ORDER BY musculo, data
    """)
    fun listarPorTreino(
        sessaoId: Long
    ): Flow<List<RecuperacaoTreino>>

    @Query("""
        SELECT *
        FROM recuperacao_treino
        ORDER BY data DESC, musculo
    """)
    fun listarHistorico():
            Flow<List<RecuperacaoTreino>>

    @Query("""
        SELECT *
        FROM recuperacao_treino
        WHERE sessaoId IS NULL
        ORDER BY data DESC, musculo
    """)
    fun listarSemTreino():
            Flow<List<RecuperacaoTreino>>

    @Query("""
        SELECT *
        FROM recuperacao_treino
        WHERE data = :data
        ORDER BY intensidade DESC, musculo
    """)
    fun listarPorData(
        data: LocalDate
    ): Flow<List<RecuperacaoTreino>>

    @Query("""
        SELECT *
        FROM recuperacao_treino
        WHERE musculo = :musculo
        ORDER BY data DESC
    """)
    fun listarPorMusculo(
        musculo: String
    ): Flow<List<RecuperacaoTreino>>

    @Query("""
        SELECT *
        FROM recuperacao_treino

        WHERE sessaoId = :sessaoId
        AND data = :data
        AND musculo = :musculo

        LIMIT 1
    """)
    suspend fun buscarRegistro(
        sessaoId: Long,
        data: LocalDate,
        musculo: String
    ): RecuperacaoTreino?

    // ========================================
    // MÚSCULOS TRABALHADOS
    // ========================================

    @Query("""
        SELECT DISTINCT g.nome

        FROM exercicios_realizados e

        INNER JOIN exercicio_musculos m
            ON m.exercicioId = e.exercicioId

        INNER JOIN grupos_musculares g
            ON g.id = m.grupoMuscularId

        WHERE e.sessaoId = :sessaoId

        AND (
            e.concluido = 1

            OR EXISTS (

                SELECT 1
                FROM series_realizadas s

                WHERE s.exercicioRealizadoId = e.id
                AND s.concluida = 1
            )
        )

        ORDER BY g.nome
    """)
    fun listarMusculosTrabalhados(
        sessaoId: Long
    ): Flow<List<String>>

    // ========================================
    // BIBLIOTECA DE MÚSCULOS
    // ========================================

    @Query("""
        SELECT nome
        FROM grupos_musculares
        ORDER BY regiao, nome
    """)
    fun listarMusculosDisponiveis():
            Flow<List<String>>

    // ========================================
    // VALIDAR TREINO
    // ========================================

    @Query("""
        SELECT d.data

        FROM sessoes_treino s

        INNER JOIN diario d
            ON d.id = s.diarioId

        WHERE s.id = :sessaoId

        AND s.status IN (
            'CONCLUIDO',
            'INCOMPLETO',
            'INTERROMPIDO'
        )

        LIMIT 1
    """)
    suspend fun buscarDataTreino(
        sessaoId: Long
    ): LocalDate?

    // ========================================
    // INSERÇÃO E ATUALIZAÇÃO
    // ========================================

    @Insert
    suspend fun inserir(
        registro: RecuperacaoTreino
    ): Long

    @Update
    suspend fun atualizar(
        registro: RecuperacaoTreino
    ): Int

    // ========================================
    // SALVAR AVALIAÇÃO MUSCULAR
    // ========================================

    @Transaction
    suspend fun salvar(
        registro: RecuperacaoTreino
    ) {

        val sessaoId = requireNotNull(
            registro.sessaoId
        ) {
            "Treino inválido."
        }

        val diaTreino = requireNotNull(
            buscarDataTreino(sessaoId)
        ) {
            "Treino não encontrado ou ainda em andamento."
        }

        require(
            registro.intensidade in 0..10
        ) {
            "A intensidade deve estar entre 0 e 10."
        }

        require(
            registro.musculo.isNotBlank()
        ) {
            "Selecione um grupo muscular."
        }

        require(
            !registro.data.isAfter(LocalDate.now())
        ) {
            "Não é possível registrar uma data futura."
        }

        require(
            registro.data in
                    diaTreino.plusDays(1)..diaTreino.plusDays(3)
        ) {
            "A avaliação deve corresponder aos três dias após o treino."
        }

        val nomeMusculo =
            registro.musculo.trim()

        val existente = buscarRegistro(
            sessaoId = sessaoId,
            data = registro.data,
            musculo = nomeMusculo
        )

        val novoRegistro = registro.copy(

            id = existente?.id ?: 0,

            diaTreino = diaTreino,

            musculo = nomeMusculo,

            nota = registro.nota
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        )

        if (existente == null) {

            inserir(novoRegistro)

        } else {

            check(
                atualizar(novoRegistro) == 1
            ) {
                "Não foi possível atualizar a avaliação."
            }
        }
    }

    // ========================================
    // EXCLUSÃO INDIVIDUAL
    // ========================================

    @Query("""
        DELETE FROM recuperacao_treino
        WHERE id = :id
    """)
    suspend fun excluir(
        id: Long
    ): Int
}