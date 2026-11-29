import { useCallback, useEffect, useMemo, useState } from 'react'
import { obtenerAgenda } from '../services/agendaService'
import { obtenerCatalogo } from '../services/catalogoService'
import { listarAvisosPublicos } from '../services/avisosPublicos'
import { urlImagenActividad, imagenTematicaActividad } from '../services/portadaActividad'
import { bloqueDia, nombreDia, rangoHoras, hoyISO } from '../services/presentacion'
import { claveArea } from '../services/areas'
import { obtenerSemanaEspecial } from '../services/campanas'
import { Comunicados } from './Comunicados'

const MINUTO = 60 * 1000
const ordenar = (lista) => lista.slice().sort((a, b) => `${a.fecha || ''} ${a.horaInicio || ''}`.localeCompare(`${b.fecha || ''} ${b.horaInicio || ''}`))


/** Inicio: avisos de Tecsup, agenda próxima y actividades por descubrir. */
// «24–26 nov.» en vez de «Martes 24 de noviembre al Jueves 26 de noviembre»
const rangoCorto = (inicio, fin) => {
  const f = (iso, op) => new Intl.DateTimeFormat('es-PE', { timeZone: 'UTC', ...op }).format(new Date(`${iso}T00:00:00Z`))
  if (!inicio) return ''
  if (!fin || fin === inicio) return f(inicio, { day: 'numeric', month: 'short' })
  return inicio.slice(0, 7) === fin.slice(0, 7) ? `${f(inicio, { day: 'numeric' })}–${f(fin, { day: 'numeric', month: 'short' })}` : `${f(inicio, { day: 'numeric', month: 'short' })} – ${f(fin, { day: 'numeric', month: 'short' })}`
}

