package com.example.aleyleo.repository

import com.example.aleyleo.dao.SesionDao
import com.example.aleyleo.model.Sesion
import com.example.aleyleo.remote.RetrofitClient

class SesionRepository(private val sesionDao: SesionDao) {

    // Guarda la marquita con el token JWT (primero borra la anterior por si existía)
    suspend fun sesionGuardar(usuarioId: Int, rol: String, correo: String, token: String) {
        sesionDao.sesionBorrar()
        sesionDao.sesionGuardar(Sesion(1, usuarioId, rol, correo, token))
        RetrofitClient.token = token
    }

    // Al abrir la app: si hay sesión guardada, el token vuelve a usarse en las llamadas
    suspend fun sesionObtener(): Sesion? {
        val sesion = sesionDao.sesionObtener()
        RetrofitClient.token = sesion?.token ?: ""
        return sesion
    }

    // Devuelve el id del usuario conectado, o 0 si no hay sesión
    suspend fun usuarioIdActual(): Int {
        return sesionDao.sesionObtener()?.usuarioId ?: 0
    }

    suspend fun sesionCerrar() {
        sesionDao.sesionBorrar()
        RetrofitClient.token = ""
    }
}
