package com.example.aleyleo.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.aleyleo.model.Actividad
import kotlinx.coroutines.flow.Flow

@Dao
interface ActividadDao {

    @Insert
    suspend fun actividadAlmacenar(actividad: Actividad)

    @Insert
    suspend fun actividadAlmacenarTodas(actividades: List<Actividad>)

    @Query("SELECT * FROM actividad ORDER BY fecha DESC")
    fun actividadListar(): Flow<List<Actividad>>

    @Query("SELECT * FROM actividad WHERE accion = :accion ORDER BY fecha DESC")
    fun actividadListarPorAccion(accion: String): Flow<List<Actividad>>

    @Query("DELETE FROM actividad")
    suspend fun actividadBorrarTodas()
}
