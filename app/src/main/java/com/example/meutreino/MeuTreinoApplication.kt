package com.example.meutreino

import android.app.Application

import com.example.meutreino.di.AppContainer

class MeuTreinoApplication : Application() {

    val container: AppContainer by lazy {

        AppContainer(
            applicationContext
        )
    }
}