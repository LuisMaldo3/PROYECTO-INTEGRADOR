/** Color e ícono de cada categoría de actividad (para gráficos y etiquetas). */
const VISUAL = {
  deportes: { color: '#16a34a', icono: 'balon' },
  conferencias: { color: '#2563eb', icono: 'documento' },
  'concursos-academicos': { color: '#dc2626', icono: 'trofeo' },
  'musica-talento': { color: '#db2777', icono: 'megafono' },
  'arte-creatividad': { color: '#ea580c', icono: 'chispa' },
  'tecnologia-videojuegos': { color: '#7c3aed', icono: 'chispa' },
  'cultura-recreacion': { color: '#0891b2', icono: 'corazon' },
  'musica-canto': { color: '#db2777', icono: 'megafono' },
  'charlas-talleres': { color: '#2563eb', icono: 'documento' },
  gymkana: { color: '#ea580c', icono: 'trofeo' },
  videojuegos: { color: '#7c3aed', icono: 'chispa' },
  'actividad-cultural': { color: '#0891b2', icono: 'corazon' },
  karaduo: { color: '#ca8a04', icono: 'usuarios' },
  'concurso-tc-week': { color: '#dc2626', icono: 'trofeo' },
}
const RESPALDO = ['#0d9488', '#4f46e5', '#be123c', '#65a30d']

export function visualCategoria(id = '', indice = 0) {
  return VISUAL[id] ?? { color: RESPALDO[indice % RESPALDO.length], icono: 'calendario' }
}
