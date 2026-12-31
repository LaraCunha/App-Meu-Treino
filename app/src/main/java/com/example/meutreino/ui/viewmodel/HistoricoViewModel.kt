package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import androidx.room.withTransaction

import com.example.meutreino.data.local.dao.ItemHistorico
import com.example.meutreino.data.local.entity.*
import com.example.meutreino.data.repository.ResumoCorrida
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.time.YearMonth

// ============================================
// DETALHES DA MUSCULAÇÃO
// ============================================

data class ExercicioHistorico(

    val exercicio: ExercicioRealizado,

    val series: List<SerieRealizada>
)

// ============================================
// DETALHES DA CORRIDA
// ============================================

data class CorridaHistorico(

    val corrida: Corrida,

    val intervalos: List<IntervaloCorrida>,

    val resumo: ResumoCorrida
)

// ============================================
// DETALHES DA YOGA
// ============================================

data class YogaHistorico(

    val pratica: PraticaYoga,

    val posturas: List<PosturaYoga>
)

// ============================================
// DETALHES COMPLETOS DA SESSÃO
// ============================================

data class DetalhesHistorico(

    val sessaoId: Long,

    val exercicios: List<ExercicioHistorico> =
        emptyList(),

    val corridas: List<CorridaHistorico> =
        emptyList(),

    val praticas: List<YogaHistorico> =
        emptyList(),

    val avaliacao: AvaliacaoTreino? = null,

    val registrosRespiratorios:
    List<RegistroRespiratorio> = emptyList()
)

// ============================================
// VIEWMODEL DO HISTÓRICO
// ============================================

