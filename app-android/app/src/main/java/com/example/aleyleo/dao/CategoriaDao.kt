package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.aleyleo.model.Categoria
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {

    @Query("SELECT * FROM categoria ORDER BY nombre")
    fun categoriaListar(): Flow<List<Categoria>>

    @Query("SELECT * FROM categoria WHERE id = :id")
    suspend fun categoriaObtener(id: Int): Categoria?

    @Query("SELECT * FROM categoria WHERE id = :id")
    fun categoriaObtenerFlow(id: Int): Flow<Categoria?>

    @Insert
    suspend fun categoriaAlmacenar(categoria: Categoria): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun categoriaAlmacenarTodas(categorias: List<Categoria>)

    @Update
    suspend fun categoriaActualizar(categoria: Categoria)

    @Update
    suspend fun categoriaActualizarTodas(categorias: List<Categoria>)

    // Sincronización: borra las categorías que ya no existen en el backend.
    @Query("DELETE FROM categoria WHERE id NOT IN (:ids)")
    suspend fun categoriaEliminarNoIncluidas(ids: List<Int>)

    @Delete
    suspend fun categoriaEliminar(categoria: Categoria)

    @Query("SELECT COUNT(*) FROM categoria")
    suspend fun categoriaContar(): Int
}
