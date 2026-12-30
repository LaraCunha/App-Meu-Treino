package com.example.meutreino.data.local.database

import android.content.Context

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.meutreino.data.local.converter.DateConverters
import com.example.meutreino.data.local.dao.*
import com.example.meutreino.data.local.entity.*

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

        Corrida::class,
        IntervaloCorrida::class,

        PraticaYoga::class,
        PosturaYoga::class,

        MedidaCorporal::class,
        Meta::class
    ],

    version = 2,

    exportSchema = true
)

@TypeConverters(DateConverters::class)

abstract class AppDatabase : RoomDatabase() {

    abstract fun exercicioDao(): ExercicioDao

    abstract fun fichaDao(): FichaDao

    abstract fun treinoDao(): TreinoDao

    abstract fun diarioDao(): DiarioDao

    abstract fun respiratorioDao(): RespiratorioDao

    abstract fun dorMuscularDao(): DorMuscularDao

    abstract fun corridaDao(): CorridaDao

    abstract fun yogaDao(): YogaDao

    abstract fun medidaCorporalDao(): MedidaCorporalDao

    abstract fun metaDao(): MetaDao

    abstract fun estatisticaDao(): EstatisticaDao

    companion object {

        private const val DATABASE_NAME = "meu_treino.db"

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
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also {
                        INSTANCE = it
                    }

                instance
            }
        }
    }
}