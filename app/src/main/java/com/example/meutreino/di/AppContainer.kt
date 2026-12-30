package com.example.meutreino.di

import android.content.Context

import com.example.meutreino.data.local.database.AppDatabase
import com.example.meutreino.data.repository.*

class AppContainer(
    context: Context
) {

    // ========================================
    // BANCO DE DADOS
    // ========================================

    val database: AppDatabase by lazy {

        AppDatabase.getDatabase(
            context.applicationContext
        )
    }

    // ========================================
    // REPOSITÓRIOS
    // ========================================

    val exercicioRepository: ExercicioRepository by lazy {

        ExercicioRepository(
            exercicioDao = database.exercicioDao()
        )
    }

    val fichaRepository: FichaRepository by lazy {

        FichaRepository(
            fichaDao = database.fichaDao(),
            exercicioDao = database.exercicioDao()
        )
    }

    val treinoRepository: TreinoRepository by lazy {

        TreinoRepository(
            database = database
        )
    }

    val saudeRepository: SaudeRepository by lazy {

        SaudeRepository(
            database = database
        )
    }

    val atividadeRepository: AtividadeRepository by lazy {

        AtividadeRepository(
            database = database
        )
    }

    val progressoRepository: ProgressoRepository by lazy {

        ProgressoRepository(
            database = database
        )
    }

    val estatisticaRepository: EstatisticaRepository by lazy {

        EstatisticaRepository(
            database = database
        )
    }
}