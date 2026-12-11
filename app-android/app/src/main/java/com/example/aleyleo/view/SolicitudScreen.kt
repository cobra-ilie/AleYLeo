package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.viewmodel.SolicitudViewModel

// Formulario de solicitud: resumen + datos de despacho + pago simulado.
@Composable
fun SolicitudScreen(
    navController: NavController,
    solicitudViewModel: SolicitudViewModel = viewModel()
) {
    Scaffold(
        topBar = { BarraSuperior("Solicitud de compra", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ---- Resumen del carro ----
            Card(colors = CardDefaults.cardColors(containerColor = Arena), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Text("Resumen", style = MaterialTheme.typography.titleMedium)
                    solicitudViewModel.items.forEach { item ->
                        Row {
                            Text("${item.cantidad} × ${item.nombre}", modifier = Modifier.weight(1f), color = CafeClaro)
                            Text(Formato.precio(item.precio * item.cantidad), color = CafeClaro)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Row {
                        Text("Total", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            Formato.precio(solicitudViewModel.total),
                            style = MaterialTheme.typography.titleMedium,
                            color = TerracotaOscuro
                        )
                    }
                }
            }

            // ---- Datos de despacho ----
            Text("Datos de despacho", style = MaterialTheme.typography.titleLarge)
            CampoTexto(solicitudViewModel.nombre, { solicitudViewModel.nombre = it }, "Nombre de quien recibe")
            CampoTexto(
                solicitudViewModel.telefono,
                { if (it.length <= 9) solicitudViewModel.telefono = it.filter { c -> c.isDigit() } },
                "Teléfono", tipoTeclado = KeyboardType.Phone
            )
            CampoTexto(solicitudViewModel.direccion, { solicitudViewModel.direccion = it }, "Dirección")
            CampoTexto(
                solicitudViewModel.comentario, { solicitudViewModel.comentario = it },
                "Comentario (opcional)", lineas = 2
            )

            // ---- Pago simulado ----
            Text("Pago (simulado)", style = MaterialTheme.typography.titleLarge)
            Text(
                "No se realiza ningún cobro real. Usa cualquier número de 16 dígitos.",
                color = CafeClaro, style = MaterialTheme.typography.bodyMedium
            )
            CampoTexto(
                solicitudViewModel.tarjeta,
                { if (it.length <= 16) solicitudViewModel.tarjeta = it.filter { c -> c.isDigit() } },
                "Número de tarjeta", tipoTeclado = KeyboardType.Number
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoTexto(
                    solicitudViewModel.vencimiento,
                    { if (it.length <= 5) solicitudViewModel.vencimiento = it },
                    "MM/AA", modifier = Modifier.weight(1f)
                )
                CampoTexto(
                    solicitudViewModel.cvv,
                    { if (it.length <= 3) solicitudViewModel.cvv = it.filter { c -> c.isDigit() } },
                    "CVV", tipoTeclado = KeyboardType.NumberPassword,
                    esClave = true, modifier = Modifier.weight(1f)
                )
            }

            MensajeError(solicitudViewModel.mensajeError)

            BotonPrincipal(
                texto = if (solicitudViewModel.procesando) "Procesando..." else "Confirmar solicitud",
                icono = Icons.Filled.CheckCircle,
                habilitado = !solicitudViewModel.procesando,
                onClick = {
                    solicitudViewModel.confirmar { pedidoId ->
                        // Se va a la confirmación y se saca el carro y el formulario del historial
                        navController.navigate(Routes.confirmacion(pedidoId)) {
                            popUpTo(Routes.Home)
                        }
                    }
                }
            )
        }
    }
}
