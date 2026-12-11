package com.example.aleyleo.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.R
import com.example.aleyleo.model.Rol
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.navigation.irYLimpiar
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.ui.components.BotonPrincipal
import com.example.aleyleo.ui.components.CampoTexto
import com.example.aleyleo.ui.components.MensajeError
import com.example.aleyleo.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    loginViewModel: LoginViewModel = viewModel()
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Crema)
            .imePadding()                       // Sube el contenido cuando aparece el teclado
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Encabezado con el logo
        Box(
            Modifier
                .fillMaxWidth()
                .background(Terracota)
                .statusBarsPadding()            // No queda debajo de la barra de estado
                .padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(110.dp)
                )
                Text("Ale y Leo", style = MaterialTheme.typography.headlineMedium, color = Crema)
            }
        }

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge, color = TerracotaOscuro)

            CampoTexto(
                valor = loginViewModel.correo,
                onCambio = { loginViewModel.correo = it },
                etiqueta = "Correo",
                tipoTeclado = KeyboardType.Email
            )
            CampoTexto(
                valor = loginViewModel.clave,
                onCambio = { loginViewModel.clave = it },
                etiqueta = "Contraseña",
                tipoTeclado = KeyboardType.Password,
                esClave = true
            )
            MensajeError(loginViewModel.mensajeError)

            BotonPrincipal(
                texto = "Ingresar",
                icono = Icons.AutoMirrored.Filled.Login,
                onClick = {
                    loginViewModel.iniciarSesion { rol ->
                        val destino = if (rol == Rol.ADMIN) Routes.Admin else Routes.Home
                        irYLimpiar(navController, destino)
                    }
                }
            )

            TextButton(
                onClick = { navController.navigate(Routes.Registro) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("¿No tienes cuenta? Regístrate", color = Terracota)
            }

            // Cuentas de prueba (datos ficticios)
            Card(colors = CardDefaults.cardColors(containerColor = Arena), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Cuentas de prueba", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Cliente: cliente@aleyleo.cl / cliente123", color = CafeClaro)
                    Text("Propietaria: admin@aleyleo.cl / admin123", color = CafeClaro)
                }
            }
        }
    }
}
