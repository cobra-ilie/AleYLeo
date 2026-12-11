package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.CarroRepository
import com.example.aleyleo.repository.CategoriaRepository
import com.example.aleyleo.repository.FavoritoRepository
import com.example.aleyleo.repository.ProductoRepository
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.launch

// Pantalla de detalle de una artesanía.
class ProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productoRepository = ProductoRepository(db)
    private val categoriaRepository = CategoriaRepository(db)
    private val favoritoRepository = FavoritoRepository(db)
    private val carroRepository = CarroRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())
    private var usuarioId = 0

    var producto by mutableStateOf<Producto?>(null)
        private set
    var categoria by mutableStateOf<Categoria?>(null)
        private set
    var esFavorito by mutableStateOf(false)
        private set
    var cantidad by mutableStateOf(1)
        private set
    var mensaje by mutableStateOf("")
        private set

    private var cargadoId = -1

    fun cargar(productoId: Int) {
        if (cargadoId == productoId) return
        cargadoId = productoId
        viewModelScope.launch {
            try {
                productoRepository.productoObtenerFlow(productoId).collect { p ->
                    producto = p
                    if (p != null && categoria?.id != p.categoriaId) {
                        categoria = categoriaRepository.categoriaObtener(p.categoriaId)
                    }
                }
            } catch (e: Exception) {
                println("JR: error al cargar el producto ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                // Primero se lee la sesión para saber de quién son los favoritos
                usuarioId = sesionRepository.usuarioIdActual()
                favoritoRepository.favoritoEsFavorito(usuarioId, productoId).collect { esFavorito = it }
            } catch (e: Exception) {
                println("JR: error al cargar favorito ${e.message}")
            }
        }
    }

    fun sumarCantidad() {
        val stock = producto?.stock ?: 0
        if (cantidad < stock) cantidad++ else mensaje = "Solo quedan $stock unidades"
    }

    fun restarCantidad() {
        if (cantidad > 1) cantidad--
    }

    fun alternarFavorito() {
        val p = producto ?: return
        viewModelScope.launch {
            try {
                // Primero el backend; si responde OK se guarda en Room y el corazón cambia solo (Flow)
                if (esFavorito) favoritoRepository.favoritoEliminar(usuarioId, p)
                else favoritoRepository.favoritoAlmacenar(usuarioId, p)
            } catch (e: Exception) {
                println("JR: error al cambiar favorito ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun agregarAlCarro() {
        val p = producto ?: return
        viewModelScope.launch {
            try {
                val ok = carroRepository.carroAgregar(usuarioId, p, cantidad)
                mensaje = if (ok) "Agregaste $cantidad × ${p.nombre} al carro"
                          else "No hay stock suficiente de ${p.nombre}"
                if (ok) cantidad = 1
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
