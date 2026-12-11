package com.example.aleyleo.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.aleyleo.dao.ActividadDao
import com.example.aleyleo.dao.CarroDao
import com.example.aleyleo.dao.CategoriaDao
import com.example.aleyleo.dao.FavoritoDao
import com.example.aleyleo.dao.PedidoDao
import com.example.aleyleo.dao.ProductoDao
import com.example.aleyleo.dao.SesionDao
import com.example.aleyleo.dao.UsuarioDao
import com.example.aleyleo.model.Actividad
import com.example.aleyleo.model.Carro
import com.example.aleyleo.model.Categoria
import com.example.aleyleo.model.Favorito
import com.example.aleyleo.model.Pedido
import com.example.aleyleo.model.PedidoDetalle
import com.example.aleyleo.model.Producto
import com.example.aleyleo.model.Sesion
import com.example.aleyleo.model.Usuario

// Base de datos local Room 3 (package androidx.room3), igual que en clases. Se crea un archivo SQLite llamado "aleyleo.db" en el teléfono.
// Si cambias una tabla durante el desarrollo: desinstala la app y vuelve a ejecutarla.
// Fase 3: Room guarda una copia de lo que está en el backend (MySQL). El backend es la fuente principal.
@Database(
    entities = [
        Usuario::class,
        Sesion::class,
        Categoria::class,
        Producto::class,
        Favorito::class,
        Carro::class,
        Pedido::class,
        PedidoDetalle::class,
        Actividad::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun sesionDao(): SesionDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun productoDao(): ProductoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun carroDao(): CarroDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun actividadDao(): ActividadDao

    companion object {
        // Patrón Singleton: una sola instancia de la base de datos para toda la app.
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aleyleo.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
