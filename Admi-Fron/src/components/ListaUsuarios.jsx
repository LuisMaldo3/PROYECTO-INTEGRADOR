import { useEffect, useMemo, useState } from 'react'
import Icono from './Iconos'
import { listarUsuarios } from '../services/usuariosService'
import { etiquetaEstado, filtrarUsuarios, inicialesDe, ordenarUsuarios, rolDestacado } from '../services/usuarios'
import { claveArea } from '../services/areas'

/** Lista de usuarios con búsqueda y filtro por rol. */
export default function ListaUsuarios({ token, seleccionadoId, onSeleccionar, onSesionExpirada, version = 0 }) {
  const [estado, setEstado] = useState({ cargando: true, error: '', usuarios: [] })
  const [texto, setTexto] = useState('')
  const [rol, setRol] = useState('')
  const [recarga, setRecarga] = useState(0)

  useEffect(() => {
    let cancelado = false
    setEstado((e) => ({ ...e, cargando: true, error: '' }))
    const temporizador = setTimeout(() => {
      listarUsuarios(token, texto)
      .then((usuarios) => {
        if (!cancelado) setEstado({ cargando: false, error: '', usuarios })
      })
      .catch((e) => {
        if (cancelado) return
        if (e.estado === 401) return onSesionExpirada(e.detalle)
        setEstado({ cargando: false, error: e.message, usuarios: [] })
      })
    }, texto.trim() ? 280 : 0)
    return () => {
      cancelado = true
      clearTimeout(temporizador)
    }
  }, [token, texto, recarga, version, onSesionExpirada])

  const visibles = useMemo(() => ordenarUsuarios(filtrarUsuarios(estado.usuarios, '', rol)), [estado.usuarios, rol])
  const conteo = useMemo(() => {
    const c = { '': estado.usuarios.length, administrador: 0, organizador: 0, usuario: 0 }
    for (const u of estado.usuarios) { const r = String(u.rol ?? '').toLowerCase(); c[r in c ? r : 'usuario'] += 1 }
    return c
  }, [estado.usuarios])

  return (
    <section className="lista">
      <header className="pagina__cabecera">
        <div>
          <h1>Usuarios</h1>
          <p>Roles, áreas y acceso de cada cuenta.</p>
        </div>
        <div className="pagina__acciones">
          <button type="button" className="boton boton--claro" onClick={() => setRecarga((n) => n + 1)}>
            <Icono nombre="actualizar" tam={18} /> Actualizar
          </button>
        </div>
      </header>

      <dl className="cifras" aria-label="Resumen de cuentas">
        <div><dt><span className="cifra__icono" data-icono="usuarios" aria-hidden="true"><Icono nombre="usuarios" tam={16} /></span>Cuentas</dt><dd>{estado.cargando ? '—' : visibles.length}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="check" aria-hidden="true"><Icono nombre="check" tam={16} /></span>Activas</dt><dd>{estado.cargando ? '—' : visibles.filter((u) => u.activo !== false).length}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="inscritos" aria-hidden="true"><Icono nombre="inscritos" tam={16} /></span>Organizadores</dt><dd>{estado.cargando ? '—' : visibles.filter((u) => u.rol === 'organizador').length}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="cerrar" aria-hidden="true"><Icono nombre="cerrar" tam={16} /></span>Inactivas</dt><dd>{estado.cargando ? '—' : visibles.filter((u) => u.activo === false).length}</dd></div>
      </dl>
      <div className="filtros" role="search" aria-label="Buscar usuarios">
        <span className="buscador">
          <Icono nombre="buscar" tam={18} />
          <input
            type="search"
            placeholder="Buscar por nombre o correo"
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
            aria-label="Buscar usuarios"
            maxLength={100}
          />
        </span>
        {texto && <button type="button" className="boton boton--claro" onClick={() => setTexto('')} aria-label="Limpiar búsqueda">Limpiar</button>}
        <div className="pestanas" role="group" aria-label="Filtrar por rol">
          {[['', 'Todos'], ['administrador', 'Administradores'], ['organizador', 'Organizadores'], ['usuario', 'Estudiantes']].map(([valor, texto]) => (
            <button key={valor} type="button" className={rol === valor ? 'pestana pestana--activa' : 'pestana'} aria-pressed={rol === valor} onClick={() => setRol(valor)}>
              {texto}<span>{conteo[valor]}</span>
            </button>
          ))}
        </div>
      </div>

      {estado.error && (
        <p className="aviso aviso--error" role="alert">
          <Icono nombre="alerta" tam={18} /> {estado.error}
        </p>
      )}

      {estado.cargando && <div className="usuarios-cargando" role="status">Cargando usuarios…</div>}

      {!estado.cargando && !estado.error && visibles.length === 0 && (
        <div className="vacio">
          <Icono nombre="usuarios" tam={40} />
          <p>No hay usuarios que coincidan.</p>
        </div>
      )}

      {!estado.cargando && visibles.length > 0 && (
        <div className="tabla-envoltura">
          <table className="tabla tabla--usuarios">
            <thead>
              <tr>
                <th>Usuario</th>
                <th>Área</th>
                <th>Estado</th>
                <th className="tabla__acciones-titulo">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {visibles.map((u) => (
                <tr
                  key={u.id}
                  className={`fila${u.id === seleccionadoId ? ' fila--activa' : ''}${u.activo === false ? ' fila--inactiva' : ''}`}
                  onClick={() => onSeleccionar(u.id)}
                  onKeyDown={(e) => { if (e.target !== e.currentTarget) return; if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); onSeleccionar(u.id) } }}
                  tabIndex={0}
                >
                  <td>
                    <span className="persona">
                      <span className={`avatar avatar--mini avatar--${String(u.rol ?? 'usuario').toLowerCase()}`} aria-hidden="true">
                        {inicialesDe(u.nombre ?? u.correo ?? '?')}
                      </span>
                      <span className="persona__datos">
                        <span className="persona__nombre"><strong>{u.nombre || 'Sin nombre'}</strong>{rolDestacado(u.rol) && <span className={`etiqueta etiqueta--${rolDestacado(u.rol).toLowerCase()}`}>{rolDestacado(u.rol)}</span>}</span>
                        <small>{u.correo}</small>
                      </span>
                    </span>
                  </td>
                  <td>
                    {u.areaVerificada && u.areaTecsup
                      ? <span className="area-celda" data-area={claveArea(u.areaTecsup)}><span className="area-celda__punto" aria-hidden="true" />{u.areaTecsup}</span>
                      : <span className="area-celda area-celda--pendiente">Sin verificar</span>}
                    {u.areaDeclarada && <span className="area-declarada" title="La eligió el estudiante al inscribirse: revísala">Por revisar</span>}
                  </td>
                  <td>
                    <span className={`punto punto--${u.activo === false ? 'off' : 'on'}`} /> {etiquetaEstado(u.activo)}
                  </td>
                  <td className="tabla__acciones-celda">
                    <button type="button" className="boton-perfil" onClick={(evento) => { evento.stopPropagation(); onSeleccionar(u.id) }} aria-label={`Ver perfil de ${u.nombre || u.correo}`}>
                      Ver perfil
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
