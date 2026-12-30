package com.example.meutreino.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(
        db: SupportSQLiteDatabase
    ) {

        // Adiciona a modalidade das fichas

        db.execSQL(
            """
            ALTER TABLE fichas
            ADD COLUMN modalidade TEXT
            NOT NULL DEFAULT 'MUSCULACAO'
            """.trimIndent()
        )

        // Adiciona as respirações planejadas da yoga

        db.execSQL(
            """
            ALTER TABLE ficha_exercicios
            ADD COLUMN respiracoesPlanejadas INTEGER
            """.trimIndent()
        )
    }
}