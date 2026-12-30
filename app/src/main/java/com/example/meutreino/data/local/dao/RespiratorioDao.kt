package com.example.meutreino.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import com.example.meutreino.data.local.entity.RegistroRespiratorio

import kotlinx.coroutines.flow.Flow

import java.time.LocalDate

@Dao
interface RespiratorioDao {

    // ========================================
    // CADASTRO E ATUALIZAÇÃO
    // ========================================

    @Insert
    suspend fun inserirRegistro(
        registro: RegistroRespiratorio
    ): Long

    @Update
    suspend fun atualizarRegistro(
        registro: RegistroRespiratorio
    ): Int

    @Query("""
        DELETE FROM registros_respiratorios
        WHERE id = :id
    """)
    suspend fun excluirRegistro(
        id: Long
    ): Int

    // ========================================
    // CONSULTAS INDIVIDUAIS
    // ========================================

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE id = :id
    """)
    suspend fun buscarRegistroPorId(
        id: Long
    ): RegistroRespiratorio?

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE id = :id
    """)
    fun observarRegistroPorId(
        id: Long
    ): Flow<RegistroRespiratorio?>

    // ========================================
    // REGISTROS POR DIA
    // ========================================

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE diarioId = :diarioId
        ORDER BY horario, id
    """)
    fun listarRegistrosDoDiario(
        diarioId: Long
    ): Flow<List<RegistroRespiratorio>>

    @Query("""
        SELECT r.*
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE d.data = :data
        ORDER BY r.horario, r.id
    """)
    fun listarRegistrosPorData(
        data: LocalDate
    ): Flow<List<RegistroRespiratorio>>

    // ========================================
    // REGISTROS POR TREINO
    // ========================================

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE sessaoId = :sessaoId
        ORDER BY horario, id
    """)
    fun listarRegistrosDaSessao(
        sessaoId: Long
    ): Flow<List<RegistroRespiratorio>>

    @Query("""
        SELECT *
        FROM registros_respiratorios
        WHERE sessaoId = :sessaoId
        AND momento = :momento
        ORDER BY horario, id
    """)
    fun listarRegistrosPorMomento(
        sessaoId: Long,
        momento: String
    ): Flow<List<RegistroRespiratorio>>

    // ========================================
    // HISTÓRICO RESPIRATÓRIO
    // ========================================

    @Query("""
        SELECT r.*
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        ORDER BY d.data DESC,
                 r.horario DESC,
                 r.id DESC
    """)
    fun listarHistorico():
            Flow<List<RegistroRespiratorio>>

    @Query("""
        SELECT r.*
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        ORDER BY d.data DESC,
                 r.horario DESC,
                 r.id DESC
    """)
    fun listarRegistrosPorPeriodo(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<List<RegistroRespiratorio>>

    // ========================================
    // HISTÓRICO DE SINTOMAS
    // ========================================

    @Query("""
        SELECT r.*
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE r.faltaDeAr = 1
           OR r.chiado = 1
           OR r.tosse = 1
           OR r.apertoNoPeito = 1
           OR r.intensidadeSintomas > 0
        ORDER BY d.data DESC,
                 r.horario DESC,
                 r.id DESC
    """)
    fun listarRegistrosComSintomas():
            Flow<List<RegistroRespiratorio>>

    @Query("""
        SELECT COUNT(DISTINCT r.diarioId)
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        AND (
            r.faltaDeAr = 1
            OR r.chiado = 1
            OR r.tosse = 1
            OR r.apertoNoPeito = 1
            OR r.intensidadeSintomas > 0
        )
    """)
    fun contarDiasComSintomas(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    // ========================================
    // USO DE BOMBINHA
    // ========================================

    @Query("""
        SELECT r.*
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE r.usoBombinha = 1
        ORDER BY d.data DESC,
                 r.horarioBombinha DESC,
                 r.id DESC
    """)
    fun listarHistoricoBombinha():
            Flow<List<RegistroRespiratorio>>

    @Query("""
        SELECT COUNT(DISTINCT r.diarioId)
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE r.usoBombinha = 1
        AND d.data BETWEEN :inicio AND :fim
    """)
    fun contarDiasUsoBombinha(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Int>

    // ========================================
    // RECUPERAÇÃO RESPIRATÓRIA
    // ========================================

    @Query("""
        SELECT AVG(r.recuperacaoMinutos)
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        AND r.recuperacaoMinutos IS NOT NULL
    """)
    fun calcularMediaRecuperacao(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Double?>

    @Query("""
        SELECT AVG(r.intensidadeSintomas)
        FROM registros_respiratorios r
        INNER JOIN diario d
            ON d.id = r.diarioId
        WHERE d.data BETWEEN :inicio AND :fim
        AND r.intensidadeSintomas IS NOT NULL
    """)
    fun calcularMediaIntensidade(
        inicio: LocalDate,
        fim: LocalDate
    ): Flow<Double?>
}