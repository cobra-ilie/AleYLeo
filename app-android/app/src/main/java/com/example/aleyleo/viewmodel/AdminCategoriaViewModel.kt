package com.example.aleyleo.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.repository.CategoriaRepository
import kotlinx.coroutines.launch

// Mantención de categorías (crear, editar y eliminar).
class AdminCategoriaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val categoriaRepository = CategoriaRepository(db)

    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var mensaje by mutableStateOf("")
        private set

    // Imágenes referenciales disponibles en res/drawable
    val imagenesDisponibles = listOf(
        "img_ceramica", "img_textil", "img_madera", "img_joyeria", "img_cesteria", "img_cuero"
    )

    init {
        viewModelScope.launch {
            try {
                categoriaRepository.categoriaListar().collect { categorias = it }
            } catch (e: Exception) {
                println("JR: error al cargar categorías ${e.message}")
            }
        }
    }

    // Si categoria.id == 0 se crea; si no, se actualiza.
    fun guardar(categoria: Categoria): Boolean {
        if (categoria.nombre.isBlank()) {
            mensaje = "El nombre es obligatorio"
            return false
        }
        viewModelScope.launch {
            try {
                categoriaRepository.categoriaGuardar(categoria)
                mensaje = "Categoría guardada"
            } catch (e: Exception) {
                println("JR: error al guardar la categoría ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
        return true
    }

    fun eliminar(categoria: Categoria) {
        viewModelScope.launch {
            try {
                val ok = categoriaRepository.categoriaEliminar(categoria)
                mensaje = if (ok) "Categoría eliminada"
                          else "No se puede eliminar: la categoría tiene productos"
            } catch (e: Exception) {
                println("JR: error al eliminar la categoría ${e.message}")
                mensaje = ErrorApi.mensaje(e)
            }
        }
    }

    fun limpiarMensaje() {
        mensaje = ""
    }
}
