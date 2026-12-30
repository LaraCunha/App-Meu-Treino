package com.example.meutreino.ui.viewmodel

import androidx.compose.runtime.*

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.meutreino.data.repository.*
import com.example.meutreino.di.AppContainer

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

class YogaViewModel(

    private val container: AppContainer,

    private val sessaoId: Long

) : ViewModel() {

    // ========================================
    // ESTADOS
    // ========================================

    var dados by mutableStateOf<SessaoYoga?>(null)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    var salvando by mutableStateOf(false)
        private set

    var saindo by mutableStateOf(false)
        private set

    var voltar by mutableStateOf(false)
        private set

    private var finalizar = false

    // ========================================
    // FILA DE SALVAMENTO
    // ========================================

    private val fila = Channel<Unit>(
        Channel.CONFLATED
    )

    init {

        viewModelScope.launch {

            var salvo = try {

                container.carregarYoga(
                    sessaoId
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erro = e.message
                    ?: "Não foi possível carregar a prática."

                return@launch
            }

            dados = salvo

            // Processar alterações em ordem

            for (sinal in fila) {

                val atual = dados ?: continue

                val sairAgora = saindo

                val concluirAgora = finalizar

                try {

                    if (
                        atual != salvo ||
                        concluirAgora
                    ) {

                        container.gravarYoga(

                            dados = atual,

                            anterior = salvo,

                            encerrar = concluirAgora
                        )

                        salvo = atual
                    }

                    erro = null

                    salvando = dados != salvo

                    if (sairAgora) {

                        voltar = true

                        break
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    saindo = false

                    finalizar = false

                    salvando = false

                    erro = e.message
                        ?: "Não foi possível salvar a prática."
                }
            }
        }
    }

    // ========================================
    // EDITAR DADOS
    // ========================================

    fun editar(
        alterar: (SessaoYoga) -> SessaoYoga
    ) {

        if (saindo) return

        val atual = dados ?: return

        dados = alterar(atual)

        salvar()
    }

    // ========================================
    // SALVAR AUTOMATICAMENTE
    // ========================================

    fun salvar() {

        salvando = true

        fila.trySend(Unit)
    }

    // ========================================
    // SAIR OU FINALIZAR
    // ========================================

    fun sair(
        concluir: Boolean
    ) {

        if (saindo) return

        saindo = true

        finalizar = concluir

        salvar()
    }
}