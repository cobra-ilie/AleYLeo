package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Actividad
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock

// Historial de actividad. El backend registra cada acción en MySQL;
// la app guarda la misma acción en la tabla "actividad" de Room.
class ActividadRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val actividadDao = db.actividadDao()

    fun actividadListar(accion: String): Flow<List<Actividad>> =
        if (accion.isEmpty()) actividadDao.actividadListar()
        else actividadDao.actividadListarPorAccion(accion)

    // Guarda en Room una acción que el backend ya aceptó.
    // Si no se indica el correo, se usa el de la sesión abierta.
    suspend fun registrar(accion: String, detalle: String, correo: String? = null) {
        val quien = correo ?: db.sesionDao().sesionObtener()?.correo ?: ""
        actividadDao.actividadAlmacenar(Actividad(correo = quien, accion = accion, detalle = detalle))
    }

    // Propietaria: trae el historial completo del backend y lo copia en Room
    // (reemplaza lo anterior). El filtro por acción se hace después en Room.
    suspend fun sincronizar() {
        val lista = api.actividad(null)
        CandadoRoom.mutex.withLock {
            actividadDao.actividadBorrarTodas()
            actividadDao.actividadAlmacenarTodas(lista.map {
                Actividad(correo = it.correo, accion = it.accion, detalle = it.detalle ?: "", fecha = it.fecha)
            })
        }
    }
}
