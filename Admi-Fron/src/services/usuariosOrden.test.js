import test from 'node:test'
import assert from 'node:assert/strict'
import { inicialesDe, ordenarUsuarios } from './usuarios.js'

test('ordena por importancia: administradores, organizadores, estudiantes; activos primero', () => {
  const lista = [
    { nombre: 'Zoe', rol: 'usuario' }, { nombre: 'Beto', rol: 'organizador' }, { nombre: 'Ana', rol: 'usuario', activo: false },
    { nombre: 'Mia', rol: 'administrador' }, { nombre: 'Ana', rol: 'usuario' },
  ]
  assert.deepEqual(ordenarUsuarios(lista).map((u) => `${u.nombre}-${u.rol}-${u.activo === false ? 'off' : 'on'}`),
    ['Mia-administrador-on', 'Beto-organizador-on', 'Ana-usuario-on', 'Zoe-usuario-on', 'Ana-usuario-off'])
})

test('iniciales del avatar', () => {
  assert.equal(inicialesDe('Ana Quispe'), 'AQ')
  assert.equal(inicialesDe('Mariana'), 'MA')
  assert.equal(inicialesDe(''), '?')
})
