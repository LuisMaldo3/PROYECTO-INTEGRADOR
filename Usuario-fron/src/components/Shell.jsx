import { useEffect, useState } from 'react'
import { Logo } from './Logo'
import { Menu } from './Menu'
import { useTema } from './useTema'
import { rolDestacado } from '../services/permisos'

const nombreCorto = (usuario) => String(usuario?.nombre || usuario?.correo?.split('@')[0] || 'Mi cuenta').trim()
const iniciales = (nombre) => nombre.split(/\s+/).filter(Boolean).slice(0, 2).map(parte => parte.charAt(0).toUpperCase()).join('') || 'V'
const CLAVE_COMPACTO = 'vynk.menu-compacto'

// Pantallas cuyo contenido no trae su propio título: aquí sí se muestra uno dentro de la página.
const CON_TITULO = new Set(['organizador-competencias', 'intereses'])

const trazo = { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true }
const IconoMenu = () => <svg {...trazo}><path d="M4 7h16M4 12h16M4 17h10" /></svg>
const IconoCerrar = () => <svg {...trazo}><path d="M6 6l12 12M18 6 6 18" /></svg>
const IconoSalir = () => <svg {...trazo}><path d="M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3M10 17l5-5-5-5M15 12H4" /></svg>
const IconoLuna = () => <svg {...trazo}><path d="M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5Z" /></svg>
const IconoSol = () => <svg {...trazo}><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" /></svg>
const IconoContraer = () => <svg {...trazo}><rect x="3" y="4" width="18" height="16" rx="2" /><path d="M9 4v16M15 10l-2 2 2 2" /></svg>

const leerCompacto = () => { try { return localStorage.getItem(CLAVE_COMPACTO) === '1' } catch { return false } }

/**
 * Estructura común: menú lateral (contraíble en laptop) y contenido.
 * En tableta y celular el menú es un cajón que se desliza desde la izquierda (botón ☰).
 */
export function Shell({ usuario, rol, rutaActual, rutaPagina, titulo, descripcion, onSalir, children }) {
  const nombre = nombreCorto(usuario)
  const [abierto, setAbierto] = useState(false)
  const [compacto, setCompacto] = useState(leerCompacto)
  const [tema, cambiarTema] = useTema()

  // Se cierra al cambiar de pantalla y con Escape; mientras está abierto, la página de atrás no se desplaza.
  useEffect(() => { setAbierto(false) }, [rutaActual])
  useEffect(() => {
    if (!abierto) return undefined
    const alTeclear = (e) => { if (e.key === 'Escape') setAbierto(false) }
    document.addEventListener('keydown', alTeclear)
    document.body.classList.add('shell--sin-scroll')
    return () => {
      document.removeEventListener('keydown', alTeclear)
      document.body.classList.remove('shell--sin-scroll')
    }
  }, [abierto])
  // El nombre de la pantalla va en la pestaña del navegador, no repetido en la página.
  useEffect(() => { document.title = titulo ? `${titulo} · VYNK` : 'VYNK · Tecsup' }, [titulo])

  const alternarCompacto = () => setCompacto(v => {
    try { localStorage.setItem(CLAVE_COMPACTO, v ? '0' : '1') } catch { /* sin almacenamiento */ }
    return !v
  })
  const oscuro = tema === 'oscuro'
  const textoTema = oscuro ? 'Modo claro' : 'Modo oscuro'
  const mostrarTitulo = titulo && CON_TITULO.has(rutaPagina)
  const clases = ['shell', rutaActual === 'asistente' && 'shell--asistente', abierto && 'shell--menu-abierto', compacto && 'shell--compacto'].filter(Boolean).join(' ')

  return (
    <div className={clases} data-ruta={rutaActual}>
      <a className="shell-saltar" href="#contenido-principal">Saltar al contenido</a>
      <aside className="shell-lateral" id="menu-lateral" aria-label="Navegación">
        <div className="shell-lateral__cabecera">
          <a className="shell-marca" href="#/inicio" aria-label="VYNK, ir al inicio">
            <Logo />
            <span className="shell-marca__sede">Tecsup</span>
          </a>
          <button type="button" className="shell-lateral__cerrar" onClick={() => setAbierto(false)} aria-label="Cerrar menú"><IconoCerrar /></button>
        </div>
        <Menu rol={rol} rutaActual={rutaActual} onElegir={() => setAbierto(false)} />
        <div className="shell-lateral__pie">
          <div className="shell-herramientas">
            <button type="button" className="shell-herramienta" onClick={() => cambiarTema()} aria-label={textoTema} title={textoTema}>
              {oscuro ? <IconoSol /> : <IconoLuna />}<span>{textoTema}</span>
            </button>
            <button type="button" className="shell-herramienta shell-herramienta--contraer" onClick={alternarCompacto} aria-pressed={compacto} aria-label={compacto ? 'Expandir menú' : 'Contraer menú'} title={compacto ? 'Expandir menú' : 'Contraer menú'}>
              <IconoContraer /><span>Contraer menú</span>
            </button>
          </div>
          <div className="shell-cuenta-fila">
            <a className="shell-cuenta" href="#/perfil" onClick={() => setAbierto(false)} title={nombre}>
              <span className="shell-cuenta__avatar" aria-hidden="true">{iniciales(nombre)}</span>
              <span className="shell-cuenta__info"><strong>{nombre}</strong>{rolDestacado(rol) ? <small>{rolDestacado(rol)}</small> : <small>Ver mi perfil</small>}</span>
            </a>
            {onSalir && <button type="button" className="shell-salir" onClick={onSalir} aria-label="Cerrar sesión" title="Cerrar sesión"><IconoSalir /></button>}
          </div>
        </div>
      </aside>
      <button type="button" className="shell-velo" tabIndex={-1} aria-hidden="true" onClick={() => setAbierto(false)} />
      <div className="shell-contenido">
        <header className="barra">
          <div className="barra__in">
            <button type="button" className="shell-abrir" onClick={() => setAbierto(true)} aria-label="Abrir menú" aria-controls="menu-lateral" aria-expanded={abierto}><IconoMenu /></button>
            <a className="barra__marca" href="#/inicio" aria-label="VYNK, ir al inicio">
              <Logo />
              <span className="barra__sede">Tecsup</span>
            </a>
            <button type="button" className="barra__tema" onClick={() => cambiarTema()} aria-label={textoTema} title={textoTema}>{oscuro ? <IconoSol /> : <IconoLuna />}</button>
          </div>
        </header>
        <main className="shell-main" id="contenido-principal" tabIndex={-1}>
          {mostrarTitulo && <div className="pagina-intro"><h1>{titulo}</h1>{descripcion && <p>{descripcion}</p>}</div>}
          {children}
        </main>
      </div>
    </div>
  )
}
