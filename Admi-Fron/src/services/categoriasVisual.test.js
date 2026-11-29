import test from 'node:test'
import assert from 'node:assert/strict'
import { visualCategoria } from './categoriasVisual.js'

test('cada categoría conocida tiene su color y las nuevas reciben uno de respaldo', () => {
  assert.equal(visualCategoria('deportes').color, '#16a34a')
  assert.match(visualCategoria('nueva', 1).color, /^#/)
  assert.equal(visualCategoria('nueva', 1).icono, 'calendario')
})
