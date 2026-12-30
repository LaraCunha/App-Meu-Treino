package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.data.local.entity.ExercicioMusculo
import com.example.meutreino.data.local.entity.GrupoMuscular

import kotlinx.coroutines.flow.Flow

@Dao
interface ExercicioDao {

    // ========================================
    // EXERCÍCIOS
    // ========================================

    @Insert
    suspend fun inserirExercicio(
        exercicio: Exercicio
    ): Long

    @Update
    suspend fun atualizarExercicio(
        exercicio: Exercicio
    ): Int

    @Query("""
        SELECT *
        FROM exercicios
        WHERE ativo = 1
        ORDER BY nome COLLATE NOCASE
    """)
    fun listarExercicios(): Flow<List<Exercicio>>

    @Query("""
        SELECT *
        FROM exercicios
        WHERE id = :id
    """)
    suspend fun buscarExercicioPorId(
        id: Long
    ): Exercicio?

    @Query("""
        SELECT *
        FROM exercicios
        WHERE modalidade = :modalidade
        AND ativo = 1
        ORDER BY nome COLLATE NOCASE
    """)
    fun listarPorModalidade(
        modalidade: String
    ): Flow<List<Exercicio>>

    @Query("""
        SELECT *
        FROM exercicios
        WHERE ativo = 1
        AND nome LIKE '%' || :nome || '%'
        ORDER BY nome COLLATE NOCASE
    """)
    fun pesquisarExercicios(
        nome: String
    ): Flow<List<Exercicio>>

    @Query("""
        UPDATE exercicios
        SET ativo = 0
        WHERE id = :id
    """)
    suspend fun arquivarExercicio(id: Long): Int

    @Query("""
        UPDATE exercicios
        SET ativo = 1
        WHERE id = :id
    """)
    suspend fun reativarExercicio(id: Long): Int

    @Query("""
        SELECT *
        FROM exercicios
        WHERE ativo = 0
        ORDER BY nome COLLATE NOCASE
    """)
    fun listarArquivados(): Flow<List<Exercicio>>

    // ========================================
    // GRUPOS MUSCULARES
    // ========================================

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirGrupoMuscular(
        grupoMuscular: GrupoMuscular
    ): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirGruposMusculares(
        grupos: List<GrupoMuscular>
    )

    @Query("""
        SELECT *
        FROM grupos_musculares
        ORDER BY regiao, nome COLLATE NOCASE
    """)
    fun listarGruposMusculares(): Flow<List<GrupoMuscular>>

    @Query("""
        SELECT *
        FROM grupos_musculares
        WHERE id = :id
    """)
    suspend fun buscarGrupoMuscularPorId(
        id: Long
    ): GrupoMuscular?

    @Query("""
        SELECT *
        FROM grupos_musculares
        WHERE nome = :nome
        LIMIT 1
    """)
    suspend fun buscarGrupoMuscularPorNome(
        nome: String
    ): GrupoMuscular?

    @Query("""
        SELECT *
        FROM grupos_musculares
        WHERE regiao = :regiao
        ORDER BY nome COLLATE NOCASE
    """)
    fun listarGruposPorRegiao(
        regiao: String
    ): Flow<List<GrupoMuscular>>

    // ========================================
    // RELACIONAMENTO EXERCÍCIO E MÚSCULO
    // ========================================

    @Upsert
    suspend fun relacionarMusculo(
        relacionamento: ExercicioMusculo
    )

    @Upsert
    suspend fun relacionarMusculos(
        relacionamentos: List<ExercicioMusculo>
    )

    @Query("""
        SELECT gm.*
        FROM grupos_musculares gm
        INNER JOIN exercicio_musculos em
            ON gm.id = em.grupoMuscularId
        WHERE em.exercicioId = :exercicioId
        ORDER BY em.principal DESC, gm.nome
    """)
    fun listarMusculosDoExercicio(
        exercicioId: Long
    ): Flow<List<GrupoMuscular>>

    @Query("""
        SELECT *
        FROM exercicio_musculos
        WHERE exercicioId = :exercicioId
        ORDER BY principal DESC
    """)
    suspend fun buscarRelacoesDoExercicio(
        exercicioId: Long
    ): List<ExercicioMusculo>

    @Query("""
        SELECT e.*
        FROM exercicios e
        INNER JOIN exercicio_musculos em
            ON e.id = em.exercicioId
        WHERE em.grupoMuscularId = :grupoMuscularId
        AND e.ativo = 1
        ORDER BY e.nome COLLATE NOCASE
    """)
    fun listarExerciciosPorMusculo(
        grupoMuscularId: Long
    ): Flow<List<Exercicio>>

    @Query("""
        DELETE FROM exercicio_musculos
        WHERE exercicioId = :exercicioId
        AND grupoMuscularId = :grupoMuscularId
    """)
    suspend fun removerRelacionamento(
        exercicioId: Long,
        grupoMuscularId: Long
    ): Int

    @Query("""
        DELETE FROM exercicio_musculos
        WHERE exercicioId = :exercicioId
    """)
    suspend fun removerTodosRelacionamentos(
        exercicioId: Long
    )

    // ========================================
    // OPERAÇÕES COMPLETAS
    // ========================================

    @Transaction
    suspend fun inserirExercicioComMusculos(
        exercicio: Exercicio,
        musculos: List<ExercicioMusculo>
    ): Long {

        val exercicioId = inserirExercicio(exercicio)

        val relacionamentos = musculos.map {
            it.copy(exercicioId = exercicioId)
        }

        relacionarMusculos(relacionamentos)

        return exercicioId
    }

    @Transaction
    suspend fun atualizarExercicioComMusculos(
        exercicio: Exercicio,
        musculos: List<ExercicioMusculo>
    ) {

        check(atualizarExercicio(exercicio) == 1) {
            "Exercício não encontrado."
        }

        removerTodosRelacionamentos(exercicio.id)

        val relacionamentos = musculos.map {
            it.copy(exercicioId = exercicio.id)
        }

        relacionarMusculos(relacionamentos)
    }
}