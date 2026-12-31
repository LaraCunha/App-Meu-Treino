package com.example.meutreino.data.local.database

import android.content.Context

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration

import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.meutreino.data.local.converter.DateConverters
import com.example.meutreino.data.local.dao.*
import com.example.meutreino.data.local.entity.*

// ============================================
// MIGRATION 2 PARA 3
// ============================================

private val MIGRATION_RECUPERACAO_2_3 =
    object : Migration(2, 3) {

        override fun migrate(
            db: SupportSQLiteDatabase
        ) {

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS recuperacao_treino (

                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,

                    sessaoId INTEGER,

                    diaTreino TEXT NOT NULL,

                    titulo TEXT NOT NULL,

                    data TEXT NOT NULL,

                    musculo TEXT NOT NULL,

                    intensidade INTEGER NOT NULL,

                    nota TEXT,

                    FOREIGN KEY(sessaoId)
                        REFERENCES sessoes_treino(id)
                        ON DELETE SET NULL
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS
                index_recuperacao_treino_sessaoId_data_musculo

                ON recuperacao_treino(
                    sessaoId,
                    data,
                    musculo
                )
                """.trimIndent()
            )
        }
    }

// ============================================
// BANCO DE DADOS
// ============================================

@Database(

    entities = [

        Exercicio::class,
        GrupoMuscular::class,
        ExercicioMusculo::class,

        Ficha::class,
        FichaExercicio::class,

        Diario::class,

        SessaoTreino::class,
        ExercicioRealizado::class,
        SerieRealizada::class,

        AvaliacaoTreino::class,

        RegistroRespiratorio::class,

        DorMuscular::class,
        EvolucaoDor::class,

        RecuperacaoTreino::class,

        Corrida::class,
        IntervaloCorrida::class,

        PraticaYoga::class,
        PosturaYoga::class,

        MedidaCorporal::class,
        Meta::class
    ],

    version = 3,

    exportSchema = true
)

@TypeConverters(DateConverters::class)

abstract class AppDatabase : RoomDatabase() {

    abstract fun exercicioDao(): ExercicioDao

    abstract fun fichaDao(): FichaDao

    abstract fun treinoDao(): TreinoDao

    abstract fun corridaDao(): CorridaDao

    abstract fun yogaDao(): YogaDao

    abstract fun diarioDao(): DiarioDao

    abstract fun historicoDao(): HistoricoDao

    abstract fun respiratorioDao(): RespiratorioDao

    abstract fun dorMuscularDao(): DorMuscularDao

    abstract fun recuperacaoDao(): RecuperacaoDao

    abstract fun medidaCorporalDao(): MedidaCorporalDao

    abstract fun metaDao(): MetaDao

    abstract fun estatisticaDao(): EstatisticaDao

    abstract fun painelEstatisticaDao(): PainelEstatisticaDao

    companion object {

        private const val DATABASE_NAME =
            "meu_treino.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val databaseCallback =
            object : RoomDatabase.Callback() {

                override fun onCreate(
                    db: SupportSQLiteDatabase
                ) {

                    super.onCreate(db)

                    DatabaseSeeder.popularBanco(db)
                }
            }

        fun getDatabase(
            context: Context
        ): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = INSTANCE ?: Room.databaseBuilder(

                    context.applicationContext,

                    AppDatabase::class.java,

                    DATABASE_NAME

                )
                    .addCallback(databaseCallback)

                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_RECUPERACAO_2_3
                    )

                    .build()

                    .also {
                        INSTANCE = it
                    }

                instance
            }
        }
    }
}