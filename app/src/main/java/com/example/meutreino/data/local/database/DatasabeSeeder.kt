package com.example.meutreino.data.local.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

import androidx.sqlite.db.SupportSQLiteDatabase

import java.time.LocalDate

object DatabaseSeeder {

    fun popularBanco(db: SupportSQLiteDatabase) {

        val grupos = inserirGruposMusculares(db)

        inserirExerciciosMusculacao(db, grupos)

        inserirPosturasYoga(db)

        inserirMetasIniciais(db)
    }

    // ========================================
    // GRUPOS MUSCULARES
    // ========================================

    private fun inserirGruposMusculares(
        db: SupportSQLiteDatabase
    ): Map<String, Long> {

        val grupos = listOf(

            // Inferiores
            "Quadríceps" to "Inferiores",
            "Posteriores de coxa" to "Inferiores",
            "Glúteos" to "Inferiores",
            "Panturrilhas" to "Inferiores",
            "Adutores" to "Inferiores",
            "Abdutores" to "Inferiores",
            "Flexores do quadril" to "Inferiores",

            // Superiores
            "Bíceps" to "Superiores",
            "Tríceps" to "Superiores",
            "Antebraços" to "Superiores",
            "Ombros" to "Superiores",
            "Peitoral" to "Superiores",
            "Trapézio" to "Superiores",
            "Dorsais" to "Superiores",
            "Romboides" to "Superiores",

            // Core
            "Abdômen" to "Core",
            "Oblíquos" to "Core",
            "Lombar" to "Core",

            // Outras regiões para registro de dores
            "Joelhos" to "Articulações",
            "Tornozelos" to "Articulações",
            "Punhos" to "Articulações",
            "Cotovelos" to "Articulações",
            "Quadril" to "Articulações",
            "Pescoço" to "Outras regiões"
        )

        val ids = mutableMapOf<String, Long>()

        grupos.forEach { (nome, regiao) ->

            val valores = ContentValues().apply {
                put("nome", nome)
                put("regiao", regiao)
            }

            val id = db.insert(
                "grupos_musculares",
                SQLiteDatabase.CONFLICT_ABORT,
                valores
            )

            check(id != -1L) {
                "Erro ao cadastrar grupo muscular: $nome"
            }

            ids[nome] = id
        }

        return ids
    }

    // ========================================
    // EXERCÍCIOS DE MUSCULAÇÃO
    // ========================================

