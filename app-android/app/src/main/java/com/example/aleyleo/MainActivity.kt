package com.example.aleyleo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.aleyleo.navigation.AppNavigation
import com.example.aleyleo.ui.theme.AleYLeoTheme

// Única Activity de la app. Todas las pantallas son funciones @Composable
// y se cambian con Navigation Compose (ver navigation/AppNavigation.kt).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos de la barra de estado en blanco, porque la cabecera es terracota
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AleYLeoTheme {
                AppNavigation()
            }
        }
    }
}
