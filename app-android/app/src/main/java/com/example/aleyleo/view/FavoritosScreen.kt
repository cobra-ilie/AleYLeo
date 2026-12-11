package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.ui.components.MostrarMensaje
import com.example.aleyleo.ui.components.ProductoCard
import com.example.aleyleo.viewmodel.FavoritosViewModel

// Favoritos guardados en Room (tabla favorito).
@Composable
fun FavoritosScreen(
    navController: NavController,
    favoritosViewModel: FavoritosViewModel = viewModel()
) {
    val snackbar = remember { SnackbarHostState() }
    MostrarMensaje(favoritosViewModel.mensaje, snackbar) { favoritosViewModel.limpiarMensaje() }

    Scaffold(
        topBar = { BarraSuperior("Mis favoritos") },
        bottomBar = { BarraInferiorCliente(navController) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        if (favoritosViewModel.favoritos.isEmpty()) {
            Column(Modifier.padding(padding)) {
                ListaVacia(Icons.Filled.FavoriteBorder, "Aún no tienes favoritos.\nToca el corazón en una artesanía para guardarla.") {
                    BotonPrincipal("Explorar catálogo", onClick = { navController.navigate(Routes.productos(0)) })
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(favoritosViewModel.favoritos, key = { it.id }) { producto ->
                    ProductoCard(
                        producto = producto,
                        onClick = { navController.navigate(Routes.detalleProducto(producto.id)) },
                        accion = {
                            Column {
                                IconButton(onClick = { favoritosViewModel.quitar(producto) }) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Quitar", tint = Terracota)
                                }
                                IconButton(onClick = { favoritosViewModel.agregarAlCarro(producto) }) {
                                    Icon(Icons.Filled.AddShoppingCart, contentDescription = "Agregar al carro", tint = Oliva)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
