import test from 'node:test'
import assert from 'node:assert/strict'
import { leerJson } from './leerJson.js'

const r = (cuerpo, status = 200) => new Response(cuerpo, { status })

test('lee el JSON normal', async () => {
  assert.deepEqual(await leerJson(r('{"ok":true}')), { ok: true })
})

test('respuesta vacía (204 al cerrar sesión) no lanza error', async () => {
  assert.equal(await leerJson(new Response(null, { status: 204 })), null)
  assert.equal(await leerJson(r('')), null)
})

test('HTML o texto que no es JSON devuelve el valor por defecto', async () => {
  assert.deepEqual(await leerJson(r('<html>Error</html>', 500), { porDefecto: {} }), {})
})

test('si el dato es obligatorio, el error es claro', async () => {
  await assert.rejects(() => leerJson(r(''), { obligatorio: true }), /respuesta vacía o inválida/)
})

test('acepta respuestas simuladas que solo tienen json()', async () => {
  assert.deepEqual(await leerJson({ ok: true, json: async () => ({ a: 1 }) }), { a: 1 })
  assert.equal(await leerJson({ ok: true, json: async () => { throw new SyntaxError('vacío') } }), null)
})
