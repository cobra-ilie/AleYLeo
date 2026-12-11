package com.example.aleyleo.util

import java.util.Calendar

// Reglas de validación de los formularios. Son funciones puras, por eso se pueden
// probar con pruebas unitarias (ver app/src/test/.../ValidacionesTest.kt).
object Validaciones {

    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun correoValido(correo: String): Boolean = regexCorreo.matches(correo.trim())

    fun claveValida(clave: String): Boolean = clave.length >= 6

    // Teléfono chileno: 9 dígitos (ej: 912345678).
    fun telefonoValido(telefono: String): Boolean =
        telefono.length == 9 && telefono.all { it.isDigit() }

    // Pago simulado: la tarjeta debe tener 16 dígitos.
    fun tarjetaValida(numero: String): Boolean {
        val limpio = numero.replace(" ", "")
        return limpio.length == 16 && limpio.all { it.isDigit() }
    }

    fun cvvValido(cvv: String): Boolean = cvv.length == 3 && cvv.all { it.isDigit() }

    // Vencimiento en formato MM/AA y que no esté vencida.
    fun vencimientoValido(texto: String, hoy: Calendar = Calendar.getInstance()): Boolean {
        val partes = texto.split("/")
        if (partes.size != 2) return false
        val mes = partes[0].toIntOrNull() ?: return false
        val anio = partes[1].toIntOrNull() ?: return false
        if (mes !in 1..12 || partes[1].length != 2) return false
        val anioActual = hoy.get(Calendar.YEAR) % 100
        val mesActual = hoy.get(Calendar.MONTH) + 1
        return anio > anioActual || (anio == anioActual && mes >= mesActual)
    }

    fun precioValido(texto: String): Boolean = (texto.toIntOrNull() ?: 0) > 0

    fun stockValido(texto: String): Boolean = (texto.toIntOrNull() ?: -1) >= 0
}
