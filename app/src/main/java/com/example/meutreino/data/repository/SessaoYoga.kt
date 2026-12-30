package com.example.meutreino.data.repository

import androidx.room.withTransaction

import com.example.meutreino.data.local.entity.*
import com.example.meutreino.di.AppContainer

import java.time.LocalDateTime

import kotlinx.coroutines.flow.first

data class SessaoYoga(
    val titulo: String,
    val pratica: PraticaYoga,
    val posturas: List<PosturaYoga>
)

// ========================================
// INICIAR PRÁTICA DE YOGA
// ========================================

suspend fun AppContainer.iniciarYoga(
    fichaId: Long
): Long = database.withTransaction {

    val dao = database.treinoDao()

    val ficha = requireNotNull(
        dao.buscarFicha(fichaId)
    ) {
        "Ficha não encontrada."
    }

    require(ficha.ativa) {
        "Esta ficha está arquivada."
    }

    require(ficha.modalidade == "YOGA") {
        "Esta ficha não pertence à modalidade yoga."
    }

    // Recuperar prática em andamento

    val aberta = dao.buscarSessaoAbertaDaFicha(
        fichaId
    )

    if (aberta != null) {

        val praticas = database
            .yogaDao()
            .listarPraticasDaSessao(aberta.id)
            .first()

        check(praticas.isNotEmpty()) {
            "Já existe uma sessão de outra modalidade nesta ficha."
        }

        return@withTransaction aberta.id
    }

    // Buscar planejamento

    val planejamento = dao.buscarPlanejamentoFicha(
        fichaId
    )

    require(planejamento.isNotEmpty()) {
        "Adicione pelo menos uma postura à ficha."
    }

    // Criar posturas da prática

    val posturas = planejamento.mapIndexed {
            index, item ->

        val exercicio = requireNotNull(
            dao.buscarExercicioCadastro(
                item.exercicioId
            )
        ) {
            "Postura não encontrada."
        }

        require(exercicio.ativo) {
            "A postura ${exercicio.nome} está arquivada."
        }

        require(exercicio.modalidade == "YOGA") {
            "A ficha contém exercícios de outra modalidade."
        }

        val nome = exercicio.nome.lowercase()

        val categoria = when {

            "namaskara" in nome ||
                    "saudação ao sol" in nome ||
                    "saudacao ao sol" in nome ->
                "SAUDACAO"

            "savasana" in nome ||
                    "shavasana" in nome ->
                "RELAXAMENTO"

            "padmasana" in nome ->
                "FINALIZACAO"

            listOf(
                "trikonasana",
                "virabhadrasana",
                "samasthiti",
                "parsvakonasana",
                "padangusthasana",
                "padahastasana",
                "prasarita",
                "parsvottanasana",
                "utkatasana"
            ).any {
                nome.startsWith(it)
            } -> "EM_PE"

            listOf(
                "dandasana",
                "paschimottanasana",
                "purvottanasana",
                "janu",
                "marichyasana",
                "navasana",
                "baddha konasana",
                "upavistha"
            ).any {
                nome.startsWith(it)
            } -> "SENTADA"

            else -> "OUTRA"
        }

        PosturaYoga(

            praticaYogaId = 0,

            exercicioId = exercicio.id,

            nomePostura = exercicio.nome,

            categoria = categoria,

            ordem = index + 1,

            repeticoesPlanejadas =
                item.repeticoesMinimas
                    ?: item.repeticoesMaximas,

            respiracoesPlanejadas =
                item.respiracoesPlanejadas
        )
    }

    // Criar sessão

    val agora = LocalDateTime.now()

    val diarioId = dao.obterOuCriarDiario(
        agora.toLocalDate()
    )

    val sessaoId = dao.inserirSessao(

        SessaoTreino(

            diarioId = diarioId,

            fichaId = ficha.id,

            nomeFicha = ficha.nome,

            tituloFicha = ficha.titulo,

            dataHoraInicio = agora,

            status = "EM_ANDAMENTO"
        )
    )

    // Registrar prática de yoga

    atividadeRepository.cadastrarPraticaYoga(

        pratica = PraticaYoga(

            sessaoId = sessaoId,

            modalidade = "ASHTANGA"
        ),

        posturas = posturas
    )

    sessaoId
}

// ========================================
// CARREGAR PRÁTICA
// ========================================

suspend fun AppContainer.carregarYoga(
    sessaoId: Long
): SessaoYoga {

    val sessao = requireNotNull(
        database.treinoDao()
            .buscarSessaoPorId(sessaoId)
    ) {
        "Sessão não encontrada."
    }

    check(sessao.status == "EM_ANDAMENTO") {
        "Esta prática já foi encerrada."
    }

    val pratica = requireNotNull(

        atividadeRepository
            .listarPraticasDaSessao(sessaoId)
            .first()
            .singleOrNull()

    ) {
        "Não foi possível identificar a prática."
    }

    val posturas = database
        .yogaDao()
        .buscarPosturas(pratica.id)

    check(posturas.isNotEmpty()) {
        "Esta prática não possui posturas."
    }

    return SessaoYoga(

        titulo = sessao.tituloFicha
            ?: "Yoga Ashtanga",

        pratica = pratica,

        posturas = posturas
    )
}

// ========================================
// SALVAR PRÁTICA
// ========================================

suspend fun AppContainer.gravarYoga(

    dados: SessaoYoga,

    anterior: SessaoYoga,

    encerrar: Boolean

) {

    database.withTransaction {

        val pratica = dados.pratica

        val sessaoId = pratica.sessaoId

        val sessao = database
            .treinoDao()
            .buscarSessaoPorId(sessaoId)

        check(sessao?.status == "EM_ANDAMENTO") {
            "Esta sessão já foi encerrada."
        }

        // Salvar avaliação geral

        if (pratica != anterior.pratica) {

            check(
                database.yogaDao()
                    .atualizarPratica(pratica) == 1
            ) {
                "Não foi possível salvar a avaliação."
            }
        }

        // Salvar posturas alteradas

        dados.posturas.forEachIndexed {
                index, postura ->

            if (postura != anterior.posturas[index]) {

                atividadeRepository
                    .atualizarPostura(postura)
            }
        }

        // Finalizar prática

        if (encerrar) {

            val lista = database
                .yogaDao()
                .buscarPosturas(pratica.id)

            require(
                lista.any { it.concluida }
            ) {
                "Conclua pelo menos uma postura."
            }

            if (lista.all { it.concluida }) {

                treinoRepository.finalizarTreino(
                    sessaoId
                )

            } else {

                treinoRepository
                    .finalizarTreinoIncompleto(
                        sessaoId
                    )
            }
        }
    }
}