package com.tecsup.tcweek.data.repository

import android.content.Context
import com.tecsup.tcweek.domain.CopiaLocal
import com.tecsup.tcweek.domain.EstadoCatalogo
import com.tecsup.tcweek.domain.TemaCuenta

/** Cómo se ve la app. Empieza en claro (como la web); si el estudiante elige otro modo, se guarda. */
enum class ModoTema(val etiqueta: String) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    OSCURO("Oscuro");

    fun aCuenta(): TemaCuenta = TemaCuenta.valueOf(name)

    companion object {
        fun desde(valor: String?): ModoTema = entries.firstOrNull { it.name == valor } ?: CLARO
        fun de(tema: TemaCuenta): ModoTema = valueOf(tema.name)
    }
}

/**
 * US-84 T03: copia de las preferencias en el celular. Sirve para pintar la app al instante al abrirla y para
 * no perder un cambio hecho sin conexión: ese cambio queda «pendiente» hasta que el servidor lo confirma.
 * También recuerda el estado visual del catálogo (T06), que nunca se sube: es solo de este celular.
 */
class PreferenciasLocales(context: Context) {
    private val ajustes = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    // El orden del catálogo ya se guardaba aquí (US-80): se mantiene para no perder lo elegido antes.
    private val orden = context.applicationContext.getSharedPreferences("vynk_preferencias", Context.MODE_PRIVATE)

    fun tema(): ModoTema = ModoTema.desde(ajustes.getString(TEMA, null))

    fun copia(): CopiaLocal = CopiaLocal(
        tema = tema().aCuenta(),
        porFecha = orden.getBoolean(POR_FECHA, false),
        temaPendiente = ajustes.getBoolean(TEMA_PENDIENTE, false),
        ordenPendiente = ajustes.getBoolean(ORDEN_PENDIENTE, false)
    )

    /** [pendiente] = true si lo eligió el estudiante y falta subirlo; false si viene del servidor. */
    fun guardarTema(modo: ModoTema, pendiente: Boolean) {
        ajustes.edit().putString(TEMA, modo.name).putBoolean(TEMA_PENDIENTE, pendiente).apply()
    }

    fun guardarOrden(porFecha: Boolean, pendiente: Boolean) {
        orden.edit().putBoolean(POR_FECHA, porFecha).apply()
        ajustes.edit().putBoolean(ORDEN_PENDIENTE, pendiente).apply()
    }

    /** El servidor ya tiene estos cambios. Solo se limpia si el valor no cambió mientras se subía. */
    fun confirmarSubida(tema: TemaCuenta?, porFecha: Boolean?) {
        val actual = copia()
        ajustes.edit().apply {
            if (tema != null && actual.tema == tema) putBoolean(TEMA_PENDIENTE, false)
            if (porFecha != null && actual.porFecha == porFecha) putBoolean(ORDEN_PENDIENTE, false)
        }.apply()
    }

    /** Al cerrar sesión: un cambio sin subir era de esa cuenta, no se debe subir a la siguiente. */
    fun olvidarPendientes() {
        ajustes.edit().putBoolean(TEMA_PENDIENTE, false).putBoolean(ORDEN_PENDIENTE, false).apply()
    }

    fun estadoCatalogo(): EstadoCatalogo = EstadoCatalogo(
        franja = ajustes.getString(CAT_FRANJA, "").orEmpty(),
        categoria = ajustes.getString(CAT_CATEGORIA, "").orEmpty(),
        area = ajustes.getString(CAT_AREA, "").orEmpty(),
        tipo = ajustes.getString(CAT_TIPO, "").orEmpty()
    )

    fun guardarEstadoCatalogo(estado: EstadoCatalogo) {
        ajustes.edit().putString(CAT_FRANJA, estado.franja).putString(CAT_CATEGORIA, estado.categoria)
            .putString(CAT_AREA, estado.area).putString(CAT_TIPO, estado.tipo).apply()
    }

    private companion object {
        const val ARCHIVO = "vynk_ajustes"
        const val TEMA = "modo_tema"
        const val TEMA_PENDIENTE = "modo_tema_pendiente"
        const val POR_FECHA = "catalogo_por_fecha"
        const val ORDEN_PENDIENTE = "catalogo_orden_pendiente"
        const val CAT_FRANJA = "catalogo_franja"
        const val CAT_CATEGORIA = "catalogo_categoria"
        const val CAT_AREA = "catalogo_area"
        const val CAT_TIPO = "catalogo_tipo"
    }
}
