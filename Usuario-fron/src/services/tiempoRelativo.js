const formato = new Intl.RelativeTimeFormat('es', { numeric: 'auto' })
const PASOS = [
  ['year', 365 * 24 * 3600], ['month', 30 * 24 * 3600], ['week', 7 * 24 * 3600],
  ['day', 24 * 3600], ['hour', 3600], ['minute', 60],
]

/**
 * «hace 5 minutos», «ayer», «hace 3 días»… a partir de una fecha ISO. Lógica pura (probada).
 * Menos de un minuto es «ahora»; una fecha inválida devuelve ''.
 */
export function tiempoRelativo(iso, ahora = Date.now()) {
  const t = Date.parse(iso || '')
  if (Number.isNaN(t)) return ''
  const segundos = Math.round((t - ahora) / 1000)
  if (Math.abs(segundos) < 60) return 'ahora'
  for (const [unidad, tam] of PASOS) {
    if (Math.abs(segundos) >= tam) return formato.format(Math.round(segundos / tam), unidad)
  }
  return 'ahora'
}
