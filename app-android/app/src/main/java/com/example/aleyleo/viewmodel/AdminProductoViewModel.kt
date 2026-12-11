package com.example.aleyleo.viewmodel

import android.app.Application
import android.net.Uri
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
import com.example.aleyleo.util.Validaciones
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Mantención del catálogo: listar, crear, editar y eliminar productos.
class AdminProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productoRepository = ProductoRepository(db)
    private val categoriaRepository = CategoriaRepository(db)

    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set

    // Campos del formulario
    var productoId by mutableStateOf(0)        // 0 = producto nuevo
        private set
    var nombre by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var material by mutableStateOf("")
    var precio by mutableStateOf("")
    var stock by mutableStateOf("")
    var categoriaId by mutableStateOf(0)
    var imagen by mutableStateOf("img_ceramica")
        private set
    var mensajeError by mutableStateOf("")
        private set

    var guardando by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            try {
                productoRepository.sincronizarCatalogo()
            } catch (e: Exception) {
                println("JR: error al sincronizar el catálogo ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
        viewModelScope.launch {
            try {
                productoRepository.productoListar().collect { productos = it }
            } catch (e: Exception) {
                println("JR: error al cargar productos ${e.message}")
            }
        }
        viewModelScope.launch {
            try {
                categoriaRepository.categoriaListar().collect { categorias = it }
            } catch (e: Exception) {
                println("JR: error al cargar categorías ${e.message}")
            }
        }
    }

    // Carga el formulario. id = 0 deja el formulario vacío para crear uno nuevo.
    fun cargarFormulario(id: Int) {
        mensajeError = ""
        if (id == 0) {
            productoId = 0; nombre = ""; descripcion = ""; material = ""
            precio = ""; stock = ""; categoriaId = 0; imagen = "img_ceramica"
            return
        }
        viewModelScope.launch {
            try {
                productoRepository.productoObtener(id)?.let {
                    productoId = it.id
                    nombre = it.nombre
                    descripcion = it.descripcion
                    material = it.material
                    precio = it.precio.toString()
                    stock = it.stock.toString()
                    categoriaId = it.categoriaId
                    imagen = it.imagen
                }
            } catch (e: Exception) {
                println("JR: error al cargar el producto ${e.message}")
            }
        }
    }

    // Al elegir categoría se usa su imagen referencial (si no se eligió foto propia).
    fun elegirCategoria(categoria: Categoria) {
        categoriaId = categoria.id
        if (!imagen.startsWith("/")) imagen = categoria.imagen
    }

    // Copia la foto elegida de la galería al almacenamiento interno de la app.
    fun guardarImagen(uri: Uri) {
        viewModelScope.launch {
            try {
                val contexto = getApplication<Application>()
                val archivo = File(contexto.filesDir, "producto_${System.currentTimeMillis()}.jpg")
                withContext(Dispatchers.IO) {
                    contexto.contentResolver.openInputStream(uri)?.use { entrada ->
                        archivo.outputStream().use { salida -> entrada.copyTo(salida) }
                    }
                }
                imagen = archivo.absolutePath
            } catch (e: Exception) {
                println("JR: error al guardar la foto ${e.message}")
                mensajeError = "No se pudo cargar la foto"
            }
        }
    }

    private fun validar(): String = when {
        nombre.isBlank() -> "Ingresa el nombre"
        descripcion.isBlank() -> "Ingresa la descripción"
        material.isBlank() -> "Ingresa el material o técnica"
        !Validaciones.precioValido(precio) -> "El precio debe ser mayor a 0"
        !Validaciones.stockValido(stock) -> "El stock debe ser 0 o más"
        categoriaId == 0 -> "Elige una categoría"
        else -> ""
    }

    fun guardar(onExito: () -> Unit) {
        mensajeError = validar()
        if (mensajeError.isNotEmpty()) return
        val producto = Producto(
            id = productoId,
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            material = material.trim(),
            precio = precio.toInt(),
            stock = stock.toInt(),
            categoriaId = categoriaId,
            imagen = imagen
        )
        val imagenCategoria = categorias.firstOrNull { it.id == categoriaId }?.imagen ?: "img_ceramica"
        guardando = true
        viewModelScope.launch {
            try {
                // Backend primero (y subida de la foto si es nueva); después Room
                productoRepository.productoGuardar(producto, imagenCategoria)
                onExito()
            } catch (e: Exception) {
                println("JR: error al guardar el producto ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            } finally {
                guardando = false
            }
        }
    }

    fun eliminar(producto: Producto) {
        viewModelScope.launch {
            try {
                productoRepository.productoEliminar(producto)
            } catch (e: Exception) {
                println("JR: error al eliminar el producto ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }
}
