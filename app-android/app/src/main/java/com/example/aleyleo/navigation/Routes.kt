package com.example.aleyleo.navigation

// Nombres de todas las rutas (pantallas) de la app.
// Las que tienen {…} reciben un parámetro, por ejemplo "producto/5".
object Routes {
    // Comunes
    const val Inicio = "inicio"
    const val Login = "login"
    const val Registro = "registro"

    // Cliente
    const val Home = "home"
    const val Productos = "productos/{categoriaId}"
    const val DetalleProducto = "producto/{productoId}"
    const val Favoritos = "favoritos"
    const val Carrito = "carrito"
    const val Solicitud = "solicitud"
    const val Confirmacion = "confirmacion/{pedidoId}"
    const val Pedidos = "pedidos"
    const val DetallePedido = "pedido/{pedidoId}"
    const val Qr = "qr"
    const val Perfil = "perfil"
    const val CambiarClave = "cambiar_clave"

    // Propietaria (admin)
    const val Admin = "admin"
    const val AdminPedidos = "admin_pedidos"
    const val AdminPedido = "admin_pedido/{pedidoId}"
    const val AdminProductos = "admin_productos"
    const val AdminProductoEditar = "admin_producto/{productoId}"
    const val AdminCategorias = "admin_categorias"
    const val AdminActividad = "admin_actividad"

    // Funciones para armar la ruta con el valor del parámetro
    fun productos(categoriaId: Int) = "productos/$categoriaId"
    fun detalleProducto(productoId: Int) = "producto/$productoId"
    fun confirmacion(pedidoId: Int) = "confirmacion/$pedidoId"
    fun detallePedido(pedidoId: Int) = "pedido/$pedidoId"
    fun adminPedido(pedidoId: Int) = "admin_pedido/$pedidoId"
    fun adminProductoEditar(productoId: Int) = "admin_producto/$productoId"   // 0 = nuevo
}
