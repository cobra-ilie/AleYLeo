package com.example.aleyleo.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aleyleo.view.CambiarClaveScreen
import com.example.aleyleo.view.CarritoScreen
import com.example.aleyleo.view.ConfirmacionScreen
import com.example.aleyleo.view.DetallePedidoScreen
import com.example.aleyleo.view.DetalleProductoScreen
import com.example.aleyleo.view.FavoritosScreen
import com.example.aleyleo.view.HomeScreen
import com.example.aleyleo.view.InicioScreen
import com.example.aleyleo.view.LoginScreen
import com.example.aleyleo.view.PedidosScreen
import com.example.aleyleo.view.PerfilScreen
import com.example.aleyleo.view.ProductosScreen
import com.example.aleyleo.view.QrScreen
import com.example.aleyleo.view.RegistroScreen
import com.example.aleyleo.view.SolicitudScreen
import com.example.aleyleo.view.admin.AdminActividadScreen
import com.example.aleyleo.view.admin.AdminCategoriasScreen
import com.example.aleyleo.view.admin.AdminPanelScreen
import com.example.aleyleo.view.admin.AdminPedidoDetalleScreen
import com.example.aleyleo.view.admin.AdminPedidosScreen
import com.example.aleyleo.view.admin.AdminProductoEditarScreen
import com.example.aleyleo.view.admin.AdminProductosScreen

// NavHost: define qué pantalla se muestra para cada ruta.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.Inicio) {

        // ---------- Comunes ----------
        composable(Routes.Inicio) { InicioScreen(navController) }
        composable(Routes.Login) { LoginScreen(navController) }
        composable(Routes.Registro) { RegistroScreen(navController) }

        // ---------- Cliente ----------
        composable(Routes.Home) { HomeScreen(navController) }

        composable(
            Routes.Productos,
            arguments = listOf(navArgument("categoriaId") { type = NavType.IntType })
        ) { entrada ->
            val categoriaId = entrada.arguments?.getInt("categoriaId") ?: 0
            ProductosScreen(navController, categoriaId)
        }

        composable(
            Routes.DetalleProducto,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { entrada ->
            val productoId = entrada.arguments?.getInt("productoId") ?: 0
            DetalleProductoScreen(navController, productoId)
        }

        composable(Routes.Favoritos) { FavoritosScreen(navController) }
        composable(Routes.Carrito) { CarritoScreen(navController) }
        composable(Routes.Solicitud) { SolicitudScreen(navController) }

        composable(
            Routes.Confirmacion,
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { entrada ->
            ConfirmacionScreen(navController, entrada.arguments?.getInt("pedidoId") ?: 0)
        }

        composable(Routes.Pedidos) { PedidosScreen(navController) }

        composable(
            Routes.DetallePedido,
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { entrada ->
            DetallePedidoScreen(navController, entrada.arguments?.getInt("pedidoId") ?: 0)
        }

        composable(Routes.Qr) { QrScreen(navController) }
        composable(Routes.Perfil) { PerfilScreen(navController) }
        composable(Routes.CambiarClave) { CambiarClaveScreen(navController) }

        // ---------- Propietaria (admin) ----------
        composable(Routes.Admin) { AdminPanelScreen(navController) }
        composable(Routes.AdminPedidos) { AdminPedidosScreen(navController) }

        composable(
            Routes.AdminPedido,
            arguments = listOf(navArgument("pedidoId") { type = NavType.IntType })
        ) { entrada ->
            AdminPedidoDetalleScreen(navController, entrada.arguments?.getInt("pedidoId") ?: 0)
        }

        composable(Routes.AdminProductos) { AdminProductosScreen(navController) }

        composable(
            Routes.AdminProductoEditar,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { entrada ->
            AdminProductoEditarScreen(navController, entrada.arguments?.getInt("productoId") ?: 0)
        }

        composable(Routes.AdminCategorias) { AdminCategoriasScreen(navController) }
        composable(Routes.AdminActividad) { AdminActividadScreen(navController) }
    }
}
