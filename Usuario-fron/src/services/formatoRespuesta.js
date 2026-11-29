/**
 * Convierte el texto plano del asistente en bloques que la interfaz puede dibujar.
 *
 * El servidor responde con párrafos separados por una línea en blanco. Cada
 * actividad empieza con "• Nombre" y sus datos van en líneas con sangría:
 *   • Campeonato de fútbol
 *     Fecha: 2026-11-05 · Horario: 12:37
 *     Organiza: Luz Rojas
 * Un párrafo con varias líneas "• algo" es una lista simple (requisitos, opciones).
 */
const DATO = /^([A-Za-zÁÉÍÓÚÜÑáéíóúüñ. ]{2,24}):\s+(.+)$/

function partirDatos(linea) {
  const datos = []
  const notas = []
  for (const parte of linea.split(' · ')) {
    const coincide = parte.trim().match(DATO)
    if (coincide) datos.push({ etiqueta: coincide[1].trim(), valor: coincide[2].trim() })
    else if (parte.trim()) notas.push(parte.trim())
  }
  // "Fecha: … · algo sin etiqueta" se considera una sola nota para no perder el orden.
  if (datos.length && notas.length) return { datos: [], notas: [linea.trim()] }
  return { datos, notas }
}

function bloqueActividad(lineas) {
  const titulo = lineas[0].replace(/^•\s*/, '').trim()
  const datos = []
  const notas = []
  for (const linea of lineas.slice(1)) {
    if (!linea.trim()) continue
    const parte = partirDatos(linea)
    datos.push(...parte.datos)
    notas.push(...parte.notas)
  }
  return { tipo: 'actividad', titulo, datos, notas }
}

/** @returns {Array<{tipo:'parrafo',texto:string}|{tipo:'lista',titulo:string,items:string[]}|{tipo:'actividad',titulo:string,datos:{etiqueta:string,valor:string}[],notas:string[]}>} */
export function formatearRespuesta(texto) {
  const limpio = String(texto ?? '').replace(/\r\n?/g, '\n').trim()
  if (!limpio) return []
  const bloques = []
  for (const parrafo of limpio.split(/\n[ \t]*\n/)) {
    const lineas = parrafo.split('\n').filter(l => l.trim() !== '')
    if (!lineas.length) continue
    const esVineta = l => /^\s*•/.test(l)
    const vinetas = lineas.filter(esVineta)
    const conSangria = lineas.slice(1).every(l => /^\s{2,}\S/.test(l) || DATO.test(l.trim()))
    const empiezaConVineta = esVineta(lineas[0])
    const items = empiezaConVineta ? lineas : lineas.slice(1)
    if (empiezaConVineta && vinetas.length === 1 && lineas.length > 1 && conSangria) {
      bloques.push(bloqueActividad(lineas))
    } else if (items.length > 0 && items.every(esVineta)) {
      bloques.push({ tipo: 'lista', titulo: empiezaConVineta ? '' : lineas[0].trim(), items: items.map(l => l.replace(/^\s*•\s*/, '').trim()) })
    } else {
      bloques.push({ tipo: 'parrafo', texto: lineas.map(l => l.trim()).join('\n') })
    }
  }
  return bloques
}

/** Separa **negritas** del texto sin usar HTML, para que React lo escape. */
export function segmentosEnLinea(texto) {
  return String(texto ?? '').split(/(\*\*[^*]+\*\*)/g).filter(Boolean).map(parte =>
    /^\*\*[^*]+\*\*$/.test(parte) ? { negrita: true, texto: parte.slice(2, -2) } : { negrita: false, texto: parte })
}

const MESES = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'set', 'oct', 'nov', 'dic']
const MESES_LARGOS = ['enero', 'febrero', 'marzo', 'abril', 'mayo', 'junio', 'julio', 'agosto', 'setiembre', 'octubre', 'noviembre', 'diciembre']
/** "2026-11-05" → { dia: '5', mes: 'nov', completa: '5 de noviembre de 2026' }; null si no es una fecha ISO. */
export function fechaCorta(valor) {
  const m = String(valor ?? '').trim().match(/^(\d{4})-(\d{2})-(\d{2})/)
  if (!m) return null
  const mes = Number(m[2]) - 1
  const dia = Number(m[3])
  if (mes < 0 || mes > 11 || dia < 1 || dia > 31) return null
  return { dia: String(dia), mes: MESES[mes], completa: `${dia} de ${MESES_LARGOS[mes]} de ${m[1]}` }
}
