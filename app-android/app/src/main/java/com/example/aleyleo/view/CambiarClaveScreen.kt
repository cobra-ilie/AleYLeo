package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.viewmodel.CambiarClaveViewModel

// Cambio de contraseña (cliente o propietaria). Queda registrado en el backend y en Room.
@Composable
fun CambiarClaveScreen(
    navController: NavController,
    cambiarClaveViewModel: CambiarClaveViewModel = viewModel()
) {
    var listo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BarraSuperior("Cambiar contraseña", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Por seguridad, primero ingresa tu contraseña actual.", color = CafeClaro)
            CampoTexto(
                cambiarClaveViewModel.claveActual, { cambiarClaveViewModel.claveActual = it },
                "Contraseña actual", esClave = true
            )
            CampoTexto(
                cambiarClaveViewModel.claveNueva, { cambiarClaveViewModel.claveNueva = it },
                "Nueva contraseña (mínimo 6)", esClave = true
            )
            CampoTexto(
                cambiarClaveViewModel.confirmarClave, { cambiarClaveViewModel.confirmarClave = it },
                "Repite la nueva contraseña", esClave = true
            )
            MensajeError(cambiarClaveViewModel.mensajeError)
            BotonPrincipal(
                if (cambiarClaveViewModel.procesando) "Guardando..." else "Guardar contraseña",
                onClick = { cambiarClaveViewModel.cambiar { listo = true } },
                habilitado = !cambiarClaveViewModel.procesando,
                icono = Icons.Filled.Lock
            )
        }
    }

    if (listo) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Contraseña actualizada") },
            text = { Text("La próxima vez inicia sesión con tu nueva contraseña.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    listo = false
                    navController.popBackStack()
                }) { Text("Aceptar", color = Terracota) }
            }
        )
    }
}
