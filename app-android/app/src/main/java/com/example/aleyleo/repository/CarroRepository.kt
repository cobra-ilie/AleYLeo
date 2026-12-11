package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Carro
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.CarroItemDto
import com.example.aleyleo.remote.CarroRequest
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock

// El carro vive en el backend (tabla carro_item) y en Room (tabla carro).
// Cada cambio en el backend devuelve el carro completo, y con eso se reemplaza la copia de Room.
class CarroRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val carroDao = db.carroDao()
    private val actividadRepository = ActividadRepository(db, api)

    fun carroListar(usuarioId: Int): Flow<List<Carro>> = carroDao.carroListar(usuarioId)

    fun carroContarUnidades(usuarioId: Int): Flow<Int> = carroDao.carroContarUnidades(usuarioId)

    suspend fun sincronizar(usuarioId: Int) {
        reemplazarEnRoom(usuarioId, api.carro())
    }

    // Agrega un producto al carro respetando el stock.
    // Si ya estaba en el carro, suma la cantidad. Devuelve false si no alcanza el stock.
    suspend fun carroAgregar(usuarioId: Int, producto: Producto, cantidad: Int): Boolean {
        val existente = carroDao.carroBuscar(usuarioId, producto.id)
        val cantidadFinal = (existente?.cantidad ?: 0) + cantidad
        if (cantidadFinal > producto.stock) return false

        reemplazarEnRoom(usuarioId, api.carroGuardar(producto.id, CarroRequest(cantidadFinal)))
        actividadRepository.registrar(Accion.CARRO_AGREGAR, "$cantidad x ${producto.nombre}")
        return true
    }

    // Botones + y - del carro
    suspend fun carroCambiarCantidad(item: Carro, nuevaCantidad: Int) {
        if (nuevaCantidad <= 0) {
            carroEliminar(item)
            return
        }
        reemplazarEnRoom(item.usuarioId, api.carroGuardar(item.productoId, CarroRequest(nuevaCantidad)))
        actividadRepository.registrar(Accion.CARRO_CAMBIAR_CANTIDAD, "${item.nombre}: $nuevaCantidad")
    }

    suspend fun carroEliminar(item: Carro) {
        reemplazarEnRoom(item.usuarioId, api.carroQuitar(item.productoId))
        actividadRepository.registrar(Accion.CARRO_QUITAR, item.nombre)
    }

    suspend fun carroVaciar(usuarioId: Int) {
        api.carroVaciar()
        carroDao.carroVaciar(usuarioId)
        actividadRepository.registrar(Accion.CARRO_VACIAR, "Vació el carro")
    }

    private suspend fun reemplazarEnRoom(usuarioId: Int, lista: List<CarroItemDto>) = CandadoRoom.mutex.withLock {
        carroDao.carroVaciar(usuarioId)
        carroDao.carroAlmacenarTodos(lista.map {
            Carro(
                usuarioId = usuarioId,
                productoId = it.productoId,
                nombre = it.nombre,
                precio = it.precio,
                cantidad = it.cantidad,
                imagen = it.imagen ?: "img_ceramica"
            )
        })
    }
}
