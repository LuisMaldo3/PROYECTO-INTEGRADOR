import test from 'node:test'
import assert from 'node:assert/strict'
import { dividirLlaves, podioTorneo, avanceTorneo } from './torneos.js'

const p = (id, ronda, posicion, extra = {}) => ({ id, ronda, posicion, nombreRonda: ['', 'Cuartos de final', 'Semifinales', 'Final'][ronda], ...extra })

test('reparte las llaves en dos mitades con la final y el tercer puesto al centro', () => {
  const partidos = [p('c1', 1, 1), p('c2', 1, 2), p('c3', 1, 3), p('c4', 1, 4), p('s1', 2, 1), p('s2', 2, 2), p('f', 3, 1), p('t', 3, 2, { tercerPuesto: true })]
  const ll = dividirLlaves(partidos)
  assert.deepEqual(ll.izquierda.map((r) => r.partidos.map((x) => x.id)), [['c1', 'c2'], ['s1']])
  assert.deepEqual(ll.derecha.map((r) => r.partidos.map((x) => x.id)), [['c3', 'c4'], ['s2']])
  assert.equal(ll.final.id, 'f')
  assert.equal(ll.tercero.id, 't')
  assert.equal(ll.nombreFinal, 'Final')
})

test('sin partidos devuelve llaves vacías', () => {
  assert.deepEqual(dividirLlaves([]).izquierda, [])
})

test('podio y avance del torneo', () => {
  const t = { posiciones: [{ puesto: 1, participante: { id: 'td' } }, { puesto: 2, participante: { id: 'mec' } }, { puesto: 3, participante: { id: 'dpg' } }],
    partidos: [{ estado: 'finalizado' }, { estado: 'pendiente' }, { descanso: true, estado: 'finalizado' }] }
  assert.deepEqual(podioTorneo(t).map((x) => x.id), ['td', 'mec', 'dpg'])
  assert.deepEqual(avanceTorneo(t), { jugados: 1, total: 2 })
})
