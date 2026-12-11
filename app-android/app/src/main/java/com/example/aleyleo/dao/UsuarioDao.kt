package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.aleyleo.model.Usuario
import kotlinx.coroutines.flow.Flow

// DAO = Data Access Object: aquí van las consultas SQL de la tabla usuario.
@Dao
interface UsuarioDao {

    // REPLACE: el usuario viene del backend (con su id de MySQL); si ya estaba guardado, se reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun usuarioAlmacenar(usuario: Usuario): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun usuarioAlmacenarTodos(usuarios: List<Usuario>)

    @Update
    suspend fun usuarioActualizar(usuario: Usuario)

    @Query("SELECT * FROM usuario WHERE correo = :correo LIMIT 1")
    suspend fun usuarioBuscarPorCorreo(correo: String): Usuario?

    @Query("SELECT * FROM usuario WHERE id = :id")
    suspend fun usuarioObtener(id: Int): Usuario?

    // Flow: la pantalla se actualiza sola cuando cambian los datos.
    @Query("SELECT * FROM usuario WHERE id = :id")
    fun usuarioObtenerFlow(id: Int): Flow<Usuario?>

    @Query("SELECT COUNT(*) FROM usuario")
    suspend fun usuarioContar(): Int
}
