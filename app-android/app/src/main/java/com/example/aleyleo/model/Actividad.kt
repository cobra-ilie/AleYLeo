package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabla "actividad": historial de lo que se hace en la app (también queda en el backend).
@Entity(tableName = "actividad")
data class Actividad(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val correo: String,
    val accion: String,
    val detalle: String,
    val fecha: Long = System.currentTimeMillis()
)

// Mismos nombres que el enum Accion del backend.
object Accion {
    const val REGISTRO = "REGISTRO"
    const val LOGIN_EXITOSO = "LOGIN_EXITOSO"
    const val LOGIN_FALLIDO = "LOGIN_FALLIDO"
    const val LOGOUT = "LOGOUT"
    const val EDITAR_PERFIL = "EDITAR_PERFIL"
    const val CAMBIO_CLAVE = "CAMBIO_CLAVE"
    const val AGREGAR_FAVORITO = "AGREGAR_FAVORITO"
    const val QUITAR_FAVORITO = "QUITAR_FAVORITO"
    const val CARRO_AGREGAR = "CARRO_AGREGAR"
    const val CARRO_CAMBIAR_CANTIDAD = "CARRO_CAMBIAR_CANTIDAD"
    const val CARRO_QUITAR = "CARRO_QUITAR"
    const val CARRO_VACIAR = "CARRO_VACIAR"
    const val COMPRA = "COMPRA"
    const val CAMBIO_ESTADO_PEDIDO = "CAMBIO_ESTADO_PEDIDO"
    const val CREAR_PRODUCTO = "CREAR_PRODUCTO"
    const val EDITAR_PRODUCTO = "EDITAR_PRODUCTO"
    const val ELIMINAR_PRODUCTO = "ELIMINAR_PRODUCTO"
    const val SUBIR_FOTO_PRODUCTO = "SUBIR_FOTO_PRODUCTO"
    const val CREAR_CATEGORIA = "CREAR_CATEGORIA"
    const val EDITAR_CATEGORIA = "EDITAR_CATEGORIA"
    const val ELIMINAR_CATEGORIA = "ELIMINAR_CATEGORIA"

    // Filtros que se muestran en la pantalla de historial
    val filtros = listOf(
        "" to "Todo",
        LOGIN_EXITOSO to "Inicios de sesión",
        LOGIN_FALLIDO to "Intentos fallidos",
        REGISTRO to "Registros",
        COMPRA to "Compras",
        CAMBIO_CLAVE to "Cambios de clave",
        CAMBIO_ESTADO_PEDIDO to "Estados de pedido",
        LOGOUT to "Cierres de sesión"
    )

    // Texto amigable para mostrar (ej: "LOGIN_EXITOSO" -> "Login exitoso")
    fun etiqueta(accion: String): String =
        accion.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
}
