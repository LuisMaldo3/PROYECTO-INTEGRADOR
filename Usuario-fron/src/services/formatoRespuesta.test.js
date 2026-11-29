import test from 'node:test'
import assert from 'node:assert/strict'
import { fechaCorta, formatearRespuesta, segmentosEnLinea } from './formatoRespuesta.js'

const RESPUESTA = 'Estas son las actividades del cronograma que encontré:\n\n'
  + '• Campeonato de fútbol\n  Fecha: 2026-11-05 · Horario: 12:37\n  Organiza: Luz Mishel Rojas Tuesta\n\n'
  + '• [DEMO] Feria de emprendimiento 6\n  Fecha: 2026-11-05 · Horario: 14:00 – 16:00\n  Organiza: Organizador de prueba 1\n\n'
  + 'Hay más resultados. Indica una fecha o el nombre de la actividad para precisar la búsqueda.'

test('separa la introducción, cada actividad con sus datos y el cierre', () => {
  const bloques = formatearRespuesta(RESPUESTA)
  assert.deepEqual(bloques.map(b => b.tipo), ['parrafo', 'actividad', 'actividad', 'parrafo'])
  assert.equal(bloques[1].titulo, 'Campeonato de fútbol')
  assert.deepEqual(bloques[1].datos, [
    { etiqueta: 'Fecha', valor: '2026-11-05' },
    { etiqueta: 'Horario', valor: '12:37' },
    { etiqueta: 'Organiza', valor: 'Luz Mishel Rojas Tuesta' },
  ])
  assert.equal(bloques[2].datos[1].valor, '14:00 – 16:00')
})

test('conserva como nota una línea de aviso dentro de una actividad', () => {
  const [bloque] = formatearRespuesta('• Taller\n  Lugar: Ubicación por confirmar\n  Administración aún no registró el lugar. Consulta al organizador antes de ir.')
  assert.equal(bloque.tipo, 'actividad')
  assert.deepEqual(bloque.datos, [{ etiqueta: 'Lugar', valor: 'Ubicación por confirmar' }])
  assert.equal(bloque.notas.length, 1)
})

test('convierte requisitos con viñetas en una lista con título', () => {
  const [bloque] = formatearRespuesta('Requisitos publicados para «Robótica»:\n• Laptop\n• Carné de estudiante')
  assert.deepEqual(bloque, { tipo: 'lista', titulo: 'Requisitos publicados para «Robótica»:', items: ['Laptop', 'Carné de estudiante'] })
})

test('deja el texto libre como párrafo y no falla con vacíos', () => {
  assert.deepEqual(formatearRespuesta('Hola, soy el asistente.'), [{ tipo: 'parrafo', texto: 'Hola, soy el asistente.' }])
  assert.deepEqual(formatearRespuesta(''), [])
  assert.deepEqual(formatearRespuesta(null), [])
})

test('marca las negritas sin generar HTML', () => {
  assert.deepEqual(segmentosEnLinea('Mañana hay **fútbol** a las 3'), [
    { negrita: false, texto: 'Mañana hay ' }, { negrita: true, texto: 'fútbol' }, { negrita: false, texto: ' a las 3' },
  ])
})

test('resume una fecha ISO en día y mes, y descarta lo que no lo es', () => {
  assert.deepEqual(fechaCorta('2026-11-05'), { dia: '5', mes: 'nov', completa: '5 de noviembre de 2026' })
  assert.equal(fechaCorta('Por confirmar'), null)
  assert.equal(fechaCorta('2026-13-01'), null)
})
