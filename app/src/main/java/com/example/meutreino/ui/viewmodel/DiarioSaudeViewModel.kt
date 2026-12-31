package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import androidx.room.withTransaction

import com.example.meutreino.data.local.entity.Diario
import com.example.meutreino.data.local.entity.RegistroRespiratorio
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

// ============================================
// FORMULÁRIO DE BEM-ESTAR
// ============================================

data class FormularioBemEstar(

    val horasSono: String = "",

    val minutosSono: String = "",

    val qualidadeSono: Int? = null,

    val humor: Int? = null,

    val motivacao: Int? = null,

    val disposicao: Int? = null,

    val cansaco: Int? = null,

    val estresse: Int? = null,

    val estadoSaude: String? = null,

    val faseCiclo: String? = null,

    val motivoDescanso: String? = null,

    val observacoesDescanso: String = ""
) {

    companion object {

        fun deDiario(
            diario: Diario?
        ): FormularioBemEstar {

            return FormularioBemEstar(

                horasSono = diario?.sonoMinutos
                    ?.let {
                        (it / 60).toString()
                    }.orEmpty(),

                minutosSono = diario?.sonoMinutos
                    ?.let {
                        (it % 60).toString()
                    }.orEmpty(),

                qualidadeSono = diario?.qualidadeSono,

                humor = diario?.humor,

                motivacao = diario?.motivacao,

                disposicao = diario?.disposicao,

                cansaco = diario?.cansaco,

                estresse = diario?.estresse,

                estadoSaude = diario?.estadoSaude,

                faseCiclo = diario?.faseCiclo,

                motivoDescanso = diario?.motivoDescanso,

                observacoesDescanso =
                    diario?.observacoesDescanso.orEmpty()
            )
        }
    }
}

// ============================================
// FORMULÁRIO RESPIRATÓRIO
// ============================================

data class FormularioRespiratorio(

    val id: Long = 0,

    val sessaoId: Long? = null,

    val momento: String = "FORA_TREINO",

    val horario: String = "",

    val faltaDeAr: Boolean? = null,

    val chiado: Boolean? = null,

    val tosse: Boolean? = null,

    val apertoNoPeito: Boolean? = null,

    val intensidade: Int? = null,

    val usoBombinha: Boolean? = null,

    val horarioBombinha: String = "",

    val recuperacao: String = "",

    val ambiente: String = "",

    val observacoes: String = ""
) {

    companion object {

        fun deRegistro(
            registro: RegistroRespiratorio
        ): FormularioRespiratorio {

            val formato =
                DateTimeFormatter.ofPattern("HH:mm")

            return FormularioRespiratorio(

                id = registro.id,

                sessaoId = registro.sessaoId,

                momento = registro.momento,

                horario = registro.horario
                    ?.format(formato)
                    .orEmpty(),

                faltaDeAr = registro.faltaDeAr,

                chiado = registro.chiado,

                tosse = registro.tosse,

                apertoNoPeito =
                    registro.apertoNoPeito,

                intensidade =
                    registro.intensidadeSintomas,

                usoBombinha = registro.usoBombinha,

                horarioBombinha =
                    registro.horarioBombinha
                        ?.format(formato)
                        .orEmpty(),

                recuperacao =
                    registro.recuperacaoMinutos
                        ?.toString()
                        .orEmpty(),

                ambiente =
                    registro.condicaoAmbiental
                        .orEmpty(),

                observacoes =
                    registro.observacoes.orEmpty()
            )
        }
    }
}

// ============================================
// VIEWMODEL
// ============================================

