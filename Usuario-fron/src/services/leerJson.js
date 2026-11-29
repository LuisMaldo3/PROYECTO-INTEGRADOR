/**
 * Lee el cuerpo JSON de una respuesta sin lanzar «Unexpected end of JSON input».
 * - Respuesta vacía (por ejemplo 204 al cerrar sesión) o que no es JSON → devuelve `porDefecto` (null).
 * - Con { obligatorio: true } lanza un error claro en lugar de devolver null.
 */
export async function leerJson(respuesta, { porDefecto = null, obligatorio = false } = {}) {
  // Respuestas simuladas (pruebas) que solo traen json()
  if (typeof respuesta?.text !== 'function' && typeof respuesta?.json === 'function') {
    try {
      const datos = await respuesta.json()
      if (datos !== undefined && datos !== null) return datos
    } catch { /* cuerpo vacío o inválido */ }
    if (obligatorio) throw new Error('El servidor devolvió una respuesta vacía o inválida. Inténtalo nuevamente.')
    return porDefecto
  }
  let texto = ''
  try {
    texto = await respuesta.text()
  } catch {
    texto = ''
  }
  if (texto.trim()) {
    try {
      return JSON.parse(texto)
    } catch { /* no era JSON: se trata como vacío */ }
  }
  if (obligatorio) throw new Error('El servidor devolvió una respuesta vacía o inválida. Inténtalo nuevamente.')
  return porDefecto
}
