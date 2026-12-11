package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.aleyleo.model.Carro
import kotlinx.coroutines.flow.Flow

@Dao
interface CarroDao {

    @Query("SELECT * FROM carro WHERE usuarioId = :usuarioId ORDER BY id")
    fun carroListar(usuarioId: Int): Flow<List<Carro>>

    // Versión que se lee una sola vez (se usa al confirmar el pedido).
    @Query("SELECT * FROM carro WHERE usuarioId = :usuarioId ORDER BY id")
    suspend fun carroListarUnaVez(usuarioId: Int): List<Carro>

    @Query("SELECT * FROM carro WHERE usuarioId = :usuarioId AND productoId = :productoId LIMIT 1")
    suspend fun carroBuscar(usuarioId: Int, productoId: Int): Carro?

    // Cantidad total de unidades (para el número rojo sobre el ícono del carro).
    @Query("SELECT COALESCE(SUM(cantidad), 0) FROM carro WHERE usuarioId = :usuarioId")
    fun carroContarUnidades(usuarioId: Int): Flow<Int>

    @Insert
    suspend fun carroAlmacenar(item: Carro)

    @Insert
    suspend fun carroAlmacenarTodos(items: List<Carro>)

    @Update
    suspend fun carroActualizar(item: Carro)

    @Delete
    suspend fun carroEliminar(item: Carro)

    @Query("DELETE FROM carro WHERE usuarioId = :usuarioId")
    suspend fun carroVaciar(usuarioId: Int)

    @Query("DELETE FROM carro WHERE productoId = :productoId")
    suspend fun carroEliminarProducto(productoId: Int)
}
