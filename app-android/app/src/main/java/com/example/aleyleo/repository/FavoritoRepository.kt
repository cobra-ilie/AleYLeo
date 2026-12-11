package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Favorito
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock

class FavoritoRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val favoritoDao = db.favoritoDao()
    private val actividadRepository = ActividadRepository(db, api)

    fun favoritoListarProductos(usuarioId: Int): Flow<List<Producto>> =
        favoritoDao.favoritoListarProductos(usuarioId)

    fun favoritoEsFavorito(usuarioId: Int, productoId: Int): Flow<Boolean> =
        favoritoDao.favoritoEsFavorito(usuarioId, productoId)

    // Deja en Room los mismos favoritos que tiene el backend.
    suspend fun sincronizar(usuarioId: Int) {
        val lista = api.favoritos()
        CandadoRoom.mutex.withLock {
            favoritoDao.favoritoVaciarUsuario(usuarioId)
            favoritoDao.favoritoAlmacenarTodos(lista.map { Favorito(usuarioId, it.id) })
        }
    }

    suspend fun favoritoAlmacenar(usuarioId: Int, producto: Producto) {
        api.agregarFavorito(producto.id)
        favoritoDao.favoritoAlmacenar(Favorito(usuarioId, producto.id))
        actividadRepository.registrar(Accion.AGREGAR_FAVORITO, producto.nombre)
    }

    suspend fun favoritoEliminar(usuarioId: Int, producto: Producto) {
        api.quitarFavorito(producto.id)
        favoritoDao.favoritoEliminar(Favorito(usuarioId, producto.id))
        actividadRepository.registrar(Accion.QUITAR_FAVORITO, producto.nombre)
    }
}
