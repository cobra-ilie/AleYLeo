package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.ImagenProducto
import com.example.aleyleo.ui.components.MostrarMensaje
import com.example.aleyleo.viewmodel.ProductoViewModel

@Composable
fun DetalleProductoScreen(
    navController: NavController,
    productoId: Int,
    productoViewModel: ProductoViewModel = viewModel()
) {
    LaunchedEffect(productoId) { productoViewModel.cargar(productoId) }

    val snackbar = remember { SnackbarHostState() }
    MostrarMensaje(productoViewModel.mensaje, snackbar) { productoViewModel.limpiarMensaje() }

    val producto = productoViewModel.producto

    Scaffold(
        topBar = {
            BarraSuperior("Detalle", onVolver = { navController.popBackStack() }, acciones = {
                IconButton(onClick = { productoViewModel.alternarFavorito() }) {
                    Icon(
                        if (productoViewModel.esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorito"
                    )
                }
            })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (producto == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Terracota)
            }
            return@Scaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            ImagenProducto(
                producto.imagen,
                Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                productoViewModel.categoria?.let {
                    Surface(color = Oliva, shape = RoundedCornerShape(50)) {
                        Text(
                            it.nombre, color = Crema,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(producto.nombre, style = MaterialTheme.typography.headlineMedium)
                Text(
                    Formato.precio(producto.precio),
                    style = MaterialTheme.typography.titleLarge,
                    color = TerracotaOscuro
                )
                HorizontalDivider(color = Arena)
                Text("Material y técnica", style = MaterialTheme.typography.titleMedium)
                Text(producto.material, color = CafeClaro)
                Text("Descripción", style = MaterialTheme.typography.titleMedium)
                Text(producto.descripcion, color = CafeClaro)
                Text(
                    if (producto.stock > 0) "Stock disponible: ${producto.stock}" else "Agotado",
                    color = if (producto.stock > 0) Oliva else RojoError,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                // Selector de cantidad
                if (producto.stock > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cantidad", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        FilledTonalIconButton(onClick = { productoViewModel.restarCantidad() }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Restar")
                        }
                        Text(
                            "${productoViewModel.cantidad}",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        FilledTonalIconButton(onClick = { productoViewModel.sumarCantidad() }) {
                            Icon(Icons.Filled.Add, contentDescription = "Sumar")
                        }
                    }
                }

                BotonPrincipal(
                    texto = if (producto.stock > 0) "Agregar al carro" else "Sin stock",
                    icono = Icons.Filled.AddShoppingCart,
                    habilitado = producto.stock > 0,
                    onClick = { productoViewModel.agregarAlCarro() }
                )
                TextButton(
                    onClick = { navController.navigate(Routes.Carrito) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Ver mi carro", color = Terracota)
                }
            }
        }
    }
}
