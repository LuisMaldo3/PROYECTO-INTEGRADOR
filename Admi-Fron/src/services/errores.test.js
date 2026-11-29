import test from 'node:test'
import assert from 'node:assert/strict'
import { SIN_CONEXION, esErrorDeRed, instalarFetchAmigable, mensajeHttp, motivoHttp } from './errores.js'

test('cada código tiene un mensaje claro, sin «HTTP»', () => {
  for (const c of [0, 400, 401, 403, 404, 409, 429, 500, 502, 503, 418]) {
    assert.ok(motivoHttp(c).length > 10)
    assert.doesNotMatch(motivoHttp(c), /HTTP|\d{3}/)
  }
  assert.equal(mensajeHttp('No se pudo guardar', 404), 'No se pudo guardar. El recurso solicitado no existe o fue eliminado.')
})

test('«Failed to fetch» se convierte en un mensaje de conexión', async () => {
  const ventana = { fetch: async () => { throw new TypeError('Failed to fetch') } }
  instalarFetchAmigable(ventana)
  await assert.rejects(() => ventana.fetch('/x'), { message: SIN_CONEXION })
  assert.equal(esErrorDeRed(new TypeError('NetworkError when attempting to fetch resource.')), true)
  assert.equal(esErrorDeRed(new Error('otro')), false)
})

test('las respuestas del servidor y otros errores pasan intactos', async () => {
  const ventana = { fetch: async () => ({ ok: false, status: 500 }) }
  instalarFetchAmigable(ventana)
  assert.equal((await ventana.fetch('/x')).status, 500)
  const conAbort = { fetch: async () => { throw new DOMException('cancelado', 'AbortError') } }
  instalarFetchAmigable(conAbort)
  await assert.rejects(() => conAbort.fetch('/x'), { name: 'AbortError' })
})
