import { useCallback, useEffect, useRef, useState } from 'react'
import { leerSesion } from '../services/authService'
import { consultarConversacion, nuevaConversacion, preguntarAsistente } from '../services/asistenteService'
import { comprobarServicios } from '../services/estadoServicio'
import { borrarHistorial, guardarHistorial, leerHistorial } from '../services/historialAsistente'
import { MensajesChat } from './MensajesChat'
import { PREGUNTAS_NATURALES } from '../services/preguntasNaturales.js'

const EJEMPLOS = [
  ...PREGUNTAS_NATURALES,
  { texto: '¿Qué actividades hay?', icono: 'calendario' },
  { texto: '¿Qué actividades hay hoy a las 15:00?', icono: 'reloj' },
  { texto: '¿Qué actividades hay mañana?', icono: 'calendario' },
  { texto: '¿A qué hora empieza una actividad?', icono: 'pregunta' },
  { texto: '¿Dónde se realizará una actividad?', icono: 'ubicacion' },
  { texto: '¿Qué requisitos tiene el taller de robótica?', icono: 'pregunta' },
]
const SUGERENCIAS_INICIO = ['¿Qué actividades hay mañana?', '¿Qué deportes hay después de las 3?', '¿Dónde se realizará una actividad?', '¿Qué requisitos tiene el taller de robótica?']

/** Iconografía propia, ligera: no requiere instalar bibliotecas. */
function Icono({ nombre, tamaño = 21 }) {
  const comun = { width: tamaño, height: tamaño, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 1.9, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true }
  switch (nombre) {
    case 'calendario': return <svg {...comun}><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4M17 3v4M3 10h18"/></svg>
    case 'ubicacion': return <svg {...comun}><path d="M20 10c0 5-8 12-8 12S4 15 4 10a8 8 0 1 1 16 0Z"/><circle cx="12" cy="10" r="2.5"/></svg>
    case 'reloj': return <svg {...comun}><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
    case 'pregunta': return <svg {...comun}><path d="M20 11.5a8.5 8.5 0 0 1-12.2 7.7L3 21l1.6-4.6A8.5 8.5 0 1 1 20 11.5Z"/><path d="M9.5 9a2.7 2.7 0 1 1 4.2 2.3c-.9.6-1.7 1.1-1.7 2.2M12 16.5h.01"/></svg>
    case 'conexion': return <svg {...comun}><path d="M2 9a15 15 0 0 1 20 0M5.5 12.5a10 10 0 0 1 13 0M9 16a5 5 0 0 1 6 0"/><circle cx="12" cy="19" r="1"/></svg>
    case 'escudo': return <svg {...comun}><path d="M12 2 20 6v6c0 5-3.4 8-8 10-4.6-2-8-5-8-10V6l8-4Z"/><path d="m8.5 12 2.3 2.3 4.7-5"/></svg>
    case 'mas': return <svg {...comun}><circle cx="12" cy="12" r="9"/><path d="M12 8v8M8 12h8"/></svg>
    case 'flecha': return <svg {...comun}><path d="m9 6 6 6-6 6"/></svg>
    default: return <svg {...comun}><path d="m12 2 2.6 7.4L22 12l-7.4 2.6L12 22l-2.6-7.4L2 12l7.4-2.6L12 2Z"/></svg>
  }
}

