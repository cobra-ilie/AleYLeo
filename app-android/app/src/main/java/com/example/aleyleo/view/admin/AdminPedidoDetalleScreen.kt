package com.example.aleyleo.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.view.ResumenPedido
import com.example.aleyleo.view.Seccion
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.LineaEstados
import com.example.aleyleo.viewmodel.AdminViewModel

// Detalle de un pedido para la propietaria: aquí cambia el estado.
@Composable
fun AdminPedidoDetalleScreen(
    navController: NavController,
    pedidoId: Int,
    adminViewModel: AdminViewModel = viewModel()
) {
    LaunchedEffect(pedidoId) { adminViewModel.cargarPedido(pedidoId) }
    var confirmarCancelacion by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraSuperior("Pedido N° $pedidoId", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        val pedido = adminViewModel.pedido ?: return@Scaffold
        val siguiente = EstadoPedido.siguiente(pedido.estado)
        val terminado = pedido.estado == EstadoPedido.FINALIZADA || pedido.estado == EstadoPedido.CANCELADA

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Seccion("Estado") {
                LineaEstados(pedido.estado)
                if (siguiente != null && !terminado) {
                    BotonPrincipal(
                        texto = "Pasar a ${EstadoPedido.etiqueta(siguiente)}",
                        icono = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = { adminViewModel.cambiarEstado(siguiente) }
                    )
                }
                if (!terminado) {
                    OutlinedButton(onClick = { confirmarCancelacion = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancelar pedido", color = RojoError)
                    }
                }
            }
            // Resultado del cambio de estado (o "No se pudo conectar con el servidor")
            if (adminViewModel.mensaje.isNotEmpty()) {
                Text(adminViewModel.mensaje, color = if (adminViewModel.mensaje.startsWith("Pedido #")) Oliva else RojoError)
            }
            ResumenPedido(pedido, adminViewModel.detalle)
        }
    }

    // Diálogo de confirmación antes de cancelar (se devuelve el stock)
    if (confirmarCancelacion) {
        AlertDialog(
            onDismissRequest = { confirmarCancelacion = false },
            title = { Text("¿Cancelar el pedido?") },
            text = { Text("Las unidades vuelven al stock del catálogo.") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.cambiarEstado(EstadoPedido.CANCELADA)
                    confirmarCancelacion = false
                }) { Text("Sí, cancelar", color = RojoError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelacion = false }) { Text("No") }
            }
        )
    }
}
