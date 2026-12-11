package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    // El pedido llega con el id que le dio el backend.
    @Insert
    suspend fun pedidoAlmacenar(pedido: Pedido): Long

    // Al borrar un pedido, su detalle se borra solo (ForeignKey CASCADE).
    @Query("DELETE FROM pedido WHERE id = :id")
    suspend fun pedidoBorrar(id: Int)

    @Query("DELETE FROM pedido WHERE usuarioId = :usuarioId")
    suspend fun pedidoBorrarPorUsuario(usuarioId: Int)

    @Query("DELETE FROM pedido")
    suspend fun pedidoBorrarTodos()

    @Insert
    suspend fun detalleAlmacenarTodos(detalles: List<PedidoDetalle>)

    @Query("SELECT * FROM pedido WHERE usuarioId = :usuarioId ORDER BY fecha DESC")
    fun pedidoListarPorUsuario(usuarioId: Int): Flow<List<Pedido>>

    @Query("SELECT * FROM pedido ORDER BY fecha DESC")
    fun pedidoListarTodos(): Flow<List<Pedido>>

    @Query("SELECT * FROM pedido WHERE id = :id")
    fun pedidoObtenerFlow(id: Int): Flow<Pedido?>

    @Query("SELECT * FROM pedido WHERE id = :id")
    suspend fun pedidoObtener(id: Int): Pedido?

    @Query("SELECT * FROM pedido_detalle WHERE pedidoId = :pedidoId")
    fun detalleListar(pedidoId: Int): Flow<List<PedidoDetalle>>

    @Query("SELECT * FROM pedido_detalle WHERE pedidoId = :pedidoId")
    suspend fun detalleListarUnaVez(pedidoId: Int): List<PedidoDetalle>

    @Query("UPDATE pedido SET estado = :estado WHERE id = :id")
    suspend fun pedidoCambiarEstado(id: Int, estado: String)

    @Query("SELECT COUNT(*) FROM pedido WHERE estado = :estado")
    fun pedidoContarPorEstado(estado: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM pedido")
    fun pedidoContar(): Flow<Int>
}
