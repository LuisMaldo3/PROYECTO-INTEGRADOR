import test from 'node:test'
import assert from 'node:assert/strict'
import { PRUEBA_TOTAL, aSoloTotal, cuerpoHoja, esSoloTotal } from './puntajes.js'

test('solo total: una columna «total» que se envía como una prueba', () => {
  assert.equal(esSoloTotal([PRUEBA_TOTAL]), true)
  assert.equal(esSoloTotal([{ id: 'relevos', nombre: 'Relevos' }]), false)
  const cuerpo = cuerpoHoja([PRUEBA_TOTAL], { a: { total: '85' }, b: { total: '' } }, 3)
  assert.deepEqual(cuerpo, { pruebas: [{ id: 'total', nombre: 'Puntaje total' }], puntajes: { a: { total: 85 } }, version: 3 })
})

test('pasar a solo total suma lo anotado por pruebas sin perderlo', () => {
  const pruebas = [{ id: 'sacos', nombre: 'Sacos' }, { id: 'tesoro', nombre: 'Tesoro' }]
  const r = aSoloTotal(pruebas, { a: { sacos: '10', tesoro: '5.5' }, b: { sacos: '', tesoro: '' } })
  assert.deepEqual(r.pruebas, [PRUEBA_TOTAL])
  assert.deepEqual(r.puntajes, { a: { total: '15.5' }, b: { total: '' } })
})
