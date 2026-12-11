package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.aleyleo.model.Sesion

@Dao
interface SesionDao {

    // Guarda la "marquita" de sesión iniciada
    @Insert
    suspend fun sesionGuardar(sesion: Sesion)

    // ¿Existe la marquita? Si devuelve null, no hay sesión
    @Query("SELECT * FROM sesion LIMIT 1")
    suspend fun sesionObtener(): Sesion?

    // Cerrar sesión = borrar la marquita
    @Query("DELETE FROM sesion")
    suspend fun sesionBorrar()
}
