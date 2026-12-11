package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.aleyleo.model.Favorito
import com.example.aleyleo.model.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun favoritoAlmacenar(favorito: Favorito)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun favoritoAlmacenarTodos(favoritos: List<Favorito>)

    @Query("DELETE FROM favorito WHERE usuarioId = :usuarioId")
    suspend fun favoritoVaciarUsuario(usuarioId: Int)

    @Delete
    suspend fun favoritoEliminar(favorito: Favorito)

    // EXISTS devuelve 1 o 0; Room lo convierte a Boolean.
    @Query("SELECT EXISTS(SELECT 1 FROM favorito WHERE usuarioId = :usuarioId AND productoId = :productoId)")
    fun favoritoEsFavorito(usuarioId: Int, productoId: Int): Flow<Boolean>

    // JOIN: trae los productos completos que el usuario marcó como favoritos.
    @Query(
        "SELECT p.* FROM producto p " +
        "INNER JOIN favorito f ON f.productoId = p.id " +
        "WHERE f.usuarioId = :usuarioId ORDER BY p.nombre"
    )
    fun favoritoListarProductos(usuarioId: Int): Flow<List<Producto>>

    @Query("DELETE FROM favorito WHERE productoId = :productoId")
    suspend fun favoritoEliminarProducto(productoId: Int)
}
