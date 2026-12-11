package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.PedidoRepository
import com.example.aleyleo.repository.ProductoRepository
import com.example.aleyleo.repository.SesionRepository
import com.example.aleyleo.repository.UsuarioRepository
import kotlinx.coroutines.launch

// Panel de la propietaria: resumen, pedidos recibidos y cambio de estado.
class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val pedidoRepository = PedidoRepository(db)
    private val productoRepository = ProductoRepository(db)
    private val usuarioRepository = UsuarioRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())

    // Resumen del panel
    var totalPedidos by mutableStateOf(0)
        private set
    var pedidosNuevos by mutableStateOf(0)
        private set
    var totalProductos by mutableStateOf(0)
        private set
    var productosSinStock by mutableStateOf(0)
        private set
    var nombreAdmin by mutableStateOf("")
        private set

    // Lista de pedidos con filtro por estado ("" = todos)
    private var todosLosPedidos: List<Pedido> = emptyList()
    var filtroEstado by mutableStateOf("")
        private set
    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set

    // Detalle de un pedido
    var pedido by mutableStateOf<Pedido?>(null)
        private set
    var detalle by mutableStateOf<List<PedidoDetalle>>(emptyList())
        private set
    var mensaje by mutableStateOf("")
        private set

    init {
        sincronizar()
        viewModelScope.launch {
            try {
                pedidoRepository.pedidoContar().collect { totalPedidos = it }
            } catch (e: Exception) {
                println("JR: error al contar pedidos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                pedidoRepository.pedidoContarPorEstado(EstadoPedido.GENERADA).collect { pedidosNuevos = it }
            } catch (e: Exception) {
                println("JR: error al contar pedidos nuevos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                productoRepository.productoContar().collect { totalProductos = it }
            } catch (e: Exception) {
                println("JR: error al contar productos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                productoRepository.productoContarSinStock().collect { productosSinStock = it }
            } catch (e: Exception) {
                println("JR: error al contar productos sin stock ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                pedidoRepository.pedidoListarTodos().collect {
                    todosLosPedidos = it
                    aplicarFiltro()
                }
            } catch (e: Exception) {
                println("JR: error al cargar pedidos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                val usuarioId = sesionRepository.usuarioIdActual()
                nombreAdmin = usuarioRepository.usuarioObtener(usuarioId)?.nombre ?: ""
            } catch (e: Exception) {
                println("JR: error al cargar la propietaria ${e.message}")
            }
        }
    }

    // Trae todos los pedidos y el catálogo desde el backend y los copia en Room.
    fun sincronizar() {
        viewModelScope.launch {
            try {
                pedidoRepository.sincronizarTodos()
                productoRepository.sincronizarCatalogo()
                mensaje = ""
            } catch (e: Exception) {
                println("JR: error al sincronizar el panel ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun filtrar(estado: String) {
        filtroEstado = estado
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        pedidos = if (filtroEstado.isEmpty()) todosLosPedidos
                  else todosLosPedidos.filter { it.estado == filtroEstado }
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

    fun cambiarEstado(nuevoEstado: String) {
        val p = pedido ?: return
        viewModelScope.launch {
            try {
                pedidoRepository.pedidoCambiarEstado(p.id, nuevoEstado)
                mensaje = "Pedido #${p.id}: ${EstadoPedido.etiqueta(nuevoEstado)}"
            } catch (e: Exception) {
                println("JR: error al cambiar el estado ${e.message}")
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
