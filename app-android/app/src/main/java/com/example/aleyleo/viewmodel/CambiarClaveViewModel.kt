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

// Cambio de contraseña: el backend revisa la clave actual y guarda la nueva (BCrypt).
// Si responde OK, se actualiza Room y queda CAMBIO_CLAVE en el historial.
class CambiarClaveViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val usuarioRepository = UsuarioRepository(db)

    var claveActual by mutableStateOf("")
    var claveNueva by mutableStateOf("")
    var confirmarClave by mutableStateOf("")
    var mensajeError by mutableStateOf("")
        private set
    var procesando by mutableStateOf(false)
        private set

    private fun validar(): String = when {
        claveActual.isBlank() -> "Ingresa tu contraseña actual"
        !Validaciones.claveValida(claveNueva) -> "La nueva contraseña debe tener al menos 6 caracteres"
        claveNueva == claveActual -> "La nueva contraseña debe ser distinta a la actual"
        claveNueva != confirmarClave -> "Las contraseñas no coinciden"
        else -> ""
    }

    fun cambiar(onExito: () -> Unit) {
        mensajeError = validar()
        if (mensajeError.isNotEmpty()) return
        procesando = true
        viewModelScope.launch {
            try {
                usuarioRepository.cambiarClave(claveActual, claveNueva)
                claveActual = ""; claveNueva = ""; confirmarClave = ""
                onExito()
            } catch (e: Exception) {
                println("JR: error al cambiar la clave ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            } finally {
                procesando = false
            }
        }
    }
}
