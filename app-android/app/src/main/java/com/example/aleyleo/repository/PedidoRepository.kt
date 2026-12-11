package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.CambioEstadoRequest
import com.example.aleyleo.remote.PedidoDto
import com.example.aleyleo.remote.PedidoItemRequest
import com.example.aleyleo.remote.PedidoRequest
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock

// Error que se lanza cuando un producto del carro ya no tiene stock suficiente.
class StockInsuficienteException(val producto: String) : Exception("Sin stock de $producto")

class PedidoRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val pedidoDao = db.pedidoDao()
    private val carroDao = db.carroDao()
    private val productoDao = db.productoDao()
    private val actividadRepository = ActividadRepository(db, api)

    fun pedidoListarPorUsuario(usuarioId: Int): Flow<List<Pedido>> =
        pedidoDao.pedidoListarPorUsuario(usuarioId)

    fun pedidoListarTodos(): Flow<List<Pedido>> = pedidoDao.pedidoListarTodos()

    fun pedidoObtenerFlow(id: Int): Flow<Pedido?> = pedidoDao.pedidoObtenerFlow(id)

    fun detalleListar(pedidoId: Int): Flow<List<PedidoDetalle>> = pedidoDao.detalleListar(pedidoId)

    fun pedidoContar(): Flow<Int> = pedidoDao.pedidoContar()

    fun pedidoContarPorEstado(estado: String): Flow<Int> = pedidoDao.pedidoContarPorEstado(estado)

    // Convierte el carro en una solicitud de compra.
    // 1. Se revisa el stock en Room (aviso rápido).  2. El backend crea el pedido, descuenta stock,
    // vacía su carro y registra la COMPRA.  3. Si respondió OK, se guarda el mismo pedido en Room.
    suspend fun pedidoGenerar(
        usuarioId: Int,
        nombre: String,
        telefono: String,
        direccion: String,
        comentario: String,
        tarjeta: String
    ): Int {
        val items = carroDao.carroListarUnaVez(usuarioId)
        require(items.isNotEmpty()) { "El carro está vacío" }

        for (item in items) {
            val producto = productoDao.productoObtener(item.productoId)
            if (producto == null || producto.stock < item.cantidad) {
                throw StockInsuficienteException(item.nombre)
            }
        }

        val dto = api.crearPedido(
            PedidoRequest(
                nombreCliente = nombre,
                telefono = telefono,
                direccion = direccion,
                comentario = comentario,
                tarjeta = tarjeta.replace(" ", ""),
                items = items.map { PedidoItemRequest(it.productoId, it.cantidad) }
            )
        )

        CandadoRoom.mutex.withLock { guardarEnRoom(dto) }
        for (item in items) {
            productoDao.productoDescontarStock(item.productoId, item.cantidad)
        }
        carroDao.carroVaciar(usuarioId)
        actividadRepository.registrar(Accion.COMPRA, "Pedido #${dto.id} por ${dto.total}")
        return dto.id
    }

    // Cliente: "Mis pedidos" desde el backend
    suspend fun sincronizarMisPedidos(usuarioId: Int) {
        val lista = api.misPedidos()
        CandadoRoom.mutex.withLock {
            pedidoDao.pedidoBorrarPorUsuario(usuarioId)
            lista.forEach { guardarEnRoom(it) }
        }
    }

    // Propietaria: todos los pedidos desde el backend
    suspend fun sincronizarTodos() {
        val lista = api.pedidos()
        CandadoRoom.mutex.withLock {
            pedidoDao.pedidoBorrarTodos()
            lista.forEach { guardarEnRoom(it) }
        }
    }

    // Cambia el estado en el backend. Si se cancela, el backend devuelve el stock
    // y aquí se hace lo mismo en Room.
    suspend fun pedidoCambiarEstado(pedidoId: Int, nuevoEstado: String) {
        val anterior = pedidoDao.pedidoObtener(pedidoId) ?: return
        val dto = api.cambiarEstado(pedidoId, CambioEstadoRequest(nuevoEstado))
        if (dto.estado == EstadoPedido.CANCELADA && anterior.estado != EstadoPedido.CANCELADA) {
            pedidoDao.detalleListarUnaVez(pedidoId).forEach {
                productoDao.productoDevolverStock(it.productoId, it.cantidad)
            }
        }
        pedidoDao.pedidoCambiarEstado(pedidoId, dto.estado)
        actividadRepository.registrar(
            Accion.CAMBIO_ESTADO_PEDIDO, "Pedido #$pedidoId -> ${EstadoPedido.etiqueta(dto.estado)}"
        )
    }

    // Guarda en Room un pedido que viene del backend (cabecera + detalle, mismo id).
    private suspend fun guardarEnRoom(d: PedidoDto) {
        pedidoDao.pedidoBorrar(d.id)
        pedidoDao.pedidoAlmacenar(
            Pedido(
                id = d.id,
                usuarioId = d.usuarioId,
                nombreCliente = d.nombreCliente,
                telefono = d.telefono ?: "",
                direccion = d.direccion ?: "",
                comentario = d.comentario ?: "",
                fecha = d.fecha,
                total = d.total,
                tarjeta = d.tarjetaUltimos4 ?: "",
                estado = d.estado
            )
        )
        pedidoDao.detalleAlmacenarTodos((d.detalles ?: emptyList()).map {
            PedidoDetalle(
                pedidoId = d.id,
                productoId = it.productoId,
                nombre = it.nombre,
                precio = it.precio,
                cantidad = it.cantidad
            )
        })
    }
}
