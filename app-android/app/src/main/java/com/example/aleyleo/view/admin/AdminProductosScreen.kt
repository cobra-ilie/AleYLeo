package com.example.aleyleo.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Producto
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.ui.components.ProductoCard
import com.example.aleyleo.viewmodel.AdminProductoViewModel

// Catálogo para la propietaria: lista con editar y eliminar, y botón + para crear.
@Composable
fun AdminProductosScreen(
    navController: NavController,
    adminProductoViewModel: AdminProductoViewModel = viewModel()
) {
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    Scaffold(
        topBar = { BarraSuperior("Catálogo", onVolver = { navController.popBackStack() }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.adminProductoEditar(0)) },
                containerColor = Terracota,
                contentColor = Crema
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo producto")
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Error al sincronizar o al eliminar (ej: producto con pedidos -> 409)
            if (adminProductoViewModel.mensajeError.isNotEmpty()) {
                item { MensajeError(adminProductoViewModel.mensajeError) }
            }
            items(adminProductoViewModel.productos, key = { it.id }) { producto ->
                ProductoCard(
                    producto = producto,
                    onClick = { navController.navigate(Routes.adminProductoEditar(producto.id)) },
                    accion = {
                        Column {
                            Text("Stock: ${producto.stock}", color = if (producto.stock == 0) RojoError else Oliva)
                            IconButton(onClick = { navController.navigate(Routes.adminProductoEditar(producto.id)) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Terracota)
                            }
                            IconButton(onClick = { productoAEliminar = producto }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = RojoError)
                            }
                        }
                    }
                )
            }
        }
    }

    productoAEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Seguro que quieres eliminar \"${producto.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    adminProductoViewModel.eliminar(producto)
                    productoAEliminar = null
                }) { Text("Eliminar", color = RojoError) }
            },
            dismissButton = { TextButton(onClick = { productoAEliminar = null }) { Text("Cancelar") } }
        )
    }
}