    private fun inserirExerciciosMusculacao(
        db: SupportSQLiteDatabase,
        grupos: Map<String, Long>
    ) {

        fun exercicio(
            nome: String,
            equipamento: String,
            principais: List<String>,
            secundarios: List<String> = emptyList(),
            tipoCarga: String = "TOTAL",
            unilateral: Boolean = false
        ) {

            val valores = ContentValues().apply {

                put("nome", nome)
                put("modalidade", "MUSCULACAO")
                put("equipamento", equipamento)
                put("unilateral", unilateral)
                put("tipoCarga", tipoCarga)
                put("ativo", true)
            }

            val exercicioId = db.insert(
                "exercicios",
                SQLiteDatabase.CONFLICT_ABORT,
                valores
            )

            check(exercicioId != -1L) {
                "Erro ao cadastrar exercício: $nome"
            }

            fun relacionar(
                nomeMusculo: String,
                principal: Boolean
            ) {

                val grupoId = grupos.getValue(nomeMusculo)

                val relacionamento = ContentValues().apply {

                    put("exercicioId", exercicioId)
                    put("grupoMuscularId", grupoId)
                    put("principal", principal)
                }

                db.insert(
                    "exercicio_musculos",
                    SQLiteDatabase.CONFLICT_ABORT,
                    relacionamento
                )
            }

            principais.forEach {
                relacionar(it, true)
            }

            secundarios.forEach {
                relacionar(it, false)
            }
        }

        // ====================================
        // QUADRÍCEPS E GLÚTEOS
        // ====================================

        exercicio(
            nome = "Leg Press Horizontal",
            equipamento = "Máquina",
            principais = listOf("Quadríceps"),
            secundarios = listOf("Glúteos")
        )

        exercicio(
            nome = "Leg Press 45°",
            equipamento = "Máquina",
            principais = listOf("Quadríceps"),
            secundarios = listOf("Glúteos")
        )

        exercicio(
            nome = "Cadeira Extensora",
            equipamento = "Máquina",
            principais = listOf("Quadríceps")
        )

        exercicio(
            nome = "Cadeira Extensora Unilateral",
            equipamento = "Máquina",
            principais = listOf("Quadríceps"),
            unilateral = true
        )

        exercicio(
            nome = "Agachamento Livre",
            equipamento = "Barra",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            secundarios = listOf(
                "Abdômen",
                "Lombar"
            )
        )

        exercicio(
            nome = "Agachamento com Peso Corporal",
            equipamento = "Peso corporal",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Agachamento Goblet",
            equipamento = "Halter",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            secundarios = listOf("Abdômen")
        )

        exercicio(
            nome = "Agachamento Sumô",
            equipamento = "Halter",
            principais = listOf(
                "Glúteos",
                "Adutores"
            ),
            secundarios = listOf("Quadríceps")
        )

        exercicio(
            nome = "Agachamento Búlgaro",
            equipamento = "Halteres",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            tipoCarga = "POR_HALTER",
            unilateral = true
        )

        exercicio(
            nome = "Afundo com Halteres",
            equipamento = "Halteres",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            tipoCarga = "POR_HALTER",
            unilateral = true
        )

        exercicio(
            nome = "Passada com Halteres",
            equipamento = "Halteres",
            principais = listOf(
                "Quadríceps",
                "Glúteos"
            ),
            tipoCarga = "POR_HALTER",
            unilateral = true
        )

        exercicio(
            nome = "Cadeira Abdutora",
            equipamento = "Máquina",
            principais = listOf(
                "Abdutores",
                "Glúteos"
            )
        )

        exercicio(
            nome = "Cadeira Adutora",
            equipamento = "Máquina",
            principais = listOf("Adutores")
        )

        // ====================================
        // POSTERIORES E GLÚTEOS
        // ====================================

        exercicio(
            nome = "Cadeira Flexora",
            equipamento = "Máquina",
            principais = listOf("Posteriores de coxa")
        )

        exercicio(
            nome = "Mesa Flexora",
            equipamento = "Máquina",
            principais = listOf("Posteriores de coxa")
        )

        exercicio(
            nome = "Stiff com Halteres",
            equipamento = "Halteres",
            principais = listOf(
                "Posteriores de coxa",
                "Glúteos"
            ),
            secundarios = listOf("Lombar"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Stiff com Barra",
            equipamento = "Barra",
            principais = listOf(
                "Posteriores de coxa",
                "Glúteos"
            ),
            secundarios = listOf("Lombar")
        )

        exercicio(
            nome = "Elevação Pélvica",
            equipamento = "Barra",
            principais = listOf("Glúteos"),
            secundarios = listOf("Posteriores de coxa")
        )

        exercicio(
            nome = "Elevação Pélvica com Halter",
            equipamento = "Halter",
            principais = listOf("Glúteos"),
            secundarios = listOf("Posteriores de coxa")
        )

        exercicio(
            nome = "Ponte de Glúteos",
            equipamento = "Peso corporal",
            principais = listOf("Glúteos"),
            secundarios = listOf("Posteriores de coxa"),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Coice de Glúteos",
            equipamento = "Caneleira",
            principais = listOf("Glúteos"),
            unilateral = true
        )

        // ====================================
        // PANTURRILHAS
        // ====================================

        exercicio(
            nome = "Panturrilha em Pé",
            equipamento = "Peso corporal",
            principais = listOf("Panturrilhas"),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Panturrilha Sentada",
            equipamento = "Máquina",
            principais = listOf("Panturrilhas")
        )

        exercicio(
            nome = "Panturrilha no Leg Press",
            equipamento = "Máquina",
            principais = listOf("Panturrilhas")
        )

        exercicio(
            nome = "Panturrilha com Halteres",
            equipamento = "Halteres",
            principais = listOf("Panturrilhas"),
            tipoCarga = "POR_HALTER"
        )

        // ====================================
        // BÍCEPS
        // ====================================

        exercicio(
            nome = "Rosca Direta com Halteres",
            equipamento = "Halteres",
            principais = listOf("Bíceps"),
            secundarios = listOf("Antebraços"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Rosca Direta com Barra",
            equipamento = "Barra",
            principais = listOf("Bíceps"),
            secundarios = listOf("Antebraços")
        )

        exercicio(
            nome = "Rosca Martelo",
            equipamento = "Halteres",
            principais = listOf(
                "Bíceps",
                "Antebraços"
            ),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Rosca Alternada",
            equipamento = "Halteres",
            principais = listOf("Bíceps"),
            secundarios = listOf("Antebraços"),
            tipoCarga = "POR_HALTER",
            unilateral = true
        )

        exercicio(
            nome = "Rosca Concentrada",
            equipamento = "Halter",
            principais = listOf("Bíceps"),
            unilateral = true
        )

        exercicio(
            nome = "Rosca Scott",
            equipamento = "Máquina",
            principais = listOf("Bíceps")
        )

        // ====================================
        // TRÍCEPS
        // ====================================

        exercicio(
            nome = "Tríceps Francês",
            equipamento = "Halter",
            principais = listOf("Tríceps")
        )

        exercicio(
            nome = "Tríceps Francês Unilateral",
            equipamento = "Halter",
            principais = listOf("Tríceps"),
            unilateral = true
        )

        exercicio(
            nome = "Tríceps Coice",
            equipamento = "Halter",
            principais = listOf("Tríceps"),
            unilateral = true
        )

        exercicio(
            nome = "Tríceps Testa",
            equipamento = "Halteres",
            principais = listOf("Tríceps"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Tríceps Corda",
            equipamento = "Polia",
            principais = listOf("Tríceps")
        )

        exercicio(
            nome = "Tríceps Banco",
            equipamento = "Banco",
            principais = listOf("Tríceps"),
            secundarios = listOf("Peitoral"),
            tipoCarga = "CORPORAL"
        )

        // ====================================
        // OMBROS
        // ====================================

        exercicio(
            nome = "Elevação Lateral",
            equipamento = "Halteres",
            principais = listOf("Ombros"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Elevação Frontal",
            equipamento = "Halteres",
            principais = listOf("Ombros"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Desenvolvimento com Halteres",
            equipamento = "Halteres",
            principais = listOf("Ombros"),
            secundarios = listOf("Tríceps"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Desenvolvimento na Máquina",
            equipamento = "Máquina",
            principais = listOf("Ombros"),
            secundarios = listOf("Tríceps")
        )

        exercicio(
            nome = "Crucifixo Invertido",
            equipamento = "Halteres",
            principais = listOf("Ombros"),
            secundarios = listOf(
                "Trapézio",
                "Romboides"
            ),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Encolhimento de Ombros",
            equipamento = "Halteres",
            principais = listOf("Trapézio"),
            tipoCarga = "POR_HALTER"
        )

        // ====================================
        // COSTAS
        // ====================================

        exercicio(
            nome = "Remada Unilateral",
            equipamento = "Halter",
            principais = listOf("Dorsais"),
            secundarios = listOf(
                "Bíceps",
                "Romboides"
            ),
            unilateral = true
        )

        exercicio(
            nome = "Remada Curvada com Halteres",
            equipamento = "Halteres",
            principais = listOf(
                "Dorsais",
                "Romboides"
            ),
            secundarios = listOf(
                "Bíceps",
                "Lombar"
            ),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Remada Baixa",
            equipamento = "Máquina",
            principais = listOf(
                "Dorsais",
                "Romboides"
            ),
            secundarios = listOf("Bíceps")
        )

        exercicio(
            nome = "Puxada Frontal",
            equipamento = "Máquina",
            principais = listOf("Dorsais"),
            secundarios = listOf("Bíceps")
        )

        exercicio(
            nome = "Pullover com Halter",
            equipamento = "Halter",
            principais = listOf("Dorsais"),
            secundarios = listOf("Peitoral")
        )

        // ====================================
        // PEITORAL
        // ====================================

        exercicio(
            nome = "Supino Reto com Halteres",
            equipamento = "Halteres",
            principais = listOf("Peitoral"),
            secundarios = listOf(
                "Tríceps",
                "Ombros"
            ),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Supino Inclinado com Halteres",
            equipamento = "Halteres",
            principais = listOf("Peitoral"),
            secundarios = listOf(
                "Tríceps",
                "Ombros"
            ),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Supino na Máquina",
            equipamento = "Máquina",
            principais = listOf("Peitoral"),
            secundarios = listOf(
                "Tríceps",
                "Ombros"
            )
        )

        exercicio(
            nome = "Crucifixo com Halteres",
            equipamento = "Halteres",
            principais = listOf("Peitoral"),
            tipoCarga = "POR_HALTER"
        )

        exercicio(
            nome = "Peck Deck",
            equipamento = "Máquina",
            principais = listOf("Peitoral")
        )

        exercicio(
            nome = "Flexão de Braços",
            equipamento = "Peso corporal",
            principais = listOf("Peitoral"),
            secundarios = listOf(
                "Tríceps",
                "Ombros"
            ),
            tipoCarga = "CORPORAL"
        )

        // ====================================
        // ABDÔMEN E CORE
        // ====================================

        exercicio(
            nome = "Abdominal Tradicional",
            equipamento = "Colchonete",
            principais = listOf("Abdômen"),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Abdominal Infra",
            equipamento = "Colchonete",
            principais = listOf("Abdômen"),
            secundarios = listOf("Flexores do quadril"),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Abdominal Bicicleta",
            equipamento = "Colchonete",
            principais = listOf(
                "Abdômen",
                "Oblíquos"
            ),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Prancha",
            equipamento = "Colchonete",
            principais = listOf("Abdômen"),
            secundarios = listOf(
                "Oblíquos",
                "Ombros"
            ),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Prancha Lateral",
            equipamento = "Colchonete",
            principais = listOf("Oblíquos"),
            secundarios = listOf("Abdômen"),
            tipoCarga = "CORPORAL",
            unilateral = true
        )

        exercicio(
            nome = "Dead Bug",
            equipamento = "Colchonete",
            principais = listOf("Abdômen"),
            tipoCarga = "CORPORAL"
        )

        exercicio(
            nome = "Bird Dog",
            equipamento = "Colchonete",
            principais = listOf(
                "Abdômen",
                "Lombar"
            ),
            secundarios = listOf("Glúteos"),
            tipoCarga = "CORPORAL",
            unilateral = true
        )

        exercicio(
            nome = "Elevação de Pernas",
            equipamento = "Colchonete",
            principais = listOf(
                "Abdômen",
                "Flexores do quadril"
            ),
            tipoCarga = "CORPORAL"
        )
    }

    // ========================================
    // BIBLIOTECA DE YOGA ASHTANGA
    // ========================================

    private fun inserirPosturasYoga(
        db: SupportSQLiteDatabase
    ) {

        val posturas = listOf(

            // Saudações
            "Surya Namaskara A — Saudação ao Sol A",
            "Surya Namaskara B — Saudação ao Sol B",

            // Posturas em pé
            "Samasthiti",
            "Padangusthasana",
            "Pada Hastasana",
            "Utthita Trikonasana",
            "Parivrtta Trikonasana",
            "Utthita Parsvakonasana",
            "Parivrtta Parsvakonasana",
            "Prasarita Padottanasana A",
            "Prasarita Padottanasana B",
            "Prasarita Padottanasana C",
            "Prasarita Padottanasana D",
            "Parsvottanasana",
            "Utthita Hasta Padangusthasana",
            "Ardha Baddha Padmottanasana",
            "Utkatasana",
            "Virabhadrasana A",
            "Virabhadrasana B",

            // Posturas sentadas
            "Dandasana",
            "Paschimottanasana A",
            "Paschimottanasana B",
            "Paschimottanasana C",
            "Purvottanasana",
            "Ardha Baddha Padma Paschimottanasana",
            "Trianga Mukha Eka Pada Paschimottanasana",
            "Janu Sirsasana A",
            "Janu Sirsasana B",
            "Janu Sirsasana C",
            "Marichyasana A",
            "Marichyasana B",
            "Marichyasana C",
            "Marichyasana D",
            "Navasana",
            "Baddha Konasana",
            "Upavistha Konasana",

            // Posturas de transição
            "Adho Mukha Svanasana",
            "Urdhva Mukha Svanasana",
            "Chaturanga Dandasana",

            // Finalização e relaxamento
            "Padmasana",
            "Savasana"
        )

        posturas.forEach { nome ->

            val valores = ContentValues().apply {

                put("nome", nome)
                put("modalidade", "YOGA")
                put("equipamento", "Tapete de yoga")
                put("unilateral", false)
                put("tipoCarga", "CORPORAL")
                put("ativo", true)
            }

            val id = db.insert(
                "exercicios",
                SQLiteDatabase.CONFLICT_ABORT,
                valores
            )

            check(id != -1L) {
                "Erro ao cadastrar postura: $nome"
            }
        }
    }

    // ========================================
    // METAS INICIAIS
    // ========================================

    private fun inserirMetasIniciais(
        db: SupportSQLiteDatabase
    ) {

        val hoje = LocalDate.now().toString()

        fun meta(
            titulo: String,
            tipo: String,
            modalidade: String,
            objetivo: Double,
            unidade: String
        ) {

            val valores = ContentValues().apply {

                put("titulo", titulo)
                put("tipo", tipo)
                put("modalidade", modalidade)
                put("valorObjetivo", objetivo)
                put("unidade", unidade)
                put("dataInicio", hoje)
                put("status", "ATIVA")
            }

            val id = db.insert(
                "metas",
                SQLiteDatabase.CONFLICT_ABORT,
                valores
            )

            check(id != -1L) {
                "Erro ao cadastrar meta: $titulo"
            }
        }

        meta(
            titulo = "Treinar 5 dias por semana",
            tipo = "FREQUENCIA_SEMANAL",
            modalidade = "GERAL",
            objetivo = 5.0,
            unidade = "DIAS"
        )

        meta(
            titulo = "Completar 30 minutos na esteira",
            tipo = "DURACAO_TOTAL",
            modalidade = "CORRIDA",
            objetivo = 30.0,
            unidade = "MINUTOS"
        )
    }
}