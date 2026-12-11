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

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val usuarioRepository = UsuarioRepository(db)

    var correo by mutableStateOf("")
    var clave by mutableStateOf("")
    var mensajeError by mutableStateOf("")
        private set
    var cargando by mutableStateOf(false)
        private set

    // onExito recibe el rol para saber si ir al home del cliente o al panel admin.
    fun iniciarSesion(onExito: (String) -> Unit) {
        if (!Validaciones.correoValido(correo)) {
            mensajeError = "Ingresa un correo válido"
            return
        }
        if (clave.isBlank()) {
            mensajeError = "Ingresa tu contraseña"
            return
        }
        cargando = true
        viewModelScope.launch {
            try {
                // El backend valida la clave y entrega el token; el repositorio lo guarda en Room
                val usuario = usuarioRepository.login(correo, clave)
                mensajeError = ""
                onExito(usuario.rol)
            } catch (e: Exception) {
                println("JR: error al iniciar sesión ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            } finally {
                cargando = false
            }
        }
    }
}
