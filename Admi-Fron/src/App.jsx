import PantallaTorneos from './components/PantallaTorneos'
import PantallaPuntajes from './components/PantallaPuntajes'
import PantallaIA from './components/PantallaIA'
import { useCallback, useEffect, useRef, useState } from 'react'
import DetalleUsuario from './components/DetalleUsuario'
import ListaUsuarios from './components/ListaUsuarios'
import Login from './components/Login'
import MenuAdmin from './components/MenuAdmin'
import { VISTA_INICIAL, ubicarVista } from './components/menuOpciones'
import Icono from './components/Iconos'
import BotonTema from './components/BotonTema'
import PaletaComandos from './components/PaletaComandos'
import { aplicarTema } from './services/tema'
import PantallaActividades from './components/PantallaActividades'
import PantallaInscritos from './components/PantallaInscritos'
import PantallaReemplazos from './components/PantallaReemplazos'
import PantallaDemanda from './components/PantallaDemanda'
import PantallaIntereses from './components/PantallaIntereses'
import PantallaResumenEvento from './components/PantallaResumenEvento'
import PantallaComparacionCategorias from './components/PantallaComparacionCategorias'
import PantallaAvisos from './components/PantallaAvisos'
import ClasificacionGeneral from './components/ClasificacionGeneral'
import { cerrarSesion, guardarSesion, leerSesion } from './services/authService'

/** Año para el pie institucional (se calcula una vez al cargar). */
const ANIO = new Date().getFullYear()

export default function App() {
  const [sesion, setSesion] = useState(() => leerSesion())
  const [vista, setVista] = useState(VISTA_INICIAL)
  const [paleta, setPaleta] = useState(false)

  // Ctrl/⌘ + K abre la paleta de comandos desde cualquier pantalla
  useEffect(() => {
    const tecla = (e) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault()
        setPaleta((v) => !v)
      }
    }
    window.addEventListener('keydown', tecla)
    return () => window.removeEventListener('keydown', tecla)
  }, [])
  const [seleccionadoId, setSeleccionadoId] = useState(null)
  const [aviso, setAviso] = useState('')
  const desplazamientoLista = useRef(0)
  const [versionLista, setVersionLista] = useState(0) // sube cuando cambia un rol: la lista se vuelve a pedir

  const abrirPerfil = (id) => {
    desplazamientoLista.current = window.scrollY
    setSeleccionadoId(id)
    window.scrollTo({ top: 0, behavior: 'instant' })
  }

  const cerrarPerfil = () => {
    setSeleccionadoId(null)
    requestAnimationFrame(() => window.scrollTo({ top: desplazamientoLista.current, behavior: 'instant' }))
  }

  const salir = useCallback(async () => {
    await cerrarSesion(sesion?.token)
    setSeleccionadoId(null)
    setSesion(null)
  }, [sesion])

  // Si el servidor responde 401 (token vencido o sesión cerrada) se vuelve al login.
  const sesionExpirada = useCallback((detalle) => {
    setAviso(
      detalle
        ? `El servidor rechazó el acceso (${detalle})`
        : 'Tu sesión expiró. Vuelve a iniciar sesión.',
    )
    cerrarSesion(null)
    setSeleccionadoId(null)
    setSesion(null)
  }, [])

  if (!sesion) {
    return (
      <Login
        aviso={aviso}
        onEntrar={(nueva) => {
          setAviso('')
          guardarSesion(nueva)
          setVista(VISTA_INICIAL)
          setSesion(nueva)
        }}
      />
    )
  }

  const { opcion, grupo } = ubicarVista(vista)
  const irA = (id) => {
    setVista(id)
    setSeleccionadoId(null)
    window.scrollTo({ top: 0 })
  }
  const nombre = (sesion.usuario?.nombre ?? sesion.usuario?.correo ?? 'Administrador').trim()
  const iniciales = nombre.split(/\s+/).slice(0, 2).map((p) => p.charAt(0).toUpperCase()).join('')

  return (
    <div className="panel">
      <a className="saltar" href="#contenido">Saltar al contenido</a>
      <MenuAdmin activa={vista} onElegir={irA} />
      {paleta && <PaletaComandos
        onCerrar={() => setPaleta(false)}
        onIr={irA}
        extras={[
          { id: 'tema', titulo: 'Cambiar modo claro / oscuro', icono: 'luna', accion: () => aplicarTema(document.documentElement.dataset.tema === 'oscuro' ? 'claro' : 'oscuro') },
          { id: 'salir', titulo: 'Cerrar sesión', icono: 'salir', accion: salir },
        ]}
      />}

      <div className="area-trabajo">
      <header className="barra-superior">
        <nav className="migas" aria-label="Ubicación">
          <span className="migas__icono" aria-hidden="true"><Icono nombre={opcion.icono} tam={15} /></span>
          <span>{grupo?.titulo}</span>
          <Icono nombre="flecha" tam={14} />
          <strong aria-current="page">{opcion.titulo}</strong>
        </nav>
        <button type="button" className="buscador-global" onClick={() => setPaleta(true)} aria-label="Buscar pantalla o acción (Ctrl + K)">
          <Icono nombre="buscar" tam={16} />
          <span>Buscar o ir a…</span>
          <kbd>Ctrl K</kbd>
        </button>
        <div className="barra-superior__usuario">
          <BotonTema />
          <span className="avatar" aria-hidden="true">{iniciales}</span>
          <span className="barra-superior__datos">
            <strong>{nombre}</strong>
            <small>{sesion.usuario?.correo}</small>
          </span>
          <button type="button" className="barra-superior__salir" onClick={salir} title="Cerrar sesión">
            <Icono nombre="salir" tam={17} /><span>Salir</span>
          </button>
        </div>
      </header>

      <main key={vista} className="contenido" id="contenido" style={{ '--grupo': `"${grupo?.titulo ?? ''}"` }}>
        {vista === 'usuarios' && (
          <div className="usuarios-vista">
            <div className="usuarios-vista__listado" hidden={Boolean(seleccionadoId)}>
              <ListaUsuarios
                token={sesion.token}
                seleccionadoId={seleccionadoId}
                onSeleccionar={abrirPerfil}
                onSesionExpirada={sesionExpirada}
                version={versionLista}
              />
            </div>
            {seleccionadoId && (
              <DetalleUsuario
                token={sesion.token}
                usuarioId={seleccionadoId}
                onCerrar={cerrarPerfil}
                onRolCambiado={() => setVersionLista((n) => n + 1)}
                onSesionExpirada={sesionExpirada}
              />
            )}
          </div>
        )}
        {vista === 'actividades' && <PantallaActividades token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'inscritos' && <PantallaInscritos token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'reemplazos' && <PantallaReemplazos token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'demanda' && <PantallaDemanda token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'intereses' && <PantallaIntereses token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'comparacion' && <PantallaComparacionCategorias token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'resumen' && <PantallaResumenEvento token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'avisos' && <PantallaAvisos token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'ia' && <PantallaIA token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'puntajes' && <PantallaPuntajes token={sesion.token} onSesionExpirada={sesionExpirada} />}
        {vista === 'arena' && <PantallaTorneos token={sesion.token} tipo="arena" onSesionExpirada={sesionExpirada} onIrA={setVista} />}
        {vista === 'clasificacion' && <ClasificacionGeneral token={sesion.token} />}
        <footer className="pie-institucional">
          <span>© {ANIO} Tecsup · VYNK</span>
          <span>Panel de administración · T&amp;C Week</span>
        </footer>
      </main>
      </div>
    </div>
  )
}
