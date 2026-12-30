package com.example.meutreino.data.repository

import androidx.room.withTransaction

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.local.entity.ExercicioRealizado
import com.example.meutreino.data.local.entity.SerieRealizada
import com.example.meutreino.data.local.entity.SessaoTreino

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.DayOfWeek

class TreinoRepository(
    private val database: AppDatabase
) {

    private val treinoDao = database.treinoDao()

    // ========================================
    // INICIAR TREINO
    // ========================================

    suspend fun iniciarTreino(
        fichaId: Long,
        dataHora: LocalDateTime = LocalDateTime.now()
    ): Long {

        require(fichaId > 0) {
            "Ficha inválida."
        }

        require(!dataHora.toLocalDate().isAfter(LocalDate.now())) {
            "Não é possível registrar um treino em uma data futura."
        }

        return database.withTransaction {

            val sessaoAberta =
                treinoDao.buscarSessaoAbertaDaFicha(fichaId)

            if (
                sessaoAberta != null &&
                sessaoAberta.dataHoraInicio.toLocalDate()
                == dataHora.toLocalDate()
            ) {

                sessaoAberta.id

            } else {

                treinoDao.iniciarTreino(
                    fichaId = fichaId,
                    dataHora = dataHora
                )
            }
        }
    }

    // ========================================
    // TREINO AVULSO
    // ========================================

    suspend fun iniciarTreinoAvulso(
        dataHora: LocalDateTime = LocalDateTime.now()
    ): Long {

        require(!dataHora.toLocalDate().isAfter(LocalDate.now())) {
            "Não é possível registrar uma atividade futura."
        }

        return treinoDao.iniciarTreinoAvulso(dataHora)
    }

    // ========================================
    // CONSULTAS DE SESSÕES
    // ========================================

    fun observarSessao(
        sessaoId: Long
    ): Flow<SessaoTreino?> {

        return treinoDao.observarSessao(sessaoId)
    }

    suspend fun buscarSessaoPorId(
        sessaoId: Long
    ): SessaoTreino? {

        return treinoDao.buscarSessaoPorId(sessaoId)
    }

    fun listarSessoesEmAndamento():
            Flow<List<SessaoTreino>> {

        return treinoDao.listarSessoesEmAndamento()
    }

    fun observarUltimoTreino():
            Flow<SessaoTreino?> {

        return treinoDao.observarUltimoTreinoConcluido()
    }

    fun observarUltimaSessaoEmAndamento():
            Flow<SessaoTreino?> {

        return treinoDao.observarUltimaSessaoEmAndamento()
    }

    // ========================================
    // HISTÓRICO
    // ========================================

    fun listarHistorico(): Flow<List<SessaoTreino>> {
        return treinoDao.listarHistorico()
    }

    fun listarHistoricoDaFicha(
        fichaId: Long
    ): Flow<List<SessaoTreino>> {

        return treinoDao.listarHistoricoDaFicha(fichaId)
    }

    fun listarTreinosDoDia(
        data: LocalDate
    ): Flow<List<SessaoTreino>> {

        return treinoDao.listarTreinosPorPeriodo(
            inicio = data.atStartOfDay(),
            fimExclusivo = data.plusDays(1).atStartOfDay()
        )
    }

    fun listarTreinosPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<SessaoTreino>> {

        require(!fim.isBefore(inicio)) {
            "Período inválido."
        }

        return treinoDao.listarTreinosPorPeriodo(
            inicio = inicio.atStartOfDay(),
            fimExclusivo = fim.plusDays(1).atStartOfDay()
        )
    }

    // ========================================
    // FREQUÊNCIA SEMANAL
    // ========================================

    fun contarDiasTreinadosNaSemana(
        data: LocalDate = LocalDate.now()
    ): Flow<Int> {

        val segunda = data.with(DayOfWeek.MONDAY)

        val proximaSegunda = segunda.plusWeeks(1)

        return treinoDao.contarDiasTreinados(
            inicio = segunda.atStartOfDay(),
            fimExclusivo = proximaSegunda.atStartOfDay()
        )
    }

    // ========================================
    // EXERCÍCIOS DA SESSÃO
    // ========================================

    fun listarExerciciosDaSessao(
        sessaoId: Long
    ): Flow<List<ExercicioRealizado>> {

        return treinoDao.listarExerciciosDaSessao(
            sessaoId
        )
    }

    fun observarExercicio(
        id: Long
    ): Flow<ExercicioRealizado?> {

        return treinoDao.observarExercicioRealizado(id)
    }

    suspend fun buscarExercicioRealizado(
        id: Long
    ): ExercicioRealizado? {

        return treinoDao.buscarExercicioRealizado(id)
    }

    // ========================================
    // ESFORÇO E OBSERVAÇÕES
    // ========================================

    suspend fun atualizarEsforco(
        exercicioRealizadoId: Long,
        esforco: Int?
    ) {

        validarEscala(esforco)

        check(
            treinoDao.atualizarEsforcoExercicio(
                id = exercicioRealizadoId,
                esforco = esforco
            ) == 1
        ) {
            "Exercício não encontrado."
        }
    }

    suspend fun atualizarObservacoes(
        exercicioRealizadoId: Long,
        observacoes: String?
    ) {

        check(
            treinoDao.atualizarObservacoesExercicio(
                id = exercicioRealizadoId,
                observacoes = observacoes
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            ) == 1
        ) {
            "Exercício não encontrado."
        }
    }

    // ========================================
    // CONCLUSÃO DOS EXERCÍCIOS
    // ========================================

    suspend fun concluirExercicio(
        exercicioRealizadoId: Long,
        esforco: Int?,
        observacoes: String?
    ) {

        validarEscala(esforco)

        database.withTransaction {

            val exercicio = requireNotNull(
                treinoDao.buscarExercicioRealizado(
                    exercicioRealizadoId
                )
            ) {
                "Exercício não encontrado."
            }

            val series = treinoDao.buscarSeriesDoExercicio(
                exercicioRealizadoId
            )

            require(series.any { it.concluida }) {
                "Registre pelo menos uma série antes de concluir."
            }

            treinoDao.atualizarExercicioRealizado(
                exercicio.copy(
                    concluido = true,
                    esforco = esforco,
                    observacoes = observacoes
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun reabrirExercicio(
        exercicioRealizadoId: Long
    ) {

        check(
            treinoDao.alterarConclusaoExercicio(
                id = exercicioRealizadoId,
                concluido = false
            ) == 1
        ) {
            "Exercício não encontrado."
        }
    }

    // ========================================
    // SÉRIES
    // ========================================

    fun listarSeries(
        exercicioRealizadoId: Long
    ): Flow<List<SerieRealizada>> {

        return treinoDao.listarSeriesDoExercicio(
            exercicioRealizadoId
        )
    }

    suspend fun buscarSeries(
        exercicioRealizadoId: Long
    ): List<SerieRealizada> {

        return treinoDao.buscarSeriesDoExercicio(
            exercicioRealizadoId
        )
    }

    suspend fun salvarSerie(
        serie: SerieRealizada
    ) {

        validarSerie(serie)

        database.withTransaction {

            val exercicio = requireNotNull(
                treinoDao.buscarExercicioRealizado(
                    serie.exercicioRealizadoId
                )
            ) {
                "Exercício não encontrado."
            }

            if (exercicio.unilateral) {

                require(
                    serie.lado == "DIREITO" ||
                            serie.lado == "ESQUERDO"
                ) {
                    "Informe o lado do exercício."
                }

            } else {

                require(serie.lado == "AMBOS") {
                    "Este exercício é bilateral."
                }
            }

            treinoDao.salvarSerie(serie)

            if (!serie.concluida && exercicio.concluido) {

                val series = treinoDao.buscarSeriesDoExercicio(
                    exercicio.id
                )

                if (series.none { it.concluida }) {

                    treinoDao.alterarConclusaoExercicio(
                        id = exercicio.id,
                        concluido = false
                    )
                }
            }
        }
    }

    // ========================================
    // ADICIONAR SÉRIE EXTRA
    // ========================================

    suspend fun adicionarSerieExtra(
        exercicioRealizadoId: Long
    ) {

        database.withTransaction {

            val exercicio = requireNotNull(
                treinoDao.buscarExercicioRealizado(
                    exercicioRealizadoId
                )
            ) {
                "Exercício não encontrado."
            }

            val series = treinoDao.buscarSeriesDoExercicio(
                exercicioRealizadoId
            )

            val proximoNumero =
                (series.maxOfOrNull { it.numeroSerie } ?: 0) + 1

            val lados = if (exercicio.unilateral) {

                listOf("DIREITO", "ESQUERDO")

            } else {

                listOf("AMBOS")
            }

            val novasSeries = lados.map { lado ->

                SerieRealizada(
                    exercicioRealizadoId = exercicioRealizadoId,
                    numeroSerie = proximoNumero,
                    lado = lado
                )
            }

            treinoDao.inserirSeries(novasSeries)
        }
    }

    // ========================================
    // REMOVER SÉRIE
    // ========================================

    suspend fun removerSerie(
        serieId: Long
    ) {

        database.withTransaction {

            val serie = requireNotNull(
                treinoDao.buscarSeriePorId(serieId)
            ) {
                "Série não encontrada."
            }

            treinoDao.removerSerie(serieId)

            val restantes = treinoDao.buscarSeriesDoExercicio(
                serie.exercicioRealizadoId
            )

            if (restantes.none { it.concluida }) {

                treinoDao.alterarConclusaoExercicio(
                    id = serie.exercicioRealizadoId,
                    concluido = false
                )
            }
        }
    }

    // ========================================
    // COPIAR SÉRIE ANTERIOR
    // ========================================

    suspend fun copiarSerieAnterior(
        serieAtualId: Long
    ) {

        database.withTransaction {

            val atual = requireNotNull(
                treinoDao.buscarSeriePorId(serieAtualId)
            ) {
                "Série não encontrada."
            }

            require(atual.numeroSerie > 1) {
                "Não existe série anterior."
            }

            require(!atual.concluida) {
                "A série atual já foi concluída."
            }

            val anterior = requireNotNull(
                treinoDao.buscarSeriePorNumeroELado(
                    exercicioRealizadoId =
                        atual.exercicioRealizadoId,
                    numeroSerie = atual.numeroSerie - 1,
                    lado = atual.lado
                )
            ) {
                "Série anterior não encontrada."
            }

            require(anterior.concluida) {
                "Conclua a série anterior primeiro."
            }

            treinoDao.atualizarSerie(
                atual.copy(
                    cargaKg = anterior.cargaKg,
                    repeticoes = anterior.repeticoes,
                    duracaoSegundos = anterior.duracaoSegundos,
                    concluida = false
                )
            )
        }
    }

    // ========================================
    // TREINO ANTERIOR
    // ========================================

    suspend fun buscarUltimaExecucao(
        exercicioId: Long,
        sessaoAtualId: Long
    ): ExercicioRealizado? {

        return treinoDao.buscarUltimaExecucao(
            exercicioId = exercicioId,
            sessaoAtualId = sessaoAtualId
        )
    }

    suspend fun buscarSeriesTreinoAnterior(
        exercicioId: Long,
        sessaoAtualId: Long
    ): List<SerieRealizada> {

        return treinoDao.buscarSeriesTreinoAnterior(
            exercicioId = exercicioId,
            sessaoAtualId = sessaoAtualId
        )
    }

    fun listarHistoricoExercicio(
        exercicioId: Long
    ): Flow<List<ExercicioRealizado>> {

        return treinoDao.listarHistoricoExercicio(
            exercicioId
        )
    }

    // ========================================
    // PROGRESSO DO TREINO
    // ========================================

    fun observarProgressoTreino(
        sessaoId: Long
    ): Flow<ProgressoTreino> {

        return combine(

            treinoDao.contarExerciciosDaSessao(sessaoId),

            treinoDao.contarExerciciosConcluidos(sessaoId)

        ) { total, concluidos ->

            ProgressoTreino(
                totalExercicios = total,
                exerciciosConcluidos = concluidos
            )
        }
    }

    // ========================================
    // FINALIZAR TREINO
    // ========================================

    suspend fun finalizarTreino(
        sessaoId: Long,
        duracaoMinutos: Int? = null
    ) {

        validarDuracao(duracaoMinutos)

        database.withTransaction {

            val pendentes =
                treinoDao.contarExerciciosPendentes(sessaoId)

            require(pendentes == 0) {
                "Existem exercícios pendentes."
            }

            check(
                treinoDao.finalizarTreino(
                    sessaoId = sessaoId,
                    duracaoMinutos = duracaoMinutos
                ) == 1
            ) {
                "Não foi possível finalizar o treino."
            }
        }
    }

    suspend fun finalizarTreinoIncompleto(
        sessaoId: Long,
        duracaoMinutos: Int? = null,
        motivo: String? = null
    ) {

        validarDuracao(duracaoMinutos)

        check(
            treinoDao.finalizarTreinoIncompleto(
                sessaoId = sessaoId,
                duracaoMinutos = duracaoMinutos,
                motivo = motivo?.trim()
            ) == 1
        ) {
            "Não foi possível encerrar o treino."
        }
    }

    suspend fun interromperTreino(
        sessaoId: Long,
        motivo: String,
        duracaoMinutos: Int? = null
    ) {

        require(motivo.isNotBlank()) {
            "Informe o motivo da interrupção."
        }

        validarDuracao(duracaoMinutos)

        check(
            treinoDao.interromperTreino(
                sessaoId = sessaoId,
                motivo = motivo.trim(),
                duracaoMinutos = duracaoMinutos
            ) == 1
        ) {
            "Não foi possível interromper o treino."
        }
    }

    suspend fun retomarTreino(
        sessaoId: Long
    ) {

        check(treinoDao.retomarTreino(sessaoId) == 1) {
            "Não foi possível retomar o treino."
        }
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private fun validarEscala(
        valor: Int?
    ) {

        require(valor == null || valor in 0..10) {
            "O valor deve estar entre 0 e 10."
        }
    }

    private fun validarDuracao(
        duracao: Int?
    ) {

        require(duracao == null || duracao > 0) {
            "A duração deve ser positiva."
        }
    }

    private fun validarSerie(
        serie: SerieRealizada
    ) {

        require(serie.numeroSerie > 0) {
            "Número de série inválido."
        }

        serie.cargaKg?.let {

            require(it >= 0 && it.isFinite()) {
                "Informe uma carga válida."
            }
        }

        serie.repeticoes?.let {

            require(it >= 0) {
                "As repetições não podem ser negativas."
            }
        }

        serie.duracaoSegundos?.let {

            require(it > 0) {
                "A duração deve ser positiva."
            }
        }

        serie.rir?.let {

            require(it >= 0) {
                "O RIR não pode ser negativo."
            }
        }

        require(
            serie.tipoSerie in setOf(
                "EFETIVA",
                "AQUECIMENTO"
            )
        ) {
            "Tipo de série inválido."
        }

        require(
            serie.lado in setOf(
                "AMBOS",
                "DIREITO",
                "ESQUERDO"
            )
        ) {
            "Lado inválido."
        }

        if (serie.concluida) {

            require(
                (serie.repeticoes ?: 0) > 0 ||
                        (serie.duracaoSegundos ?: 0) > 0
            ) {
                "Informe as repetições ou a duração da série."
            }
        }
    }
}

// ============================================
// MODELO DE PROGRESSO DO TREINO
// ============================================

data class ProgressoTreino(

    val totalExercicios: Int,

    val exerciciosConcluidos: Int

) {

    val exerciciosPendentes: Int
        get() = (totalExercicios - exerciciosConcluidos)
            .coerceAtLeast(0)

    val percentual: Float
        get() = if (totalExercicios > 0) {

            (
                    exerciciosConcluidos.toFloat() /
                            totalExercicios.toFloat()
                    ).coerceIn(0f, 1f)

        } else {
            0f
        }

    val finalizado: Boolean
        get() = totalExercicios > 0 &&
                totalExercicios == exerciciosConcluidos
}