import { test } from 'node:test'
import assert from 'node:assert/strict'
import { temaInicial, temaOpuesto, leerTemaGuardado, guardarTema, aplicarTema, CLAVE_TEMA } from './tema.js'

test('la elección guardada se respeta', () => {
  assert.equal(temaInicial('claro'), 'claro')
  assert.equal(temaInicial('oscuro'), 'oscuro')
})

test('sin elección empieza en modo claro, aunque el sistema esté en oscuro', () => {
  assert.equal(temaInicial(null, true), 'claro')
  assert.equal(temaInicial(undefined), 'claro')
  assert.equal(temaInicial('azul'), 'claro')
})

test('alterna entre claro y oscuro', () => {
  assert.equal(temaOpuesto('claro'), 'oscuro')
  assert.equal(temaOpuesto('oscuro'), 'claro')
})

test('guarda y lee; si el almacenamiento falla no rompe', () => {
  const datos = {}
  const almacen = { getItem: (k) => datos[k] ?? null, setItem: (k, v) => { datos[k] = v } }
  guardarTema('oscuro', almacen)
  assert.equal(datos[CLAVE_TEMA], 'oscuro')
  assert.equal(leerTemaGuardado(almacen), 'oscuro')
  const roto = { getItem: () => { throw new Error('bloqueado') }, setItem: () => { throw new Error('bloqueado') } }
  assert.equal(leerTemaGuardado(roto), null)
  assert.doesNotThrow(() => guardarTema('claro', roto))
})

test('aplica el atributo y el color-scheme', () => {
  const raiz = { dataset: {}, style: {} }
  aplicarTema('oscuro', raiz)
  assert.equal(raiz.dataset.tema, 'oscuro')
  assert.equal(raiz.style.colorScheme, 'dark')
})
