package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabla "pedido": cabecera de la solicitud de compra generada desde el carro.
// El id es el mismo que entrega el backend (MySQL), así ambos números coinciden.
@Entity(tableName = "pedido")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val nombreCliente: String,
    val telefono: String,
    val direccion: String,
    val comentario: String,
    val fecha: Long,            // Fecha en milisegundos (System.currentTimeMillis())
    val total: Int,
    val tarjeta: String,        // Solo los últimos 4 dígitos (pago simulado)
    val estado: String = EstadoPedido.GENERADA
)

// Estados por los que pasa una solicitud. La propietaria los cambia desde el panel admin.
object EstadoPedido {
    const val GENERADA = "GENERADA"
    const val RECIBIDA = "RECIBIDA"
    const val EN_PREPARACION = "EN_PREPARACION"   // Igual que el enum del backend
    const val FINALIZADA = "FINALIZADA"
    const val CANCELADA = "CANCELADA"

    // Orden normal del flujo (CANCELADA queda fuera porque es un estado final alternativo).
    val flujo = listOf(GENERADA, RECIBIDA, EN_PREPARACION, FINALIZADA)
    val todos = flujo + CANCELADA

    // Texto para mostrar en pantalla (EN_PREPARACION -> EN PREPARACIÓN)
    fun etiqueta(estado: String): String =
        if (estado == EN_PREPARACION) "EN PREPARACIÓN" else estado

    // Devuelve el estado que sigue, o null si ya terminó.
    fun siguiente(actual: String): String? {
        val i = flujo.indexOf(actual)
        return if (i in 0 until flujo.size - 1) flujo[i + 1] else null
    }
}
