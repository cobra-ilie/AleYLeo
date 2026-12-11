package com.example.aleyleo.view.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.util.QrUtil
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.ImagenProducto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.viewmodel.AdminProductoViewModel

// Crear (productoId = 0) o editar un producto del catálogo.
@Composable
fun AdminProductoEditarScreen(
    navController: NavController,
    productoId: Int,
    adminProductoViewModel: AdminProductoViewModel = viewModel()
) {
    LaunchedEffect(productoId) { adminProductoViewModel.cargarFormulario(productoId) }

    // Abre la galería del teléfono para elegir una foto.
    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) adminProductoViewModel.guardarImagen(uri)
    }

    val vm = adminProductoViewModel
    Scaffold(
        topBar = {
            BarraSuperior(
                if (productoId == 0) "Nuevo producto" else "Editar producto",
                onVolver = { navController.popBackStack() }
            )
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
            // Imagen
            ImagenProducto(
                vm.imagen,
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            OutlinedButton(onClick = { lanzadorGaleria.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Terracota)
                Text("  Elegir foto de la galería", color = Terracota)
            }

            CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre de la artesanía")
            CampoTexto(vm.descripcion, { vm.descripcion = it }, "Descripción", lineas = 3)
            CampoTexto(vm.material, { vm.material = it }, "Materiales o técnica")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    vm.precio, { vm.precio = it.filter { c -> c.isDigit() } }, "Precio base",
                    tipoTeclado = KeyboardType.Number, modifier = Modifier.weight(1f)
                )
                CampoTexto(
                    vm.stock, { vm.stock = it.filter { c -> c.isDigit() } }, "Stock",
                    tipoTeclado = KeyboardType.Number, modifier = Modifier.weight(1f)
                )
            }

            Text("Categoría", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(vm.categorias) { categoria ->
                    FilterChip(
                        selected = vm.categoriaId == categoria.id,
                        onClick = { vm.elegirCategoria(categoria) },
                        label = { Text(categoria.nombre) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracota,
                            selectedLabelColor = Crema
                        )
                    )
                }
            }

            MensajeError(vm.mensajeError)
            // Se envía al backend (y se sube la foto si es nueva); después se guarda en Room
            BotonPrincipal(
                if (vm.guardando) "Guardando..." else "Guardar",
                icono = Icons.Filled.Save,
                habilitado = !vm.guardando,
                onClick = { vm.guardar { navController.popBackStack() } }
            )

            // QR de la etiqueta (solo para productos ya guardados)
            if (vm.productoId != 0) {
                val texto = QrUtil.textoProducto(vm.productoId)
                val qr = remember(texto) { QrUtil.generar(texto).asImageBitmap() }
                Text("QR para la etiqueta", style = MaterialTheme.typography.titleMedium)
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(qr, contentDescription = "QR del producto", modifier = Modifier.size(200.dp))
                    Text(texto, color = CafeClaro)
                }
            }
        }
    }
}
