/** Secciones del menú lateral, en el orden en que se muestran. */
const GRUPOS = [
  { titulo: 'Explorar', rutas: ['inicio', 'actividades', 'recomendaciones'] },
  { titulo: 'Mi semana', rutas: ['agenda', 'asistente'] },
  { titulo: 'T&C Week', rutas: ['resultados'] },
  { titulo: 'Organización', prefijo: 'organizador' },
  { titulo: 'Cuenta', rutas: ['perfil'] },
]

const grupoDe = (ruta) =>
  GRUPOS.findIndex((g) => (g.rutas ? g.rutas.includes(ruta) : ruta.startsWith(g.prefijo)))

/**
 * Agrupa las pantallas del menú por sección, sin perder ninguna: lo que no encaja va a «Más».
 * Lógica pura (probada): no cambia qué pantallas ve cada rol, solo cómo se ordenan.
 */
export function agruparMenu(pantallas) {
  const grupos = GRUPOS.map((g) => ({ titulo: g.titulo, pantallas: [] }))
  const otras = []
  for (const p of pantallas) {
    const i = grupoDe(p.ruta)
    if (i >= 0) grupos[i].pantallas.push(p)
    else otras.push(p)
  }
  if (otras.length) grupos.push({ titulo: 'Más', pantallas: otras })
  return grupos.filter((g) => g.pantallas.length > 0)
}
