package com.example.aleyleo.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.aleyleo.remote.RetrofitClient
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import com.example.aleyleo.R
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.model.Producto
import com.example.aleyleo.navigation.Routes
import com.example.aleyleo.navigation.irA
import com.example.aleyleo.ui.theme.Arena
import com.example.aleyleo.ui.theme.Cafe
import com.example.aleyleo.ui.theme.CafeClaro
import com.example.aleyleo.ui.theme.Crema
import com.example.aleyleo.ui.theme.Mostaza
import com.example.aleyleo.ui.theme.Oliva
import com.example.aleyleo.ui.theme.RojoError
import com.example.aleyleo.ui.theme.Terracota
import com.example.aleyleo.ui.theme.TerracotaOscuro
import com.example.aleyleo.util.Formato
import com.example.aleyleo.viewmodel.CarritoViewModel
import java.io.File

// Componentes reutilizables: así todas las pantallas se ven iguales (diseño consistente).

// Barra superior con título y flecha de volver opcional.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = { acciones() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Terracota,
            titleContentColor = Crema,
            navigationIconContentColor = Crema,
            actionIconContentColor = Crema
        )
    )
}

// Barra inferior del cliente: Inicio, Favoritos, Escanear, Carro y Perfil.
@Composable
fun BarraInferiorCliente(navController: NavController) {
    val carritoViewModel: CarritoViewModel = viewModel()
    val unidades = carritoViewModel.items.sumOf { it.cantidad }
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    data class Item(val ruta: String, val texto: String, val icono: ImageVector)
    val items = listOf(
        Item(Routes.Home, "Inicio", Icons.Filled.Home),
        Item(Routes.Favoritos, "Favoritos", Icons.Filled.Favorite),
        Item(Routes.Qr, "Escanear", Icons.Filled.QrCodeScanner),
        Item(Routes.Carrito, "Carro", Icons.Filled.ShoppingCart),
        Item(Routes.Perfil, "Perfil", Icons.Filled.Person)
    )

    NavigationBar(containerColor = Arena) {
        items.forEach { item ->
            NavigationBarItem(
                selected = rutaActual == item.ruta,
                onClick = {
                    // irA: cambia de pestaña sin acumular pantallas en el historial
                    if (rutaActual != item.ruta) irA(navController, item.ruta)
                },
                icon = {
                    if (item.ruta == Routes.Carrito && unidades > 0) {
                        BadgedBox(badge = { Badge { Text("$unidades") } }) {
                            Icon(item.icono, contentDescription = item.texto)
                        }
                    } else {
                        Icon(item.icono, contentDescription = item.texto)
                    }
                },
                label = { Text(item.texto) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Crema,
                    selectedTextColor = TerracotaOscuro,
                    indicatorColor = Terracota,
                    unselectedIconColor = CafeClaro,
                    unselectedTextColor = CafeClaro
                )
            )
        }
    }
}

// Muestra la imagen de un producto o categoría.
// "/uploads/..." = foto subida al backend (Coil la descarga desde el servidor);
// otro texto que empieza con "/" = foto del almacenamiento interno del teléfono;
// si no, es el nombre de un drawable de res/drawable.
@SuppressLint("DiscouragedApi")
@Composable
fun ImagenProducto(imagen: String, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    if (imagen.startsWith("/uploads/")) {
        AsyncImage(
            model = RetrofitClient.BASE_URL.trimEnd('/') + imagen,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.img_ceramica),
            error = painterResource(R.drawable.img_ceramica),
            modifier = modifier
        )
    } else if (imagen.startsWith("/")) {
        AsyncImage(
            model = File(imagen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val id = contexto.resources.getIdentifier(imagen, "drawable", contexto.packageName)
        Image(
            painter = painterResource(if (id != 0) id else R.drawable.img_ceramica),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

// Tarjeta de producto usada en listas (catálogo, favoritos, búsqueda).
@Composable
fun ProductoCard(
    producto: Producto,
    onClick: () -> Unit,
    accion: @Composable () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Arena)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenProducto(
                producto.imagen,
                Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Text(
                    producto.material,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CafeClaro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    Formato.precio(producto.precio),
                    style = MaterialTheme.typography.titleMedium,
                    color = TerracotaOscuro
                )
                if (producto.stock == 0) {
                    Text("Agotado", color = RojoError, style = MaterialTheme.typography.bodyMedium)
                }
            }
            accion()
        }
    }
}

// Campo de texto con el estilo de la app.
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esClave: Boolean = false,
    lineas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Terracota,
            focusedLabelColor = Terracota,
            cursorColor = Terracota
        ),
        modifier = modifier.fillMaxWidth()
    )
}

// Botón principal (terracota) de ancho completo.
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icono: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Terracota, contentColor = Crema),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null)
            Spacer(Modifier.size(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

// Texto rojo para errores de validación.
@Composable
fun MensajeError(texto: String) {
    if (texto.isNotEmpty()) {
        Text(
            texto,
            color = RojoError,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

// Etiqueta de color con el estado del pedido.
@Composable
fun EstadoChip(estado: String) {
    val color = when (estado) {
        EstadoPedido.GENERADA -> Mostaza
        EstadoPedido.RECIBIDA -> Terracota
        EstadoPedido.EN_PREPARACION -> TerracotaOscuro
        EstadoPedido.FINALIZADA -> Oliva
        else -> RojoError
    }
    Surface(color = color, shape = RoundedCornerShape(50)) {
        Text(
            EstadoPedido.etiqueta(estado),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// Mensaje centrado para listas vacías.
@Composable
fun ListaVacia(icono: ImageVector, texto: String, accion: @Composable () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(48.dp))
                .background(Arena),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = Terracota, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(texto, textAlign = TextAlign.Center, color = Cafe, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        accion()
    }
}

// Muestra un mensaje corto abajo (Snackbar) cuando "mensaje" cambia.
@Composable
fun MostrarMensaje(mensaje: String, estado: SnackbarHostState, onMostrado: () -> Unit) {
    LaunchedEffect(mensaje) {
        if (mensaje.isNotEmpty()) {
            estado.showSnackbar(mensaje)
            onMostrado()
        }
    }
}

// Línea de tiempo con los estados del pedido (se marcan los ya alcanzados).
@Composable
fun LineaEstados(estadoActual: String) {
    if (estadoActual == EstadoPedido.CANCELADA) {
        EstadoChip(estadoActual)
        return
    }
    val indiceActual = EstadoPedido.flujo.indexOf(estadoActual)
    Column {
        EstadoPedido.flujo.forEachIndexed { i, estado ->
            val alcanzado = i <= indiceActual
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (alcanzado) Oliva else Arena),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (alcanzado) "✓" else "${i + 1}", color = if (alcanzado) Color.White else CafeClaro)
                }
                Spacer(Modifier.size(10.dp))
                Text(
                    EstadoPedido.etiqueta(estado),
                    color = if (alcanzado) Cafe else CafeClaro,
                    fontWeight = if (i == indiceActual) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
