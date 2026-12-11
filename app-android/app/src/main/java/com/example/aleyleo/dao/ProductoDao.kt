package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.aleyleo.model.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM producto ORDER BY nombre")
    fun productoListar(): Flow<List<Producto>>

    @Query("SELECT * FROM producto WHERE categoriaId = :categoriaId ORDER BY nombre")
    fun productoListarPorCategoria(categoriaId: Int): Flow<List<Producto>>

    // Búsqueda por nombre o material (LIKE con % a ambos lados).
    @Query("SELECT * FROM producto WHERE nombre LIKE '%' || :texto || '%' OR material LIKE '%' || :texto || '%' ORDER BY nombre")
    fun productoBuscar(texto: String): Flow<List<Producto>>

    @Query("SELECT * FROM producto WHERE id = :id")
    suspend fun productoObtener(id: Int): Producto?

    @Query("SELECT * FROM producto WHERE id = :id")
    fun productoObtenerFlow(id: Int): Flow<Producto?>

    @Insert
    suspend fun productoAlmacenar(producto: Producto): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun productoAlmacenarTodos(productos: List<Producto>)

    @Update
    suspend fun productoActualizar(producto: Producto)

    @Update
    suspend fun productoActualizarTodos(productos: List<Producto>)

    // Sincronización: borra los productos que ya no existen en el backend.
    @Query("DELETE FROM producto WHERE id NOT IN (:ids)")
    suspend fun productoEliminarNoIncluidos(ids: List<Int>)

    @Delete
    suspend fun productoEliminar(producto: Producto)

    @Query("SELECT COUNT(*) FROM producto WHERE categoriaId = :categoriaId")
    suspend fun productoContarPorCategoria(categoriaId: Int): Int

    @Query("SELECT COUNT(*) FROM producto")
    fun productoContar(): Flow<Int>

    @Query("SELECT COUNT(*) FROM producto WHERE stock = 0")
    fun productoContarSinStock(): Flow<Int>

    // Control de stock: solo descuenta si alcanza. Devuelve cuántas filas cambió (1 = OK, 0 = sin stock).
    @Query("UPDATE producto SET stock = stock - :cantidad WHERE id = :id AND stock >= :cantidad")
    suspend fun productoDescontarStock(id: Int, cantidad: Int): Int

    @Query("UPDATE producto SET stock = stock + :cantidad WHERE id = :id")
    suspend fun productoDevolverStock(id: Int, cantidad: Int)
}
