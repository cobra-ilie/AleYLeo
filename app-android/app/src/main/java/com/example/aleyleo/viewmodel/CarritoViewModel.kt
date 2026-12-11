package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Carro
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.CarroRepository
import com.example.aleyleo.repository.ProductoRepository
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.launch

class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val carroRepository = CarroRepository(db)
    private val productoRepository = ProductoRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())
    private var usuarioId = 0

    var items by mutableStateOf<List<Carro>>(emptyList())
        private set
    var mensajeError by mutableStateOf("")
        private set

    // Total calculado a partir de los items (precio × cantidad).
    val total: Int
        get() = items.sumOf { it.precio * it.cantidad }

    init {
        viewModelScope.launch {
            try {
                usuarioId = sesionRepository.usuarioIdActual()
                sincronizar()
                carroRepository.carroListar(usuarioId).collect { items = it }
            } catch (e: Exception) {
                println("JR: error al cargar carrito ${e.message}")
            }
        }
    }

    // Trae el carro guardado en el backend (por si se usó la cuenta en otro teléfono)
    private fun sincronizar() {
        viewModelScope.launch {
            try {
                carroRepository.sincronizar(usuarioId)
            } catch (e: Exception) {
                println("JR: error al sincronizar el carro ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    // Botón "+": suma 1 si hay stock disponible.
    fun sumar(item: Carro) {
        viewModelScope.launch {
            try {
                val producto = productoRepository.productoObtener(item.productoId)
                if (producto != null && item.cantidad < producto.stock) {
                    carroRepository.carroCambiarCantidad(item, item.cantidad + 1)
                    mensajeError = ""
                } else {
                    mensajeError = "No hay más stock de ${item.nombre}"
                }
            } catch (e: Exception) {
                println("JR: error al sumar ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    // Botón "-": resta 1; si llega a 0, saca el producto del carro.
    fun restar(item: Carro) {
        viewModelScope.launch {
            try {
                carroRepository.carroCambiarCantidad(item, item.cantidad - 1)
                mensajeError = ""
            } catch (e: Exception) {
                println("JR: error al restar ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    fun eliminar(item: Carro) {
        viewModelScope.launch {
            try {
                carroRepository.carroEliminar(item)
                mensajeError = ""
            } catch (e: Exception) {
                println("JR: error al eliminar del carro ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    fun vaciar() {
        viewModelScope.launch {
            try {
                carroRepository.carroVaciar(usuarioId)
                mensajeError = ""
            } catch (e: Exception) {
                println("JR: error al vaciar el carro ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }
}
