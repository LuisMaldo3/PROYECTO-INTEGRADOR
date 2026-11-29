import { useState } from 'react'
import { definirPassword } from '../services/authService'
import { ResumenIntereses } from './ResumenIntereses'
import { RolBadge } from './RolBadge'
import { useTema } from './useTema'

/**
 * Perfil del estudiante, ordenado como una página de ajustes: quién es (identidad), sus preferencias (intereses y
 * apariencia) y su cuenta (contraseña y sesión). Cada fila lleva su explicación a la izquierda y el control a la derecha.
 */
export function Perfil({ usuario, rol, token, onSalir }) {
  const [nueva, setNueva] = useState('')
  const [mensaje, setMensaje] = useState(null) // { tipo: 'ok' | 'error', texto }
  const [guardando, setGuardando] = useState(false)
  const [tema, cambiarTema] = useTema()

  const guardar = async (e) => {
    e.preventDefault()
    setMensaje(null)
    setGuardando(true)
    try {
      await definirPassword(token, nueva)
      setNueva('')
      setMensaje({ tipo: 'ok', texto: 'Contraseña guardada. Ya puedes entrar con tu correo y contraseña.' })
    } catch (err) {
      setMensaje({ tipo: 'error', texto: err.message })
    } finally {
      setGuardando(false)
    }
  }

  const nombre = (usuario.nombre || usuario.correo || 'Mi perfil').trim()
  const iniciales = nombre.split(/\s+/).filter(Boolean).slice(0, 2).map(parte => parte[0].toUpperCase()).join('')
  return (
    <div className="perfil-est">
      <header className="perfil-est__cabecera">
        <div className="perfil-est__avatar" aria-hidden="true">{iniciales}</div>
        <div className="perfil-est__identidad">
          <div className="perfil-est__titulo"><h1>{nombre}</h1><RolBadge rol={rol} /></div>
          <p className="perfil-est__correo">{usuario.correo}</p>
          <p className="perfil-est__nota">Cuenta institucional de Tecsup</p>
        </div>
      </header>

      <section className="perfil-est__tarjeta" aria-labelledby="perfil-preferencias">
        <h2 id="perfil-preferencias">Preferencias</h2>
        <div className="perfil-est__fila">
          <div className="perfil-est__texto"><h3>Mis intereses</h3><p>Con ellos ordenamos lo que ves en «Para ti».</p></div>
          <div className="perfil-est__control"><ResumenIntereses token={token} /></div>
        </div>
        <div className="perfil-est__fila">
          <div className="perfil-est__texto"><h3>Apariencia</h3><p>Se guarda en este navegador hasta que la cambies.</p></div>
          <div className="perfil-est__control">
            <div className="segmentos" role="group" aria-label="Apariencia">
              <button type="button" aria-pressed={tema !== 'oscuro'} onClick={() => cambiarTema('claro')}>Claro</button>
              <button type="button" aria-pressed={tema === 'oscuro'} onClick={() => cambiarTema('oscuro')}>Oscuro</button>
            </div>
          </div>
        </div>
      </section>

      <section className="perfil-est__tarjeta" aria-labelledby="perfil-seguridad">
        <h2 id="perfil-seguridad">Cuenta y seguridad</h2>
        <form className="perfil-est__fila" onSubmit={guardar}>
          <div className="perfil-est__texto"><h3><label htmlFor="nueva-password">Contraseña</label></h3><p>Opcional. Te permite entrar con tu correo sin usar Google.</p></div>
          <div className="perfil-est__control">
            <div className="perfil-est__clave">
              <input
                id="nueva-password"
                type="password"
                autoComplete="new-password"
                placeholder="Mínimo 8 caracteres"
                value={nueva}
                onChange={(e) => setNueva(e.target.value)}
                disabled={guardando}
                minLength={8}
                maxLength={64}
                required
              />
              <button type="submit" className="perfil-est__boton" disabled={guardando}>{guardando ? 'Guardando…' : 'Guardar'}</button>
            </div>
            {mensaje && (
              <p className={`perfil-est__mensaje perfil-est__mensaje--${mensaje.tipo}`} role={mensaje.tipo === 'ok' ? 'status' : 'alert'}>{mensaje.texto}</p>
            )}
          </div>
        </form>
        <div className="perfil-est__fila">
          <div className="perfil-est__texto"><h3>Sesión</h3><p>Cierra tu sesión en este dispositivo.</p></div>
          <div className="perfil-est__control"><button type="button" className="perfil-est__salir" onClick={onSalir}>Cerrar sesión</button></div>
        </div>
      </section>
    </div>
  )
}
