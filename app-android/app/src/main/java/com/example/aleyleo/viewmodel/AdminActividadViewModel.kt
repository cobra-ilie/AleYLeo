package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Actividad
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.ActividadRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Historial de actividad (propietaria): todo lo que pasó en la app, traído del backend.
class AdminActividadViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val actividadRepository = ActividadRepository(db)

    var actividades by mutableStateOf<List<Actividad>>(emptyList())
        private set
    var filtro by mutableStateOf("")       // "" = todas las acciones
        private set
    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set

    private var trabajoLista: Job? = null

    init {
        escuchar()
        sincronizar()
    }

    // Botón actualizar: backend -> Room. La lista se refresca sola por el Flow.
    fun sincronizar() {
        cargando = true
        viewModelScope.launch {
            try {
                actividadRepository.sincronizar()
                mensaje = ""
            } catch (e: Exception) {
                println("JR: error al cargar el historial ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            } finally {
                cargando = false
            }
        }
    }

    fun filtrar(accion: String) {
        filtro = accion
        escuchar()
    }

    private fun escuchar() {
        trabajoLista?.cancel()
        trabajoLista = viewModelScope.launch {
            try {
                actividadRepository.actividadListar(filtro).collect { actividades = it }
            } catch (e: Exception) {
                println("JR: error al leer el historial ${e.message}")
            }
        }
    }

    fun limpiarMensaje() {
        mensaje = ""
    }
}
