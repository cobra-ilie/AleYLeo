package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.ui.components.ProductoCard
import com.example.aleyleo.viewmodel.CatalogoViewModel

// Lista de artesanías de una categoría (categoriaId = 0 muestra todo el catálogo).
@Composable
fun ProductosScreen(
    navController: NavController,
    categoriaId: Int,
    catalogoViewModel: CatalogoViewModel = viewModel()
) {
    LaunchedEffect(categoriaId) { catalogoViewModel.cargarProductos(categoriaId) }

    val titulo = catalogoViewModel.categoriaActual?.nombre ?: "Todo el catálogo"

    Scaffold(
        topBar = { BarraSuperior(titulo, onVolver = { navController.popBackStack() }) },
        bottomBar = { BarraInferiorCliente(navController) }
    ) { padding ->
        if (catalogoViewModel.productos.isEmpty()) {
            ListaVacia(Icons.Filled.Inventory2, "Aún no hay artesanías en esta categoría")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                catalogoViewModel.categoriaActual?.let { categoria ->
                    item {
                        Text(categoria.descripcion, color = CafeClaro, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                items(catalogoViewModel.productos, key = { it.id }) { producto ->
                    ProductoCard(producto, onClick = {
                        navController.navigate(Routes.detalleProducto(producto.id))
                    })
                }
            }
        }
    }
}
