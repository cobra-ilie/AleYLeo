package com.example.aleyleo.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.ImagenProducto
import com.example.aleyleo.ui.components.MostrarMensaje
import com.example.aleyleo.viewmodel.AdminCategoriaViewModel

@Composable
fun AdminCategoriasScreen(
    navController: NavController,
    adminCategoriaViewModel: AdminCategoriaViewModel = viewModel()
) {
    // Categoría que se está editando en el diálogo (id = 0 es nueva). null = diálogo cerrado.
    var enEdicion by remember { mutableStateOf<Categoria?>(null) }
    val snackbar = remember { SnackbarHostState() }
    MostrarMensaje(adminCategoriaViewModel.mensaje, snackbar) { adminCategoriaViewModel.limpiarMensaje() }

    Scaffold(
        topBar = { BarraSuperior("Categorías", onVolver = { navController.popBackStack() }) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { enEdicion = Categoria(0, "", "", "img_ceramica") },
                containerColor = Terracota,
                contentColor = Crema
            ) { Icon(Icons.Filled.Add, contentDescription = "Nueva categoría") }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(adminCategoriaViewModel.categorias, key = { it.id }) { categoria ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Arena),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ImagenProducto(categoria.imagen, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(categoria.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(categoria.descripcion, color = CafeClaro, maxLines = 2)
                        }
                        IconButton(onClick = { enEdicion = categoria }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Terracota)
                        }
                        IconButton(onClick = { adminCategoriaViewModel.eliminar(categoria) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = RojoError)
                        }
                    }
                }
            }
        }
    }

    enEdicion?.let { inicial ->
        DialogoCategoria(
            inicial = inicial,
            imagenes = adminCategoriaViewModel.imagenesDisponibles,
            onCancelar = { enEdicion = null },
            onGuardar = { categoria ->
                if (adminCategoriaViewModel.guardar(categoria)) enEdicion = null
            }
        )
    }
}

@Composable
private fun DialogoCategoria(
    inicial: Categoria,
    imagenes: List<String>,
    onCancelar: () -> Unit,
    onGuardar: (Categoria) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var descripcion by remember { mutableStateOf(inicial.descripcion) }
    var imagen by remember { mutableStateOf(inicial.imagen) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial.id == 0) "Nueva categoría" else "Editar categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(nombre, { nombre = it }, "Nombre")
                CampoTexto(descripcion, { descripcion = it }, "Descripción", lineas = 2)
                Text("Imagen", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(imagenes) { img ->
                        FilterChip(
                            selected = imagen == img,
                            onClick = { imagen = img },
                            label = { Text(img.removePrefix("img_")) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Terracota,
                                selectedLabelColor = Crema
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(inicial.copy(nombre = nombre.trim(), descripcion = descripcion.trim(), imagen = imagen))
            }) { Text("Guardar", color = Terracota) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