class DiarioSaudeViewModel(

    private val container: AppContainer

) : ViewModel() {

    private val repository =
        container.saudeRepository

    private val banco =
        container.database

    // ========================================
    // ESTADOS GERAIS
    // ========================================

    var dataSelecionada by mutableStateOf(
        LocalDate.now()
    )
        private set

    var salvando by mutableStateOf(false)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var mensagem by mutableStateOf<String?>(null)
        private set

    // ========================================
    // BEM-ESTAR
    // ========================================

    var bemEstar by mutableStateOf(
        FormularioBemEstar()
    )

    var editandoBemEstar by mutableStateOf(false)
        private set

    // ========================================
    // RESPIRATÓRIO
    // ========================================

    var respiratorio by mutableStateOf(
        FormularioRespiratorio()
    )

    var editandoRespiratorio by mutableStateOf(false)
        private set

    // ========================================
    // CONSULTAS
    // ========================================

    fun observarDiario(
        data: LocalDate
    ) = repository.observarDiario(data)

    fun observarRespiratorios(
        data: LocalDate
    ) = repository.listarRegistrosRespiratorios(
        data
    )

    fun observarTreinos(
        data: LocalDate
    ) = container.treinoRepository
        .listarTreinosDoDia(data)

    // ========================================
    // NAVEGAÇÃO ENTRE DATAS
    // ========================================

    fun selecionarData(
        data: LocalDate
    ) {

        if (salvando) return

        if (editandoBemEstar || editandoRespiratorio) {
            return
        }

        if (data.isAfter(LocalDate.now())) {

            erro = "Não é possível selecionar uma data futura."

            return
        }

        dataSelecionada = data
    }

    fun diaAnterior() {

        selecionarData(
            dataSelecionada.minusDays(1)
        )
    }

    fun proximoDia() {

        selecionarData(
            dataSelecionada.plusDays(1)
        )
    }

    fun hoje() {

        selecionarData(LocalDate.now())
    }

    // ========================================
    // EDITAR BEM-ESTAR
    // ========================================

    fun abrirBemEstar(
        diario: Diario?
    ) {

        if (salvando) return

        bemEstar =
            FormularioBemEstar.deDiario(diario)

        editandoBemEstar = true
    }

    fun fecharBemEstar() {

        if (salvando) return

        editandoBemEstar = false

        bemEstar = FormularioBemEstar()
    }

    // ========================================
    // SALVAR BEM-ESTAR
    // ========================================

    fun salvarBemEstar() {

        val formulario = bemEstar

        val data = dataSelecionada

        executar(
            sucesso = "Bem-estar registrado!"
        ) {

            val sonoMinutos = converterSono(
                formulario.horasSono,
                formulario.minutosSono
            )

            banco.withTransaction {

                repository.salvarCondicoesPessoais(

                    data = data,

                    humor = formulario.humor,

                    motivacao = formulario.motivacao,

                    disposicao = formulario.disposicao,

                    cansaco = formulario.cansaco,

                    estresse = formulario.estresse
                )

                repository.salvarSono(

                    data = data,

                    sonoMinutos = sonoMinutos,

                    qualidadeSono =
                        formulario.qualidadeSono
                )

                repository.salvarSaude(

                    data = data,

                    estadoSaude =
                        formulario.estadoSaude,

                    faseCiclo =
                        formulario.faseCiclo
                )

                repository.salvarDescanso(

                    data = data,

                    motivo =
                        formulario.motivoDescanso,

                    observacoes =
                        formulario.observacoesDescanso
                )
            }

            editandoBemEstar = false

            bemEstar = FormularioBemEstar()
        }
    }

    // ========================================
    // LIMPAR BEM-ESTAR
    // ========================================

    fun limparBemEstar() {

        val data = dataSelecionada

        executar(
            sucesso = "Avaliação de bem-estar removida."
        ) {

            banco.withTransaction {

                repository.salvarCondicoesPessoais(
                    data,
                    null,
                    null,
                    null,
                    null,
                    null
                )

                repository.salvarSono(
                    data,
                    null,
                    null
                )

                repository.salvarSaude(
                    data,
                    null,
                    null
                )

                repository.salvarDescanso(
                    data,
                    null,
                    null
                )
            }

            editandoBemEstar = false

            bemEstar = FormularioBemEstar()
        }
    }

    // ========================================
    // NOVO REGISTRO RESPIRATÓRIO
    // ========================================

    fun novoRespiratorio() {

        if (salvando) return

        respiratorio = FormularioRespiratorio(

            horario = if (
                dataSelecionada == LocalDate.now()
            ) {

                LocalTime.now().format(
                    DateTimeFormatter.ofPattern(
                        "HH:mm"
                    )
                )

            } else {

                ""
            }
        )

        editandoRespiratorio = true
    }

    // ========================================
    // EDITAR REGISTRO RESPIRATÓRIO
    // ========================================

    fun editarRespiratorio(
        registro: RegistroRespiratorio
    ) {

        if (salvando) return

        respiratorio =
            FormularioRespiratorio.deRegistro(
                registro
            )

        editandoRespiratorio = true
    }

    fun fecharRespiratorio() {

        if (salvando) return

        editandoRespiratorio = false

        respiratorio = FormularioRespiratorio()
    }

    // ========================================
    // SALVAR REGISTRO RESPIRATÓRIO
    // ========================================

    fun salvarRespiratorio() {

        val formulario = respiratorio

        val data = dataSelecionada

        executar(
            sucesso = "Registro respiratório salvo!"
        ) {

            val horario = converterHorario(
                formulario.horario,
                "Horário do registro"
            )

            val horarioBombinha =
                if (formulario.usoBombinha == true) {

                    converterHorario(
                        formulario.horarioBombinha,
                        "Horário da bombinha"
                    )

                } else {

                    null
                }

            val recuperacao =
                if (formulario.recuperacao.isBlank()) {

                    null

                } else {

                    requireNotNull(
                        formulario.recuperacao
                            .trim()
                            .toIntOrNull()
                            ?.takeIf {
                                it >= 0
                            }
                    ) {
                        "Informe um tempo de recuperação válido."
                    }
                }

            val sintomas = listOf(
                formulario.faltaDeAr,
                formulario.chiado,
                formulario.tosse,
                formulario.apertoNoPeito
            )

            require(
                sintomas.any { it != null } ||
                        formulario.intensidade != null ||
                        formulario.usoBombinha != null ||
                        formulario.observacoes.isNotBlank() ||
                        formulario.ambiente.isNotBlank() ||
                        recuperacao != null
            ) {
                "Preencha pelo menos uma informação respiratória."
            }

            require(
                !(
                        sintomas.any { it == true } &&
                                formulario.intensidade == 0
                        )
            ) {
                "Revise a intensidade dos sintomas informados."
            }

            require(
                !(
                        sintomas.all { it == false } &&
                                (formulario.intensidade ?: 0) > 0
                        )
            ) {
                "Você marcou ausência de sintomas e intensidade positiva."
            }

            banco.withTransaction {

                val diario =
                    repository.obterOuCriarDiario(data)

                if (formulario.id != 0L) {

                    val existente = requireNotNull(
                        banco.respiratorioDao()
                            .buscarRegistroPorId(
                                formulario.id
                            )
                    ) {
                        "O registro não foi encontrado."
                    }

                    require(
                        existente.diarioId == diario.id
                    ) {
                        "O registro pertence a outra data."
                    }
                }

                repository.salvarRegistroRespiratorio(

                    RegistroRespiratorio(

                        id = formulario.id,

                        diarioId = diario.id,

                        sessaoId =
                            if (formulario.momento == "FORA_TREINO") {
                                null
                            } else {
                                formulario.sessaoId
                            },

                        momento = formulario.momento,

                        horario = horario,

                        faltaDeAr = formulario.faltaDeAr,

                        chiado = formulario.chiado,

                        tosse = formulario.tosse,

                        apertoNoPeito =
                            formulario.apertoNoPeito,

                        intensidadeSintomas =
                            formulario.intensidade,

                        usoBombinha =
                            formulario.usoBombinha,

                        horarioBombinha =
                            horarioBombinha,

                        recuperacaoMinutos =
                            recuperacao,

                        condicaoAmbiental =
                            formulario.ambiente
                                .trim()
                                .ifBlank { null },

                        observacoes =
                            formulario.observacoes
                                .trim()
                                .ifBlank { null }
                    )
                )
            }

            editandoRespiratorio = false

            respiratorio = FormularioRespiratorio()
        }
    }

    // ========================================
    // EXCLUIR REGISTRO RESPIRATÓRIO
    // ========================================

    fun excluirRespiratorio(
        id: Long
    ) {

        executar(
            sucesso = "Registro respiratório excluído."
        ) {

            check(
                banco.respiratorioDao()
                    .excluirRegistro(id) == 1
            ) {
                "Registro respiratório não encontrado."
            }
        }
    }

    // ========================================
    // CONVERSÃO DO SONO
    // ========================================

    private fun converterSono(
        horas: String,
        minutos: String
    ): Int? {

        if (
            horas.isBlank() &&
            minutos.isBlank()
        ) {

            return null
        }

        val h = if (horas.isBlank()) {

            0

        } else {

            requireNotNull(
                horas.trim().toIntOrNull()
            ) {
                "Informe as horas de sono corretamente."
            }
        }

        val m = if (minutos.isBlank()) {

            0

        } else {

            requireNotNull(
                minutos.trim().toIntOrNull()
            ) {
                "Informe os minutos de sono corretamente."
            }
        }

        require(h in 0..24) {
            "As horas devem estar entre 0 e 24."
        }

        require(m in 0..59) {
            "Os minutos devem estar entre 0 e 59."
        }

        val total = h * 60 + m

        require(total <= 1440) {
            "O tempo de sono não pode ultrapassar 24 horas."
        }

        return total
    }

    // ========================================
    // CONVERSÃO DE HORÁRIO
    // ========================================

    private fun converterHorario(
        texto: String,
        nome: String
    ): LocalTime? {

        if (texto.isBlank()) return null

        val formato = DateTimeFormatter
            .ofPattern("HH:mm")
            .withResolverStyle(
                ResolverStyle.STRICT
            )

        return runCatching {

            LocalTime.parse(
                texto.trim(),
                formato
            )

        }.getOrNull()
            ?: error(
                "$nome inválido. Utilize o formato HH:mm."
            )
    }

    // ========================================
    // EXECUÇÃO DAS OPERAÇÕES
    // ========================================

    private fun executar(
        sucesso: String,
        operacao: suspend () -> Unit
    ) {

        if (salvando) return

        salvando = true

        erro = null

        viewModelScope.launch {

            try {

                operacao()

                mensagem = sucesso

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível completar a operação."

            } finally {

                salvando = false
            }
        }
    }

    fun limparMensagem() {
        mensagem = null
    }

    fun limparErro() {
        erro = null
    }
}