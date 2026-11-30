import { API_URL } from '../config.js'
import { leerJson } from './leerJson.js'

export class ErrorDepartamento extends Error {
  constructor(mensaje, estado) {
    super(mensaje)
    this.estado = estado
  }
}

/** Lógica pura (probada): normaliza la respuesta de /api/mi-departamento. */
export function leerEstadoDepartamento(datos) {
  const dep = datos?.departamento && datos.departamento.id ? datos.departamento : null
  return {
    requerido: datos?.requerido === true,
    departamento: dep,
    opciones: Array.isArray(datos?.opciones) ? datos.opciones.filter((o) => o && o.id) : [],
  }
}

async function pedir(token, { metodo = 'GET', cuerpo, signal } = {}) {
  let respuesta
  try {
    respuesta = await fetch(`${API_URL}/api/mi-departamento`, {
      method: metodo,
      headers: { Authorization: `Bearer ${token}`, ...(cuerpo ? { 'Content-Type': 'application/json' } : {}) },
      body: cuerpo ? JSON.stringify(cuerpo) : undefined,
      signal,
    })
  } catch (error) {
    if (signal?.aborted) throw error
    throw new ErrorDepartamento('No se pudo conectar con el servidor. Revisa tu conexión.', 0)
  }
  const datos = await leerJson(respuesta)
  if (!respuesta.ok) {
    const mensaje = respuesta.status === 401
      ? 'Tu sesión expiró. Vuelve a iniciar sesión.'
      : (datos?.mensaje ?? 'No se pudo guardar tu departamento. Inténtalo nuevamente.')
    throw new ErrorDepartamento(mensaje, respuesta.status)
  }
  return leerEstadoDepartamento(datos)
}

/** GET: si debe elegirlo (estudiante sin departamento) y cuál tiene. */
export const consultarMiDepartamento = (token, signal) => pedir(token, { signal })

/** PUT: lo elige (solo la primera vez; si ya tenía uno responde 409). */
export const elegirMiDepartamento = (token, id) => pedir(token, { metodo: 'PUT', cuerpo: { departamento: id } })
