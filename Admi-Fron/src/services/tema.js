/**
 * Tema claro / oscuro del panel.
 * La primera vez respeta la preferencia del sistema; luego recuerda la elección del usuario.
 */
export const CLAVE_TEMA = 'vynkAdmin.tema'
export const TEMAS = ['claro', 'oscuro']

/** Empieza en claro; si la persona eligió un tema, se respeta hasta que lo cambie. */
export function temaInicial(guardado) {
  return TEMAS.includes(guardado) ? guardado : 'claro'
}

export function leerTema() {
  let guardado = null
  try { guardado = window.localStorage.getItem(CLAVE_TEMA) } catch { /* sin almacenamiento */ }
  return temaInicial(guardado)
}

export function aplicarTema(tema) {
  document.documentElement.dataset.tema = tema
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', tema === 'oscuro' ? '#0b111d' : '#081732')
  try { window.localStorage.setItem(CLAVE_TEMA, tema) } catch { /* sin almacenamiento */ }
  window.dispatchEvent(new CustomEvent('vynk-tema', { detail: tema }))
}
