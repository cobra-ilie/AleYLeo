package com.example.aleyleo.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.view.PedidoCard
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.viewmodel.AdminViewModel

// Pedidos recibidos (información consolidada para la propietaria), con filtro por estado.
@Composable
fun AdminPedidosScreen(
    navController: NavController,
    adminViewModel: AdminViewModel = viewModel()
) {
    Scaffold(
        topBar = { BarraSuperior("Pedidos recibidos", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filtros: "" = Todos
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("") + EstadoPedido.todos) { estado ->
                    FilterChip(
                        selected = adminViewModel.filtroEstado == estado,
                        onClick = { adminViewModel.filtrar(estado) },
                        label = { Text(if (estado.isEmpty()) "Todos" else EstadoPedido.etiqueta(estado)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracota,
                            selectedLabelColor = Crema
                        )
                    )
                }
            }

            if (adminViewModel.pedidos.isEmpty()) {
                ListaVacia(Icons.AutoMirrored.Filled.ReceiptLong, "No hay pedidos con este filtro")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(adminViewModel.pedidos, key = { it.id }) { pedido ->
                        PedidoCard(pedido, mostrarCliente = true) {
                            navController.navigate(Routes.adminPedido(pedido.id))
                        }
                    }
                }
            }
        }
    }
}
