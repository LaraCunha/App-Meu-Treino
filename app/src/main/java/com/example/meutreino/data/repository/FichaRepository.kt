package com.example.meutreino.data.repository

import com.example.meutreino.data.local.dao.FichaDao
import com.example.meutreino.data.local.dao.ExercicioDao

import com.example.meutreino.data.local.entity.Ficha
import com.example.meutreino.data.local.entity.FichaExercicio

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class FichaRepository(
    private val fichaDao: FichaDao,
    private val exercicioDao: ExercicioDao
) {

    // ========================================
    // CONSULTAS
    // ========================================

    fun listarFichasAtivas(): Flow<List<Ficha>> {
        return fichaDao.listarFichasAtivas()
    }

    fun listarFichasArquivadas(): Flow<List<Ficha>> {
        return fichaDao.listarFichasArquivadas()
    }

    fun observarFichaPorId(
        id: Long
    ): Flow<Ficha?> {
        return fichaDao.observarFichaPorId(id)
    }

    suspend fun buscarFichaPorId(
        id: Long
    ): Ficha? {
        return fichaDao.buscarFichaPorId(id)
    }

    fun contarFichasAtivas(): Flow<Int> {
        return fichaDao.contarFichasAtivas()
    }

    fun listarExerciciosDaFicha(
        fichaId: Long
    ): Flow<List<FichaExercicio>> {
        return fichaDao.listarExerciciosDaFicha(fichaId)
    }

    suspend fun buscarExerciciosDaFicha(
        fichaId: Long
    ): List<FichaExercicio> {
        return fichaDao.buscarExerciciosDaFicha(fichaId)
    }

    fun contarExerciciosDaFicha(
        fichaId: Long
    ): Flow<Int> {
        return fichaDao.contarExerciciosDaFicha(fichaId)
    }

    // ========================================
    // CADASTRO
    // ========================================

    suspend fun cadastrarFicha(
        ficha: Ficha,
        exercicios: List<FichaExercicio>
    ): Long {

        validarFicha(ficha)

        validarExercicios(
            exercicios,
            ficha.modalidade
        )

        return fichaDao.inserirFichaCompleta(
            ficha = ficha.copy(
                id = 0,
                nome = ficha.nome.trim(),
                titulo = ficha.titulo.trim(),
                ativa = true,
                dataArquivamento = null
            ),
            exercicios = exercicios
        )
    }

    // ========================================
    // EDIÇÃO
    // ========================================

    suspend fun atualizarFicha(
        ficha: Ficha,
        exercicios: List<FichaExercicio>
    ) {

        require(ficha.id > 0) {
            "Ficha inválida."
        }

        validarFicha(ficha)

        validarExercicios(
            exercicios,
            ficha.modalidade
        )

        fichaDao.atualizarFichaCompleta(
            ficha = ficha.copy(
                nome = ficha.nome.trim(),
                titulo = ficha.titulo.trim()
            ),
            exercicios = exercicios
        )
    }

    // ========================================
    // DUPLICAÇÃO
    // ========================================

    suspend fun duplicarFicha(
        fichaOriginalId: Long,
        novoNome: String,
        novoTitulo: String
    ): Long {

        val original = requireNotNull(
            fichaDao.buscarFichaPorId(fichaOriginalId)
        ) {
            "Ficha não encontrada."
        }

        require(novoNome.isNotBlank()) {
            "Informe o nome da ficha."
        }

        require(novoTitulo.isNotBlank()) {
            "Informe o título da ficha."
        }

        val exercicios =
            fichaDao.buscarExerciciosDaFicha(
                fichaOriginalId
            )

        validarExercicios(
            exercicios,
            original.modalidade
        )

        return fichaDao.duplicarFicha(
            fichaOriginalId,
            novoNome.trim(),
            novoTitulo.trim()
        )
    }

    // ========================================
    // ARQUIVAMENTO
    // ========================================

    suspend fun arquivarFicha(
        fichaId: Long
    ) {

        check(
            fichaDao.arquivarFicha(
                fichaId,
                LocalDate.now()
            ) == 1
        ) {
            "Ficha não encontrada."
        }
    }

    suspend fun reativarFicha(
        fichaId: Long
    ) {

        check(
            fichaDao.reativarFicha(fichaId) == 1
        ) {
            "Ficha não encontrada."
        }
    }

    // ========================================
    // EXCLUSÃO DEFINITIVA
    // ========================================

    suspend fun excluirFicha(
        fichaId: Long
    ) {

        require(fichaId > 0) {
            "Ficha inválida."
        }

        val quantidadeExcluida =
            fichaDao.excluirFicha(fichaId)

        if (quantidadeExcluida == 0) {

            val ficha =
                fichaDao.buscarFichaPorId(fichaId)

            if (ficha == null) {
                error("Ficha não encontrada.")
            }

            error(
                "Existe um treino em andamento " +
                        "vinculado a esta ficha. " +
                        "Encerre o treino antes de excluí-la."
            )
        }
    }

    // ========================================
    // VALIDAÇÕES
    // ========================================

    private fun validarFicha(ficha: Ficha) {

        require(ficha.nome.isNotBlank()) {
            "Informe o nome da ficha."
        }

        require(ficha.titulo.isNotBlank()) {
            "Informe o título da ficha."
        }

        require(
            ficha.modalidade in setOf(
                "MUSCULACAO",
                "YOGA"
            )
        ) {
            "Modalidade inválida."
        }
    }

    private suspend fun validarExercicios(
        exercicios: List<FichaExercicio>,
        modalidade: String
    ) {

        require(exercicios.isNotEmpty()) {
            if (modalidade == "YOGA") {
                "Adicione pelo menos uma postura."
            } else {
                "Adicione pelo menos um exercício."
            }
        }

        exercicios.forEach { item ->

            val exercicio = requireNotNull(
                exercicioDao.buscarExercicioPorId(
                    item.exercicioId
                )
            ) {
                "Exercício não encontrado."
            }

            require(exercicio.ativo) {
                "${exercicio.nome} está arquivado."
            }

            require(
                exercicio.modalidade == modalidade
            ) {
                "Exercício incompatível com a modalidade."
            }

            require(item.seriesPlanejadas > 0) {
                "A quantidade de séries deve ser positiva."
            }

            item.repeticoesMinimas?.let {

                require(it > 0) {
                    "Informe uma quantidade válida de repetições."
                }
            }

            item.repeticoesMaximas?.let {

                require(it > 0) {
                    "Informe uma quantidade válida de repetições."
                }
            }

            val minimo = item.repeticoesMinimas
            val maximo = item.repeticoesMaximas

            if (minimo != null && maximo != null) {

                require(minimo <= maximo) {
                    "Revise o intervalo de repetições."
                }
            }

            item.cargaPlanejada?.let {

                require(it >= 0 && it.isFinite()) {
                    "Carga inválida."
                }
            }

            item.duracaoSegundos?.let {

                require(it > 0) {
                    "Duração inválida."
                }
            }
        }
    }
}