import test from 'node:test'
import assert from 'node:assert/strict'
import { tiempoRelativo } from './tiempoRelativo.js'

const ahora = Date.parse('2026-11-24T12:00:00Z')

test('dice «ahora» para lo publicado hace segundos', () => {
  assert.equal(tiempoRelativo('2026-11-24T11:59:40Z', ahora), 'ahora')
})

test('usa minutos, horas y días según cuánto pasó', () => {
  assert.equal(tiempoRelativo('2026-11-24T11:55:00Z', ahora), 'hace 5 minutos')
  assert.equal(tiempoRelativo('2026-11-24T09:00:00Z', ahora), 'hace 3 horas')
  assert.equal(tiempoRelativo('2026-11-23T12:00:00Z', ahora), 'ayer')
  assert.equal(tiempoRelativo('2026-11-21T12:00:00Z', ahora), 'hace 3 días')
})

test('una fecha vacía o inválida no muestra nada', () => {
  assert.equal(tiempoRelativo('', ahora), '')
  assert.equal(tiempoRelativo('no es fecha', ahora), '')
})
