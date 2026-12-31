package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import androidx.room.withTransaction

import com.example.meutreino.data.local.entity.MedidaCorporal
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.time.LocalDate

// ============================================
// TIPOS DE MEDIDAS
// ============================================

enum class TipoMedida(
    val titulo: String,
    val unidade: String
) {

    PESO("Peso", "kg"),

    CINTURA("Cintura", "cm"),

    ABDOMEN("Abdômen", "cm"),

    QUADRIL("Quadril", "cm"),

    BRACO_DIREITO("Braço direito", "cm"),

    BRACO_ESQUERDO("Braço esquerdo", "cm"),

    COXA_DIREITA("Coxa direita", "cm"),

    COXA_ESQUERDA("Coxa esquerda", "cm"),

    PANTURRILHA_DIREITA("Panturrilha direita", "cm"),

    PANTURRILHA_ESQUERDA("Panturrilha esquerda", "cm");

    fun obterValor(
        medida: MedidaCorporal
    ): Double? {

        return when (this) {

            PESO -> medida.pesoKg

            CINTURA -> medida.cinturaCm

            ABDOMEN -> medida.abdomenCm

            QUADRIL -> medida.quadrilCm

            BRACO_DIREITO -> medida.bracoDireitoCm

            BRACO_ESQUERDO -> medida.bracoEsquerdoCm

            COXA_DIREITA -> medida.coxaDireitaCm

            COXA_ESQUERDA -> medida.coxaEsquerdaCm

            PANTURRILHA_DIREITA ->
                medida.panturrilhaDireitaCm

            PANTURRILHA_ESQUERDA ->
                medida.panturrilhaEsquerdaCm
        }
    }
}

// ============================================
// MODELO DE COMPARAÇÃO
// ============================================

data class ComparacaoMedida(

    val tipo: TipoMedida,

    val anterior: Double?,

    val atual: Double?
) {

    val diferenca: Double?
        get() {

            return if (
                anterior != null &&
                atual != null
            ) {

                atual - anterior

            } else {

                null
            }
        }
}

// ============================================
// VIEWMODEL
// ============================================

class MedidasViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val repository =
        container.progressoRepository

    private val dao =
        container.database.medidaCorporalDao()

    // ========================================
    // ESTADOS
    // ========================================

    var formularioAberto by mutableStateOf(false)
        private set

    var medidaOriginal by mutableStateOf<MedidaCorporal?>(null)
        private set

    var dataSelecionada by mutableStateOf(
        LocalDate.now()
    )
        private set

    var valores by mutableStateOf(
        emptyMap<TipoMedida, String>()
    )
        private set

    var observacoes by mutableStateOf("")

    var salvando by mutableStateOf(false)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var mensagem by mutableStateOf<String?>(null)
        private set

    // ========================================
    // HISTÓRICO
    // ========================================

    val historico = repository
        .listarHistoricoMedidas()
        .catch { e ->

            erro = e.message
                ?: "Erro ao carregar medidas."

            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    // ========================================
    // NOVA AVALIAÇÃO
    // ========================================

    fun novaAvaliacao(
        data: LocalDate = LocalDate.now()
    ) {

        if (salvando) return

        if (data.isAfter(LocalDate.now())) {

            erro = "Não é possível registrar medidas futuras."

            return
        }

        salvando = true

        viewModelScope.launch {

            try {

                val existente =
                    dao.buscarPorData(data)

                abrirFormulario(
                    medida = existente,
                    data = data
                )

                if (existente != null) {

                    mensagem =
                        "Você já possui uma avaliação nesta data."
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Erro ao consultar avaliação."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // EDITAR
    // ========================================

    fun editar(
        medida: MedidaCorporal
    ) {

        if (salvando) return

        abrirFormulario(
            medida = medida,
            data = medida.data
        )
    }

    private fun abrirFormulario(
        medida: MedidaCorporal?,
        data: LocalDate
    ) {

        medidaOriginal = medida

        dataSelecionada = data

        valores = TipoMedida.entries.associateWith {
                tipo ->

            medida?.let {
                tipo.obterValor(it)
            }
                ?.toString()
                ?.removeSuffix(".0")
                ?.replace(".", ",")
                .orEmpty()
        }

        observacoes = medida?.observacoes.orEmpty()

        formularioAberto = true

        erro = null
    }

    // ========================================
    // ATUALIZAR CAMPO
    // ========================================

    fun alterarValor(
        tipo: TipoMedida,
        valor: String
    ) {

        if (salvando) return

        if (
            valor.isEmpty() ||
            valor.matches(
                Regex("""\d*([.,]\d*)?""")
            )
        ) {

            valores = valores + (
                    tipo to valor
                    )
        }
    }

    // ========================================
    // CONVERTER VALORES
    // ========================================

    private fun converter(
        tipo: TipoMedida
    ): Double? {

        val texto = valores[tipo]
            .orEmpty()
            .trim()

        if (texto.isBlank()) return null

        val valor = texto
            .replace(",", ".")
            .toDoubleOrNull()

        require(
            valor != null &&
                    valor > 0 &&
                    valor.isFinite()
        ) {

            "Informe um valor válido para ${tipo.titulo}."
        }

        return valor
    }

    // ========================================
    // SALVAR AVALIAÇÃO
    // ========================================

    fun salvar() {

        if (salvando) return

        salvando = true

        viewModelScope.launch {

            try {

                val original = medidaOriginal

                val medida = MedidaCorporal(

                    id = original?.id ?: 0,

                    data = dataSelecionada,

                    pesoKg = converter(
                        TipoMedida.PESO
                    ),

                    cinturaCm = converter(
                        TipoMedida.CINTURA
                    ),

                    abdomenCm = converter(
                        TipoMedida.ABDOMEN
                    ),

                    quadrilCm = converter(
                        TipoMedida.QUADRIL
                    ),

                    bracoDireitoCm = converter(
                        TipoMedida.BRACO_DIREITO
                    ),

                    bracoEsquerdoCm = converter(
                        TipoMedida.BRACO_ESQUERDO
                    ),

                    coxaDireitaCm = converter(
                        TipoMedida.COXA_DIREITA
                    ),

                    coxaEsquerdaCm = converter(
                        TipoMedida.COXA_ESQUERDA
                    ),

                    panturrilhaDireitaCm = converter(
                        TipoMedida.PANTURRILHA_DIREITA
                    ),

                    panturrilhaEsquerdaCm = converter(
                        TipoMedida.PANTURRILHA_ESQUERDA
                    ),

                    observacoes = observacoes
                        .trim()
                        .ifBlank { null }
                )

                container.database.withTransaction {

                    val existente =
                        dao.buscarPorData(dataSelecionada)

                    check(existente == original) {

                        "Essa avaliação foi alterada. " +
                                "Feche e abra novamente para revisar."
                    }

                    repository.salvarMedida(medida)
                }

                mensagem = if (original == null) {

                    "Avaliação cadastrada!"

                } else {

                    "Avaliação atualizada!"
                }

                limparFormulario()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Erro ao salvar medidas."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // EXCLUIR
    // ========================================

    fun excluir(
        medida: MedidaCorporal
    ) {

        if (salvando) return

        salvando = true

        viewModelScope.launch {

            try {

                container.database.withTransaction {

                    check(
                        dao.buscarPorId(medida.id) == medida
                    ) {

                        "A avaliação foi alterada ou removida."
                    }

                    check(
                        dao.excluirMedida(medida.id) == 1
                    ) {

                        "Não foi possível excluir a avaliação."
                    }
                }

                mensagem = "Avaliação excluída!"

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Erro ao excluir avaliação."

            } finally {

                salvando = false
            }
        }
    }

    // ========================================
    // COMPARAR AVALIAÇÕES
    // ========================================

    fun comparar(
        primeira: MedidaCorporal,
        segunda: MedidaCorporal
    ): List<ComparacaoMedida> {

        return TipoMedida.entries.map { tipo ->

            ComparacaoMedida(

                tipo = tipo,

                anterior = tipo.obterValor(
                    primeira
                ),

                atual = tipo.obterValor(
                    segunda
                )
            )
        }
    }

    // ========================================
    // LIMPEZA
    // ========================================

    fun fecharFormulario() {

        if (salvando) return

        limparFormulario()
    }

    private fun limparFormulario() {

        formularioAberto = false

        medidaOriginal = null

        dataSelecionada = LocalDate.now()

        valores = emptyMap()

        observacoes = ""
    }

    fun limparErro() {

        erro = null
    }

    fun limparMensagem() {

        mensagem = null
    }
}