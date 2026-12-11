package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Tabla "categoria": agrupa las artesanías (Cerámica, Textiles, Madera...).
@Entity(tableName = "categoria")
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val imagen: String          // Nombre del drawable, ej: "img_ceramica"
)
