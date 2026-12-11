package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Rol
import com.example.aleyleo.repository.SesionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Pantalla de inicio (splash): decide a qué pantalla ir.
// Fase 3: los datos ya no se cargan de ejemplo en Room; vienen del backend.
class InicioViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val sesionRepository = SesionRepository(db.sesionDao())

    // null = todavía cargando; luego "login", "home" o "admin"
    var destino by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            try {
                delay(1200) // Para que alcance a verse el logo

                // Si existe la "marquita" de sesión, se entra directo (y se recupera el token)
                val sesion = sesionRepository.sesionObtener()
                destino = when {
                    sesion == null -> "login"
                    sesion.rol == Rol.ADMIN -> "admin"
                    else -> "home"
                }
            } catch (e: Exception) {
                println("JR: error al iniciar la app ${e.message}")
                destino = "login"
            }
        }
    }
}
