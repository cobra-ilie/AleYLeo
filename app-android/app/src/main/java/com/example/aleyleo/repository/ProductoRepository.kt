package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.model.Producto
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.ProductoDto
import com.example.aleyleo.remote.ProductoRequest
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ProductoRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val productoDao = db.productoDao()
    private val categoriaDao = db.categoriaDao()
    private val actividadRepository = ActividadRepository(db, api)

    // Las pantallas leen desde Room (Flow): se actualizan solas cuando cambia la copia local.
    fun productoListar(): Flow<List<Producto>> = productoDao.productoListar()

    fun productoListarPorCategoria(categoriaId: Int): Flow<List<Producto>> =
        productoDao.productoListarPorCategoria(categoriaId)

    fun productoBuscar(texto: String): Flow<List<Producto>> = productoDao.productoBuscar(texto)

    suspend fun productoObtener(id: Int): Producto? = productoDao.productoObtener(id)

    fun productoObtenerFlow(id: Int): Flow<Producto?> = productoDao.productoObtenerFlow(id)

    fun productoContar(): Flow<Int> = productoDao.productoContar()

    fun productoContarSinStock(): Flow<Int> = productoDao.productoContarSinStock()

    // Trae categorías y productos del backend y deja Room igual (mismos id).
    // Orden: primero categorías (los productos dependen de ellas), luego productos,
    // y al final se borra lo que ya no existe en el backend.
    suspend fun sincronizarCatalogo() {
        val categorias = api.categorias().map {
            Categoria(it.id, it.nombre, it.descripcion ?: "", it.imagen ?: "img_ceramica")
        }
        val productos = api.productos().map { aProducto(it) }

        CandadoRoom.mutex.withLock {
            categoriaDao.categoriaAlmacenarTodas(categorias)      // nuevas (IGNORE si ya existen)
            categoriaDao.categoriaActualizarTodas(categorias)     // existentes con datos nuevos
            productoDao.productoAlmacenarTodos(productos)
            productoDao.productoActualizarTodos(productos)
            productoDao.productoEliminarNoIncluidos(productos.map { it.id })
            categoriaDao.categoriaEliminarNoIncluidas(categorias.map { it.id })
        }
    }

    // Crea (id = 0) o edita un producto en el backend y luego en Room.
    // Si la imagen es una foto del teléfono, se sube al backend después de guardar.
    suspend fun productoGuardar(producto: Producto, imagenCategoria: String) {
        val esFotoLocal = esFotoDelTelefono(producto.imagen)
        val datos = ProductoRequest(
            nombre = producto.nombre,
            descripcion = producto.descripcion,
            material = producto.material,
            precio = producto.precio,
            stock = producto.stock,
            // Mientras se sube la foto, el backend guarda la imagen de la categoría
            imagen = if (esFotoLocal) imagenCategoria else producto.imagen,
            categoriaId = producto.categoriaId
        )
        val nuevo = producto.id == 0
        var dto = if (nuevo) api.crearProducto(datos) else api.actualizarProducto(producto.id, datos)
        actividadRepository.registrar(
            if (nuevo) Accion.CREAR_PRODUCTO else Accion.EDITAR_PRODUCTO, dto.nombre
        )

        if (esFotoLocal) {
            val archivo = File(producto.imagen)
            val parte = MultipartBody.Part.createFormData(
                "imagen", archivo.name, archivo.asRequestBody("image/jpeg".toMediaType())
            )
            dto = api.subirImagen(dto.id, parte)
            actividadRepository.registrar(Accion.SUBIR_FOTO_PRODUCTO, dto.nombre)
        }

        val enRoom = aProducto(dto)
        if (nuevo) productoDao.productoAlmacenar(enRoom) else productoDao.productoActualizar(enRoom)
    }

    // Al eliminar un producto también se saca de favoritos y de los carros.
    suspend fun productoEliminar(producto: Producto) {
        api.eliminarProducto(producto.id)
        db.favoritoDao().favoritoEliminarProducto(producto.id)
        db.carroDao().carroEliminarProducto(producto.id)
        productoDao.productoEliminar(producto)
        actividadRepository.registrar(Accion.ELIMINAR_PRODUCTO, producto.nombre)
    }

    // Foto elegida de la galería = ruta del teléfono (empieza con "/" pero no con "/uploads/")
    private fun esFotoDelTelefono(imagen: String) =
        imagen.startsWith("/") && !imagen.startsWith("/uploads/")

    private fun aProducto(d: ProductoDto) = Producto(
        id = d.id,
        nombre = d.nombre,
        descripcion = d.descripcion ?: "",
        material = d.material ?: "",
        precio = d.precio,
        stock = d.stock,
        categoriaId = d.categoriaId,
        imagen = d.imagen ?: "img_ceramica"
    )
}
