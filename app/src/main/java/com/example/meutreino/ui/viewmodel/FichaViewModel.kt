package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.data.local.entity.FichaExercicio
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FichaViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val fichaRepository =
        container.fichaRepository

    private val exercicioRepository =
        container.exercicioRepository

    val fichasAtivas = fichaRepository
        .listarFichasAtivas()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val fichasArquivadas = fichaRepository
        .listarFichasArquivadas()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val exercicios = exercicioRepository
        .listarExercicios()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    var formularioAberto by mutableStateOf(false)
        private set

    var fichaEmEdicao by mutableStateOf<Ficha?>(null)
        private set

    var nomeFicha by mutableStateOf("")

    var tituloFicha by mutableStateOf("")

    var modalidade by mutableStateOf("MUSCULACAO")
        private set

    var exerciciosSelecionados by mutableStateOf(
        emptyList<ExercicioFormulario>()
    )
        private set

    var salvando by mutableStateOf(false)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var mensagem by mutableStateOf<String?>(null)
        private set

    // ========================================
    // NOVA FICHA
    // ========================================

    fun novaFicha(
        modalidadeInicial: String = "MUSCULACAO"
    ) {

        if (salvando) return

        limparFormulario()

        modalidade = modalidadeInicial

        formularioAberto = true
    }

    fun alterarModalidade(novaModalidade: String) {

        if (exerciciosSelecionados.isNotEmpty()) {

            erro = "Remova os exercícios antes de trocar a modalidade."

            return
        }

        modalidade = novaModalidade
    }

    // ========================================
    // EDIÇÃO E DUPLICAÇÃO
    // ========================================

    fun abrirFicha(
        ficha: Ficha,
        duplicar: Boolean = false
    ) {

        if (salvando) return

        viewModelScope.launch {

            salvando = true

            try {

                val itens = fichaRepository
                    .buscarExerciciosDaFicha(ficha.id)

                val formulario = itens.map { item ->

                    val exercicio = requireNotNull(
                        exercicioRepository.buscarPorId(
                            item.exercicioId
                        )
                    ) {
                        "Exercício não encontrado."
                    }

                    ExercicioFormulario(

                        exercicio = exercicio,

                        series =
                            item.seriesPlanejadas.toString(),

                        repeticoesMinimas =
                            item.repeticoesMinimas
                                ?.toString().orEmpty(),

                        repeticoesMaximas =
                            item.repeticoesMaximas
                                ?.toString().orEmpty(),

                        carga =
                            item.cargaPlanejada
                                ?.toString().orEmpty(),

                        respiracoes =
                            item.respiracoesPlanejadas
                                ?.toString().orEmpty(),

                        duracaoOriginal =
                            item.duracaoSegundos,

                        observacoes =
                            item.observacoes.orEmpty()
                    )
                }

                fichaEmEdicao =
                    if (duplicar) null else ficha

                nomeFicha =
                    if (duplicar) "" else ficha.nome

                tituloFicha =
                    if (duplicar) {
                        "${ficha.titulo} (cópia)"
                    } else {
                        ficha.titulo
                    }

                modalidade = ficha.modalidade

                exerciciosSelecionados = formulario

                formularioAberto = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message ?: "Erro ao carregar ficha."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // EXERCÍCIOS E POSTURAS
    // ========================================

    fun adicionarExercicio(exercicio: Exercicio) {

        if (exercicio.modalidade != modalidade) return

        exerciciosSelecionados =
            exerciciosSelecionados + ExercicioFormulario(

                exercicio = exercicio,

                series = if (modalidade == "YOGA") {
                    "1"
                } else {
                    "3"
                }
            )
    }

    fun removerExercicio(indice: Int) {

        exerciciosSelecionados =
            exerciciosSelecionados.filterIndexed { index, _ ->
                index != indice
            }
    }

    fun atualizarExercicio(
        indice: Int,
        item: ExercicioFormulario
    ) {

        exerciciosSelecionados =
            exerciciosSelecionados.mapIndexed { index, atual ->
                if (index == indice) item else atual
            }
    }

    // ========================================
    // SALVAR
    // ========================================

    fun salvarFicha() {

        if (salvando) return

        viewModelScope.launch {

            salvando = true
            erro = null

            try {

                val atual = fichaEmEdicao

                val ficha = atual?.copy(

                    nome = nomeFicha.trim(),

                    titulo = tituloFicha.trim(),

                    modalidade = modalidade

                ) ?: Ficha(

                    nome = nomeFicha.trim(),

                    titulo = tituloFicha.trim(),

                    modalidade = modalidade,

                    ordemExibicao =
                        (fichasAtivas.value.maxOfOrNull {
                            it.ordemExibicao
                        } ?: -1) + 1
                )

                val planejamento =
                    exerciciosSelecionados.mapIndexed {
                            indice, item ->

                        item.converterParaEntidade(
                            fichaId = ficha.id,
                            ordem = indice
                        )
                    }

                if (atual == null) {

                    fichaRepository.cadastrarFicha(
                        ficha,
                        planejamento
                    )

                    mensagem = "Ficha cadastrada!"

                } else {

                    fichaRepository.atualizarFicha(
                        ficha,
                        planejamento
                    )

                    mensagem = "Ficha atualizada!"
                }

                formularioAberto = false

                limparFormulario()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message ?: "Erro ao salvar ficha."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // ARQUIVAMENTO
    // ========================================

    fun arquivarFicha(id: Long) {

        executarAcao("Ficha arquivada!") {

            fichaRepository.arquivarFicha(id)
        }
    }

    fun reativarFicha(id: Long) {

        executarAcao("Ficha recuperada!") {

            fichaRepository.reativarFicha(id)
        }
    }

    private fun executarAcao(
        sucesso: String,
        acao: suspend () -> Unit
    ) {

        if (salvando) return

        viewModelScope.launch {

            salvando = true

            try {

                acao()

                mensagem = sucesso

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message ?: "Erro ao realizar operação."

            } finally {

                salvando = false
            }
        }
    }

    fun fecharFormulario() {

        if (salvando) return

        formularioAberto = false

        limparFormulario()
    }

    fun limparMensagem() {
        mensagem = null
    }

    fun limparErro() {
        erro = null
    }

    private fun limparFormulario() {

        fichaEmEdicao = null
        nomeFicha = ""
        tituloFicha = ""
        modalidade = "MUSCULACAO"
        exerciciosSelecionados = emptyList()
        erro = null
    }
}

// ============================================
// MODELO DO FORMULÁRIO
// ============================================

data class ExercicioFormulario(

    val exercicio: Exercicio,

    val series: String = "3",

    val repeticoesMinimas: String = "",

    val repeticoesMaximas: String = "",

    val carga: String = "",

    val respiracoes: String = "",

    val duracaoOriginal: Int? = null,

    val observacoes: String = ""

) {

    fun converterParaEntidade(
        fichaId: Long,
        ordem: Int
    ): FichaExercicio {

        fun inteiroOpcional(
            valor: String,
            campo: String
        ): Int? {

            if (valor.isBlank()) return null

            return requireNotNull(valor.toIntOrNull()) {
                "${exercicio.nome}: $campo inválido."
            }
        }

        val yoga = exercicio.modalidade == "YOGA"

        val quantidadeSeries = if (yoga) {

            1

        } else {

            requireNotNull(series.toIntOrNull()) {
                "Informe as séries de ${exercicio.nome}."
            }
        }

        val cargaConvertida =
            if (carga.isBlank() || yoga) {

                null

            } else {

                requireNotNull(
                    carga.replace(",", ".").toDoubleOrNull()
                ) {
                    "Carga inválida em ${exercicio.nome}."
                }
            }

        val repeticoes = inteiroOpcional(
            repeticoesMinimas,
            "repetições"
        )

        return FichaExercicio(

            fichaId = fichaId,

            exercicioId = exercicio.id,

            seriesPlanejadas = quantidadeSeries,

            repeticoesMinimas = repeticoes,

            repeticoesMaximas = if (yoga) {

                repeticoes

            } else {

                inteiroOpcional(
                    repeticoesMaximas,
                    "repetições máximas"
                )
            },

            cargaPlanejada = cargaConvertida,

            respiracoesPlanejadas = if (yoga) {

                inteiroOpcional(
                    respiracoes,
                    "respirações"
                )

            } else {

                null
            },

            duracaoSegundos = duracaoOriginal,

            ordemExibicao = ordem,

            observacoes = observacoes.trim()
                .takeIf { it.isNotEmpty() }
        )
    }
}