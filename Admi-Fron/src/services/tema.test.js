import test from 'node:test'
import assert from 'node:assert/strict'
import { temaInicial } from './tema.js'

test('respeta el tema guardado por el usuario', () => {
  assert.equal(temaInicial('oscuro', false), 'oscuro')
  assert.equal(temaInicial('claro', true), 'claro')
})

test('sin elección guardada empieza en claro, aunque el sistema esté en oscuro', () => {
  assert.equal(temaInicial(null, true), 'claro')
  assert.equal(temaInicial(null, false), 'claro')
  assert.equal(temaInicial('otro', false), 'claro')
})
