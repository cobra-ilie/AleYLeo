package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.CarroRepository
import com.example.aleyleo.repository.FavoritoRepository
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.launch

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val favoritoRepository = FavoritoRepository(db)
    private val carroRepository = CarroRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())
    private var usuarioId = 0

    var favoritos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var mensaje by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            try {
                usuarioId = sesionRepository.usuarioIdActual()
                sincronizar()
                favoritoRepository.favoritoListarProductos(usuarioId).collect { favoritos = it }
            } catch (e: Exception) {
                println("JR: error al cargar favoritos ${e.message}")
            }
        }
    }

    // Trae los favoritos del backend a Room (la lista se actualiza sola por el Flow)
    private fun sincronizar() {
        viewModelScope.launch {
            try {
                favoritoRepository.sincronizar(usuarioId)
            } catch (e: Exception) {
                println("JR: error al sincronizar favoritos ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun quitar(producto: Producto) {
        viewModelScope.launch {
            try {
                favoritoRepository.favoritoEliminar(usuarioId, producto)
            } catch (e: Exception) {
                println("JR: error al quitar favorito ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun agregarAlCarro(producto: Producto) {
        viewModelScope.launch {
            try {
                val ok = carroRepository.carroAgregar(usuarioId, producto, 1)
                mensaje = if (ok) "${producto.nombre} agregado al carro"
                          else "No hay stock de ${producto.nombre}"
            } catch (e: Exception) {
                println("JR: error al agregar al carro ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun limpiarMensaje() {
        mensaje = ""
    }
}
