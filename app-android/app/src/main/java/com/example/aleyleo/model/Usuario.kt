package com.example.aleyleo.model

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Tabla "usuario": clientes y propietaria (rol ADMIN).
// La clave NO se guarda en texto plano: se guarda su hash SHA-256 (ver util/Seguridad.kt).
@Entity(tableName = "usuario", indices = [Index(value = ["correo"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val clave: String,
    val telefono: String,
    val direccion: String,
    val rol: String = Rol.CLIENTE
)

// Roles posibles de un usuario.
object Rol {
    const val CLIENTE = "CLIENTE"
    const val ADMIN = "ADMIN"
}
