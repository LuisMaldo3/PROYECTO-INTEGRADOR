package com.tecsup.tcweek.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cómo va la descarga de una imagen (portadas de actividades y fotos de avisos). */
sealed interface EstadoImagen {
    data object Cargando : EstadoImagen
    data class Lista(val imagen: ImageBitmap) : EstadoImagen
    data object Fallo : EstadoImagen
}

/**
 * Imágenes que publica administración (subidas, generadas o de Wikimedia Commons), guardadas en memoria.
 *
 * Antes cada tarjeta volvía a descargar su foto al hacer scroll y la decodificaba a medio tamaño original: las
 * fotos grandes que sube administración podían agotar la memoria y quedaba la ilustración de respaldo. Ahora:
 *  - una sola descarga por imagen mientras la app está abierta (caché LRU de 1/8 de la memoria disponible);
 *  - se decodifica al ancho que necesita la pantalla, no al tamaño original;
 *  - se identifica la app en la petición (Wikimedia rechaza clientes sin identificar).
 */
object CacheImagenes {
    private const val AGENTE = "VYNK-TCWeek/1.0 (Android; Tecsup)"
    private const val MAXIMO_BYTES = 12 * 1024 * 1024

    private val memoria = object : LruCache<String, ImageBitmap>(
        (Runtime.getRuntime().maxMemory() / 8 / 1024).toInt().coerceAtLeast(8 * 1024)
    ) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = (value.width * value.height * 4 / 1024).coerceAtLeast(1)
    }

    fun enMemoria(url: String): ImageBitmap? = if (url.isBlank()) null else memoria.get(url)

    suspend fun obtener(url: String, anchoMaximo: Int = 1080): ImageBitmap? {
        if (url.isBlank()) return null
        memoria.get(url)?.let { return it }
        val imagen = withContext(Dispatchers.IO) { descargar(url, anchoMaximo) }
        if (imagen != null) memoria.put(url, imagen)
        return imagen
    }

    private fun descargar(url: String, anchoMaximo: Int): ImageBitmap? {
        val bytes = try {
            val conexion = URL(url).openConnection() as HttpURLConnection
            conexion.connectTimeout = 7000
            conexion.readTimeout = 12000
            conexion.setRequestProperty("User-Agent", AGENTE)
            conexion.setRequestProperty("Accept", "image/*")
            try {
                if (conexion.responseCode !in 200..299) return null
                conexion.inputStream.use { entrada ->
                    val salida = ByteArrayOutputStream()
                    val bloque = ByteArray(16 * 1024)
                    var total = 0
                    while (true) {
                        val leidos = entrada.read(bloque)
                        if (leidos < 0) break
                        total += leidos
                        if (total > MAXIMO_BYTES) return null
                        salida.write(bloque, 0, leidos)
                    }
                    salida.toByteArray()
                }
            } finally {
                conexion.disconnect()
            }
        } catch (_: Exception) {
            return null
        }
        return try {
            val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, medidas)
            if (medidas.outWidth <= 0 || medidas.outHeight <= 0) return null
            var muestra = 1
            while (medidas.outWidth / (muestra * 2) >= anchoMaximo) muestra *= 2
            val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones)?.asImageBitmap()
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Descarga (o toma de memoria) la imagen de [url]. Si ya se vio antes, sale al instante, sin parpadeo.
 * Una [url] vacía termina en [EstadoImagen.Fallo] para que se muestre la ilustración de respaldo.
 */
@Composable
fun rememberImagenRemota(url: String, anchoMaximo: Int = 1080): EstadoImagen {
    var estado by remember(url) {
        mutableStateOf<EstadoImagen>(
            CacheImagenes.enMemoria(url)?.let { EstadoImagen.Lista(it) }
                ?: if (url.isBlank()) EstadoImagen.Fallo else EstadoImagen.Cargando
        )
    }
    LaunchedEffect(url) {
        if (estado is EstadoImagen.Cargando) {
            val imagen = CacheImagenes.obtener(url, anchoMaximo)
            estado = if (imagen != null) EstadoImagen.Lista(imagen) else EstadoImagen.Fallo
        }
    }
    return estado
}
