package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Carro
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.ImagenProducto
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.viewmodel.CarritoViewModel

// Carro de compras: se guarda en Room, por eso se conserva al cerrar la app.
@Composable
fun CarritoScreen(
    navController: NavController,
    carritoViewModel: CarritoViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            BarraSuperior("Mi carro", acciones = {
                if (carritoViewModel.items.isNotEmpty()) {
                    IconButton(onClick = { carritoViewModel.vaciar() }) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Vaciar carro")
                    }
                }
            })
        },
        bottomBar = { BarraInferiorCliente(navController) }
    ) { padding ->
        if (carritoViewModel.items.isEmpty()) {
            Column(Modifier.padding(padding)) {
                ListaVacia(Icons.Filled.ShoppingCart, "Tu carro está vacío") {
                    BotonPrincipal("Ver catálogo", onClick = { navController.navigate(Routes.productos(0)) })
                }
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(carritoViewModel.items, key = { it.id }) { item ->
                    ItemCarro(
                        item = item,
                        onSumar = { carritoViewModel.sumar(item) },
                        onRestar = { carritoViewModel.restar(item) },
                        onEliminar = { carritoViewModel.eliminar(item) }
                    )
                }
            }

            // Resumen con el total y el botón para continuar
            Surface(color = Arena, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                Column(Modifier.padding(20.dp)) {
                    MensajeError(carritoViewModel.mensajeError)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Total", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        Text(
                            Formato.precio(carritoViewModel.total),
                            style = MaterialTheme.typography.titleLarge,
                            color = TerracotaOscuro
                        )
                    }
                    Text(
                        "${carritoViewModel.items.sumOf { it.cantidad }} unidades",
                        color = CafeClaro
                    )
                    BotonPrincipal(
                        texto = "Continuar con la solicitud",
                        icono = Icons.Filled.ShoppingCartCheckout,
                        onClick = { navController.navigate(Routes.Solicitud) },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemCarro(item: Carro, onSumar: () -> Unit, onRestar: () -> Unit, onEliminar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Arena),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenProducto(
                item.imagen,
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Text(item.nombre, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Text("${Formato.precio(item.precio)} c/u", color = CafeClaro)
                Text(
                    "Subtotal: ${Formato.precio(item.precio * item.cantidad)}",
                    color = TerracotaOscuro,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = onRestar, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Remove, contentDescription = "Restar")
                    }
                    Text(
                        "${item.cantidad}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    FilledTonalIconButton(onClick = onSumar, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = "Sumar")
                    }
                }
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = RojoError)
            }
        }
    }
}
