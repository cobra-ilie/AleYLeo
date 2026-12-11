package com.example.aleyleo.repository

import com.example.aleyleo.database.AppDatabase
import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.Usuario
import com.example.aleyleo.remote.AleYLeoApi
import com.example.aleyleo.remote.AuthResponse
import com.example.aleyleo.remote.CambioClaveRequest
import com.example.aleyleo.remote.LoginRequest
import com.example.aleyleo.remote.PerfilRequest
import com.example.aleyleo.remote.RegistroRequest
import com.example.aleyleo.remote.RetrofitClient
import com.example.aleyleo.util.Seguridad
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

// El Repository es el intermediario entre el ViewModel y los datos.
// Fase 3: primero se llama al backend (Retrofit). Si responde OK, se guarda también en Room.
// Si el backend no responde, la excepción sube al ViewModel y no se guarda nada.
class UsuarioRepository(
    private val db: AppDatabase,
    private val api: AleYLeoApi = RetrofitClient.api
) {
    private val usuarioDao = db.usuarioDao()
    private val sesionRepository = SesionRepository(db.sesionDao())
    private val actividadRepository = ActividadRepository(db, api)

    suspend fun usuarioObtener(id: Int): Usuario? = usuarioDao.usuarioObtener(id)

    fun usuarioObtenerFlow(id: Int): Flow<Usuario?> = usuarioDao.usuarioObtenerFlow(id)

    // Inicio de sesión: el backend revisa la clave y devuelve el token JWT.
    suspend fun login(correo: String, clave: String): Usuario {
        val correoLimpio = correo.trim().lowercase()
        try {
            val respuesta = api.login(LoginRequest(correoLimpio, clave))
            val usuario = guardarSesion(respuesta, clave)
            actividadRepository.registrar(Accion.LOGIN_EXITOSO, "Inicio de sesión", usuario.correo)
            return usuario
        } catch (e: HttpException) {
            // El backend respondió "clave incorrecta": también queda en el historial local
            if (e.code() == 401) {
                actividadRepository.registrar(Accion.LOGIN_FALLIDO, "Clave incorrecta", correoLimpio)
            }
            throw e
        }
    }

    // Registro de cliente nuevo: el backend lo crea y devuelve el token (queda logueado).
    suspend fun registrar(
        nombre: String, correo: String, clave: String, telefono: String, direccion: String
    ): Usuario {
        val respuesta = api.registro(
            RegistroRequest(nombre.trim(), correo.trim().lowercase(), clave, telefono, direccion.trim())
        )
        val usuario = guardarSesion(respuesta, clave)
        actividadRepository.registrar(Accion.REGISTRO, "Nuevo cliente: ${usuario.nombre}", usuario.correo)
        return usuario
    }

    // Copia el usuario del backend en Room y guarda la marquita de sesión con el token.
    private suspend fun guardarSesion(respuesta: AuthResponse, clave: String): Usuario {
        val u = respuesta.usuario
        val usuario = Usuario(
            id = u.id,
            nombre = u.nombre,
            correo = u.correo,
            clave = Seguridad.hash(clave),      // En Room solo se guarda el hash
            telefono = u.telefono ?: "",
            direccion = u.direccion ?: "",
            rol = u.rol
        )
        usuarioDao.usuarioAlmacenar(usuario)
        sesionRepository.sesionGuardar(usuario.id, usuario.rol, usuario.correo, respuesta.token)
        return usuario
    }

    suspend fun actualizarPerfil(usuario: Usuario, telefono: String, direccion: String): Usuario {
        val u = api.actualizarPerfil(PerfilRequest(telefono, direccion.trim()))
        val actualizado = usuario.copy(telefono = u.telefono ?: "", direccion = u.direccion ?: "")
        usuarioDao.usuarioActualizar(actualizado)
        actividadRepository.registrar(Accion.EDITAR_PERFIL, "Actualizó teléfono y dirección")
        return actualizado
    }

    suspend fun cambiarClave(claveActual: String, claveNueva: String) {
        api.cambiarClave(CambioClaveRequest(claveActual, claveNueva))
        val usuarioId = sesionRepository.usuarioIdActual()
        usuarioDao.usuarioObtener(usuarioId)?.let {
            usuarioDao.usuarioActualizar(it.copy(clave = Seguridad.hash(claveNueva)))
        }
        actividadRepository.registrar(Accion.CAMBIO_CLAVE, "Cambió su contraseña")
    }

    // Cierra sesión: avisa al backend (queda registrado) y borra la marquita local.
    // Devuelve false si el backend no respondió (igual se cierra la sesión en el teléfono).
    suspend fun cerrarSesion(): Boolean {
        var registrado = false
        try {
            api.logout()
            actividadRepository.registrar(Accion.LOGOUT, "Cierre de sesión")
            registrado = true
        } catch (e: Exception) {
            println("JR: no se pudo registrar el logout en el backend ${e.message}")
        }
        sesionRepository.sesionCerrar()
        return registrado
    }
}
