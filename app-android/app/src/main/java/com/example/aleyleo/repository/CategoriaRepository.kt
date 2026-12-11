package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.CategoriaRequest
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow

class CategoriaRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val categoriaDao = db.categoriaDao()
    private val productoDao = db.productoDao()
    private val actividadRepository = ActividadRepository(db, api)

    fun categoriaListar(): Flow<List<Categoria>> = categoriaDao.categoriaListar()

    suspend fun categoriaObtener(id: Int): Categoria? = categoriaDao.categoriaObtener(id)

    fun categoriaObtenerFlow(id: Int): Flow<Categoria?> = categoriaDao.categoriaObtenerFlow(id)

    // id = 0 -> se crea; si no, se actualiza. Primero backend, después Room con el id del backend.
    suspend fun categoriaGuardar(categoria: Categoria) {
        val datos = CategoriaRequest(categoria.nombre.trim(), categoria.descripcion.trim(), categoria.imagen)
        if (categoria.id == 0) {
            val dto = api.crearCategoria(datos)
            categoriaDao.categoriaAlmacenar(Categoria(dto.id, dto.nombre, dto.descripcion ?: "", dto.imagen ?: ""))
            actividadRepository.registrar(Accion.CREAR_CATEGORIA, dto.nombre)
        } else {
            val dto = api.actualizarCategoria(categoria.id, datos)
            categoriaDao.categoriaActualizar(Categoria(dto.id, dto.nombre, dto.descripcion ?: "", dto.imagen ?: ""))
            actividadRepository.registrar(Accion.EDITAR_CATEGORIA, dto.nombre)
        }
    }

    // Solo se elimina si no tiene productos. Devuelve true si se pudo eliminar.
    suspend fun categoriaEliminar(categoria: Categoria): Boolean {
        if (productoDao.productoContarPorCategoria(categoria.id) > 0) return false
        api.eliminarCategoria(categoria.id)
        categoriaDao.categoriaEliminar(categoria)
        actividadRepository.registrar(Accion.ELIMINAR_CATEGORIA, categoria.nombre)
        return true
    }
}
