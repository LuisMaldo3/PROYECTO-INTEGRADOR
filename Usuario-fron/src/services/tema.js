/** Tema de la interfaz: 'claro' u 'oscuro'. Lógica pura (probada). */
export const TEMAS = ['claro', 'oscuro']
export const CLAVE_TEMA = 'vynk.tema'

/**
 * La web empieza siempre en modo claro. Si la persona eligió un tema, se respeta
 * (también después de cerrar sesión o recargar) hasta que ella misma lo cambie.
 */
export function temaInicial(guardado) {
  return TEMAS.includes(guardado) ? guardado : 'claro'
}

export const temaOpuesto = (tema) => (tema === 'oscuro' ? 'claro' : 'oscuro')

/** Lee la elección guardada sin romper si el navegador bloquea el almacenamiento. */
export function leerTemaGuardado(almacen = globalThis.localStorage) {
  try { return almacen?.getItem(CLAVE_TEMA) ?? null } catch { return null }
}

export function guardarTema(tema, almacen = globalThis.localStorage) {
  try { almacen?.setItem(CLAVE_TEMA, tema) } catch { /* sin almacenamiento: solo dura esta visita */ }
}

/** Aplica el tema al documento (atributo data-tema y color-scheme para controles nativos). */
export function aplicarTema(tema, raiz = globalThis.document?.documentElement) {
  if (!raiz) return
  raiz.dataset.tema = tema
  raiz.style.colorScheme = tema === 'oscuro' ? 'dark' : 'light'
}
