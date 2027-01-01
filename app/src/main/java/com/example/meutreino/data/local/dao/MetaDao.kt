package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import com.example.meutreino.data.local.entity.Meta

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface MetaDao {

    // ========================================
    // CADASTRO
    // ========================================

    @Insert
    suspend fun inserirMeta(
        meta: Meta
    ): Long

    @Update
    suspend fun atualizarMeta(
        meta: Meta
    ): Int

    @Query("""
        DELETE FROM metas
        WHERE id = :id
    """)
    suspend fun excluirMeta(id: Long): Int

    // ========================================
    // CONSULTAS
    // ========================================

    @Query("""
        SELECT *
        FROM metas
        WHERE id = :id
    """)
    suspend fun buscarMetaPorId(
        id: Long
    ): Meta?

    @Query("""
        SELECT *
        FROM metas
        WHERE id = :id
    """)
    fun observarMetaPorId(
        id: Long
    ): Flow<Meta?>

    @Query("""
        SELECT *
        FROM metas
        ORDER BY dataInicio DESC, id DESC
    """)
    fun listarTodasMetas(): Flow<List<Meta>>

    @Query("""
        SELECT *
        FROM metas
        WHERE status = 'ATIVA'
        ORDER BY dataInicio DESC, id DESC
    """)
    fun listarMetasAtivas(): Flow<List<Meta>>

    @Query("""
        SELECT *
        FROM metas
        WHERE status = 'CONCLUIDA'
        ORDER BY dataConclusao DESC
    """)
    fun listarMetasConcluidas(): Flow<List<Meta>>

    @Query("""
        SELECT *
        FROM metas
        WHERE status = 'PAUSADA'
        ORDER BY dataInicio DESC
    """)
    fun listarMetasPausadas(): Flow<List<Meta>>

    @Query("""
        SELECT *
        FROM metas
        WHERE modalidade = :modalidade
        AND status = 'ATIVA'
        ORDER BY dataInicio DESC
    """)
    fun listarMetasPorModalidade(
        modalidade: String
    ): Flow<List<Meta>>

    @Query("""
        SELECT *
        FROM metas
        WHERE tipo = :tipo
        AND status = 'ATIVA'
        ORDER BY dataInicio DESC
    """)
    fun listarMetasPorTipo(
        tipo: String
    ): Flow<List<Meta>>

    // Meta geral válida na data atual, para edição sem duplicar registros.

    @Query("""
        SELECT *
        FROM metas
        WHERE tipo = 'FREQUENCIA_SEMANAL'
        AND modalidade = 'GERAL'
        AND status = 'ATIVA'
        AND dataInicio <= :data
        AND (dataLimite IS NULL OR dataLimite >= :data)
        ORDER BY dataInicio DESC, id DESC
        LIMIT 1
    """)
    suspend fun buscarMetaSemanalAtiva(
        data: LocalDate
    ): Meta?

    @Query("""
        SELECT *
        FROM metas
        WHERE status = 'ATIVA'
        AND dataLimite IS NOT NULL
        AND dataLimite < :data
        ORDER BY dataLimite
    """)
    fun listarMetasVencidas(
        data: LocalDate
    ): Flow<List<Meta>>

    // ========================================
    // ALTERAÇÃO DE STATUS
    // ========================================

    @Query("""
        UPDATE metas
        SET status = 'CONCLUIDA',
            dataConclusao = :data
        WHERE id = :id
        AND dataInicio <= :data
    """)
    suspend fun concluirMeta(
        id: Long,
        data: LocalDate
    ): Int

    @Query("""
        UPDATE metas
        SET status = 'PAUSADA'
        WHERE id = :id
        AND status = 'ATIVA'
    """)
    suspend fun pausarMeta(id: Long): Int

    @Query("""
        UPDATE metas
        SET status = 'ATIVA',
            dataConclusao = NULL
        WHERE id = :id
    """)
    suspend fun reativarMeta(id: Long): Int

    @Query("""
        UPDATE metas
        SET status = 'ARQUIVADA'
        WHERE id = :id
    """)
    suspend fun arquivarMeta(id: Long): Int

    // ========================================
    // CONTADORES
    // ========================================

    @Query("""
        SELECT COUNT(*)
        FROM metas
        WHERE status = 'ATIVA'
    """)
    fun contarMetasAtivas(): Flow<Int>

    @Query("""
        SELECT COUNT(*)
        FROM metas
        WHERE status = 'CONCLUIDA'
    """)
    fun contarMetasConcluidas(): Flow<Int>
}