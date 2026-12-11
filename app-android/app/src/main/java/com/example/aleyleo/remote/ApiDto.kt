package com.example.aleyleo.remote

// DTO = Data Transfer Object: la forma del JSON que se envía y se recibe del backend.
// Los nombres de los campos deben ser iguales a los del backend (Gson los une por nombre).

// ---------- Autenticación y usuario ----------
data class LoginRequest(val correo: String, val clave: String)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val telefono: String,
    val direccion: String
)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val correo: String,
    val telefono: String?,
    val direccion: String?,
    val rol: String
)

data class AuthResponse(val token: String, val usuario: UsuarioDto)

data class PerfilRequest(val telefono: String, val direccion: String)

data class CambioClaveRequest(val claveActual: String, val claveNueva: String)

data class MensajeResponse(val mensaje: String)

// Formato de los errores del backend (GlobalExceptionHandler)
data class ErrorResponse(val estado: Int, val mensaje: String?, val campos: Map<String, String>?)

// ---------- Catálogo ----------
data class CategoriaDto(val id: Int, val nombre: String, val descripcion: String?, val imagen: String?)

data class CategoriaRequest(val nombre: String, val descripcion: String, val imagen: String)

data class ProductoDto(
    val id: Int,
    val nombre: String,
    val descripcion: String?,
    val material: String?,
    val precio: Int,
    val stock: Int,
    val imagen: String?,
    val categoriaId: Int
)

data class ProductoRequest(
    val nombre: String,
    val descripcion: String,
    val material: String,
    val precio: Int,
    val stock: Int,
    val imagen: String,
    val categoriaId: Int
)

// ---------- Carro ----------
data class CarroRequest(val cantidad: Int)

data class CarroItemDto(
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int,
    val imagen: String?
)

// ---------- Pedidos ----------
data class PedidoItemRequest(val productoId: Int, val cantidad: Int)

data class PedidoRequest(
    val nombreCliente: String,
    val telefono: String,
    val direccion: String,
    val comentario: String,
    val tarjeta: String,
    val items: List<PedidoItemRequest>
)

data class DetalleDto(val productoId: Int, val nombre: String, val precio: Int, val cantidad: Int)

data class PedidoDto(
    val id: Int,
    val usuarioId: Int,
    val nombreCliente: String,
    val telefono: String?,
    val direccion: String?,
    val comentario: String?,
    val fecha: Long,                // milisegundos
    val total: Int,
    val tarjetaUltimos4: String?,
    val estado: String,
    val detalles: List<DetalleDto>?
)

data class CambioEstadoRequest(val estado: String)

// ---------- Historial de actividad ----------
data class ActividadDto(
    val id: Int,
    val correo: String,
    val accion: String,
    val detalle: String?,
    val fecha: Long
)
