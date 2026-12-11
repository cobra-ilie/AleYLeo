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
import com.example.aleyleo.repository.CategoriaRepository
import com.example.aleyleo.repository.ProductoRepository
import com.example.aleyleo.repository.SesionRepository
import com.example.aleyleo.repository.UsuarioRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Lo usan la pantalla Home (categorías) y la lista de productos de una categoría.
class CatalogoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val categoriaRepository = CategoriaRepository(db)
    private val productoRepository = ProductoRepository(db)
    private val usuarioRepository = UsuarioRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())

    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var categoriaActual by mutableStateOf<Categoria?>(null)
        private set
    var nombreUsuario by mutableStateOf("")
        private set
    var busqueda by mutableStateOf("")
        private set
    var mensaje by mutableStateOf("")
        private set

    private var trabajoProductos: Job? = null

    init {
        sincronizar()
        // Se "escuchan" los Flow de Room: cualquier cambio en la BD actualiza la pantalla.
        viewModelScope.launch {
            try {
                categoriaRepository.categoriaListar().collect { categorias = it }
            } catch (e: Exception) {
                println("JR: error al cargar categorías ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                val usuarioId = sesionRepository.usuarioIdActual()
                nombreUsuario = usuarioRepository.usuarioObtener(usuarioId)?.nombre ?: ""
            } catch (e: Exception) {
                println("JR: error al cargar el usuario ${e.message}")
            }
        }
    }

    // Trae el catálogo actualizado del backend y lo copia en Room.
    // Si el backend no responde, se sigue mostrando la última copia guardada en Room.
    fun sincronizar() {
        viewModelScope.launch {
            try {
                productoRepository.sincronizarCatalogo()
                mensaje = ""
            } catch (e: Exception) {
                println("JR: error al sincronizar el catálogo ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    // Carga los productos de una categoría (o todos si categoriaId = 0).
    fun cargarProductos(categoriaId: Int) {
        trabajoProductos?.cancel()
        trabajoProductos = viewModelScope.launch {
            try {
                val flujo = if (categoriaId == 0) productoRepository.productoListar()
                            else productoRepository.productoListarPorCategoria(categoriaId)
                flujo.collect { productos = it }
            } catch (e: Exception) {
                println("JR: error al cargar productos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                categoriaRepository.categoriaObtenerFlow(categoriaId).collect { categoriaActual = it }
            } catch (e: Exception) {
                println("JR: error al cargar la categoría ${e.message}")
            }
        }
    }

    // Búsqueda por texto en todo el catálogo (se usa en Home).
    fun buscar(texto: String) {
        busqueda = texto
        trabajoProductos?.cancel()
        if (texto.isBlank()) {
            productos = emptyList()
            return
        }
        trabajoProductos = viewModelScope.launch {
            try {
                productoRepository.productoBuscar(texto.trim()).collect { productos = it }
            } catch (e: Exception) {
                println("JR: error al buscar ${e.message}")
            }
        }
    }
}
