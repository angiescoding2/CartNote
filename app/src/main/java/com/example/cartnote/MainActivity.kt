package com.example.cartnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cartnote.ui.CartNoteScreen
import com.example.cartnote.ui.theme.CartNoteTheme

// Startpunkten för appen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CartNoteTheme {
                CartNoteScreen()
            }
        }
    }
}

