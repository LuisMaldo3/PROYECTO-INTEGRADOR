import { test } from 'node:test'
import assert from 'node:assert/strict'
import { leerEstadoDepartamento } from './miDepartamentoService.js'

test('sin departamento: se pide y trae las cinco opciones', () => {
  const e = leerEstadoDepartamento({ requerido: true, departamento: null, opciones: [{ id: 'td' }, { id: 'mecanica' }] })
  assert.equal(e.requerido, true)
  assert.equal(e.departamento, null)
  assert.deepEqual(e.opciones.map((o) => o.id), ['td', 'mecanica'])
})

test('con departamento no se pide', () => {
  const e = leerEstadoDepartamento({ requerido: false, departamento: { id: 'td', area: 'Tecnología Digital' } })
  assert.equal(e.requerido, false)
  assert.equal(e.departamento.id, 'td')
})

test('respuesta vacía no rompe', () => {
  assert.deepEqual(leerEstadoDepartamento(null), { requerido: false, departamento: null, opciones: [] })
})
