package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Tabla "producto": cada artesanía del catálogo.
// categoriaId es llave foránea a categoria (no se puede borrar una categoría con productos).
@Entity(
    tableName = "producto",
    foreignKeys = [ForeignKey(
        entity = Categoria::class,
        parentColumns = ["id"],
        childColumns = ["categoriaId"],
        onDelete = ForeignKey.RESTRICT
    )],
    indices = [Index("categoriaId")]
)
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val material: String,       // Materiales o técnica utilizada
    val precio: Int,            // Precio base en pesos chilenos
    val stock: Int,
    val categoriaId: Int,
    val imagen: String          // Nombre de un drawable o ruta de una foto en el almacenamiento interno
)
