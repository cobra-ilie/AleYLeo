package com.example.aleyleo.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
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
import com.example.aleyleo.navigation.irYLimpiar
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    navController: NavController,
    registroViewModel: RegistroViewModel = viewModel()
) {
    Scaffold(
        topBar = { BarraSuperior("Crear cuenta", onVolver = { navController.popBackStack() }) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Completa tus datos. La dirección se usará para el despacho de tus pedidos.",
                style = MaterialTheme.typography.bodyMedium,
                color = CafeClaro
            )
            CampoTexto(registroViewModel.nombre, { registroViewModel.nombre = it }, "Nombre completo")
            CampoTexto(
                registroViewModel.correo, { registroViewModel.correo = it }, "Correo",
                tipoTeclado = KeyboardType.Email
            )
            CampoTexto(
                registroViewModel.telefono,
                { if (it.length <= 9) registroViewModel.telefono = it.filter { c -> c.isDigit() } },
                "Teléfono (9 dígitos)",
                tipoTeclado = KeyboardType.Phone
            )
            CampoTexto(registroViewModel.direccion, { registroViewModel.direccion = it }, "Dirección de despacho")
            CampoTexto(
                registroViewModel.clave, { registroViewModel.clave = it }, "Contraseña",
                tipoTeclado = KeyboardType.Password, esClave = true
            )
            CampoTexto(
                registroViewModel.confirmarClave, { registroViewModel.confirmarClave = it },
                "Confirmar contraseña", tipoTeclado = KeyboardType.Password, esClave = true
            )
            MensajeError(registroViewModel.mensajeError)

            BotonPrincipal(
                texto = "Registrarme",
                icono = Icons.Filled.PersonAdd,
                onClick = {
                    registroViewModel.registrar {
                        // Al registrarse queda con sesión iniciada y va al catálogo
                        irYLimpiar(navController, Routes.Home)
                    }
                }
            )
        }
    }
}
