package com.example.aleyleo

import com.example.aleyleo.model.Accion
import com.example.aleyleo.model.EstadoPedido
import com.example.aleyleo.remote.ErrorApi
import com.example.aleyleo.util.Formato
import com.example.aleyleo.util.QrUtil
import com.example.aleyleo.util.Seguridad
import com.example.aleyleo.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.Calendar

// Pruebas unitarias (se ejecutan en el PC, sin emulador): clic derecho > Run 'ValidacionesTest'.
class ValidacionesTest {

    @Test
    fun correo_valido_e_invalido() {
        assertTrue(Validaciones.correoValido("cliente@aleyleo.cl"))
        assertFalse(Validaciones.correoValido("cliente.aleyleo.cl"))
        assertFalse(Validaciones.correoValido(""))
    }

    @Test
    fun telefono_debe_tener_9_digitos() {
        assertTrue(Validaciones.telefonoValido("912345678"))
        assertFalse(Validaciones.telefonoValido("12345"))
        assertFalse(Validaciones.telefonoValido("91234567a"))
    }

    @Test
    fun tarjeta_y_cvv() {
        assertTrue(Validaciones.tarjetaValida("4111111111111111"))
        assertFalse(Validaciones.tarjetaValida("4111"))
        assertTrue(Validaciones.cvvValido("123"))
        assertFalse(Validaciones.cvvValido("12"))
    }

    @Test
    fun vencimiento_no_puede_estar_vencido() {
        val hoy = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 14) }
        assertTrue(Validaciones.vencimientoValido("12/27", hoy))
        assertTrue(Validaciones.vencimientoValido("11/26", hoy))
        assertFalse(Validaciones.vencimientoValido("10/26", hoy))
        assertFalse(Validaciones.vencimientoValido("13/27", hoy))
    }

    @Test
    fun formato_precio_chileno() {
        assertEquals("$18.990", Formato.precio(18990))
        assertEquals("$990", Formato.precio(990))
        assertEquals("$1.250.000", Formato.precio(1250000))
    }

    @Test
    fun total_del_carro() {
        val items = listOf(18990 to 2, 3990 to 1)   // (precio, cantidad)
        assertEquals(41970, Formato.total(items))
    }

    @Test
    fun hash_no_guarda_la_clave_en_texto_plano() {
        val hash = Seguridad.hash("cliente123")
        assertNotEquals("cliente123", hash)
        assertEquals(64, hash.length)
        assertEquals(hash, Seguridad.hash("cliente123"))
    }

    @Test
    fun siguiente_estado_del_pedido() {
        assertEquals(EstadoPedido.RECIBIDA, EstadoPedido.siguiente(EstadoPedido.GENERADA))
        assertEquals(EstadoPedido.FINALIZADA, EstadoPedido.siguiente(EstadoPedido.EN_PREPARACION))
        assertNull(EstadoPedido.siguiente(EstadoPedido.FINALIZADA))
    }

    @Test
    fun lectura_del_codigo_qr() {
        assertEquals(5, QrUtil.leerProductoId("ALEYLEO:PRODUCTO:5"))
        assertEquals("ALEYLEO:PRODUCTO:12", QrUtil.textoProducto(12))
        assertNull(QrUtil.leerProductoId("https://otra-pagina.cl"))
        assertNull(QrUtil.leerProductoId("ALEYLEO:PRODUCTO:abc"))
    }

    // Fase 3: el estado se guarda igual que en el backend, pero se muestra con tilde y espacio
    @Test
    fun etiqueta_de_estado_y_accion() {
        assertEquals("EN_PREPARACION", EstadoPedido.EN_PREPARACION)
        assertEquals("EN PREPARACIÓN", EstadoPedido.etiqueta(EstadoPedido.EN_PREPARACION))
        assertEquals("GENERADA", EstadoPedido.etiqueta(EstadoPedido.GENERADA))
        assertEquals("Login exitoso", Accion.etiqueta(Accion.LOGIN_EXITOSO))
    }

    // Si el backend está apagado, Retrofit lanza IOException
    @Test
    fun error_sin_conexion_con_el_backend() {
        assertEquals("No se pudo conectar con el servidor", ErrorApi.mensaje(IOException("timeout")))
    }
}
