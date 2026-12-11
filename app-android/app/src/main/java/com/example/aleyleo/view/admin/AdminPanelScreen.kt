package com.example.aleyleo.view.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.navigation.irYLimpiar
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Mostaza
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.viewmodel.AdminViewModel

// Panel de la propietaria: resumen y acceso a la mantención.
@Composable
fun AdminPanelScreen(
    navController: NavController,
    adminViewModel: AdminViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            BarraSuperior("Panel propietaria", acciones = {
                IconButton(onClick = {
                    adminViewModel.cerrarSesion { irYLimpiar(navController, Routes.Login) }
                }) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                }
            })
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Hola, ${adminViewModel.nombreAdmin.substringBefore(" ")}",
                style = MaterialTheme.typography.titleLarge,
                color = TerracotaOscuro
            )
            Text("Resumen del negocio", color = CafeClaro)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicador("Pedidos nuevos", adminViewModel.pedidosNuevos, Mostaza, Modifier.weight(1f))
                Indicador("Pedidos totales", adminViewModel.totalPedidos, Terracota, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicador("Productos", adminViewModel.totalProductos, Oliva, Modifier.weight(1f))
                Indicador("Sin stock", adminViewModel.productosSinStock, RojoError, Modifier.weight(1f))
            }

            Spacer(Modifier.size(4.dp))
            Text("Gestión", style = MaterialTheme.typography.titleLarge)
            OpcionMenu(Icons.AutoMirrored.Filled.ReceiptLong, "Pedidos recibidos", "Revisar y cambiar estados") {
                navController.navigate(Routes.AdminPedidos)
            }
            OpcionMenu(Icons.Filled.Inventory2, "Catálogo de productos", "Crear, editar y eliminar artesanías") {
                navController.navigate(Routes.AdminProductos)
            }
            OpcionMenu(Icons.Filled.Category, "Categorías", "Administrar las categorías") {
                navController.navigate(Routes.AdminCategorias)
            }
            OpcionMenu(Icons.Filled.History, "Historial de actividad", "Inicios de sesión, compras, cambios de clave...") {
                navController.navigate(Routes.AdminActividad)
            }
            if (adminViewModel.mensaje.isNotEmpty()) {
                Text(adminViewModel.mensaje, color = RojoError)
            }
        }
    }
}

@Composable
private fun Indicador(titulo: String, valor: Int, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("$valor", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(titulo, color = Color.White)
        }
    }
}

@Composable
private fun OpcionMenu(icono: ImageVector, titulo: String, subtitulo: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Arena)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = Terracota, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(subtitulo, color = CafeClaro)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CafeClaro)
        }
    }
}
