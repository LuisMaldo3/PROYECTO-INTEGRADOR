/**
 * Movimiento de cada área en la tabla (▲ subió / ▼ bajó) respecto de la última vez que cambió el orden.
 * guardado: { anterior: {area: posicion}, actual: {area: posicion} } (o null la primera vez)
 * Devuelve { movimientos: {area: número}, guardar } — positivo = subió esos puestos.
 */
export function calcularMovimientos(guardado, areas = []) {
  const ahora = Object.fromEntries(areas.map((a) => [a.area, a.posicion]))
  const actual = guardado?.actual ?? null
  const cambio = !actual || areas.some((a) => actual[a.area] !== a.posicion)
  const referencia = cambio ? actual : guardado?.anterior ?? null
  const movimientos = Object.fromEntries(areas.map((a) => [a.area, referencia?.[a.area] ? referencia[a.area] - a.posicion : 0]))
  const guardar = cambio ? { anterior: actual, actual: ahora } : guardado
  return { movimientos, guardar }
}
