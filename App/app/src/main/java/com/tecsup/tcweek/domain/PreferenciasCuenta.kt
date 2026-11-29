package com.tecsup.tcweek.domain

import org.json.JSONObject

/**
 * US-84: preferencias que la cuenta guarda en el servidor y el celular conserva en una copia local.
 *
 * Reglas (T06 «persistir estado visual sin sustituir la verdad del servidor»):
 *  - Al abrir, la app pinta con la copia local (sin esperar a la red ni parpadear).
 *  - Cuando el servidor responde, su valor manda: la copia local se actualiza.
 *  - Excepción: lo que el estudiante cambió sin conexión queda «pendiente» y se sube primero; ese cambio es
 *    más nuevo que lo que tiene el servidor.
 *  - Si la cuenta nunca guardó nada en el servidor, la copia local sirve de valor inicial y se sube.
 *  - El estado visual (filtros del catálogo) se recuerda solo en el celular y se descarta lo que el servidor
 *    ya no ofrece (por ejemplo, una categoría que se eliminó).
 * Todo aquí es lógica pura para poder probarla sin Android.
 */
enum class TemaCuenta(val id: String) {
    CLARO("claro"), OSCURO("oscuro"), SISTEMA("sistema");

    companion object {
        fun de(id: String?): TemaCuenta? = entries.firstOrNull { it.id == id?.trim()?.lowercase() }
    }
}

/** Lo que entrega el servidor. [guardadas] = false si la cuenta nunca guardó preferencias (son las por defecto). */
data class PreferenciasCuenta(
    val tema: TemaCuenta,
    val porFecha: Boolean,
    val recomendaciones: Boolean,
    val guardadas: Boolean
)

/** Lee la respuesta de GET/PUT /api/preferencias o el bloque «preferencias» del inicio de sesión. */
fun leerPreferenciasCuenta(json: JSONObject?): PreferenciasCuenta? {
    if (json == null || !json.has("tema")) return null
    return PreferenciasCuenta(
        tema = TemaCuenta.de(json.optString("tema")) ?: TemaCuenta.CLARO,
        porFecha = json.optString("ordenCatalogo") == "fecha",
        recomendaciones = json.optBoolean("recomendaciones", true),
        guardadas = !json.isNull("actualizadoEn") && json.optString("actualizadoEn").isNotBlank()
    )
}

/** Cuerpo del PUT: solo los campos que hay que subir. */
fun cuerpoPreferencias(tema: TemaCuenta?, porFecha: Boolean?): JSONObject = JSONObject().apply {
    tema?.let { put("tema", it.id) }
    porFecha?.let { put("ordenCatalogo", if (it) "fecha" else "intereses") }
}

/** Copia local de las preferencias y qué cambios no se pudieron subir todavía. */
data class CopiaLocal(
    val tema: TemaCuenta,
    val porFecha: Boolean,
    val temaPendiente: Boolean = false,
    val ordenPendiente: Boolean = false
)

/** Qué valores aplicar y cuáles subir al servidor después de comparar la copia local con el servidor. */
data class Reconciliacion(
    val tema: TemaCuenta,
    val porFecha: Boolean,
    val subirTema: Boolean,
    val subirOrden: Boolean
) {
    val hayQueSubir: Boolean get() = subirTema || subirOrden
}

fun reconciliar(local: CopiaLocal, servidor: PreferenciasCuenta?): Reconciliacion = when {
    // Sin respuesta del servidor: se sigue con la copia local y se reintenta subir lo pendiente.
    servidor == null -> Reconciliacion(local.tema, local.porFecha, local.temaPendiente, local.ordenPendiente)
    // Cuenta sin preferencias guardadas: lo que el estudiante ya usa en este celular pasa a ser su preferencia.
    !servidor.guardadas -> Reconciliacion(local.tema, local.porFecha, subirTema = true, subirOrden = true)
    else -> Reconciliacion(
        tema = if (local.temaPendiente) local.tema else servidor.tema,
        porFecha = if (local.ordenPendiente) local.porFecha else servidor.porFecha,
        subirTema = local.temaPendiente,
        subirOrden = local.ordenPendiente
    )
}

/** Filtros del catálogo que se recuerdan en el celular (estado visual, no datos). */
data class EstadoCatalogo(val franja: String = "", val categoria: String = "", val area: String = "", val tipo: String = "")

/**
 * Quita del estado guardado lo que el servidor ya no ofrece. Se llama con las opciones de una respuesta
 * correcta del servidor; si nada cambió devuelve el mismo estado.
 */
fun depurarEstadoCatalogo(guardado: EstadoCatalogo, opciones: OpcionesFiltro): EstadoCatalogo = guardado.copy(
    franja = guardado.franja.takeIf { Franja.de(it) != null }.orEmpty(),
    categoria = guardado.categoria.takeIf { c -> c.isNotBlank() && opciones.categorias.any { it.id == c } }.orEmpty(),
    area = guardado.area.takeIf { a -> a.isNotBlank() && opciones.areas.any { it.id == a } }.orEmpty()
)