class HistoricoViewModel(

    private val container: AppContainer

) : ViewModel() {

    private val banco = container.database

    private val historicoDao =
        banco.historicoDao()

    // ========================================
    // ESTADOS
    // ========================================

    var mesSelecionado by mutableStateOf(
        YearMonth.now()
    )
        private set

    var modalidade by mutableStateOf("Todos")
        private set

    var todosOsMeses by mutableStateOf(false)
        private set

    var sessaoExpandida by mutableStateOf<Long?>(null)
        private set

    var detalhes by mutableStateOf<DetalhesHistorico?>(null)
        private set

    var carregandoDetalhes by mutableStateOf(false)
        private set

    var excluindo by mutableStateOf(false)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var mensagem by mutableStateOf<String?>(null)
        private set

    private var tarefaDetalhes: Job? = null

    // ========================================
    // HISTÓRICO REATIVO
    // ========================================

    val historico = historicoDao
        .listarHistorico()
        .catch { e ->

            erro = e.message
                ?: "Não foi possível carregar o histórico."

            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // ========================================
    // FILTRAGEM
    // ========================================

    fun filtrarHistorico(
        lista: List<ItemHistorico>
    ): List<ItemHistorico> {

        return lista.filter { item ->

            val correspondeMes =
                todosOsMeses ||
                        YearMonth.from(item.dia) ==
                        mesSelecionado

            val correspondeModalidade =
                modalidade == "Todos" ||
                        modalidade == item.modalidade

            correspondeMes && correspondeModalidade
        }
    }

    fun alterarModalidade(
        novaModalidade: String
    ) {

        modalidade = novaModalidade

        recolherDetalhes()
    }

    fun mesAnterior() {

        mesSelecionado =
            mesSelecionado.minusMonths(1)

        todosOsMeses = false

        recolherDetalhes()
    }

    fun proximoMes() {

        if (mesSelecionado >= YearMonth.now()) {
            return
        }

        mesSelecionado =
            mesSelecionado.plusMonths(1)

        todosOsMeses = false

        recolherDetalhes()
    }

    fun voltarMesAtual() {

        mesSelecionado = YearMonth.now()

        todosOsMeses = false

        recolherDetalhes()
    }

    fun alternarTodosOsMeses() {

        todosOsMeses = !todosOsMeses

        recolherDetalhes()
    }

    // ========================================
    // EXPANDIR E RECOLHER
    // ========================================

    fun alternarDetalhes(
        sessaoId: Long
    ) {

        if (sessaoExpandida == sessaoId) {

            recolherDetalhes()

        } else {

            carregarDetalhes(sessaoId)
        }
    }

    private fun recolherDetalhes() {

        tarefaDetalhes?.cancel()

        tarefaDetalhes = null

        sessaoExpandida = null

        detalhes = null

        carregandoDetalhes = false
    }

    // ========================================
    // CARREGAR DETALHES
    // ========================================

    private fun carregarDetalhes(
        sessaoId: Long
    ) {

        tarefaDetalhes?.cancel()

        sessaoExpandida = sessaoId

        detalhes = null

        carregandoDetalhes = true

        tarefaDetalhes = viewModelScope.launch {

            try {

                val resultado = banco.withTransaction {

                    val treinoDao = banco.treinoDao()

                    val corridaDao = banco.corridaDao()

                    val yogaDao = banco.yogaDao()

                    // ============================
                    // MUSCULAÇÃO
                    // ============================

                    val exercicios =
                        treinoDao.buscarExerciciosDaSessao(
                            sessaoId
                        )

                    val series =
                        historicoDao.buscarSeriesDaSessao(
                            sessaoId
                        ).groupBy {
                            it.exercicioRealizadoId
                        }

                    val exerciciosDetalhados =
                        exercicios.map { exercicio ->

                            ExercicioHistorico(

                                exercicio = exercicio,

                                series =
                                    series[exercicio.id]
                                        .orEmpty()
                            )
                        }

                    // ============================
                    // CORRIDA
                    // ============================

                    val corridas =
                        historicoDao.buscarCorridas(
                            sessaoId
                        )

                    val corridasDetalhadas =
                        corridas.map { corrida ->

                            val intervalos =
                                corridaDao.buscarIntervalos(
                                    corrida.id
                                )

                            val resumo =
                                container.atividadeRepository
                                    .calcularResumoCorrida(
                                        corrida,
                                        intervalos
                                    )

                            CorridaHistorico(

                                corrida = corrida,

                                intervalos = intervalos,

                                resumo = resumo
                            )
                        }

                    // ============================
                    // YOGA
                    // ============================

                    val praticas =
                        historicoDao.buscarPraticasYoga(
                            sessaoId
                        )

                    val praticasDetalhadas =
                        praticas.map { pratica ->

                            YogaHistorico(

                                pratica = pratica,

                                posturas =
                                    yogaDao.buscarPosturas(
                                        pratica.id
                                    )
                            )
                        }

                    // ============================
                    // RESULTADO
                    // ============================

                    DetalhesHistorico(

                        sessaoId = sessaoId,

                        exercicios = exerciciosDetalhados,

                        corridas = corridasDetalhadas,

                        praticas = praticasDetalhadas,

                        avaliacao =
                            historicoDao.buscarAvaliacao(
                                sessaoId
                            ),

                        registrosRespiratorios =
                            historicoDao
                                .buscarRegistrosRespiratorios(
                                    sessaoId
                                )
                    )
                }

                if (sessaoExpandida == sessaoId) {

                    detalhes = resultado
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (sessaoExpandida == sessaoId) {

                    sessaoExpandida = null

                    erro = e.message
                        ?: "Erro ao carregar os detalhes."
                }

            } finally {

                if (
                    sessaoExpandida == sessaoId ||
                    sessaoExpandida == null
                ) {

                    carregandoDetalhes = false
                }
            }
        }
    }

    // ========================================
    // EXCLUIR TREINO REALIZADO
    // ========================================

    fun excluirTreino(
        sessaoId: Long
    ) {

        if (excluindo) return

        excluindo = true

        erro = null

        viewModelScope.launch {

            try {

                val quantidade =
                    historicoDao.excluirTreinoRealizado(
                        sessaoId
                    )

                check(quantidade == 1) {

                    "O treino não foi encontrado ou ainda " +
                            "está em andamento."
                }

                if (sessaoExpandida == sessaoId) {

                    recolherDetalhes()
                }

                mensagem =
                    "Treino excluído do histórico."

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível excluir o treino."

            } finally {

                excluindo = false
            }
        }
    }

    // ========================================
    // MENSAGENS
    // ========================================

    fun limparMensagem() {
        mensagem = null
    }

    fun limparErro() {
        erro = null
    }
}