package com.example.aleyleo.repository

import kotlinx.coroutines.sync.Mutex

// Candado para la sincronización backend -> Room.
// Varias pantallas pueden sincronizar al mismo tiempo (ej: la barra inferior y la pantalla del carro).
// Con withLock, un "borrar + insertar" termina completo antes de que empiece el otro (no se duplican filas).
object CandadoRoom {
    val mutex = Mutex()
}
