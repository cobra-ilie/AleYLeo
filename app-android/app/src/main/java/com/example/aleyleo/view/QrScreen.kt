package com.example.aleyleo.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.ui.components.MostrarMensaje
import com.example.aleyleo.ui.components.ProductoCard
import com.example.aleyleo.viewmodel.QrViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

// Lector de QR con Google Code Scanner (mismo código visto en clases).
@Composable
fun QrScreen(
    navController: NavController,
    qrViewModel: QrViewModel = viewModel()
) {
    val context = LocalContext.current

    // Se leen los StateFlow del ViewModel respetando el ciclo de vida de la pantalla
    val contenidoQR by qrViewModel.contenidoQR.collectAsStateWithLifecycle()
    val productoEncontrado by qrViewModel.productoEncontrado.collectAsStateWithLifecycle()
    val mensajeError by qrViewModel.mensajeError.collectAsStateWithLifecycle()
    val mensaje by qrViewModel.mensaje.collectAsStateWithLifecycle()

    // Opciones: solo códigos QR
    val opciones = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    }

    // Cliente del escáner de Google Play Services
    val scanner = remember(context, opciones) {
        GmsBarcodeScanning.getClient(context, opciones)
    }

    val snackbar = remember { SnackbarHostState() }
    MostrarMensaje(mensaje, snackbar) { qrViewModel.limpiarMensaje() }
    var codigoManual by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = { BarraSuperior("Escanear artesanía") },
        bottomBar = { BarraInferiorCliente(navController) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = Terracota, modifier = Modifier.size(96.dp))
            Text(
                "Lector de Código QR",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Apunta la cámara al código QR de la etiqueta de la artesanía.",
                style = MaterialTheme.typography.bodyLarge
            )

            BotonPrincipal(
                texto = "Escanear QR",
                icono = Icons.Filled.QrCodeScanner,
                onClick = {
                    scanner.startScan()
                        .addOnSuccessListener { barcode ->
                            val contenido = barcode.rawValue.orEmpty()
                            qrViewModel.guardarQR(contenido)
                        }
                        .addOnCanceledListener {
                            qrViewModel.escaneoCancelado()
                        }
                        .addOnFailureListener { error ->
                            Toast.makeText(
                                context,
                                "Error: ${error.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
            )

            // Contenido leído
            Text("Contenido del QR:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = contenidoQR.ifEmpty { "Todavía no se ha escaneado ningún código" },
                color = CafeClaro
            )

            MensajeError(mensajeError)

            // Resultado: la artesanía encontrada
            productoEncontrado?.let { producto ->
                Text("Artesanía encontrada", style = MaterialTheme.typography.titleLarge)
                ProductoCard(producto, onClick = { navController.navigate(Routes.detalleProducto(producto.id)) })
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { qrViewModel.agregarAFavoritos() }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.FavoriteBorder, contentDescription = null, tint = Terracota)
                        Text(" Favorito", color = Terracota)
                    }
                    OutlinedButton(onClick = { qrViewModel.agregarAlCarro() }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.AddShoppingCart, contentDescription = null, tint = Oliva)
                        Text(" Al carro", color = Oliva)
                    }
                }
            }

            // Ingreso manual (útil si el emulador no tiene cámara)
            Card(colors = CardDefaults.cardColors(containerColor = Arena), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("¿Sin cámara? Escribe el código", style = MaterialTheme.typography.titleMedium)
                    Text("Ejemplo: ALEYLEO:PRODUCTO:1", color = CafeClaro)
                    CampoTexto(codigoManual, { codigoManual = it }, "Código")
                    TextButton(onClick = { qrViewModel.guardarQR(codigoManual.trim()) }) {
                        Text("Buscar", color = Terracota)
                    }
                }
            }
        }
    }
}
