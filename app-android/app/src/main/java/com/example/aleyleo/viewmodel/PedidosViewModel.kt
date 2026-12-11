package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.PedidoRepository
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.launch

// "Mis pedidos" del cliente y el detalle de un pedido con su estado.
class PedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val pedidoRepository = PedidoRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var pedido by mutableStateOf<Pedido?>(null)
        private set
    var detalle by mutableStateOf<List<PedidoDetalle>>(emptyList())
        private set
    var mensaje by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            try {
                val usuarioId = sesionRepository.usuarioIdActual()
                sincronizar(usuarioId)
                pedidoRepository.pedidoListarPorUsuario(usuarioId).collect { pedidos = it }
            } catch (e: Exception) {
                println("JR: error al cargar pedidos ${e.message}")
            }
        }
    }

    // Trae "mis pedidos" del backend (ahí la propietaria cambia los estados)
    private fun sincronizar(usuarioId: Int) {
        viewModelScope.launch {
            try {
                pedidoRepository.sincronizarMisPedidos(usuarioId)
            } catch (e: Exception) {
                println("JR: error al sincronizar pedidos ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun cargarPedido(pedidoId: Int) {
        viewModelScope.launch {
            try {
                pedidoRepository.pedidoObtenerFlow(pedidoId).collect { pedido = it }
            } catch (e: Exception) {
                println("JR: error al cargar el pedido ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                pedidoRepository.detalleListar(pedidoId).collect { detalle = it }
            } catch (e: Exception) {
                println("JR: error al cargar el detalle ${e.message}")
            }
        }
    }
}
