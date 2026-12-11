package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BotonPrincipal

// Confirmación de solicitud generada (paso final del flujo del MVP).
@Composable
fun ConfirmacionScreen(navController: NavController, pedidoId: Int) {
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Oliva, modifier = Modifier.size(120.dp))
        Spacer(Modifier.height(16.dp))
        Text("¡Solicitud generada!", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Pedido N° $pedidoId", style = MaterialTheme.typography.titleLarge, color = Terracota)
        Spacer(Modifier.height(8.dp))
        Text(
            "La propietaria recibió tu solicitud. Puedes revisar su estado en \"Mis pedidos\".",
            textAlign = TextAlign.Center, color = CafeClaro
        )
        Spacer(Modifier.height(32.dp))
        BotonPrincipal(
            texto = "Ver estado del pedido",
            icono = Icons.AutoMirrored.Filled.ReceiptLong,
            onClick = {
                navController.navigate(Routes.detallePedido(pedidoId)) { popUpTo(Routes.Home) }
            }
        )
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { navController.navigate(Routes.Home) { popUpTo(Routes.Home) { inclusive = true } } },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seguir comprando", color = Terracota)
        }
    }
}
