package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabla "carro": productos que el cliente va agregando antes de confirmar la solicitud.
// Se guarda en Room para que el carro se conserve aunque se cierre la app.
@Entity(tableName = "carro")
data class Carro(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int,
    val imagen: String
)
