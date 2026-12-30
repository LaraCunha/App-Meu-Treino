package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert

import com.example.meutreino.data.local.entity.*

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate
import java.time.LocalDateTime

@Dao
interface TreinoDao {

    // ========================================
    // SESSÕES DE TREINO
    // ========================================

    @Insert
    suspend fun inserirSessao(
        sessao: SessaoTreino
    ): Long

    @Update
    suspend fun atualizarSessao(
        sessao: SessaoTreino
    ): Int

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE id = :sessaoId
    """)
    suspend fun buscarSessaoPorId(
        sessaoId: Long
    ): SessaoTreino?

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE id = :sessaoId
    """)
    fun observarSessao(
        sessaoId: Long
    ): Flow<SessaoTreino?>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE status = 'EM_ANDAMENTO'
        ORDER BY dataHoraInicio DESC, id DESC
    """)
    fun listarSessoesEmAndamento():
            Flow<List<SessaoTreino>>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE status = 'EM_ANDAMENTO'
        ORDER BY dataHoraInicio DESC, id DESC
        LIMIT 1
    """)
    fun observarUltimaSessaoEmAndamento():
            Flow<SessaoTreino?>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE fichaId = :fichaId
        AND status = 'EM_ANDAMENTO'
        ORDER BY dataHoraInicio DESC, id DESC
        LIMIT 1
    """)
    suspend fun buscarSessaoAbertaDaFicha(
        fichaId: Long
    ): SessaoTreino?

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE diarioId = :diarioId
        ORDER BY dataHoraInicio DESC, id DESC
    """)
    fun listarSessoesDoDiario(
        diarioId: Long
    ): Flow<List<SessaoTreino>>

    // ========================================
    // HISTÓRICO DE TREINOS
    // ========================================

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE status != 'EM_ANDAMENTO'
        ORDER BY dataHoraInicio DESC, id DESC
    """)
    fun listarHistorico():
            Flow<List<SessaoTreino>>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE fichaId = :fichaId
        AND status != 'EM_ANDAMENTO'
        ORDER BY dataHoraInicio DESC, id DESC
    """)
    fun listarHistoricoDaFicha(
        fichaId: Long
    ): Flow<List<SessaoTreino>>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE dataHoraInicio >= :inicio
        AND dataHoraInicio < :fimExclusivo
        ORDER BY dataHoraInicio DESC, id DESC
    """)
    fun listarTreinosPorPeriodo(
        inicio: LocalDateTime,
        fimExclusivo: LocalDateTime
    ): Flow<List<SessaoTreino>>

    @Query("""
        SELECT *
        FROM sessoes_treino
        WHERE status = 'CONCLUIDO'
        ORDER BY dataHoraInicio DESC, id DESC
        LIMIT 1
    """)
    fun observarUltimoTreinoConcluido():
            Flow<SessaoTreino?>

    @Query("""
        SELECT COUNT(DISTINCT diarioId)
        FROM sessoes_treino
        WHERE status = 'CONCLUIDO'
        AND dataHoraInicio >= :inicio
        AND dataHoraInicio < :fimExclusivo
    """)
    fun contarDiasTreinados(
        inicio: LocalDateTime,
        fimExclusivo: LocalDateTime
    ): Flow<Int>

    // ========================================
    // FINALIZAÇÃO E INTERRUPÇÃO
    // ========================================

    @Query("""
        UPDATE sessoes_treino
        SET status = 'CONCLUIDO',
            duracaoMinutos = :duracaoMinutos,
            motivoInterrupcao = NULL
        WHERE id = :sessaoId
        AND status = 'EM_ANDAMENTO'
    """)
    suspend fun finalizarTreino(
        sessaoId: Long,
        duracaoMinutos: Int?
    ): Int

    @Query("""
        UPDATE sessoes_treino
        SET status = 'INCOMPLETO',
            duracaoMinutos = :duracaoMinutos,
            motivoInterrupcao = :motivo
        WHERE id = :sessaoId
        AND status = 'EM_ANDAMENTO'
    """)
    suspend fun finalizarTreinoIncompleto(
        sessaoId: Long,
        duracaoMinutos: Int?,
        motivo: String?
    ): Int

    @Query("""
        UPDATE sessoes_treino
        SET status = 'INTERROMPIDO',
            motivoInterrupcao = :motivo,
            duracaoMinutos = :duracaoMinutos
        WHERE id = :sessaoId
        AND status = 'EM_ANDAMENTO'
    """)
    suspend fun interromperTreino(
        sessaoId: Long,
        motivo: String,
        duracaoMinutos: Int?
    ): Int

    @Query("""
        UPDATE sessoes_treino
        SET status = 'EM_ANDAMENTO'
        WHERE id = :sessaoId
        AND status IN ('INTERROMPIDO', 'INCOMPLETO')
    """)
    suspend fun retomarTreino(
        sessaoId: Long
    ): Int

    // ========================================
    // EXERCÍCIOS REALIZADOS
    // ========================================

    @Insert
    suspend fun inserirExercicioRealizado(
        exercicio: ExercicioRealizado
    ): Long

    @Insert
    suspend fun inserirExerciciosRealizados(
        exercicios: List<ExercicioRealizado>
    )

    @Update
    suspend fun atualizarExercicioRealizado(
        exercicio: ExercicioRealizado
    ): Int

    @Query("""
        SELECT *
        FROM exercicios_realizados
        WHERE sessaoId = :sessaoId
        ORDER BY ordemExibicao, id
    """)
    fun listarExerciciosDaSessao(
        sessaoId: Long
    ): Flow<List<ExercicioRealizado>>

    @Query("""
        SELECT *
        FROM exercicios_realizados
        WHERE sessaoId = :sessaoId
        ORDER BY ordemExibicao, id
    """)
    suspend fun buscarExerciciosDaSessao(
        sessaoId: Long
    ): List<ExercicioRealizado>

    @Query("""
        SELECT *
        FROM exercicios_realizados
        WHERE id = :id
    """)
    suspend fun buscarExercicioRealizado(
        id: Long
    ): ExercicioRealizado?

    @Query("""
        SELECT *
        FROM exercicios_realizados
        WHERE id = :id
    """)
    fun observarExercicioRealizado(
        id: Long
    ): Flow<ExercicioRealizado?>

    @Query("""
        UPDATE exercicios_realizados
        SET concluido = :concluido
        WHERE id = :id
    """)
    suspend fun alterarConclusaoExercicio(
        id: Long,
        concluido: Boolean
    ): Int

    @Query("""
        UPDATE exercicios_realizados
        SET esforco = :esforco
        WHERE id = :id
    """)
    suspend fun atualizarEsforcoExercicio(
        id: Long,
        esforco: Int?
    ): Int

    @Query("""
        UPDATE exercicios_realizados
        SET observacoes = :observacoes
        WHERE id = :id
    """)
    suspend fun atualizarObservacoesExercicio(
        id: Long,
        observacoes: String?
    ): Int

    // ========================================
    // PROGRESSO DO TREINO
    // ========================================

    @Query("""
        SELECT COUNT(*)
        FROM exercicios_realizados
        WHERE sessaoId = :sessaoId
    """)
    fun contarExerciciosDaSessao(
        sessaoId: Long
    ): Flow<Int>

    @Query("""
        SELECT COUNT(*)
        FROM exercicios_realizados
        WHERE sessaoId = :sessaoId
        AND concluido = 1
    """)
    fun contarExerciciosConcluidos(
        sessaoId: Long
    ): Flow<Int>

    @Query("""
        SELECT COUNT(*)
        FROM exercicios_realizados
        WHERE sessaoId = :sessaoId
        AND concluido = 0
    """)
    suspend fun contarExerciciosPendentes(
        sessaoId: Long
    ): Int

    // ========================================
    // SÉRIES REALIZADAS
    // ========================================

    @Insert
    suspend fun inserirSerie(
        serie: SerieRealizada
    ): Long

    @Insert
    suspend fun inserirSeries(
        series: List<SerieRealizada>
    )

    @Update
    suspend fun atualizarSerie(
        serie: SerieRealizada
    ): Int

    @Upsert
    suspend fun inserirOuAtualizarSerie(
        serie: SerieRealizada
    )

    @Query("""
        SELECT *
        FROM series_realizadas
        WHERE exercicioRealizadoId = :exercicioRealizadoId
        ORDER BY numeroSerie, lado
    """)
    fun listarSeriesDoExercicio(
        exercicioRealizadoId: Long
    ): Flow<List<SerieRealizada>>

    @Query("""
        SELECT *
        FROM series_realizadas
        WHERE exercicioRealizadoId = :exercicioRealizadoId
        ORDER BY numeroSerie, lado
    """)
    suspend fun buscarSeriesDoExercicio(
        exercicioRealizadoId: Long
    ): List<SerieRealizada>

    @Query("""
        SELECT *
        FROM series_realizadas
        WHERE id = :serieId
    """)
    suspend fun buscarSeriePorId(
        serieId: Long
    ): SerieRealizada?

    @Query("""
        SELECT *
        FROM series_realizadas
        WHERE exercicioRealizadoId = :exercicioRealizadoId
        AND numeroSerie = :numeroSerie
        AND lado = :lado
        LIMIT 1
    """)
    suspend fun buscarSeriePorNumeroELado(
        exercicioRealizadoId: Long,
        numeroSerie: Int,
        lado: String
    ): SerieRealizada?

    @Query("""
        UPDATE series_realizadas
        SET concluida = :concluida
        WHERE id = :serieId
    """)
    suspend fun alterarConclusaoSerie(
        serieId: Long,
        concluida: Boolean
    ): Int

    @Query("""
        DELETE FROM series_realizadas
        WHERE id = :serieId
    """)
    suspend fun removerSerie(
        serieId: Long
    ): Int

    @Query("""
        SELECT COUNT(*)
        FROM series_realizadas
        WHERE exercicioRealizadoId = :exercicioRealizadoId
        AND concluida = 1
    """)
    fun contarSeriesConcluidas(
        exercicioRealizadoId: Long
    ): Flow<Int>

    // ========================================
    // SALVAMENTO INDIVIDUAL DE SÉRIE
    // ========================================

    @Transaction
    suspend fun salvarSerie(
        serie: SerieRealizada
    ) {

        val existente = buscarSeriePorNumeroELado(
            exercicioRealizadoId = serie.exercicioRealizadoId,
            numeroSerie = serie.numeroSerie,
            lado = serie.lado
        )

        if (existente != null) {

            atualizarSerie(
                serie.copy(id = existente.id)
            )

        } else {

            inserirSerie(
                serie.copy(id = 0)
            )
        }
    }

    // ========================================
    // HISTÓRICO INDIVIDUAL DOS EXERCÍCIOS
    // ========================================

    @Query("""
        SELECT er.*
        FROM exercicios_realizados er
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        WHERE er.exercicioId = :exercicioId
        AND er.concluido = 1
        AND st.status != 'EM_ANDAMENTO'
        ORDER BY st.dataHoraInicio DESC, er.id DESC
    """)
    fun listarHistoricoExercicio(
        exercicioId: Long
    ): Flow<List<ExercicioRealizado>>

    @Query("""
        SELECT er.*
        FROM exercicios_realizados er
        INNER JOIN sessoes_treino st
            ON st.id = er.sessaoId
        INNER JOIN sessoes_treino atual
            ON atual.id = :sessaoAtualId
        WHERE er.exercicioId = :exercicioId
        AND er.concluido = 1
        AND st.status != 'EM_ANDAMENTO'
        AND (
            st.dataHoraInicio < atual.dataHoraInicio
            OR (
                st.dataHoraInicio = atual.dataHoraInicio
                AND st.id < atual.id
            )
        )
        ORDER BY st.dataHoraInicio DESC, er.id DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaExecucao(
        exercicioId: Long,
        sessaoAtualId: Long
    ): ExercicioRealizado?

    @Transaction
    suspend fun buscarSeriesTreinoAnterior(
        exercicioId: Long,
        sessaoAtualId: Long
    ): List<SerieRealizada> {

        val ultimaExecucao = buscarUltimaExecucao(
            exercicioId = exercicioId,
            sessaoAtualId = sessaoAtualId
        ) ?: return emptyList()

        return buscarSeriesDoExercicio(
            ultimaExecucao.id
        ).filter {
            it.concluida
        }
    }

    // ========================================
    // CONSULTAS AUXILIARES
    // ========================================

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserirDiarioSeNaoExistir(
        diario: Diario
    ): Long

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
        FROM fichas
        WHERE id = :fichaId
    """)
    suspend fun buscarFicha(
        fichaId: Long
    ): Ficha?

    @Query("""
        SELECT *
        FROM ficha_exercicios
        WHERE fichaId = :fichaId
        ORDER BY ordemExibicao, id
    """)
    suspend fun buscarPlanejamentoFicha(
        fichaId: Long
    ): List<FichaExercicio>

    @Query("""
        SELECT *
        FROM exercicios
        WHERE id = :exercicioId
    """)
    suspend fun buscarExercicioCadastro(
        exercicioId: Long
    ): Exercicio?

    // ========================================
    // CRIAR OU RECUPERAR DIÁRIO
    // ========================================

    @Transaction
    suspend fun obterOuCriarDiario(
        data: LocalDate
    ): Long {

        val diarioExistente = buscarDiarioPorData(data)

        if (diarioExistente != null) {
            return diarioExistente.id
        }

        inserirDiarioSeNaoExistir(
            Diario(data = data)
        )

        return requireNotNull(
            buscarDiarioPorData(data)
        ) {
            "Não foi possível criar o diário."
        }.id
    }

    // ========================================
    // INICIAR TREINO COMPLETO
    // ========================================

    @Transaction
    suspend fun iniciarTreino(
        fichaId: Long,
        dataHora: LocalDateTime
    ): Long {

        val ficha = requireNotNull(
            buscarFicha(fichaId)
        ) {
            "Ficha não encontrada."
        }

        require(ficha.ativa) {
            "A ficha está arquivada."
        }

        val planejamento = buscarPlanejamentoFicha(
            fichaId
        )

        require(planejamento.isNotEmpty()) {
            "A ficha não possui exercícios."
        }

        val diarioId = obterOuCriarDiario(
            dataHora.toLocalDate()
        )

        val sessaoId = inserirSessao(
            SessaoTreino(
                diarioId = diarioId,
                fichaId = ficha.id,
                nomeFicha = ficha.nome,
                tituloFicha = ficha.titulo,
                dataHoraInicio = dataHora,
                status = "EM_ANDAMENTO"
            )
        )

        planejamento.forEach { item ->

            val exercicio = requireNotNull(
                buscarExercicioCadastro(item.exercicioId)
            ) {
                "Exercício não encontrado."
            }

            require(exercicio.ativo) {
                "O exercício ${exercicio.nome} está arquivado."
            }

            require(exercicio.modalidade == "MUSCULACAO") {
                "Esta rotina é exclusiva para musculação."
            }

            require(item.seriesPlanejadas > 0) {
                "A quantidade de séries deve ser positiva."
            }

            val exercicioRealizadoId =
                inserirExercicioRealizado(
                    ExercicioRealizado(

                        sessaoId = sessaoId,

                        exercicioId = exercicio.id,

                        nomeExercicio = exercicio.nome,

                        tipoCarga = exercicio.tipoCarga,

                        unilateral = exercicio.unilateral,

                        ordemExibicao = item.ordemExibicao,

                        seriesPlanejadas =
                            item.seriesPlanejadas,

                        repeticoesMinimas =
                            item.repeticoesMinimas,

                        repeticoesMaximas =
                            item.repeticoesMaximas,

                        cargaPlanejada =
                            item.cargaPlanejada,

                        duracaoPlanejadaSegundos =
                            item.duracaoSegundos,

                        concluido = false
                    )
                )

            val series = mutableListOf<SerieRealizada>()

            for (numero in 1..item.seriesPlanejadas) {

                if (exercicio.unilateral) {

                    series.add(
                        SerieRealizada(
                            exercicioRealizadoId =
                                exercicioRealizadoId,
                            numeroSerie = numero,
                            lado = "DIREITO"
                        )
                    )

                    series.add(
                        SerieRealizada(
                            exercicioRealizadoId =
                                exercicioRealizadoId,
                            numeroSerie = numero,
                            lado = "ESQUERDO"
                        )
                    )

                } else {

                    series.add(
                        SerieRealizada(
                            exercicioRealizadoId =
                                exercicioRealizadoId,
                            numeroSerie = numero,
                            lado = "AMBOS"
                        )
                    )
                }
            }

            inserirSeries(series)
        }

        return sessaoId
    }

    // ========================================
    // INICIAR TREINO AVULSO
    // ========================================

    @Transaction
    suspend fun iniciarTreinoAvulso(
        dataHora: LocalDateTime
    ): Long {

        val diarioId = obterOuCriarDiario(
            dataHora.toLocalDate()
        )

        return inserirSessao(
            SessaoTreino(
                diarioId = diarioId,
                dataHoraInicio = dataHora,
                status = "EM_ANDAMENTO"
            )
        )
    }
}