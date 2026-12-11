package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// La "marquita" de sesión: si existe un registro, el usuario sigue logueado.
// Siempre usamos id = 1 porque solo puede haber una sesión abierta.
// Ahora también guarda el token JWT que entrega el backend y el correo (para el historial).
@Entity(tableName = "sesion")
data class Sesion(
    @PrimaryKey
    val id: Int = 1,
    val usuarioId: Int,
    val rol: String,
    val correo: String,
    val token: String
)
