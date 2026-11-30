import { useEffect, useState } from 'react'
import Escudo from './Escudo'
import { departamentoPorId } from '../services/departamentos'
import { elegirMiDepartamento } from '../services/miDepartamentoService.js'

const corto = (d) => departamentoPorId(d.id)?.nombre ?? d.nombre
const hex = (d) => departamentoPorId(d.id)?.hex ?? '#1557d0'

const ICONOS = {
  equipo: 'M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z',
  copa: 'M19 5h-2V3H7v2H5c-1.1 0-2 .9-2 2v1c0 2.55 1.92 4.63 4.39 4.94.63 1.5 1.98 2.63 3.61 2.96V19H7v2h10v-2h-4v-3.1c1.63-.33 2.98-1.46 3.61-2.96C19.08 12.63 21 10.55 21 8V7c0-1.1-.9-2-2-2zM5 8V7h2v3.82C5.84 10.4 5 9.3 5 8zm14 0c0 1.3-.84 2.4-2 2.82V7h2v1z',
  candado: 'M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z',
  check: 'M9 16.2 4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4z',
}
const Icono = ({ d, tam = 18 }) => <svg viewBox="0 0 24 24" width={tam} height={tam} aria-hidden="true"><path fill="currentColor" d={ICONOS[d]} /></svg>

/**
 * Paso obligatorio del primer ingreso (no se puede omitir): el estudiante elige su departamento.
 * Con él se inscribe solo en el equipo de su departamento y suma puntos para él. Se elige una vez.
 */
export default function ElegirDepartamento({ token, opciones, onListo, onSesionExpirada }) {
  const [elegido, setElegido] = useState(null)
  const [confirmando, setConfirmando] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!confirmando) return undefined
    const alTeclear = (e) => { if (e.key === 'Escape' && !guardando) setConfirmando(false) }
    window.addEventListener('keydown', alTeclear)
    return () => window.removeEventListener('keydown', alTeclear)
  }, [confirmando, guardando])

  async function confirmar() {
    setGuardando(true)
    setError('')
    try {
      await elegirMiDepartamento(token, elegido.id)
      onListo()
    } catch (e) {
      if (e.estado === 401) return onSesionExpirada?.()
      if (e.estado === 409) return onListo() // ya tenía uno registrado (por ejemplo, desde la app)
      setError(e.message)
      setConfirmando(false)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <section className="elegir-dep" aria-labelledby="elegir-dep-titulo">
      <header className="elegir-dep__cabecera">
        <p className="elegir-dep__paso">Paso obligatorio</p>
        <h1 id="elegir-dep-titulo">¿De qué departamento eres?</h1>
        <p>Te inscribes solo en su equipo y tus puntos suman para él en T&amp;C Arena.</p>
      </header>

      <div className="elegir-dep__cuerpo">
        <div className="elegir-dep__lista" role="radiogroup" aria-label="Departamentos">
          {opciones.map((d) => {
            const activo = elegido?.id === d.id
            return (
              <button key={d.id} type="button" role="radio" aria-checked={activo} style={{ '--dep': hex(d) }}
                className={`elegir-dep__opcion${activo ? ' is-activo' : ''}`}
                onClick={() => { setElegido(d); setError('') }}>
                {activo && <span className="elegir-dep__check"><Icono d="check" tam={14} /></span>}
                <Escudo id={d.id} tam={56} decorativo />
                <strong>{corto(d)}</strong>
                <small>{d.area}</small>
              </button>
            )
          })}
        </div>
        <p className="elegir-dep__candado"><Icono d="candado" tam={16} />Se elige una sola vez. Solo el administrador lo cambia.</p>
        {error && <p className="elegir-dep__error" role="alert">{error}</p>}
        <button type="button" className="boton-primario elegir-dep__continuar" disabled={!elegido || guardando} onClick={() => setConfirmando(true)}>
          {elegido ? `Continuar como ${corto(elegido)}` : 'Elige tu departamento'}
        </button>
      </div>

      {confirmando && elegido && (
        <div className="elegir-dep__fondo" onClick={() => !guardando && setConfirmando(false)}>
          <div className="elegir-dep__hoja" role="dialog" aria-modal="true" aria-labelledby="elegir-dep-confirmar"
            style={{ '--dep': hex(elegido) }} onClick={(e) => e.stopPropagation()}>
            <span className="elegir-dep__halo"><Escudo id={elegido.id} tam={66} decorativo /></span>
            <h2 id="elegir-dep-confirmar">Te unes a {elegido.area}</h2>
            <p className="elegir-dep__sub">Revisa que sea tu departamento.</p>
            <ul>
              <li><span><Icono d="equipo" /></span><div><strong>Inscripción automática</strong>Entras directo al equipo de {corto(elegido)} en cada competencia.</div></li>
              <li><span><Icono d="copa" /></span><div><strong>Tus puntos suman para {corto(elegido)}</strong>En la tabla de T&amp;C Arena.</div></li>
              <li><span><Icono d="candado" /></span><div><strong>No podrás cambiarlo tú</strong>Si te equivocas, pídelo al administrador.</div></li>
            </ul>
            <div className="elegir-dep__acciones">
              <button type="button" className="boton-secundario" onClick={() => setConfirmando(false)} disabled={guardando}>Cambiar</button>
              <button type="button" className="boton-primario" onClick={confirmar} disabled={guardando} autoFocus>{guardando ? 'Guardando…' : 'Confirmar'}</button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
