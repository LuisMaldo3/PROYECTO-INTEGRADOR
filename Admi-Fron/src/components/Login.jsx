import { useState } from 'react'
import Icono from './Iconos'
import Logo from './Logo'
import BotonTema from './BotonTema'
import { AuthError, loginAdmin } from '../services/authService'

/** Año para el pie institucional (se calcula una vez al cargar). */
const ANIO = new Date().getFullYear()

const DATOS = [
  ['usuarios', 'Usuarios y roles'],
  ['calendario', 'Actividades e inscripciones'],
  ['trofeo', 'Competencias y resultados'],
]

export default function Login({ onEntrar, aviso = '' }) {
  const [correo, setCorreo] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(aviso)
  const [enviando, setEnviando] = useState(false)
  const [verClave, setVerClave] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    setError('')
    setEnviando(true)
    try {
      onEntrar(await loginAdmin(correo, password))
    } catch (e) {
      setError(e instanceof AuthError ? e.message : 'No se pudo iniciar sesión. Inténtalo nuevamente.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="login login--institucional">
      <aside className="login__campus" aria-label="Tecsup · T&C Week 2026">
        <div className="login__campus-marca">
          <Logo />
          <span className="login__separador" aria-hidden="true" />
          <span className="login__institucion">Tecsup</span>
        </div>
        <div className="login__texto">
          <p className="login__sello">T&amp;C Week 2026</p>
          <h2>Panel de administración</h2>
          <ul className="login__datos">
            {DATOS.map(([icono, texto]) => <li key={texto}><Icono nombre={icono} tam={16} />{texto}</li>)}
          </ul>
        </div>
      </aside>

      <main className="login__area">
        <header className="login__barra">
          <div className="login__marca"><Logo claro /></div>
          <BotonTema className="login__tema" />
        </header>

        <form className="login__formulario" onSubmit={enviar}>
          <div className="login__encabezado">
            <span className="login__icono" aria-hidden="true"><Icono nombre="candado" tam={20} /></span>
            <h1>Iniciar sesión</h1>
            <p className="login__sub">Ingresa con tu cuenta institucional de administrador.</p>
          </div>
          <label className="campo">Correo institucional
            <span className="entrada"><Icono nombre="correo" tam={17}/><input type="email" value={correo} onChange={(e) => setCorreo(e.target.value)} placeholder="nombre@tecsup.edu.pe" autoComplete="username" required autoFocus/></span>
          </label>
          <label className="campo">Contraseña
            <span className="entrada"><Icono nombre="candado" tam={17}/><input type={verClave ? 'text' : 'password'} value={password} onChange={(e) => setPassword(e.target.value)} placeholder="Tu contraseña" autoComplete="current-password" required/><button type="button" className="entrada__mostrar" onClick={() => setVerClave((v) => !v)} aria-label={verClave ? 'Ocultar contraseña' : 'Mostrar contraseña'}>{verClave ? 'Ocultar' : 'Mostrar'}</button></span>
          </label>
          {error && <p className="aviso aviso--error" role="alert"><Icono nombre="alerta" tam={18}/>{error}</p>}
          <button className="boton boton--grande login__entrar" type="submit" disabled={enviando}>
            {enviando ? 'Verificando…' : 'Ingresar'}
          </button>
          <p className="login__ayuda">¿No puedes ingresar? Solicita acceso al coordinador del T&amp;C Week.</p>
        </form>

        <footer className="login__pie-pagina">
          <span>© {ANIO} Tecsup · VYNK</span>
          <span><Icono nombre="candado" tam={13}/> Uso exclusivo del personal autorizado</span>
        </footer>
      </main>
    </div>
  )
}
