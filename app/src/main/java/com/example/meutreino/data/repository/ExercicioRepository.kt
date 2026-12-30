package com.example.meutreino.data.repository

import com.example.meutreino.data.local.dao.ExercicioDao
import com.example.meutreino.data.local.entity.Exercicio
import com.example.meutreino.data.local.entity.ExercicioMusculo
import com.example.meutreino.data.local.entity.GrupoMuscular

import kotlinx.coroutines.flow.Flow

class ExercicioRepository(
    private val exercicioDao: ExercicioDao
) {

    // ========================================
    // CONSULTAS
    // ========================================

    fun listarExercicios(): Flow<List<Exercicio>> {
        return exercicioDao.listarExercicios()
    }

    fun listarExerciciosMusculacao(): Flow<List<Exercicio>> {
        return exercicioDao.listarPorModalidade("MUSCULACAO")
    }

    fun listarPosturasYoga(): Flow<List<Exercicio>> {
        return exercicioDao.listarPorModalidade("YOGA")
    }

    fun listarArquivados(): Flow<List<Exercicio>> {
        return exercicioDao.listarArquivados()
    }

    fun pesquisarExercicios(
        nome: String
    ): Flow<List<Exercicio>> {

        return exercicioDao.pesquisarExercicios(
            nome.trim()
        )
    }

    suspend fun buscarPorId(
        id: Long
    ): Exercicio? {

        return exercicioDao.buscarExercicioPorId(id)
    }

    // ========================================
    // GRUPOS MUSCULARES
    // ========================================

    fun listarGruposMusculares():
            Flow<List<GrupoMuscular>> {

        return exercicioDao.listarGruposMusculares()
    }

    fun listarGruposPorRegiao(
        regiao: String
    ): Flow<List<GrupoMuscular>> {

        return exercicioDao.listarGruposPorRegiao(regiao)
    }

    fun listarMusculosDoExercicio(
        exercicioId: Long
    ): Flow<List<GrupoMuscular>> {

        return exercicioDao.listarMusculosDoExercicio(
            exercicioId
        )
    }

    fun listarExerciciosPorMusculo(
        grupoMuscularId: Long
    ): Flow<List<Exercicio>> {

        return exercicioDao.listarExerciciosPorMusculo(
            grupoMuscularId
        )
    }

    suspend fun buscarRelacoesDoExercicio(
        exercicioId: Long
    ): List<ExercicioMusculo> {

        return exercicioDao.buscarRelacoesDoExercicio(
            exercicioId
        )
    }

    // ========================================
    // CADASTRO
    // ========================================

    suspend fun cadastrarExercicio(
        exercicio: Exercicio,
        musculosPrincipais: List<Long> = emptyList(),
        musculosSecundarios: List<Long> = emptyList()
    ): Long {

        validarExercicio(exercicio)

        val relacionamentos = montarRelacionamentos(
            exercicioId = 0,
            principais = musculosPrincipais,
            secundarios = musculosSecundarios
        )

        return exercicioDao.inserirExercicioComMusculos(
            exercicio = exercicio.copy(
                id = 0,
                nome = exercicio.nome.trim()
            ),
            musculos = relacionamentos
        )
    }

    // ========================================
    // EDIÇÃO
    // ========================================

    suspend fun atualizarExercicio(
        exercicio: Exercicio,
        musculosPrincipais: List<Long>,
        musculosSecundarios: List<Long>
    ) {

        require(exercicio.id > 0) {
            "Exercício inválido."
        }

        validarExercicio(exercicio)

        val relacionamentos = montarRelacionamentos(
            exercicioId = exercicio.id,
            principais = musculosPrincipais,
            secundarios = musculosSecundarios
        )

        exercicioDao.atualizarExercicioComMusculos(
            exercicio = exercicio.copy(
                nome = exercicio.nome.trim()
            ),
            musculos = relacionamentos
        )
    }

    // ========================================
    // ARQUIVAMENTO
    // ========================================

    suspend fun arquivarExercicio(id: Long) {

        check(exercicioDao.arquivarExercicio(id) == 1) {
            "Exercício não encontrado."
        }
    }

    suspend fun reativarExercicio(id: Long) {

        check(exercicioDao.reativarExercicio(id) == 1) {
            "Exercício não encontrado."
        }
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private fun validarExercicio(
        exercicio: Exercicio
    ) {

        require(exercicio.nome.isNotBlank()) {
            "Informe o nome do exercício."
        }

        require(
            exercicio.modalidade in setOf(
                "MUSCULACAO",
                "YOGA"
            )
        ) {
            "Modalidade inválida."
        }

        require(
            exercicio.tipoCarga in setOf(
                "TOTAL",
                "POR_HALTER",
                "POR_LADO",
                "CORPORAL"
            )
        ) {
            "Tipo de carga inválido."
        }
    }

    // ========================================
    // RELACIONAMENTOS MUSCULARES
    // ========================================

    private fun montarRelacionamentos(
        exercicioId: Long,
        principais: List<Long>,
        secundarios: List<Long>
    ): List<ExercicioMusculo> {

        val idsPrincipais = principais.toSet()

        val idsSecundarios =
            secundarios.toSet() - idsPrincipais

        require(
            (idsPrincipais + idsSecundarios).all { it > 0 }
        ) {
            "Grupo muscular inválido."
        }

        val lista = mutableListOf<ExercicioMusculo>()

        idsPrincipais.forEach { id ->

            lista.add(
                ExercicioMusculo(
                    exercicioId = exercicioId,
                    grupoMuscularId = id,
                    principal = true
                )
            )
        }

        idsSecundarios.forEach { id ->

            lista.add(
                ExercicioMusculo(
                    exercicioId = exercicioId,
                    grupoMuscularId = id,
                    principal = false
                )
            )
        }

        return lista
    }
}