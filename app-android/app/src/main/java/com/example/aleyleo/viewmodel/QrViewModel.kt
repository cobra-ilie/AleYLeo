package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.CarroRepository
import com.example.aleyleo.repository.FavoritoRepository
import com.example.aleyleo.repository.ProductoRepository
import com.example.aleyleo.util.QrUtil
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel del lector QR (igual que en clases: StateFlow + collectAsStateWithLifecycle).
// Guarda el texto leído y busca la artesanía en Room.
class QrViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val productoRepository = ProductoRepository(db)
    private val carroRepository = CarroRepository(db)
    private val favoritoRepository = FavoritoRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())
    private var usuarioId = 0

    // _privado (Mutable) se modifica aquí; público (solo lectura) lo lee la pantalla.
    private val _contenidoQR = MutableStateFlow("")
    val contenidoQR: StateFlow<String> = _contenidoQR.asStateFlow()

    private val _productoEncontrado = MutableStateFlow<Producto?>(null)
    val productoEncontrado: StateFlow<Producto?> = _productoEncontrado.asStateFlow()

    private val _mensajeError = MutableStateFlow("")
    val mensajeError: StateFlow<String> = _mensajeError.asStateFlow()

    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                usuarioId = sesionRepository.usuarioIdActual()
            } catch (e: Exception) {
                println("JR: error al leer la sesión ${e.message}")
            }
        }
    }

    // Se llama con el texto que leyó el escáner (o el escrito a mano).
    fun guardarQR(contenido: String) {
        _contenidoQR.value = contenido
        _mensaje.value = ""

        val productoId = QrUtil.leerProductoId(contenido)
        if (productoId == null) {
            _productoEncontrado.value = null
            _mensajeError.value = "Este QR no pertenece a Ale y Leo"
            return
        }
        viewModelScope.launch {
            try {
                val producto = productoRepository.productoObtener(productoId)
                _productoEncontrado.value = producto
                _mensajeError.value = if (producto == null) "La artesanía ya no está en el catálogo" else ""
            } catch (e: Exception) {
                println("JR: error al buscar producto del QR ${e.message}")
            }
        }
    }

    fun escaneoCancelado() {
        _mensajeError.value = "Escaneo cancelado"
    }

    fun agregarAlCarro() {
        val p = _productoEncontrado.value ?: return
        viewModelScope.launch {
            try {
                val ok = carroRepository.carroAgregar(usuarioId, p, 1)
                _mensaje.value = if (ok) "${p.nombre} agregado al carro" else "No hay stock de ${p.nombre}"
            } catch (e: Exception) {
                println("JR: error al agregar al carro ${e.message}")
                _mensaje.value = ErrorApi.mensaje(e)
            }
        }
    }

    fun agregarAFavoritos() {
        val p = _productoEncontrado.value ?: return
        viewModelScope.launch {
            try {
                favoritoRepository.favoritoAlmacenar(usuarioId, p)
                _mensaje.value = "${p.nombre} guardado en favoritos"
            } catch (e: Exception) {
                println("JR: error al guardar favorito ${e.message}")
                _mensaje.value = ErrorApi.mensaje(e)
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = ""
    }
}
