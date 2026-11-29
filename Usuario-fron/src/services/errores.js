/**
 * Mensajes de error que ve la persona: en español y sin códigos técnicos («HTTP 500», «Failed to fetch»).
 * Lógica pura, se prueba con `npm test`.
 */

export const SIN_CONEXION = 'No hay conexión con el servidor. Revisa tu conexión a internet y vuelve a intentarlo.'

/** Qué pasó, según el código que devolvió el servidor. */
export function motivoHttp(estado) {
  switch (Number(estado)) {
    case 0: return SIN_CONEXION
    case 400: return 'Hay datos incompletos o con formato incorrecto. Revísalos y vuelve a intentarlo.'
    case 401: return 'Tu sesión expiró. Inicia sesión nuevamente.'
    case 403: return 'No tienes permiso para hacer esto.'
    case 404: return 'El recurso solicitado no existe o fue eliminado.'
    case 408: return 'El servidor tardó demasiado en responder. Vuelve a intentarlo.'
    case 409: return 'Otra persona modificó esta información. Recarga la página para ver la versión actual.'
    case 413: return 'El archivo es demasiado grande.'
    case 429: return 'Demasiadas solicitudes seguidas. Espera un momento antes de volver a intentarlo.'
    case 502: case 503: case 504: return 'El servicio no está disponible en este momento. Vuelve a intentarlo en unos minutos.'
    default: return Number(estado) >= 500 ? 'Error en el servidor. Vuelve a intentarlo en unos minutos.' : 'No se pudo completar la acción. Vuelve a intentarlo.'
  }
}

/** «No se pudo cargar X» + el motivo. */
export function mensajeHttp(accion, estado) {
  return `${accion}. ${motivoHttp(estado)}`
}

/** true si el error es de red (servidor apagado, sin internet, CORS), no una respuesta del servidor. */
export function esErrorDeRed(error) {
  return error instanceof TypeError && /fetch|network|load failed|conexi/i.test(error.message || '')
}

/**
 * Cambia el «Failed to fetch» del navegador por un mensaje claro en todas las pantallas a la vez.
 * Se llama una sola vez al arrancar (main.jsx).
 */
export function instalarFetchAmigable(ventana = globalThis) {
  const original = ventana.fetch?.bind(ventana)
  if (!original || original.amigable) return
  const amigable = async (...args) => {
    try {
      return await original(...args)
    } catch (e) {
      if (esErrorDeRed(e)) throw new TypeError(SIN_CONEXION)
      throw e
    }
  }
  amigable.amigable = true
  ventana.fetch = amigable
}
