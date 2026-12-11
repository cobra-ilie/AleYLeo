package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.UsuarioRepository
import com.example.aleyleo.util.Validaciones
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val usuarioRepository = UsuarioRepository(db)

    var nombre by mutableStateOf("")
    var correo by mutableStateOf("")
    var telefono by mutableStateOf("")
    var direccion by mutableStateOf("")
    var clave by mutableStateOf("")
    var confirmarClave by mutableStateOf("")
    var mensajeError by mutableStateOf("")
        private set

    // Revisa los campos y devuelve el primer error, o "" si todo está bien.
    private fun validar(): String = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        !Validaciones.correoValido(correo) -> "El correo no es válido"
        !Validaciones.telefonoValido(telefono) -> "El teléfono debe tener 9 dígitos"
        direccion.isBlank() -> "Ingresa tu dirección de despacho"
        !Validaciones.claveValida(clave) -> "La contraseña debe tener al menos 6 caracteres"
        clave != confirmarClave -> "Las contraseñas no coinciden"
        else -> ""
    }

    fun registrar(onExito: () -> Unit) {
        mensajeError = validar()
        if (mensajeError.isNotEmpty()) return

        viewModelScope.launch {
            try {
                // El backend revisa que el correo no exista (si existe responde 409)
                usuarioRepository.registrar(nombre, correo, clave, telefono, direccion)
                onExito()   // Queda con la sesión iniciada
            } catch (e: Exception) {
                println("JR: error al registrar ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }
}
