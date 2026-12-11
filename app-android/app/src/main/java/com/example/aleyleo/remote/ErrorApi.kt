package com.example.aleyleo.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Convierte cualquier error de una llamada al backend en un texto para mostrar en pantalla.
// Mismo criterio del ejemplo del profesor: HttpException = el servidor respondió con error;
// cualquier otro problema de red = no hay conexión con el servidor.
object ErrorApi {

    const val SIN_CONEXION = "No se pudo conectar con el servidor"

    fun mensaje(e: Exception): String = when (e) {
        is HttpException -> leerMensaje(e) ?: when (e.code()) {
            400 -> "Datos inválidos"
            401 -> "Tu sesión expiró, vuelve a iniciar sesión"
            403 -> "No tienes permiso para esta acción"
            404 -> "No se encontró lo que buscas"
            409 -> "La acción no se puede realizar"
            else -> "Error del servidor (${e.code()})"
        }
        is IOException -> SIN_CONEXION
        else -> e.message ?: "Ocurrió un error inesperado"
    }

    // El backend envía {"estado":409,"mensaje":"..."}; si viene el mensaje, se muestra ese.
    private fun leerMensaje(e: HttpException): String? {
        return try {
            val cuerpo = e.response()?.errorBody()?.string() ?: return null
            val error = Gson().fromJson(cuerpo, ErrorResponse::class.java)
            val campo = error?.campos?.values?.firstOrNull()
            campo ?: error?.mensaje
        } catch (ex: Exception) {
            null
        }
    }
}
