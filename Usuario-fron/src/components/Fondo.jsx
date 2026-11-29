import campus from '../assets/campus.webp'
import { Logo } from './Logo'
import { AREAS_TECSUP, claveArea } from '../services/areas'

const ANIO = new Date().getFullYear()

const icono = { viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true }
const BENEFICIOS = [
  { titulo: 'Inscríbete en segundos', texto: 'Talleres, charlas y competencias del campus en un solo catálogo.', svg: <svg {...icono}><path d="M9 11l3 3 8-8" /><path d="M20 12v6a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h9" /></svg> },
  { titulo: 'Tu semana sin cruces', texto: 'Arma tu agenda con tu horario de clases y sugerencias con IA.', svg: <svg {...icono}><rect x="3" y="5" width="18" height="16" rx="2" /><path d="M3 10h18M8 3v4M16 3v4" /></svg> },
  { titulo: 'Sigue la T&C Week', texto: 'Resultados y clasificación de las cinco áreas en tiempo real.', svg: <svg {...icono}><path d="M8 4h8v5a4 4 0 0 1-8 0zM8 6H4v2a4 4 0 0 0 4 4M16 6h4v2a4 4 0 0 1-4 4M12 13v4M8 20h8" /></svg> },
]

/** Pantalla de acceso: foto del campus de fondo, la propuesta de VYNK a la izquierda y el formulario en una tarjeta. */
export function Fondo({ children }) {
  return (
    <div className="ingreso" style={{ '--foto-campus': `url(${campus})` }}>
      <section className="ingreso__intro" aria-label="VYNK, actividades de Tecsup">
        <div className="ingreso__marca"><Logo /><span>Tecsup</span></div>
        <div className="ingreso__mensaje">
          <h2>La vida del campus, organizada.</h2>
          <p>Actividades, competencias y avisos de Tecsup en un solo lugar.</p>
        </div>
        <ul className="ingreso__beneficios">
          {BENEFICIOS.map(b => (
            <li key={b.titulo}>
              <span className="ingreso__beneficio-icono">{b.svg}</span>
              <span><strong>{b.titulo}</strong><small>{b.texto}</small></span>
            </li>
          ))}
        </ul>
        <ul className="ingreso__areas" aria-label="Áreas de Tecsup">
          {AREAS_TECSUP.map(area => <li key={area} data-area={claveArea(area)}>{area}</li>)}
        </ul>
      </section>

      <div className="ingreso__lado">
        <div className="ingreso__tarjeta">
          <div className="ingreso__tarjeta-marca"><Logo /><span>Tecsup</span></div>
          <main className="vynk-sheet-body">{children}</main>
        </div>
        <footer className="ingreso__pie">© {ANIO} VYNK · Tecsup</footer>
      </div>
    </div>
  )
}
