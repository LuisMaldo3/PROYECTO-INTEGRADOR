import test from 'node:test'
import assert from 'node:assert/strict'
import { calcularMovimientos } from './movimientos.js'

const tabla = (...orden) => orden.map((area, i) => ({ area, posicion: i + 1 }))

test('la primera vez nadie se movió', () => {
  const { movimientos } = calcularMovimientos(null, tabla('TD', 'MEC'))
  assert.deepEqual(movimientos, { TD: 0, MEC: 0 })
})

test('marca quién subió y quién bajó cuando cambia el orden', () => {
  const primero = calcularMovimientos(null, tabla('TD', 'MEC', 'DPG')).guardar
  const { movimientos, guardar } = calcularMovimientos(primero, tabla('DPG', 'TD', 'MEC'))
  assert.deepEqual(movimientos, { DPG: 2, TD: -1, MEC: -1 })
  // al volver a entrar sin cambios se siguen mostrando las flechas del último cambio
  assert.deepEqual(calcularMovimientos(guardar, tabla('DPG', 'TD', 'MEC')).movimientos, { DPG: 2, TD: -1, MEC: -1 })
})
