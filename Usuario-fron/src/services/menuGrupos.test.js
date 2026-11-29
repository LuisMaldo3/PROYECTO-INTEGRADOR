import test from 'node:test'
import assert from 'node:assert/strict'
import { agruparMenu } from './menuGrupos.js'
import { pantallasDelMenu } from './permisos.js'

const p = (ruta) => ({ ruta, tituloMenu: ruta })

test('agrupa las pantallas del estudiante en secciones con nombre', () => {
  const grupos = agruparMenu(['inicio', 'actividades', 'recomendaciones', 'resultados', 'agenda', 'asistente', 'perfil'].map(p))
  assert.deepEqual(grupos.map((g) => g.titulo), ['Explorar', 'Mi semana', 'T&C Week', 'Cuenta'])
  assert.deepEqual(grupos[0].pantallas.map((x) => x.ruta), ['inicio', 'actividades', 'recomendaciones'])
})

test('no pierde ninguna pantalla: lo desconocido va a «Más»', () => {
  const grupos = agruparMenu([p('inicio'), p('nueva-pantalla')])
  assert.equal(grupos.at(-1).titulo, 'Más')
  assert.equal(grupos.flatMap((g) => g.pantallas).length, 2)
})

test('las pantallas del organizador van juntas y no quedan grupos vacíos', () => {
  const grupos = agruparMenu([p('organizador-actividades'), p('organizador-competencias'), p('perfil')])
  assert.deepEqual(grupos.map((g) => g.titulo), ['Organización', 'Cuenta'])
})

test('con el menú real de cada rol, el total de pantallas no cambia', () => {
  for (const rol of ['usuario', 'organizador', 'administrador']) {
    const menu = pantallasDelMenu(rol)
    assert.equal(agruparMenu(menu).flatMap((g) => g.pantallas).length, menu.length)
  }
})
