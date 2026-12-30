package com.example.meutreino.data.repository

import androidx.room.withTransaction

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.local.entity.*

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

class SaudeRepository(
    private val database: AppDatabase
) {

    private val diarioDao = database.diarioDao()
    private val respiratorioDao = database.respiratorioDao()
    private val dorDao = database.dorMuscularDao()

    // ========================================
    // DIÁRIO
    // ========================================

    fun observarDiario(
        data: LocalDate
    ): Flow<Diario?> {

        return diarioDao.observarDiarioPorData(data)
    }

    suspend fun obterOuCriarDiario(
        data: LocalDate
    ): Diario {

        validarData(data)

        return diarioDao.obterOuCriarDiario(data)
    }

    fun listarDiarios(): Flow<List<Diario>> {

        return diarioDao.listarDiarios()
    }

    fun listarDiariosPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<Diario>> {

        return diarioDao.listarDiariosPorPeriodo(
            inicio,
            fim
        )
    }

    // ========================================
    // CONDIÇÕES PESSOAIS
    // ========================================

    suspend fun salvarCondicoesPessoais(
        data: LocalDate,
        humor: Int?,
        motivacao: Int?,
        disposicao: Int?,
        cansaco: Int?,
        estresse: Int?
    ) {

        validarEscala(humor)
        validarEscala(motivacao)
        validarEscala(disposicao)
        validarEscala(cansaco)
        validarEscala(estresse)

        val diario = obterOuCriarDiario(data)

        diarioDao.atualizarCondicoesPessoais(
            diarioId = diario.id,
            humor = humor,
            motivacao = motivacao,
            disposicao = disposicao,
            cansaco = cansaco,
            estresse = estresse
        )
    }

    // ========================================
    // SONO
    // ========================================

    suspend fun salvarSono(
        data: LocalDate,
        sonoMinutos: Int?,
        qualidadeSono: Int?
    ) {

        validarEscala(qualidadeSono)

        require(
            sonoMinutos == null ||
                    sonoMinutos in 0..1440
        ) {
            "Informe uma duração de sono válida."
        }

        val diario = obterOuCriarDiario(data)

        diarioDao.atualizarSono(
            diarioId = diario.id,
            sonoMinutos = sonoMinutos,
            qualidadeSono = qualidadeSono
        )
    }

    // ========================================
    // SAÚDE E CICLO
    // ========================================

    suspend fun salvarSaude(
        data: LocalDate,
        estadoSaude: String?,
        faseCiclo: String?
    ) {

        val diario = obterOuCriarDiario(data)

        diarioDao.atualizarSaude(
            diarioId = diario.id,
            estadoSaude = limparTexto(estadoSaude),
            faseCiclo = limparTexto(faseCiclo)
        )
    }

    // ========================================
    // DESCANSO
    // ========================================

    suspend fun salvarDescanso(
        data: LocalDate,
        motivo: String?,
        observacoes: String?
    ) {

        val diario = obterOuCriarDiario(data)

        diarioDao.atualizarDescanso(
            diarioId = diario.id,
            motivo = limparTexto(motivo),
            observacoes = limparTexto(observacoes)
        )
    }

    fun listarDiasDescanso(): Flow<List<Diario>> {

        return diarioDao.listarDiasDescanso()
    }

    // ========================================
    // AVALIAÇÃO DO TREINO
    // ========================================

    suspend fun salvarAvaliacao(
        avaliacao: AvaliacaoTreino
    ): Long {

        validarEscala(avaliacao.esforcoFisico)
        validarEscala(avaliacao.esforcoRespiratorio)
        validarEscala(avaliacao.satisfacao)

        return database.withTransaction {

            avaliacao.exercicioMaisDificilId?.let { id ->

                val exercicio = requireNotNull(
                    database.treinoDao()
                        .buscarExercicioRealizado(id)
                ) {
                    "Exercício não encontrado."
                }

                require(
                    exercicio.sessaoId == avaliacao.sessaoId
                ) {
                    "O exercício pertence a outra sessão."
                }
            }

            diarioDao.salvarAvaliacao(
                avaliacao.copy(
                    observacoes = limparTexto(
                        avaliacao.observacoes
                    )
                )
            )
        }
    }

    fun observarAvaliacao(
        sessaoId: Long
    ): Flow<AvaliacaoTreino?> {

        return diarioDao.observarAvaliacaoDaSessao(
            sessaoId
        )
    }

    fun listarAvaliacoesDoDia(
        diarioId: Long
    ): Flow<List<AvaliacaoTreino>> {

        return diarioDao.listarAvaliacoesDoDia(
            diarioId
        )
    }

    // ========================================
    // REGISTROS RESPIRATÓRIOS
    // ========================================

    suspend fun salvarRegistroRespiratorio(
        registro: RegistroRespiratorio
    ): Long {

        validarEscala(registro.intensidadeSintomas)

        require(
            registro.momento in setOf(
                "ANTES",
                "DURANTE",
                "APOS",
                "FORA_TREINO"
            )
        ) {
            "Momento do registro inválido."
        }

        registro.recuperacaoMinutos?.let {

            require(it >= 0) {
                "Tempo de recuperação inválido."
            }
        }

        return database.withTransaction {

            registro.sessaoId?.let { sessaoId ->

                val sessao = requireNotNull(
                    database.treinoDao()
                        .buscarSessaoPorId(sessaoId)
                ) {
                    "Sessão não encontrada."
                }

                require(sessao.diarioId == registro.diarioId) {
                    "O registro e a sessão pertencem a dias diferentes."
                }
            }

            if (registro.id == 0L) {

                respiratorioDao.inserirRegistro(registro)

            } else {

                check(
                    respiratorioDao.atualizarRegistro(
                        registro
                    ) == 1
                ) {
                    "Registro respiratório não encontrado."
                }

                registro.id
            }
        }
    }

    fun listarRegistrosRespiratorios(
        data: LocalDate
    ): Flow<List<RegistroRespiratorio>> {

        return respiratorioDao.listarRegistrosPorData(
            data
        )
    }

    fun listarRegistrosDaSessao(
        sessaoId: Long
    ): Flow<List<RegistroRespiratorio>> {

        return respiratorioDao.listarRegistrosDaSessao(
            sessaoId
        )
    }

    fun listarHistoricoRespiratorio():
            Flow<List<RegistroRespiratorio>> {

        return respiratorioDao.listarHistorico()
    }

    fun listarHistoricoBombinha():
            Flow<List<RegistroRespiratorio>> {

        return respiratorioDao.listarHistoricoBombinha()
    }

    suspend fun excluirRegistroRespiratorio(
        id: Long
    ) {

        respiratorioDao.excluirRegistro(id)
    }

    // ========================================
    // DORES MUSCULARES
    // ========================================

    suspend fun registrarNovaDor(
        data: LocalDate,
        grupoMuscularId: Long,
        intensidade: Int,
        lado: String = "AMBOS",
        tipoDor: String? = null,
        momentoInicio: String? = null,
        exercicioRealizadoId: Long? = null,
        observacoes: String? = null
    ): Long {

        validarData(data)

        require(intensidade in 1..10) {
            "A intensidade inicial deve estar entre 1 e 10."
        }

        require(
            lado in setOf(
                "DIREITO",
                "ESQUERDO",
                "AMBOS"
            )
        ) {
            "Lado inválido."
        }

        return database.withTransaction {

            val diario = obterOuCriarDiario(data)

            val dor = DorMuscular(
                diarioId = diario.id,
                grupoMuscularId = grupoMuscularId,
                exercicioRealizadoId = exercicioRealizadoId,
                lado = lado,
                tipoDor = tipoDor,
                momentoInicio = momentoInicio,
                dataInicio = data,
                observacoes = limparTexto(observacoes)
            )

            dorDao.registrarNovaDor(
                dor = dor,
                intensidadeInicial = intensidade,
                observacoesIniciais = limparTexto(observacoes)
            )
        }
    }

    fun listarDoresAtivas(): Flow<List<DorMuscular>> {

        return dorDao.listarDoresAtivas()
    }

    fun listarDoresPorData(
        data: LocalDate
    ): Flow<List<DorMuscular>> {

        return dorDao.listarDoresPorData(data)
    }

    fun listarHistoricoDores():
            Flow<List<DorMuscular>> {

        return dorDao.listarHistorico()
    }

    fun listarHistoricoPorMusculo(
        grupoMuscularId: Long
    ): Flow<List<DorMuscular>> {

        return dorDao.listarHistoricoPorMusculo(
            grupoMuscularId
        )
    }

    fun contarDoresAtivas(): Flow<Int> {

        return dorDao.contarDoresAtivas()
    }

    fun observarUltimaEvolucao(
        dorId: Long
    ): Flow<EvolucaoDor?> {

        return dorDao.observarUltimaEvolucao(dorId)
    }

    fun listarEvolucaoDor(
        dorId: Long
    ): Flow<List<EvolucaoDor>> {

        return dorDao.listarEvolucaoDaDor(dorId)
    }

    suspend fun registrarEvolucaoDor(
        dorId: Long,
        data: LocalDate,
        intensidade: Int,
        observacoes: String? = null
    ) {

        validarData(data)
        validarEscala(intensidade)

        dorDao.registrarEvolucao(
            dorId = dorId,
            data = data,
            intensidade = intensidade,
            observacoes = limparTexto(observacoes)
        )
    }

    suspend fun encerrarDor(
        dorId: Long,
        data: LocalDate = LocalDate.now(),
        observacoes: String? = null
    ) {

        validarData(data)

        dorDao.encerrarDor(
            dorId = dorId,
            data = data,
            observacoes = limparTexto(observacoes)
        )
    }

    suspend fun excluirDor(
        id: Long
    ) {

        dorDao.excluirDor(id)
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private fun validarEscala(valor: Int?) {

        require(valor == null || valor in 0..10) {
            "O valor deve estar entre 0 e 10."
        }
    }

    private fun validarData(data: LocalDate) {

        require(!data.isAfter(LocalDate.now())) {
            "Não é possível registrar uma data futura."
        }
    }

    private fun limparTexto(
        texto: String?
    ): String? {

        return texto
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
}