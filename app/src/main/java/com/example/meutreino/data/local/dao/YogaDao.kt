package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.PraticaYoga
import com.example.meutreino.data.local.entity.PosturaYoga

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface YogaDao {

    // ========================================
    // PRÁTICAS DE YOGA
    // ========================================

    @Insert
    suspend fun inserirPratica(
        pratica: PraticaYoga
    ): Long

    @Update
    suspend fun atualizarPratica(
        pratica: PraticaYoga
    ): Int

    @Query("""
        DELETE FROM praticas_yoga
        WHERE id = :id
    """)
    suspend fun excluirPratica(id: Long): Int

    @Query("""
        SELECT *
        FROM praticas_yoga
        WHERE id = :id
    """)
    suspend fun buscarPraticaPorId(
        id: Long
    ): PraticaYoga?

    @Query("""
        SELECT *
        FROM praticas_yoga
        WHERE id = :id
    """)
    fun observarPratica(
        id: Long
    ): Flow<PraticaYoga?>

    @Query("""
        SELECT *
        FROM praticas_yoga
        WHERE sessaoId = :sessaoId
    """)
    fun listarPraticasDaSessao(
        sessaoId: Long
    ): Flow<List<PraticaYoga>>

    // ========================================
    // HISTÓRICO
    // ========================================

    @Query("""
        SELECT p.*
        FROM praticas_yoga p
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC, p.id DESC
    """)
    fun listarHistorico():
            Flow<List<PraticaYoga>>

    @Query("""
        SELECT p.*
        FROM praticas_yoga p
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        INNER JOIN diario d
            ON d.id = st.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        AND st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC
    """)
    fun listarPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<PraticaYoga>>

    @Query("""
        SELECT p.*
        FROM praticas_yoga p
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE st.status = 'CONCLUIDO'
        ORDER BY st.dataHoraInicio DESC, p.id DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaPratica(): PraticaYoga?

    // ========================================
    // POSTURAS
    // ========================================

    @Insert
    suspend fun inserirPostura(
        postura: PosturaYoga
    ): Long

    @Insert
    suspend fun inserirPosturas(
        posturas: List<PosturaYoga>
    )

    @Update
    suspend fun atualizarPostura(
        postura: PosturaYoga
    ): Int

    @Query("""
        DELETE FROM posturas_yoga
        WHERE id = :id
    """)
    suspend fun excluirPostura(id: Long): Int

    @Query("""
        DELETE FROM posturas_yoga
        WHERE praticaYogaId = :praticaId
    """)
    suspend fun removerTodasPosturas(
        praticaId: Long
    )

    @Query("""
        SELECT *
        FROM posturas_yoga
        WHERE praticaYogaId = :praticaId
        ORDER BY ordem, id
    """)
    fun listarPosturas(
        praticaId: Long
    ): Flow<List<PosturaYoga>>

    @Query("""
        SELECT *
        FROM posturas_yoga
        WHERE praticaYogaId = :praticaId
        ORDER BY ordem, id
    """)
    suspend fun buscarPosturas(
        praticaId: Long
    ): List<PosturaYoga>

    @Query("""
        SELECT *
        FROM posturas_yoga
        WHERE id = :id
    """)
    suspend fun buscarPosturaPorId(
        id: Long
    ): PosturaYoga?

    @Query("""
        UPDATE posturas_yoga
        SET concluida = :concluida
        WHERE id = :id
    """)
    suspend fun alterarConclusaoPostura(
        id: Long,
        concluida: Boolean
    ): Int

    // ========================================
    // HISTÓRICO INDIVIDUAL DAS POSTURAS
    // ========================================

    @Query("""
        SELECT py.*
        FROM posturas_yoga py
        INNER JOIN praticas_yoga p
            ON p.id = py.praticaYogaId
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE py.exercicioId = :exercicioId
        AND py.concluida = 1
        AND st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC, py.id DESC
    """)
    fun listarHistoricoPostura(
        exercicioId: Long
    ): Flow<List<PosturaYoga>>

    @Query("""
        SELECT py.*
        FROM posturas_yoga py
        INNER JOIN praticas_yoga p
            ON p.id = py.praticaYogaId
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE py.exercicioId = :exercicioId
        AND py.concluida = 1
        AND st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC, py.id DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaExecucaoPostura(
        exercicioId: Long
    ): PosturaYoga?

    // ========================================
    // ESTATÍSTICAS DE YOGA
    // ========================================

    @Query("""
        SELECT COUNT(*)
        FROM posturas_yoga
        WHERE praticaYogaId = :praticaId
        AND concluida = 1
    """)
    fun contarPosturasConcluidas(
        praticaId: Long
    ): Flow<Int>

    @Query("""
        SELECT COALESCE(
            SUM(repeticoesRealizadas), 0
        )
        FROM posturas_yoga
        WHERE praticaYogaId = :praticaId
        AND categoria = 'SAUDACAO'
        AND concluida = 1
    """)
    fun contarSaudacoesRealizadas(
        praticaId: Long
    ): Flow<Int>

    @Query("""
        SELECT AVG(py.dificuldade)
        FROM posturas_yoga py
        INNER JOIN praticas_yoga p
            ON p.id = py.praticaYogaId
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE py.exercicioId = :exercicioId
        AND py.concluida = 1
        AND st.status != 'EM_ANDAMENTO'
    """)
    fun calcularDificuldadeMedia(
        exercicioId: Long
    ): Flow<Double?>

    @Query("""
        SELECT COUNT(*)
        FROM posturas_yoga py
        INNER JOIN praticas_yoga p
            ON p.id = py.praticaYogaId
        INNER JOIN sessoes_treino st
            ON st.id = p.sessaoId
        WHERE py.exercicioId = :exercicioId
        AND py.concluida = 1
        AND py.adaptada = 0
        AND st.status != 'EM_ANDAMENTO'
    """)
    fun contarExecucoesSemAdaptacao(
        exercicioId: Long
    ): Flow<Int>

    // ========================================
    // PRÁTICA COMPLETA
    // ========================================

    @Transaction
    suspend fun inserirPraticaCompleta(
        pratica: PraticaYoga,
        posturas: List<PosturaYoga>
    ): Long {

        val praticaId = inserirPratica(pratica)

        val lista = posturas.mapIndexed { index, postura ->

            postura.copy(
                id = 0,
                praticaYogaId = praticaId,
                ordem = index + 1
            )
        }

        inserirPosturas(lista)

        return praticaId
    }

    @Transaction
    suspend fun atualizarPraticaCompleta(
        pratica: PraticaYoga,
        posturas: List<PosturaYoga>
    ) {

        check(atualizarPratica(pratica) == 1) {
            "Prática de yoga não encontrada."
        }

        removerTodasPosturas(pratica.id)

        val lista = posturas.mapIndexed { index, postura ->

            postura.copy(
                id = 0,
                praticaYogaId = pratica.id,
                ordem = index + 1
            )
        }

        inserirPosturas(lista)
    }

    // ========================================
    // COPIAR SEQUÊNCIA ANTERIOR
    // ========================================

    @Transaction
    suspend fun copiarSequencia(
        praticaAnteriorId: Long,
        novaPraticaId: Long
    ) {

        require(praticaAnteriorId != novaPraticaId)

        require(buscarPosturas(novaPraticaId).isEmpty()) {
            "A prática já possui posturas."
        }

        val anteriores = buscarPosturas(
            praticaAnteriorId
        )

        val novas = anteriores.map { postura ->

            PosturaYoga(
                praticaYogaId = novaPraticaId,
                exercicioId = postura.exercicioId,
                nomePostura = postura.nomePostura,
                categoria = postura.categoria,
                ordem = postura.ordem,
                lado = postura.lado,

                repeticoesPlanejadas =
                    postura.repeticoesRealizadas
                        ?: postura.repeticoesPlanejadas,

                respiracoesPlanejadas =
                    postura.respiracoesRealizadas
                        ?: postura.respiracoesPlanejadas
            )
        }

        inserirPosturas(novas)
    }
}