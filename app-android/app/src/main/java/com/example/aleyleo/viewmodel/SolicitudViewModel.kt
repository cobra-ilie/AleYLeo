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
import com.example.aleyleo.repository.PedidoRepository
import com.example.aleyleo.repository.SesionRepository
import com.example.aleyleo.repository.StockInsuficienteException
import com.example.aleyleo.repository.UsuarioRepository
import com.example.aleyleo.util.Validaciones
import kotlinx.coroutines.launch

// Formulario de solicitud de compra: datos de despacho + pago simulado.
class SolicitudViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val pedidoRepository = PedidoRepository(db)
    private val carroRepository = CarroRepository(db)
    private val usuarioRepository = UsuarioRepository(db)
    private val sesionRepository = SesionRepository(db.sesionDao())
    private var usuarioId = 0

    // Datos de despacho (se rellenan con los datos del registro)
    var nombre by mutableStateOf("")
    var telefono by mutableStateOf("")
    var direccion by mutableStateOf("")
    var comentario by mutableStateOf("")

    // Pago simulado
    var tarjeta by mutableStateOf("")
    var vencimiento by mutableStateOf("")
    var cvv by mutableStateOf("")

    var items by mutableStateOf<List<Carro>>(emptyList())
        private set
    var mensajeError by mutableStateOf("")
        private set
    var procesando by mutableStateOf(false)
        private set

    val total: Int
        get() = items.sumOf { it.precio * it.cantidad }

    init {
        viewModelScope.launch {
            try {
                usuarioId = sesionRepository.usuarioIdActual()
                usuarioRepository.usuarioObtener(usuarioId)?.let {
                    nombre = it.nombre
                    telefono = it.telefono
                    direccion = it.direccion
                }
                carroRepository.carroListar(usuarioId).collect { items = it }
            } catch (e: Exception) {
                println("JR: error al cargar la solicitud ${e.message}")
            }
        }
    }

    private fun validar(): String = when {
        items.isEmpty() -> "Tu carro está vacío"
        nombre.isBlank() -> "Ingresa el nombre de quien recibe"
        !Validaciones.telefonoValido(telefono) -> "El teléfono debe tener 9 dígitos"
        direccion.isBlank() -> "Ingresa la dirección de despacho"
        !Validaciones.tarjetaValida(tarjeta) -> "La tarjeta debe tener 16 dígitos"
        !Validaciones.vencimientoValido(vencimiento) -> "Vencimiento inválido (MM/AA)"
        !Validaciones.cvvValido(cvv) -> "El CVV debe tener 3 dígitos"
        else -> ""
    }

    // onExito recibe el número del pedido generado (el mismo id que tiene en el backend).
    fun confirmar(onExito: (Int) -> Unit) {
        mensajeError = validar()
        if (mensajeError.isNotEmpty()) return
        procesando = true
        viewModelScope.launch {
            try {
                val pedidoId = pedidoRepository.pedidoGenerar(
                    usuarioId, nombre.trim(), telefono, direccion.trim(), comentario.trim(), tarjeta
                )
                onExito(pedidoId)
            } catch (e: StockInsuficienteException) {
                mensajeError = "Ya no queda stock suficiente de ${e.producto}. Revisa tu carro."
            } catch (e: Exception) {
                println("JR: error al generar la solicitud ${e.message}")
                mensajeError = ErrorApi.mensaje(e)
            } finally {
                procesando = false
            }
        }
    }
}
