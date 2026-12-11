package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Usuario
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.SesionRepository
import com.example.aleyleo.repository.UsuarioRepository
import com.example.aleyleo.util.Validaciones
import kotlinx.coroutines.launch

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val usuarioRepository = UsuarioRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var telefono by mutableStateOf("")
    var direccion by mutableStateOf("")
    var mensaje by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            try {
                val usuarioId = sesionRepository.usuarioIdActual()
                usuarioRepository.usuarioObtener(usuarioId)?.let {
                    usuario = it
                    telefono = it.telefono
                    direccion = it.direccion
                }
            } catch (e: Exception) {
                println("JR: error al cargar el perfil ${e.message}")
            }
        }
    }

    fun guardar() {
        val u = usuario ?: return
        if (!Validaciones.telefonoValido(telefono)) {
            mensaje = "El teléfono debe tener 9 dígitos"
            return
        }
        if (direccion.isBlank()) {
            mensaje = "La dirección no puede quedar vacía"
            return
        }
        viewModelScope.launch {
            try {
                // Backend primero; si responde OK se actualiza Room
                usuario = usuarioRepository.actualizarPerfil(u, telefono, direccion)
                mensaje = "Datos actualizados"
            } catch (e: Exception) {
                println("JR: error al guardar el perfil ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    // Avisa al backend (queda el LOGOUT en el historial), borra la marquita y va al login.
    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            try {
                usuarioRepository.cerrarSesion()
            } catch (e: Exception) {
                println("JR: error al cerrar sesión ${e.message}")
            }
            onListo()
        }
    }
}
