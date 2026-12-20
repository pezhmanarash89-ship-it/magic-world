package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.game.GameManager
import com.example.ui.MagicWorldApp

class MainActivity : ComponentActivity() {
    private val gameManager: GameManager by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MagicWorldApp(gameManager = gameManager)
        }
    }
}
