package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

import com.example.meutreino.data.local.entity.MedidaCorporal

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface MedidaCorporalDao {

    // ========================================
    // CADASTRO
    // ========================================

    @Insert
    suspend fun inserirMedida(
        medida: MedidaCorporal
    ): Long

    @Update
    suspend fun atualizarMedida(
        medida: MedidaCorporal
    ): Int

    @Query("""
        DELETE FROM medidas_corporais
        WHERE id = :id
    """)
    suspend fun excluirMedida(id: Long): Int

    // ========================================
    // CONSULTAS
    // ========================================

    @Query("""
        SELECT *
        FROM medidas_corporais
        WHERE id = :id
    """)
    suspend fun buscarPorId(
        id: Long
    ): MedidaCorporal?

    @Query("""
        SELECT *
        FROM medidas_corporais
        WHERE data = :data
        LIMIT 1
    """)
    suspend fun buscarPorData(
        data: LocalDate
    ): MedidaCorporal?

    @Query("""
        SELECT *
        FROM medidas_corporais
        WHERE data = :data
        LIMIT 1
    """)
    fun observarPorData(
        data: LocalDate
    ): Flow<MedidaCorporal?>

    @Query("""
        SELECT *
        FROM medidas_corporais
        ORDER BY data DESC
    """)
    fun listarHistorico():
            Flow<List<MedidaCorporal>>

    @Query("""
        SELECT *
        FROM medidas_corporais
        WHERE data BETWEEN :inicio AND :fim
        ORDER BY data ASC
    """)
    fun listarPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<MedidaCorporal>>

    @Query("""
        SELECT *
        FROM medidas_corporais
        ORDER BY data DESC
        LIMIT 1
    """)
    fun observarUltimaMedida():
            Flow<MedidaCorporal?>

    @Query("""
        SELECT *
        FROM medidas_corporais
        ORDER BY data ASC
        LIMIT 1
    """)
    fun observarPrimeiraMedida():
            Flow<MedidaCorporal?>

    // ========================================
    // PESO CORPORAL
    // ========================================

    @Query("""
        SELECT *
        FROM medidas_corporais
        WHERE pesoKg IS NOT NULL
        ORDER BY data ASC
    """)
    fun listarHistoricoPeso():
            Flow<List<MedidaCorporal>>

    @Query("""
        SELECT pesoKg
        FROM medidas_corporais
        WHERE pesoKg IS NOT NULL
        ORDER BY data DESC
        LIMIT 1
    """)
    fun observarUltimoPeso(): Flow<Double?>

    @Query("""
        SELECT pesoKg
        FROM medidas_corporais
        WHERE pesoKg IS NOT NULL
        ORDER BY data ASC
        LIMIT 1
    """)
    fun observarPesoInicial(): Flow<Double?>

    @Query("""
        SELECT AVG(pesoKg)
        FROM medidas_corporais
        WHERE data BETWEEN :inicio AND :fim
        AND pesoKg IS NOT NULL
    """)
    fun calcularPesoMedio(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Double?>

    @Query("""
        SELECT MIN(pesoKg)
        FROM medidas_corporais
        WHERE pesoKg IS NOT NULL
    """)
    fun observarMenorPeso(): Flow<Double?>

    @Query("""
        SELECT MAX(pesoKg)
        FROM medidas_corporais
        WHERE pesoKg IS NOT NULL
    """)
    fun observarMaiorPeso(): Flow<Double?>

    // ========================================
    // SALVAR MEDIDAS COMPLETAS
    // ========================================

    @Transaction
    suspend fun salvarMedida(
        medida: MedidaCorporal
    ): Long {

        val existente = buscarPorData(medida.data)

        return if (existente != null) {

            atualizarMedida(
                medida.copy(id = existente.id)
            )

            existente.id

        } else {

            inserirMedida(
                medida.copy(id = 0)
            )
        }
    }

    // ========================================
    // ATUALIZAR SOMENTE O PESO
    // ========================================

    @Query("""
        UPDATE medidas_corporais
        SET pesoKg = :peso
        WHERE data = :data
    """)
    suspend fun atualizarPesoPorData(
        data: LocalDate,
        peso: Double
    ): Int

    @Transaction
    suspend fun registrarPeso(
        data: LocalDate,
        peso: Double
    ) {

        require(peso > 0 && peso.isFinite()) {
            "O peso deve ser um valor positivo."
        }

        val existente = buscarPorData(data)

        if (existente == null) {

            inserirMedida(
                MedidaCorporal(
                    data = data,
                    pesoKg = peso
                )
            )

        } else {

            atualizarPesoPorData(
                data = data,
                peso = peso
            )
        }
    }
}