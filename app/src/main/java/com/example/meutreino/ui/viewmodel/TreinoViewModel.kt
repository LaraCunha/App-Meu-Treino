package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.meutreino.data.local.entity.*
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TreinoViewModel(
    private val container: AppContainer,
    val sessaoId: Long
) : ViewModel() {

    private val repository = container.treinoRepository

    // ========================================
    // DADOS DA SESSÃO
    // ========================================

    val sessao = repository
        .observarSessao(sessaoId)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val exercicios = repository
        .listarExerciciosDaSessao(sessaoId)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val progresso = repository
        .observarProgressoTreino(sessaoId)

    // ========================================
    // ESTADOS DA INTERFACE
    // ========================================

    var erro by mutableStateOf<String?>(null)
        private set

    var finalizado by mutableStateOf(false)
        private set

    var finalizando by mutableStateOf(false)
        private set

    var voltarSolicitado by mutableStateOf(false)
        private set

    var operacoesPendentes by mutableStateOf(0)
        private set

    // ========================================
    // FILA DE SALVAMENTO
    // ========================================

    private val fila = Channel<suspend () -> Unit>(
        Channel.UNLIMITED
    )

    init {

        viewModelScope.launch {

            for (operacao in fila) {

                try {

                    operacao()

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    erro = e.message
                        ?: "Não foi possível salvar os dados."

                    finalizando = false

                } finally {

                    operacoesPendentes--
                }
            }
        }
    }

    private fun executar(
        operacao: suspend () -> Unit
    ) {

        operacoesPendentes++

        val resultado = fila.trySend(operacao)

        if (resultado.isFailure) {

            operacoesPendentes--

            erro = "Não foi possível iniciar o salvamento."
        }
    }

    // ========================================
    // SÉRIES
    // ========================================

    fun listarSeries(exercicioRealizadoId: Long) =
        repository.listarSeries(exercicioRealizadoId)

    fun salvarSerie(
        serie: SerieRealizada
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.salvarSerie(serie)
        }
    }

    fun adicionarSerie(
        exercicioRealizadoId: Long
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.adicionarSerieExtra(
                exercicioRealizadoId
            )
        }
    }

    fun removerSerie(serieId: Long) {

        if (finalizando || finalizado) return

        executar {

            repository.removerSerie(serieId)
        }
    }

    // ========================================
    // TREINO ANTERIOR
    // ========================================

    suspend fun buscarSeriesAnteriores(
        exercicioId: Long
    ): List<SerieRealizada> {

        return repository.buscarSeriesTreinoAnterior(
            exercicioId = exercicioId,
            sessaoAtualId = sessaoId
        )
    }

    suspend fun buscarExecucaoAnterior(
        exercicioId: Long
    ): ExercicioRealizado? {

        return repository.buscarUltimaExecucao(
            exercicioId = exercicioId,
            sessaoAtualId = sessaoId
        )
    }

    // ========================================
    // ESFORÇO
    // ========================================

    fun salvarEsforco(
        exercicioRealizadoId: Long,
        esforco: Int?
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.atualizarEsforco(
                exercicioRealizadoId,
                esforco
            )
        }
    }

    // ========================================
    // OBSERVAÇÕES
    // ========================================

    fun salvarObservacoes(
        exercicioRealizadoId: Long,
        observacoes: String
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.atualizarObservacoes(
                exercicioRealizadoId,
                observacoes
            )
        }
    }

    // ========================================
    // CONCLUSÃO DOS EXERCÍCIOS
    // ========================================

    fun concluirExercicio(
        exercicioRealizadoId: Long,
        esforco: Int?,
        observacoes: String
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.concluirExercicio(
                exercicioRealizadoId = exercicioRealizadoId,
                esforco = esforco,
                observacoes = observacoes
            )
        }
    }

    fun reabrirExercicio(
        exercicioRealizadoId: Long
    ) {

        if (finalizando || finalizado) return

        executar {

            repository.reabrirExercicio(
                exercicioRealizadoId
            )
        }
    }

    // ========================================
    // FINALIZAR TREINO
    // ========================================

    fun finalizarTreino(
        incompleto: Boolean
    ) {

        if (finalizando || finalizado) return

        finalizando = true

        executar {

            if (erro != null) {

                finalizando = false

                return@executar
            }

            if (incompleto) {

                repository.finalizarTreinoIncompleto(
                    sessaoId = sessaoId
                )

            } else {

                repository.finalizarTreino(
                    sessaoId = sessaoId
                )
            }

            finalizado = true
            finalizando = false
        }
    }

    // ========================================
    // SAIR SEM FINALIZAR
    // ========================================

    fun sairDoTreino() {

        if (finalizando || voltarSolicitado) return

        executar {

            if (erro == null) {

                voltarSolicitado = true
            }
        }
    }

    fun mostrarErro(mensagem: String) {
        erro = mensagem
    }

    fun limparErro() {
        erro = null
    }
}