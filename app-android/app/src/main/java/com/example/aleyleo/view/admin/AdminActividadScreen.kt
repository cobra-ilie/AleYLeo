package com.example.aleyleo.view.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Actividad
import com.example.aleyleo.ui.components.BarraSuperior
import com.example.aleyleo.ui.components.ListaVacia
import com.example.aleyleo.ui.components.MostrarMensaje
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.Cafe
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.viewmodel.AdminActividadViewModel

// Historial de actividad: todo lo que se hizo en la app (viene del backend y se guarda en Room).
@Composable
fun AdminActividadScreen(
    navController: NavController,
    adminActividadViewModel: AdminActividadViewModel = viewModel()
) {
    val snackbar = remember { SnackbarHostState() }
    MostrarMensaje(adminActividadViewModel.mensaje, snackbar) { adminActividadViewModel.limpiarMensaje() }

    Scaffold(
        topBar = {
            BarraSuperior("Historial de actividad", onVolver = { navController.popBackStack() }, acciones = {
                IconButton(onClick = { adminActividadViewModel.sincronizar() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                }
            })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (adminActividadViewModel.cargando) {
                LinearProgressIndicator(color = Terracota, modifier = Modifier.fillMaxWidth())
            }
            // Filtros por tipo de acción
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Accion.filtros) { (accion, texto) ->
                    FilterChip(
                        selected = adminActividadViewModel.filtro == accion,
                        onClick = { adminActividadViewModel.filtrar(accion) },
                        label = { Text(texto) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracota,
                            selectedLabelColor = Crema
                        )
                    )
                }
            }

            if (adminActividadViewModel.actividades.isEmpty()) {
                ListaVacia(Icons.Filled.History, "No hay actividad registrada con este filtro")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(adminActividadViewModel.actividades, key = { it.id }) { actividad ->
                        FilaActividad(actividad)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaActividad(actividad: Actividad) {
    val color = when (actividad.accion) {
        Accion.LOGIN_FALLIDO -> RojoError
        Accion.COMPRA -> TerracotaOscuro
        else -> Cafe
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Arena),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(
                    Accion.etiqueta(actividad.accion),
                    color = color,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(Formato.fecha(actividad.fecha), color = CafeClaro, style = MaterialTheme.typography.bodySmall)
            }
            Text(actividad.correo, style = MaterialTheme.typography.bodyMedium)
            if (actividad.detalle.isNotEmpty()) {
                Text(actividad.detalle, color = CafeClaro, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
