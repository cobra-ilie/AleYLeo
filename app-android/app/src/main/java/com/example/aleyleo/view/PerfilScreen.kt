package com.example.aleyleo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.navigation.irYLimpiar
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.components.BarraInferiorCliente
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    navController: NavController,
    perfilViewModel: PerfilViewModel = viewModel()
) {
    val usuario = perfilViewModel.usuario

    Scaffold(
        topBar = { BarraSuperior("Mi perfil") },
        bottomBar = { BarraInferiorCliente(navController) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar con la inicial del nombre
            Box(
                Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Terracota),
                contentAlignment = Alignment.Center
            ) {
                Text(usuario?.nombre?.take(1) ?: "", style = MaterialTheme.typography.headlineMedium, color = Crema)
            }
            Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleLarge)
            Text(usuario?.correo ?: "", color = CafeClaro)

            OutlinedButton(
                onClick = { navController.navigate(Routes.Pedidos) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = Terracota)
                Text("  Mis pedidos", color = Terracota)
            }

            Text("Datos de despacho", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
            CampoTexto(
                perfilViewModel.telefono,
                { if (it.length <= 9) perfilViewModel.telefono = it.filter { c -> c.isDigit() } },
                "Teléfono", tipoTeclado = KeyboardType.Phone
            )
            CampoTexto(perfilViewModel.direccion, { perfilViewModel.direccion = it }, "Dirección")
            if (perfilViewModel.mensaje.isNotEmpty()) {
                Text(
                    perfilViewModel.mensaje,
                    color = if (perfilViewModel.mensaje == "Datos actualizados") Oliva else RojoError
                )
            }
            BotonPrincipal("Guardar cambios", onClick = { perfilViewModel.guardar() }, icono = Icons.Filled.Save)

            OutlinedButton(
                onClick = { navController.navigate(Routes.CambiarClave) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = Terracota)
                Text("  Cambiar contraseña", color = Terracota)
            }

            OutlinedButton(
                onClick = {
                    // Borra la sesión y vuelve al login sin historial
                    perfilViewModel.cerrarSesion { irYLimpiar(navController, Routes.Login) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RojoError)
                Text("  Cerrar sesión", color = RojoError)
            }
        }
    }
}
