package com.example.aleyleo.util

import java.security.MessageDigest

// Guarda las contraseñas de forma segura: en vez del texto, se guarda su hash SHA-256.
// Al iniciar sesión se calcula el hash de lo escrito y se compara con el guardado.
object Seguridad {
    fun hash(texto: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
