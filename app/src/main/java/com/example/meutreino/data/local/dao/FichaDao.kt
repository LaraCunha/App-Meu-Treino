package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.data.local.entity.FichaExercicio

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface FichaDao {

    // ========================================
    // FICHAS
    // ========================================

    @Insert
    suspend fun inserirFicha(
        ficha: Ficha
    ): Long

    @Update
    suspend fun atualizarFicha(
        ficha: Ficha
    ): Int

    @Query("""
        SELECT *
        FROM fichas
        WHERE ativa = 1
        ORDER BY ordemExibicao, nome
    """)
    fun listarFichasAtivas(): Flow<List<Ficha>>

    @Query("""
        SELECT *
        FROM fichas
        WHERE ativa = 0
        ORDER BY dataArquivamento DESC
    """)
    fun listarFichasArquivadas(): Flow<List<Ficha>>

    @Query("""
        SELECT *
        FROM fichas
        WHERE id = :id
    """)
    suspend fun buscarFichaPorId(
        id: Long
    ): Ficha?

    @Query("""
        SELECT *
        FROM fichas
        WHERE id = :id
    """)
    fun observarFichaPorId(
        id: Long
    ): Flow<Ficha?>

    @Query("""
        UPDATE fichas
        SET ativa = 0,
            dataArquivamento = :data
        WHERE id = :id
    """)
    suspend fun arquivarFicha(
        id: Long,
        data: LocalDate
    ): Int

    @Query("""
        UPDATE fichas
        SET ativa = 1,
            dataArquivamento = NULL
        WHERE id = :id
    """)
    suspend fun reativarFicha(
        id: Long
    ): Int

    @Query("""
        SELECT COUNT(*)
        FROM fichas
        WHERE ativa = 1
    """)
    fun contarFichasAtivas(): Flow<Int>

    // ========================================
    // EXCLUSÃO DEFINITIVA
    // ========================================

    @Query("""
        DELETE FROM fichas
        WHERE id = :id
        AND NOT EXISTS (
            SELECT 1
            FROM sessoes_treino
            WHERE fichaId = :id
            AND status = 'EM_ANDAMENTO'
        )
    """)
    suspend fun excluirFicha(
        id: Long
    ): Int

    // ========================================
    // EXERCÍCIOS DA FICHA
    // ========================================

    @Insert
    suspend fun adicionarExercicio(
        fichaExercicio: FichaExercicio
    ): Long

    @Insert
    suspend fun adicionarExercicios(
        exercicios: List<FichaExercicio>
    )

    @Update
    suspend fun atualizarExercicioDaFicha(
        fichaExercicio: FichaExercicio
    ): Int

    @Query("""
        SELECT *
        FROM ficha_exercicios
        WHERE fichaId = :fichaId
        ORDER BY ordemExibicao, id
    """)
    fun listarExerciciosDaFicha(
        fichaId: Long
    ): Flow<List<FichaExercicio>>

    @Query("""
        SELECT *
        FROM ficha_exercicios
        WHERE fichaId = :fichaId
        ORDER BY ordemExibicao, id
    """)
    suspend fun buscarExerciciosDaFicha(
        fichaId: Long
    ): List<FichaExercicio>

    @Query("""
        SELECT *
        FROM ficha_exercicios
        WHERE id = :id
    """)
    suspend fun buscarExercicioDaFichaPorId(
        id: Long
    ): FichaExercicio?

    @Query("""
        DELETE FROM ficha_exercicios
        WHERE id = :id
    """)
    suspend fun removerExercicioDaFicha(
        id: Long
    ): Int

    @Query("""
        DELETE FROM ficha_exercicios
        WHERE fichaId = :fichaId
    """)
    suspend fun removerTodosExercicios(
        fichaId: Long
    )

    @Query("""
        SELECT COUNT(*)
        FROM ficha_exercicios
        WHERE fichaId = :fichaId
    """)
    fun contarExerciciosDaFicha(
        fichaId: Long
    ): Flow<Int>

    // ========================================
    // CADASTRO COMPLETO DA FICHA
    // ========================================

    @Transaction
    suspend fun inserirFichaCompleta(
        ficha: Ficha,
        exercicios: List<FichaExercicio>
    ): Long {

        val fichaId = inserirFicha(ficha)

        val listaExercicios =
            exercicios.mapIndexed { index, item ->

                item.copy(
                    id = 0,
                    fichaId = fichaId,
                    ordemExibicao = index
                )
            }

        adicionarExercicios(listaExercicios)

        return fichaId
    }

    // ========================================
    // ATUALIZAÇÃO COMPLETA DA FICHA
    // ========================================

    @Transaction
    suspend fun atualizarFichaCompleta(
        ficha: Ficha,
        exercicios: List<FichaExercicio>
    ) {

        check(atualizarFicha(ficha) == 1) {
            "Ficha não encontrada."
        }

        removerTodosExercicios(ficha.id)

        val listaExercicios =
            exercicios.mapIndexed { index, item ->

                item.copy(
                    id = 0,
                    fichaId = ficha.id,
                    ordemExibicao = index
                )
            }

        adicionarExercicios(listaExercicios)
    }

    // ========================================
    // DUPLICAÇÃO DE FICHA
    // ========================================

    @Transaction
    suspend fun duplicarFicha(
        fichaOriginalId: Long,
        novoNome: String,
        novoTitulo: String
    ): Long {

        val fichaOriginal = requireNotNull(
            buscarFichaPorId(fichaOriginalId)
        ) {
            "Ficha original não encontrada."
        }

        val exerciciosOriginais =
            buscarExerciciosDaFicha(fichaOriginalId)

        val novaFicha = fichaOriginal.copy(
            id = 0,
            nome = novoNome,
            titulo = novoTitulo,
            dataCriacao = LocalDate.now(),
            ativa = true,
            dataArquivamento = null
        )

        return inserirFichaCompleta(
            ficha = novaFicha,
            exercicios = exerciciosOriginais
        )
    }
}