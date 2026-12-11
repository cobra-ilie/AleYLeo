package com.example.aleyleo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.ImagenProducto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.ui.components.ProductoCard
import com.example.aleyleo.viewmodel.CatalogoViewModel

// Pantalla principal del cliente: buscador, acceso al QR y categorías.
@Composable
fun HomeScreen(
    navController: NavController,
    catalogoViewModel: CatalogoViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            BarraSuperior("Ale y Leo", acciones = {
                IconButton(onClick = { navController.navigate(Routes.Pedidos) }) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Mis pedidos")
                }
            })
        },
        bottomBar = { BarraInferiorCliente(navController) }
    ) { padding ->
        // Una grilla de 2 columnas; los títulos ocupan el ancho completo (GridItemSpan).
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Text(
                        "Hola, ${catalogoViewModel.nombreUsuario.substringBefore(" ")}",
                        style = MaterialTheme.typography.titleLarge,
                        color = TerracotaOscuro
                    )
                    Text("¿Qué artesanía buscas hoy?", color = CafeClaro)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = catalogoViewModel.busqueda,
                        onValueChange = { catalogoViewModel.buscar(it) },
                        placeholder = { Text("Buscar por nombre o material") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Terracota,
                            unfocusedContainerColor = Arena,
                            focusedContainerColor = Arena
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Aviso si no se pudo traer el catálogo del backend (se muestra la copia de Room)
                    if (catalogoViewModel.mensaje.isNotEmpty()) {
                        MensajeError(catalogoViewModel.mensaje)
                        OutlinedButton(onClick = { catalogoViewModel.sincronizar() }) {
                            Text("Reintentar", color = Terracota)
                        }
                    }
                }
            }

            if (catalogoViewModel.busqueda.isNotBlank()) {
                // ---- Resultados de búsqueda ----
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "${catalogoViewModel.productos.size} resultados",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(catalogoViewModel.productos, span = { GridItemSpan(maxLineSpan) }) { producto ->
                    ProductoCard(producto, onClick = {
                        navController.navigate(Routes.detalleProducto(producto.id))
                    })
                }
            } else {
                // ---- Banner del QR ----
                item(span = { GridItemSpan(maxLineSpan) }) {
                    BannerQr { navController.navigate(Routes.Qr) }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Categorías", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { navController.navigate(Routes.productos(0)) }) {
                            Text("Ver todo", color = Terracota)
                        }
                    }
                }
                // ---- Grilla de categorías ----
                items(catalogoViewModel.categorias) { categoria ->
                    CategoriaCard(categoria) {
                        navController.navigate(Routes.productos(categoria.id))
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerQr(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Oliva),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Crema),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = Oliva, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("¿Estás en la feria?", style = MaterialTheme.typography.titleMedium, color = Crema)
                Text("Escanea el QR de la etiqueta y compra desde aquí", color = Crema)
            }
        }
    }
}

@Composable
private fun CategoriaCard(categoria: Categoria, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Arena)
    ) {
        Column {
            ImagenProducto(
                categoria.imagen,
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )
            Text(
                categoria.nombre,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                maxLines = 1
            )
        }
    }
}
