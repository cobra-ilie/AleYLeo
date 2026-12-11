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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.LineaEstados
import com.example.aleyleo.viewmodel.PedidosViewModel

@Composable
fun DetallePedidoScreen(
    navController: NavController,
    pedidoId: Int,
    pedidosViewModel: PedidosViewModel = viewModel()
) {
    LaunchedEffect(pedidoId) { pedidosViewModel.cargarPedido(pedidoId) }

    Scaffold(
        topBar = { BarraSuperior("Pedido N° $pedidoId", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        val pedido = pedidosViewModel.pedido ?: return@Scaffold
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Seccion("Estado") { LineaEstados(pedido.estado) }
            ResumenPedido(pedido, pedidosViewModel.detalle)
        }
    }
}

// Caja con título (se reutiliza en el detalle admin).
@Composable
fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Arena),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

// Productos, total y datos de despacho de un pedido.
@Composable
fun ResumenPedido(pedido: Pedido, detalle: List<PedidoDetalle>) {
    Seccion("Productos") {
        detalle.forEach {
            Row {
                Text("${it.cantidad} × ${it.nombre}", modifier = Modifier.weight(1f), color = CafeClaro)
                Text(Formato.precio(it.precio * it.cantidad), color = CafeClaro)
            }
        }
        HorizontalDivider()
        Row {
            Text("Total", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(Formato.precio(pedido.total), style = MaterialTheme.typography.titleMedium, color = TerracotaOscuro)
        }
    }
    Seccion("Despacho") {
        Text(pedido.nombreCliente)
        Text(pedido.direccion, color = CafeClaro)
        Text("Teléfono: ${pedido.telefono}", color = CafeClaro)
        if (pedido.comentario.isNotBlank()) Text("Comentario: ${pedido.comentario}", color = CafeClaro)
    }
    Seccion("Pago") {
        Text("Tarjeta terminada en ${pedido.tarjeta}", color = CafeClaro)
        Text("Fecha: ${Formato.fecha(pedido.fecha)}", color = CafeClaro)
    }
}
