package com.example.aleyleo.model

import androidx.room3.Entity

// Tabla "favorito": relaciona un usuario con un producto que marcó con el corazón.
// La llave primaria es la pareja (usuarioId, productoId), así no se repite.
@Entity(tableName = "favorito", primaryKeys = ["usuarioId", "productoId"])
data class Favorito(
    val usuarioId: Int,
    val productoId: Int
)
