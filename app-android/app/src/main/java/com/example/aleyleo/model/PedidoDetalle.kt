package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Tabla "pedido_detalle": cada producto dentro de un pedido.
// Guarda nombre y precio del momento de la compra, por si después cambian en el catálogo.
@Entity(
    tableName = "pedido_detalle",
    foreignKeys = [ForeignKey(
        entity = Pedido::class,
        parentColumns = ["id"],
        childColumns = ["pedidoId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("pedidoId")]
)
data class PedidoDetalle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int
)
