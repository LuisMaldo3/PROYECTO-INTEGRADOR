import { normalizarRol, rolDestacado } from '../services/permisos'

/** Etiqueta del rol, solo para Organizador y Administrador (a un estudiante no se le muestra). */
export function RolBadge({ rol }) {
  const etiqueta = rolDestacado(rol)
  if (!etiqueta) return null
  return <span className={`rol-badge rol-${normalizarRol(rol)}`}>{etiqueta}</span>
}
