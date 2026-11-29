/**
 * Menú lateral del panel, ordenado por prioridad (lo que más se usa, arriba).
 * Para agregar una pantalla nueva, súmala a OPCIONES con su grupo.
 */
export const GRUPOS = [
  { id: 'principal', titulo: 'Principal' },
  { id: 'competencias', titulo: 'Competencias' },
  { id: 'reportes', titulo: 'Reportes' },
  { id: 'sistema', titulo: 'Configuración' },
]

export const OPCIONES = [
  { id: 'usuarios', titulo: 'Usuarios', icono: 'usuarios', grupo: 'principal', color: '#3b82f6' },
  { id: 'actividades', titulo: 'Actividades', icono: 'calendario', grupo: 'principal', color: '#10b981' },
  { id: 'inscritos', titulo: 'Inscritos', icono: 'inscritos', grupo: 'principal', color: '#06b6d4' },
  { id: 'avisos', titulo: 'Avisos', icono: 'megafono', grupo: 'principal', color: '#f59e0b' },
  { id: 'reemplazos', titulo: 'Reemplazos y cupos', icono: 'intercambio', grupo: 'principal', color: '#8b5cf6' },
  { id: 'arena', titulo: 'T&C Arena', icono: 'balon', grupo: 'competencias', color: '#ef4444' },
  { id: 'puntajes', titulo: 'Gymkanas y concursos', icono: 'tabla', grupo: 'competencias', color: '#f97316' },
  { id: 'clasificacion', titulo: 'Clasificación', icono: 'trofeo', grupo: 'competencias', color: '#eab308' },
  { id: 'resumen', titulo: 'Resumen del evento', icono: 'documento', grupo: 'reportes', color: '#6366f1' },
  { id: 'demanda', titulo: 'Demanda', icono: 'tendencia', grupo: 'reportes', color: '#14b8a6' },
  { id: 'intereses', titulo: 'Intereses', icono: 'corazon', grupo: 'reportes', color: '#ec4899' },
  { id: 'comparacion', titulo: 'Comparación', icono: 'balanza', grupo: 'reportes', color: '#0ea5e9' },
  { id: 'ia', titulo: 'Inteligencia artificial', icono: 'chispa', grupo: 'sistema', color: '#a855f7' },
]

/** Pantalla que se abre al entrar al panel. */
export const VISTA_INICIAL = OPCIONES[0].id

/** { opcion, grupo } de una vista, para la barra superior. */
export function ubicarVista(id) {
  const opcion = OPCIONES.find((op) => op.id === id) ?? OPCIONES[0]
  return { opcion, grupo: GRUPOS.find((g) => g.id === opcion.grupo) }
}
