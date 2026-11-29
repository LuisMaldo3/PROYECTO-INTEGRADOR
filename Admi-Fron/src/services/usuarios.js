/** Lógica pura de la pantalla de usuarios (etiquetas, búsqueda y mensajes). */

const ETIQUETAS_ROL = {
  usuario: 'Estudiante',
  organizador: 'Organizador',
  administrador: 'Administrador',
}

export function etiquetaRol(rol) {
  const clave = typeof rol === 'string' ? rol.trim().toLowerCase() : ''
  return ETIQUETAS_ROL[clave] ?? 'Estudiante'
}

export function etiquetaEstado(activo) {
  return activo === false ? 'Inactivo' : 'Activo'
}

const sinTildes = (texto) =>
  String(texto ?? '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()

/** Filtra por texto (nombre o correo, sin importar mayúsculas ni tildes) y por rol ('' = todos). */
export function filtrarUsuarios(usuarios, texto = '', rol = '') {
  const buscado = sinTildes(texto).trim()
  return usuarios.filter((u) => {
    if (rol && etiquetaRol(u.rol) !== etiquetaRol(rol)) return false
    if (!buscado) return true
    return sinTildes(u.nombre).includes(buscado) || sinTildes(u.correo).includes(buscado)
  })
}

/** Texto que ve la persona según el estado HTTP que devolvió el servidor. */
export function mensajeDeEstado(estado, mensajeDelServidor) {
  if (estado === 401) return 'Tu sesión expiró. Vuelve a iniciar sesión.'
  if (estado === 403) return mensajeDelServidor || 'Solo los administradores pueden ver esta información.'
  if (estado === 404) return 'No se encontró el usuario.'
  return mensajeDelServidor || 'No se pudo completar la operación. Inténtalo nuevamente.'
}

const PRIORIDAD_ROL = { administrador: 0, organizador: 1 }

/** Orden por importancia: administradores, organizadores y estudiantes; dentro de cada grupo, activos primero y por nombre. */
export function ordenarUsuarios(usuarios = []) {
  const prioridad = (u) => PRIORIDAD_ROL[String(u.rol ?? '').toLowerCase()] ?? 2
  return [...usuarios].sort((a, b) =>
    prioridad(a) - prioridad(b)
    || Number(a.activo === false) - Number(b.activo === false)
    || sinTildes(a.nombre ?? a.correo ?? '').localeCompare(sinTildes(b.nombre ?? b.correo ?? ''), 'es'))
}

/** Iniciales para el avatar: «Ana Quispe» → «AQ». */
export function inicialesDe(nombre = '') {
  const partes = String(nombre).trim().split(/\s+/).filter(Boolean)
  return (partes.length > 1 ? partes[0][0] + partes[1][0] : (partes[0] ?? '?').slice(0, 2)).toUpperCase()
}

/**
 * Rol que vale la pena mostrar: solo Administrador y Organizador. A un estudiante (la gran mayoría) no se le pone
 * etiqueta, así la lista y el perfil destacan a quienes tienen permisos especiales.
 */
export function rolDestacado(rol) {
  const clave = typeof rol === 'string' ? rol.trim().toLowerCase() : ''
  return clave === 'administrador' || clave === 'organizador' ? etiquetaRol(clave) : null
}