export function Inicio({ token, usuario }) {
  const [estado, setEstado] = useState({ cargando: true, agenda: [], catalogo: [], agendaError: false, catalogoError: false })
  const [avisos, setAvisos] = useState({ cargando: true, lista: [], error: '' })
  const [revision, setRevision] = useState(0)
  const [imagenFallida, setImagenFallida] = useState({})
  const marcarFallida = useCallback((id) => setImagenFallida(f => f[id] ? f : { ...f, [id]: true }), [])

  useEffect(() => {
    const ctrl = new AbortController()
    Promise.allSettled([obtenerAgenda(token, ctrl.signal), obtenerCatalogo(ctrl.signal)]).then(([agenda, catalogo]) => {
      if (ctrl.signal.aborted) return
      setEstado({
        cargando: false,
        agenda: agenda.status === 'fulfilled' ? agenda.value : [],
        catalogo: catalogo.status === 'fulfilled' ? catalogo.value : [],
        agendaError: agenda.status === 'rejected',
        catalogoError: catalogo.status === 'rejected',
      })
    })
    return () => ctrl.abort()
  }, [token, revision])

  // Los avisos se vuelven a pedir cada minuto y al volver a la pestaña:
  // lo que publique administración aparece sin recargar la página.
  const cargarAvisos = useCallback((signal) => {
    listarAvisosPublicos(signal)
      .then(lista => { if (!signal?.aborted) setAvisos({ cargando: false, lista, error: '' }) })
      .catch(e => { if (!signal?.aborted) setAvisos(a => ({ ...a, cargando: false, error: e.message || 'No se pudieron cargar los avisos.' })) })
  }, [])
  useEffect(() => {
    const ctrl = new AbortController()
    cargarAvisos(ctrl.signal)
    const refrescar = () => { if (document.visibilityState === 'visible') cargarAvisos(ctrl.signal) }
    const intervalo = window.setInterval(refrescar, MINUTO)
    window.addEventListener('focus', refrescar)
    document.addEventListener('visibilitychange', refrescar)
    return () => {
      ctrl.abort()
      window.clearInterval(intervalo)
      window.removeEventListener('focus', refrescar)
      document.removeEventListener('visibilitychange', refrescar)
    }
  }, [cargarAvisos, revision])

  const hoy = hoyISO()
  const primerNombre = String(usuario?.nombre || '').trim().split(/\s+/)[0]
  const especial = useMemo(() => estado.catalogoError ? null : obtenerSemanaEspecial(estado.catalogo, hoy), [estado.catalogo, estado.catalogoError, hoy])
  const descubrir = useMemo(() => ordenar(estado.catalogo.filter(a => a.fecha && a.fecha >= hoy)).slice(0, 4), [estado.catalogo, hoy])
  const proximasTodas = useMemo(() => ordenar(estado.agenda.filter(a => a.estado !== 'cancelada' && a.fecha >= hoy)), [estado.agenda, hoy])
  const proximas = proximasTodas.slice(0, 3)
  const cifra = (valor, error) => estado.cargando || error ? '—' : valor

  return (
    <div className="inicio-panel">
      <section className="inicio-saludo">
        <div className="inicio-saludo__texto">
          <h2>{primerNombre ? `Hola, ${primerNombre}` : 'Bienvenido a VYNK'}</h2>
          <p>Esto es lo que pasa hoy en el campus.</p>
        </div>
        <dl className="inicio-saludo__cifras">
          <div><dd>{cifra(estado.agenda.length, estado.agendaError)}</dd><dt>inscripciones</dt></div>
          <div><dd>{cifra(proximasTodas.length, estado.agendaError)}</dd><dt>próximas</dt></div>
          <div><dd>{cifra(estado.catalogo.length, estado.catalogoError)}</dd><dt>publicadas</dt></div>
        </dl>
        <a href="#/actividades" className="vynk-up-btn vynk-up-btn--primary inicio-saludo__accion">Explorar actividades</a>
      </section>

      {(estado.agendaError || estado.catalogoError) && <div className="inicio-panel__error" role="alert">
        {estado.agendaError && estado.catalogoError ? 'No se pudieron cargar tu agenda ni las actividades.' : estado.agendaError ? 'No se pudo cargar tu agenda.' : 'No se pudieron cargar las actividades.'}
        <button type="button" onClick={() => { setEstado(e => ({ ...e, cargando: true })); setRevision(n => n + 1) }}>Reintentar</button>
      </div>}

      <div className="inicio-panel__columnas">
        <Comunicados lista={avisos.lista} cargando={avisos.cargando} error={avisos.error} onReintentar={() => cargarAvisos()}
          imagenFallida={imagenFallida} onImagenFallida={marcarFallida} />

        <div className="inicio-panel__lateral">
          {especial && <aside className="inicio-semana" aria-label="Semana especial">
            <div>
              <h3>T&amp;C Week</h3>
              <p>{especial.cantidad} {especial.cantidad === 1 ? 'actividad' : 'actividades'} · {rangoCorto(especial.inicio, especial.fin)}</p>
            </div>
            <a href="#/actividades">Ver competencias</a>
          </aside>}

          <section aria-labelledby="inicio-agenda">
            <div className="inicio-panel__seccion"><h2 id="inicio-agenda">Próximo en tu agenda</h2><a href="#/agenda">Ver agenda</a></div>
            {estado.cargando && <div className="inicio-panel__vacio" role="status">Cargando…</div>}
            {!estado.cargando && !estado.agendaError && proximas.length === 0 && <div className="inicio-panel__vacio">No tienes actividades próximas. <a href="#/actividades">Busca una</a>.</div>}
            {proximas.length > 0 && <ul className="inicio-lista">{proximas.map((a, i) => <li key={a.id || a.actividadId || i} data-area={claveArea(a.areaTecsup)}>
              <span className="inicio-lista__fecha">{a.fecha ? a.fecha.slice(8, 10) : '—'}<small>{bloqueDia(a.fecha)?.mes || ''}</small></span>
              <div><strong>{a.nombreActividad || a.nombre || 'Actividad'}</strong><small>{rangoHoras(a.horaInicio, a.horaFin)} · {a.ubicacion || 'Lugar por confirmar'}</small></div>
            </li>)}</ul>}
          </section>

          <section aria-labelledby="inicio-descubrir">
            <div className="inicio-panel__seccion"><h2 id="inicio-descubrir">Para descubrir</h2><a href="#/actividades">Ver todas</a></div>
            {!estado.cargando && !estado.catalogoError && descubrir.length === 0 && <div className="inicio-panel__vacio">Aún no hay nuevas actividades.</div>}
            {descubrir.length > 0 && <ul className="inicio-lista">{descubrir.map((a, i) => <li key={a.id || i} data-area={claveArea(a.areaTecsup)}>
              <a href={`#/actividad?id=${encodeURIComponent(a.id)}`}>
                <img src={urlImagenActividad(a) || imagenTematicaActividad(a)} onError={e => { e.currentTarget.onerror = null; e.currentTarget.src = imagenTematicaActividad(a) }} alt="" loading="lazy" />
                <div><strong>{a.nombre || 'Actividad'}</strong><small>{nombreDia(a.fecha)} · {rangoHoras(a.horaInicio, a.horaFin)}</small></div>
              </a>
            </li>)}</ul>}
          </section>
        </div>
      </div>
    </div>
  )
}
