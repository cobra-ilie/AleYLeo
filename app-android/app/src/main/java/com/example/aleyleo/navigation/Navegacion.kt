package com.example.aleyleo.navigation

import androidx.navigation.NavController

// Funciones de ayuda para navegar (responsabilidad del package navigation)

// Cambia de pestaña sin ir acumulando pantallas en el historial
fun irA(navController: NavController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id)
        launchSingleTop = true
    }
}

// Borra todo el historial y abre la ruta (al iniciar o cerrar sesión).
// Así el botón "atrás" no vuelve al login.
fun irYLimpiar(navController: NavController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id) { inclusive = true }
    }
}