/** Asistente: preguntas sobre horarios, lugares, cupos y requisitos. */
export function Asistente() {
  const sesion = leerSesion()
  const correo = sesion?.usuario?.correo ?? ''
  const [mensajes, setMensajes] = useState(() => leerHistorial(correo))
  const [texto, setTexto] = useState('')
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState('')
  const [estado, setEstado] = useState('En línea')
  const [diagnostico, setDiagnostico] = useState(null)
  const [diagnosticoError, setDiagnosticoError] = useState('')
  const [verificando, setVerificando] = useState(false)
  const [reiniciando, setReiniciando] = useState(false)
  const [sincronizando, setSincronizando] = useState(true)
  const peticion = useRef(null)

  useEffect(() => {
    const controller = new AbortController()
    setMensajes(leerHistorial(correo))
    setSincronizando(true)
    const token = leerSesion()?.token
    if (correo && token) {
      consultarConversacion({ token, signal: controller.signal })
        .then(historialRemoto => {
          if (controller.signal.aborted) return
          setMensajes(historialRemoto)
          guardarHistorial(correo, historialRemoto)
        })
        .catch(e => { if (!controller.signal.aborted) setError(e.message) })
        .finally(() => { if (!controller.signal.aborted) setSincronizando(false) })
    } else setSincronizando(false)
    return () => { controller.abort(); peticion.current?.abort() }
  }, [correo])
  useEffect(() => { guardarHistorial(correo, mensajes) }, [correo, mensajes])

  const verificar = useCallback(async () => {
    const controller = new AbortController()
    setVerificando(true); setDiagnosticoError('')
    try { setDiagnostico(await comprobarServicios(leerSesion()?.token, controller.signal)) }
    catch (e) { setDiagnostico(null); setDiagnosticoError(e.message) }
    finally { setVerificando(false) }
  }, [])

  const enviar = useCallback(async (pregunta = texto) => {
    const contenido = String(pregunta).trim()
    if (!contenido || cargando || sincronizando || reiniciando) return
    const token = leerSesion()?.token
    if (!token) { setError('Inicia sesión para utilizar el asistente.'); return }
    const nuevo = { rol: 'usuario', contenido }
    const controller = new AbortController()
    peticion.current = controller
    setMensajes(prev => [...prev, nuevo])
    setTexto(''); setCargando(true); setError(''); setEstado('Consultando las actividades publicadas…')
    const reloj = setTimeout(() => controller.abort(), 28000)
    try {
      const resultado = await preguntarAsistente({ mensaje: contenido, token, signal: controller.signal })
      setMensajes(prev => [...prev, { rol: 'asistente', contenido: resultado.respuesta, origen: resultado.origen, aviso: resultado.aviso, ubicaciones: resultado.ubicaciones || [], tipoConsulta: resultado.tipoConsulta || 'general', requisitos: resultado.requisitos || [], actividades: ['momento', 'tema_horario'].includes(resultado.tipoConsulta) ? resultado.actividades || [] : [] }])
      setEstado('En línea')
    } catch (e) {
      if (controller.signal.aborted) { setError('La consulta tardó demasiado. Inténtalo otra vez en unos segundos.') }
      else setError(e.message || 'No fue posible consultar el asistente.')
      setEstado('No se pudo completar la consulta')
    } finally { clearTimeout(reloj); setCargando(false); peticion.current = null }
  }, [texto, cargando, sincronizando, reiniciando])

  const limpiar = async () => {
    const token = leerSesion()?.token
    if (!token || cargando || reiniciando || sincronizando) return
    setReiniciando(true); setError('')
    try {
      await nuevaConversacion({ token })
      borrarHistorial(correo)
      setMensajes([]); setTexto('')
      setEstado('Nueva conversación iniciada')
    } catch (e) { setError(e.message || 'No fue posible borrar el historial.') }
    finally { setReiniciando(false) }
  }
  const ocupado = cargando || sincronizando || reiniciando
  const tono = ocupado ? 'ocupado' : error ? 'error' : 'ok'
  return <section className="ia" aria-label="Asistente de horarios">
    <div className="ia-marco">
      <aside className="ia-lateral" aria-label="Preguntas sugeridas">
        <div className="ia-lateral__cab"><h3>Sugerencias</h3><p>Toca una para preguntar.</p></div>
        <ul className="ia-sugerencias">
          {EJEMPLOS.map(e => <li key={e.texto}><button type="button" onClick={() => enviar(e.texto)} disabled={ocupado}>
            <span className="ia-sugerencias__icono"><Icono nombre={e.icono} tamaño={16} /></span>
            <span>{e.texto}</span>
          </button></li>)}
        </ul>
        <div className="ia-lateral__pie">
          {import.meta.env.DEV && <div className="ia-diagnostico">
            <button type="button" onClick={verificar} disabled={verificando}><Icono nombre="conexion" tamaño={15}/>{verificando ? 'Comprobando…' : 'Comprobar conexiones'}</button>
            {diagnostico && <p role="status">{diagnostico.mongodb === 'conectado' ? 'MongoDB conectado' : 'MongoDB sin conexión'} · {diagnostico.actividadesPublicadas} actividades · Gemini {diagnostico.geminiConfigurado ? 'configurado' : 'sin configurar'}</p>}
            {diagnosticoError && <p role="alert">{diagnosticoError}</p>}
          </div>}
          <p className="ia-confianza"><Icono nombre="escudo" tamaño={16}/><span><strong>Datos oficiales</strong>Solo usa las actividades publicadas por Tecsup.</span></p>
        </div>
      </aside>
      <div className="ia-chat">
        <header className="ia-cab">
          <span className="ia-marca" aria-hidden="true"><Icono nombre="estrella" tamaño={20}/></span>
          <div className="ia-cab__texto"><h2>Asistente VYNK</h2><p className="ia-estado" data-tono={tono}><i aria-hidden="true" />{estado}</p></div>
          <button className="ia-nueva" type="button" onClick={limpiar} disabled={ocupado || mensajes.length === 0} title="Borrar la conversación en todos tus dispositivos"><Icono nombre="mas" tamaño={16}/><span>Nueva conversación</span></button>
        </header>
        <MensajesChat mensajes={mensajes} texto={texto} onTexto={setTexto} onEnviar={() => enviar()} cargando={ocupado} deshabilitado={!correo || sincronizando || reiniciando}
          sugerencias={SUGERENCIAS_INICIO} onSugerencia={enviar} error={error} onCerrarError={() => setError('')} />
      </div>
    </div>
  </section>
}
