package com.example.aleyleo.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.EstadoChip
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.viewmodel.PedidosViewModel

// "Mis pedidos": historial de solicitudes del cliente con su estado.
@Composable
fun PedidosScreen(
    navController: NavController,
    pedidosViewModel: PedidosViewModel = viewModel()
) {
    Scaffold(
        topBar = { BarraSuperior("Mis pedidos", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        if (pedidosViewModel.pedidos.isEmpty()) {
            Column(Modifier.padding(padding)) {
                ListaVacia(Icons.AutoMirrored.Filled.ReceiptLong, "Todavía no has generado solicitudes")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(pedidosViewModel.pedidos, key = { it.id }) { pedido ->
                    PedidoCard(pedido) { navController.navigate(Routes.detallePedido(pedido.id)) }
                }
            }
        }
    }
}

// Tarjeta de pedido (también la usa el panel admin).
@Composable
fun PedidoCard(pedido: Pedido, mostrarCliente: Boolean = false, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Arena)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pedido N° ${pedido.id}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                EstadoChip(pedido.estado)
            }
            if (mostrarCliente) Text(pedido.nombreCliente, color = CafeClaro)
            Text(Formato.fecha(pedido.fecha), color = CafeClaro)
            Text(
                Formato.precio(pedido.total),
                style = MaterialTheme.typography.titleMedium,
                color = TerracotaOscuro
            )
        }
    }
}
