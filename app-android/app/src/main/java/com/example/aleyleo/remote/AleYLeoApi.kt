package com.example.aleyleo.remote

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Todos los endpoints del backend Spring Boot.
// "suspend" = la llamada se hace en una corrutina, sin congelar la pantalla.
// Si el backend responde un error (400, 401, 404, 409...) Retrofit lanza HttpException.
// Si el backend está apagado se lanza IOException.
interface AleYLeoApi {

    // ---------- Autenticación ----------
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): AuthResponse

    @POST("api/auth/registro")
    suspend fun registro(@Body datos: RegistroRequest): AuthResponse

    @POST("api/auth/logout")
    suspend fun logout(): MensajeResponse

    // ---------- Perfil ----------
    @GET("api/usuarios/me")
    suspend fun perfil(): UsuarioDto

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body datos: PerfilRequest): UsuarioDto

    @PUT("api/usuarios/me/clave")
    suspend fun cambiarClave(@Body datos: CambioClaveRequest): MensajeResponse

    // ---------- Categorías ----------
    @GET("api/categorias")
    suspend fun categorias(): List<CategoriaDto>

    @POST("api/categorias")
    suspend fun crearCategoria(@Body datos: CategoriaRequest): CategoriaDto

    @PUT("api/categorias/{id}")
    suspend fun actualizarCategoria(@Path("id") id: Int, @Body datos: CategoriaRequest): CategoriaDto

    @DELETE("api/categorias/{id}")
    suspend fun eliminarCategoria(@Path("id") id: Int)

    // ---------- Productos ----------
    @GET("api/productos")
    suspend fun productos(): List<ProductoDto>

    @POST("api/productos")
    suspend fun crearProducto(@Body datos: ProductoRequest): ProductoDto

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body datos: ProductoRequest): ProductoDto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int)

    // Sube la foto del producto (multipart = archivo dentro de la petición)
    @Multipart
    @POST("api/productos/{id}/imagen")
    suspend fun subirImagen(@Path("id") id: Int, @Part imagen: MultipartBody.Part): ProductoDto

    // ---------- Favoritos ----------
    @GET("api/favoritos")
    suspend fun favoritos(): List<ProductoDto>

    @POST("api/favoritos/{productoId}")
    suspend fun agregarFavorito(@Path("productoId") productoId: Int)

    @DELETE("api/favoritos/{productoId}")
    suspend fun quitarFavorito(@Path("productoId") productoId: Int)

    // ---------- Carro (cada cambio devuelve el carro completo) ----------
    @GET("api/carro")
    suspend fun carro(): List<CarroItemDto>

    @PUT("api/carro/{productoId}")
    suspend fun carroGuardar(@Path("productoId") productoId: Int, @Body datos: CarroRequest): List<CarroItemDto>

    @DELETE("api/carro/{productoId}")
    suspend fun carroQuitar(@Path("productoId") productoId: Int): List<CarroItemDto>

    @DELETE("api/carro")
    suspend fun carroVaciar()

    // ---------- Pedidos ----------
    @POST("api/pedidos")
    suspend fun crearPedido(@Body datos: PedidoRequest): PedidoDto

    @GET("api/pedidos/mis-pedidos")
    suspend fun misPedidos(): List<PedidoDto>

    @GET("api/pedidos")
    suspend fun pedidos(): List<PedidoDto>

    @PUT("api/pedidos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Int, @Body datos: CambioEstadoRequest): PedidoDto

    // ---------- Historial de actividad (propietaria) ----------
    @GET("api/actividad")
    suspend fun actividad(@Query("accion") accion: String?): List<ActividadDto>
}
