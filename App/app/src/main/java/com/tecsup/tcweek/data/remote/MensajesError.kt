package com.tecsup.tcweek.data.remote

/**
 * Mensajes de error que ve el estudiante: en español y sin códigos técnicos («HTTP 500», «failed to connect to…»).
 * Las mismas frases que la web (Usuario-fron/src/services/errores.js).
 */

const val SIN_CONEXION = "No hay conexión con el servidor. Revisa tu conexión a internet y vuelve a intentarlo."

/** Qué pasó, según el código que devolvió el servidor. */
fun motivoHttp(codigo: Int): String = when (codigo) {
    0 -> SIN_CONEXION
    400 -> "Hay datos incompletos o con formato incorrecto. Revísalos y vuelve a intentarlo."
    401 -> "Tu sesión expiró. Inicia sesión nuevamente."
    403 -> "No tienes permiso para hacer esto."
    404 -> "El recurso solicitado no existe o fue eliminado."
    408 -> "El servidor tardó demasiado en responder. Vuelve a intentarlo."
    409 -> "Otra persona modificó esta información. Recarga la página para ver la versión actual."
    413 -> "El archivo es demasiado grande."
    429 -> "Demasiadas solicitudes seguidas. Espera un momento antes de volver a intentarlo."
    502, 503, 504 -> "El servicio no está disponible en este momento. Vuelve a intentarlo en unos minutos."
    else -> if (codigo >= 500) "Error en el servidor. Vuelve a intentarlo en unos minutos."
    else "No se pudo completar la acción. Vuelve a intentarlo."
}

/** «No se pudo cargar X» + el motivo. */
fun mensajeHttp(accion: String, codigo: Int): String = "$accion. ${motivoHttp(codigo)}"

/**
 * Texto para mostrar de cualquier error: los de red (servidor apagado, sin internet, tiempo agotado) salen con un
 * mensaje claro; los demás conservan su mensaje (que ya viene en español) o usan [respaldo].
 */
fun mensajeAmigable(e: Throwable, respaldo: String = "No se pudo completar la acción. Vuelve a intentarlo."): String = when (e) {
    is java.net.SocketTimeoutException -> "El servidor tardó demasiado en responder. Vuelve a intentarlo."
    is java.net.UnknownHostException -> "Sin conexión a internet. Revisa tu wifi o tus datos móviles."
    is java.net.ConnectException, is java.net.NoRouteToHostException -> SIN_CONEXION
    is java.io.IOException -> if (e.message.orEmpty().contains("failed to connect", ignoreCase = true)) SIN_CONEXION
    else e.message?.takeIf { it.isNotBlank() && !it.contains("://") } ?: SIN_CONEXION
    else -> e.message?.takeIf { it.isNotBlank() } ?: respaldo
}
