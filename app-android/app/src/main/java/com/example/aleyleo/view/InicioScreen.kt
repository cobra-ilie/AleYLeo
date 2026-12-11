package com.example.aleyleo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.R
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.navigation.irYLimpiar
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.viewmodel.InicioViewModel

// Pantalla de bienvenida: muestra el logo mientras se cargan los datos.
@Composable
fun InicioScreen(
    navController: NavController,
    inicioViewModel: InicioViewModel = viewModel()
) {
    // Cuando el ViewModel decide el destino, se navega y se borra el splash del historial.
    LaunchedEffect(inicioViewModel.destino) {
        val ruta = when (inicioViewModel.destino) {
            "login" -> Routes.Login
            "admin" -> Routes.Admin
            "home" -> Routes.Home
            else -> null
        }
        if (ruta != null) {
            irYLimpiar(navController, ruta)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Terracota),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "Logo Ale y Leo",
            modifier = Modifier
                .size(140.dp)
                .clip(RoundedCornerShape(32.dp))
        )
        Text("Ale y Leo", style = MaterialTheme.typography.headlineMedium, color = Crema)
        Text("Artesanías hechas a mano", style = MaterialTheme.typography.bodyLarge, color = Crema)
        Spacer(Modifier.height(32.dp))
        CircularProgressIndicator(color = Crema)
    }
}
