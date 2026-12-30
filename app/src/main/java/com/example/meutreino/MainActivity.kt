package com.example.meutreino

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import com.example.meutreino.navigation.AppNavigation
import com.example.meutreino.ui.theme.MeuTreinoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val app = application as MeuTreinoApplication

        setContent {

            MeuTreinoTheme {

                AppNavigation(
                    container = app.container
                )
            }
        }
    }
}