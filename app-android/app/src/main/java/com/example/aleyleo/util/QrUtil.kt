package com.example.aleyleo.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

// Formato del texto de los QR de Ale y Leo: "ALEYLEO:PRODUCTO:<id>"
// Cada artesanía de la feria lleva una etiqueta con este código.
object QrUtil {

    private const val PREFIJO = "ALEYLEO:PRODUCTO:"

    fun textoProducto(productoId: Int): String = "$PREFIJO$productoId"

    // Devuelve el id del producto, o null si el QR no es de Ale y Leo.
    fun leerProductoId(texto: String): Int? {
        if (!texto.startsWith(PREFIJO)) return null
        return texto.removePrefix(PREFIJO).toIntOrNull()
    }

    // Dibuja la imagen del QR (se muestra en "Editar producto" de la propietaria).
    // ZXing core crea una matriz de puntos negros y blancos que se pasa a un Bitmap.
    fun generar(texto: String, tamano: Int = 512): Bitmap {
        val matriz = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, tamano, tamano)
        val bitmap = Bitmap.createBitmap(tamano, tamano, Bitmap.Config.RGB_565)
        for (x in 0 until tamano) {
            for (y in 0 until tamano) {
                bitmap.setPixel(x, y, if (matriz[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }
}
