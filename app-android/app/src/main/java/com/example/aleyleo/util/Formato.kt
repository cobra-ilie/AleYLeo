package com.example.aleyleo.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Funciones para mostrar datos con formato chileno.
object Formato {

    // 18990 -> "$18.990"
    fun precio(valor: Int): String {
        val texto = valor.toString().reversed().chunked(3).joinToString(".").reversed()
        return "$$texto"
    }

    // Milisegundos -> "14/11/2026 11:30"
    fun fecha(millis: Long): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(Date(millis))

    // Calcula el total de una lista de (precio, cantidad).
    fun total(items: List<Pair<Int, Int>>): Int = items.sumOf { it.first * it.second }
}
