import { useEffect, useRef, useState } from 'react'
import Icono from './Iconos'
import ConfirmarRol from './ConfirmarRol'
import SelectorRol from './SelectorRol'
import PermisosUsuario from './PermisosUsuario'
import EstadoUsuario from './EstadoUsuario'
import { useCambioRol } from '../hooks/useCambioRol'
import { obtenerUsuario, verificarAreaTecsup } from '../services/usuariosService'
import { etiquetaEstado, inicialesDe, rolDestacado } from '../services/usuarios'
import { AREAS_TECSUP, claveArea } from '../services/areas'

/**
 * Perfil de un usuario en una sola página, por orden de importancia: quién es (nombre, correo, estado y área), luego
 * su acceso (rol, área y estado, cada uno en una fila con su explicación) y, solo para administradores, los permisos.
 */
export default function DetalleUsuario({ token, usuarioId, onCerrar, onSesionExpirada, onRolCambiado }) {
  const [estado, setEstado] = useState({ cargando: true, error: '', usuario: null })
  const [aviso, setAviso] = useState('')
  const [areaElegida, setAreaElegida] = useState('')
  const [guardandoArea, setGuardandoArea] = useState(false)
  const [errorArea, setErrorArea] = useState('')
  const tituloRef = useRef(null)

  const cambio = useCambioRol({
    token,
    usuarioId,
    onSesionExpirada,
    onCambiado: (actualizado) => {
      setEstado({ cargando: false, error: '', usuario: actualizado })
      setAviso('El rol se actualizó correctamente.')
      onRolCambiado?.()
    },
  })

  useEffect(() => {
    let cancelado = false
    setEstado({ cargando: true, error: '', usuario: null })
    setAviso('')
    setErrorArea('')
    obtenerUsuario(token, usuarioId)
      .then((usuario) => {
        if (!cancelado) { setEstado({ cargando: false, error: '', usuario }); setAreaElegida(usuario.areaTecsup || '') }
      })
      .catch((e) => {
        if (cancelado) return
        if (e.estado === 401) return onSesionExpirada(e.detalle)
        setEstado({ cargando: false, error: e.message, usuario: null })
      })
    return () => { cancelado = true }
  }, [token, usuarioId, onSesionExpirada])

  useEffect(() => {
    if (!estado.cargando) tituloRef.current?.focus()
  }, [estado.cargando])

  const { cargando, error, usuario } = estado
  const nombre = usuario?.nombre?.trim() || usuario?.correo || 'Usuario'
  const actualizar = (nuevo) => {
    setEstado({ cargando: false, error: '', usuario: nuevo })
    setAviso(nuevo.activo === false ? 'Cuenta desactivada.' : 'Cuenta activada.')
    onRolCambiado?.()
  }

  return (
    <section className="perfil" aria-label="Perfil del usuario">
      <div className="perfil__navegacion">
        <button type="button" className="perfil__volver" onClick={onCerrar}>
          <Icono nombre="flecha-izquierda" tam={18} /> Volver a usuarios
        </button>
      </div>

      {cargando && <div className="perfil__cargando" role="status">Cargando información del perfil…</div>}
      {error && <div className="perfil__error"><p className="aviso aviso--error" role="alert">{error}</p><button className="boton boton--claro" onClick={onCerrar}>Volver al listado</button></div>}

      {usuario && (
        <>
          <header className="perfil__cabecera" data-area={usuario.areaVerificada ? claveArea(usuario.areaTecsup) : undefined}>
            <div className={`perfil__avatar${usuario.areaVerificada ? ' perfil__avatar--area' : ''}`} aria-hidden="true">{inicialesDe(nombre)}</div>
            <div className="perfil__identidad">
              <div className="perfil__titulo">
                <h1 tabIndex={-1} ref={tituloRef}>{nombre}</h1>
                {rolDestacado(usuario.rol) && <span className={`etiqueta etiqueta--${rolDestacado(usuario.rol).toLowerCase()}`}>{rolDestacado(usuario.rol)}</span>}
              </div>
              <p className="perfil__correo"><Icono nombre="correo" tam={16} />{usuario.correo}</p>
              <div className="perfil__etiquetas">
                <span className={`perfil__estado ${usuario.activo === false ? 'perfil__estado--inactivo' : ''}`}><span className={`punto punto--${usuario.activo === false ? 'off' : 'on'}`} />{etiquetaEstado(usuario.activo)}</span>
                {usuario.areaVerificada && usuario.areaTecsup
                  ? <span className="area-celda"><span className="area-celda__punto" aria-hidden="true" />{usuario.areaTecsup}</span>
                  : <span className="area-celda area-celda--pendiente">Área sin verificar</span>}
                {usuario.areaDeclarada && <span className="area-declarada" title="El estudiante la eligió al entrar por primera vez (o al inscribirse en una competencia)">Elegida por el estudiante</span>}
              </div>
            </div>
          </header>

          {aviso && <p className="aviso aviso--ok perfil__aviso" role="status"><Icono nombre="check" tam={18} /> {aviso}</p>}

          <section className="perfil__tarjeta perfil__ajustes" aria-labelledby="perfil-acceso-titulo">
            <div className="perfil__tarjeta-cabecera"><div><h2 id="perfil-acceso-titulo">Acceso</h2><p>Lo que puede hacer esta cuenta en VYNK.</p></div></div>

            <div className="ajuste">
              <div className="ajuste__texto"><h3>Rol</h3><p>Estudiante, organizador o administrador. Se pide confirmación antes de cambiarlo.</p></div>
              <div className="ajuste__control"><SelectorRol rolActual={usuario.rol} deshabilitado={cambio.enviando} onElegir={cambio.pedir} etiquetaOculta /></div>
            </div>

            <form className="ajuste" onSubmit={async (e) => { e.preventDefault(); setGuardandoArea(true); setAviso(''); setErrorArea(''); try {
              const nuevo = await verificarAreaTecsup(token, usuarioId, areaElegida)
              setEstado(v => ({ ...v, usuario: nuevo })); onRolCambiado?.()
              setAviso(nuevo.areaVerificada ? `Área verificada: ${nuevo.areaTecsup}` : 'Se retiró la verificación del área.')
            } catch (error) {
              if (error.estado === 401) onSesionExpirada?.(error.detalle)
              else setErrorArea(error.detalle || error.message || 'No se pudo verificar el área.')
            } finally { setGuardandoArea(false) } }}>
              <div className="ajuste__texto"><h3><label htmlFor="area-tecsup-usuario">Área de Tecsup</label></h3><p>{usuario.areaDeclarada
                ? 'La eligió el estudiante al entrar por primera vez. Revísala: si es correcta pulsa «Confirmar»; si no, elige la suya (también se le cambia de equipo en las competencias por departamentos).'
                : 'Sus puntos en competencias suman a esta área. Sin área verificada no suma.'}</p></div>
              <div className="ajuste__control ajuste__control--fila">
                <select id="area-tecsup-usuario" value={areaElegida} onChange={e => setAreaElegida(e.target.value)} disabled={guardandoArea}>
                  <option value="">Sin área verificada</option>
                  {AREAS_TECSUP.map(area => <option key={area} value={area}>{area}</option>)}
                </select>
                <button type="submit" className="boton" disabled={guardandoArea || (!usuario.areaDeclarada && areaElegida === (usuario.areaTecsup || ''))}>{guardandoArea ? 'Guardando…' : usuario.areaDeclarada && areaElegida === (usuario.areaTecsup || '') ? 'Confirmar' : 'Guardar'}</button>
              </div>
              {errorArea && <p className="aviso aviso--error ajuste__error" role="alert">{errorArea}</p>}
            </form>

            <div className="ajuste">
              <div className="ajuste__texto"><h3>Estado de la cuenta</h3><p>Una cuenta desactivada no puede iniciar sesión en la web ni en la app.</p></div>
              <div className="ajuste__control"><EstadoUsuario token={token} usuario={usuario} onSesionExpirada={onSesionExpirada} onActualizado={actualizar} compacto /></div>
            </div>
          </section>

          {String(usuario.rol ?? '').trim().toLowerCase() === 'administrador' && (
            <section className="perfil__tarjeta perfil__tarjeta--permisos">
              <PermisosUsuario token={token} usuario={usuario} onSesionExpirada={onSesionExpirada} onAviso={setAviso} />
            </section>
          )}

          <p className="perfil__meta">
            El nombre y el correo vienen de la cuenta institucional y no se editan aquí · ID <span className="mono">{usuario.id}</span>
          </p>

          {cambio.pendiente && (
            <ConfirmarRol usuario={usuario} rolNuevo={cambio.pendiente} enviando={cambio.enviando} error={cambio.error} onConfirmar={cambio.confirmar} onCancelar={cambio.cancelar} />
          )}
        </>
      )}
    </section>
  )
}
