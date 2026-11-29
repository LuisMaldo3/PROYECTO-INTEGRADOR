import { useEffect, useMemo, useState } from 'react'
import { obtenerAgenda } from '../services/agendaService'
import { obtenerAgendaSugerida } from '../services/agendaSugeridaService'
import { leerSesion } from '../services/authService'
import { actividadesEnCruce } from '../services/cruces'
import { obtenerCruces } from '../services/crucesService'
import { agruparPorDia, bloqueDia, cantidad, estiloCategoria, hoyISO, nombreDia } from '../services/presentacion'
import { claveArea } from '../services/areas'
import { AvisoCruces } from './AvisoCruces'
import EstadoPantalla from './EstadoPantalla'
import Icono from './Iconos'
import HorarioLibre from './HorarioLibre'

/** Códigos internos de categoría («vynk120-cat-1», ids de Mongo): nunca se muestran. */
export const esCodigoInterno = (t) => { const v = String(t ?? '').trim(); return !v || v === 'null' || /^[0-9a-f]{24}$/.test(v) || (/^[a-z0-9_-]+$/.test(v) && /\d/.test(v)) }

/** Pestañas de la agenda, siempre de la más antigua a la más reciente: próximas (desde hoy), pasadas o todas. */
export function filtrarAgenda(lista, filtro, hoy) {
  return lista.filter((a) => a.fecha && (filtro === 'todas' || (filtro === 'pasadas' ? a.fecha < hoy : a.fecha >= hoy)))
}

function Item({ actividad: a, conflicto, sugerida = false, pasada = false }) {
  // Nunca se muestra el código interno de la categoría: si falta su nombre, se usa el tipo de actividad.
  const nombreCategoria = esCodigoInterno(a.categoria) ? '' : a.categoria
  const categoria = estiloCategoria({ nombre: nombreCategoria || (a.tipoActividad === 'competencia' ? 'Competencia' : 'Actividad') })
  const area = claveArea(a.areaTecsup)
  const cancelada = a.estado === 'cancelada'
  return (
    <li data-area={area} className={`agenda-item${conflicto ? ' agenda-item--cruce' : ''}${cancelada ? ' agenda-item--cancelada' : ''}${pasada ? ' agenda-item--pasada' : ''}`}>
      <div className="agenda-item__hora">
        <strong>{a.horaInicio || '--:--'}</strong>
        {a.horaFin && <small>hasta {a.horaFin}</small>}
      </div>
      <div className="agenda-item__cuerpo">
        <div className="agenda-item__etiquetas">
          <span className={`categoria categoria--${categoria.clase}`}>
            <Icono nombre={categoria.icono} tamano={14} />
            {categoria.nombre}
          </span>
          <span className={`estado-inscripcion${cancelada || pasada ? ' estado-inscripcion--cancelada' : ''}`}>{sugerida ? 'Sugerida' : cancelada ? 'Cancelada' : pasada ? 'Finalizada' : 'Inscrito'}</span>
          {conflicto && (
            <span className="etiqueta-cruce">
              <Icono nombre="alerta" tamano={14} /> Cruce de horario
            </span>
          )}
        </div>
        <h3>{a.nombreActividad || a.nombre || 'Actividad sin título'}</h3>
        <p className="agenda-item__lugar">
          <Icono nombre="ubicacion" tamano={16} />
          {a.ubicacion || a.ubicacionId || 'Ubicación por confirmar'}
        </p>
        {sugerida && a.motivo && <p className="agenda-sugerida__motivo" title={a.motivo}><Icono nombre="chispa" tamano={15} /><span>{a.motivo}</span></p>}
        {sugerida && a.id && <a className="vynk-up-agenda-enlace" href={`#/actividad?id=${encodeURIComponent(a.id)}`}>Ver detalles</a>}
      </div>
    </li>
  )
}

/** Agenda: las actividades en las que está inscrita la persona, por día, con los cruces de horario marcados. */
export function Agenda() {
  const [estado, setEstado] = useState({ cargando: true, error: '', actividades: [], cruces: [], errorCruces: '' })
  // Por defecto lo que viene; las pasadas tienen su propia pestaña.
  const [filtro, setFiltro] = useState('proximas')
  const [vista, setVista] = useState('inscritas')
  const [sugerida, setSugerida] = useState({ cargando: false, cargada: false, error: '', actividades: [], origen: '', aviso: '', inscripciones: [] })
  const [refrescarSugerida, setRefrescarSugerida] = useState(0)
  const [recargar, setRecargar] = useState(0)

  useEffect(() => {
    const ctrl = new AbortController()
    const token = leerSesion()?.token
    if (!token) {
      queueMicrotask(() => setEstado((e) => ({ ...e, cargando: false, error: 'Inicia sesión para consultar tu agenda.' })))
      return () => ctrl.abort()
    }
    Promise.allSettled([obtenerAgenda(token, ctrl.signal), obtenerCruces(token, ctrl.signal)]).then(([agenda, conflictos]) => {
      if (ctrl.signal.aborted) return
      if (agenda.status === 'rejected') {
        setEstado({ cargando: false, error: agenda.reason.message, actividades: [], cruces: [], errorCruces: '' })
        return
      }
      const cruces = conflictos.status === 'fulfilled' ? conflictos.value : []
      setEstado({
        cargando: false,
        error: '',
        actividades: agenda.value,
        cruces,
        errorCruces: conflictos.status === 'fulfilled' ? '' : 'No se pudo comprobar los cruces de horario.',
      })
    })
    return () => ctrl.abort()
  }, [recargar])

  useEffect(() => {
    if (vista !== 'sugerida') return undefined
    const ctrl = new AbortController()
    const token = leerSesion()?.token
    if (!token) {
      queueMicrotask(() => setSugerida((s) => ({ ...s, cargando: false, cargada: true, error: 'Inicia sesión para generar tu agenda.' })))
      return () => ctrl.abort()
    }
    // Se calcula cada vez que se abre la vista o se pulsa Actualizar.
    queueMicrotask(() => { if (!ctrl.signal.aborted) setSugerida((s) => ({ ...s, cargando: true, error: '' })) })
    obtenerAgendaSugerida(token, ctrl.signal)
      .then((datos) => { if (!ctrl.signal.aborted) setSugerida({ ...datos, cargada: true, cargando: false, error: '' }) })
      .catch((e) => { if (!ctrl.signal.aborted) setSugerida((s) => ({ ...s, cargada: true, cargando: false, error: e.message })) })
    return () => ctrl.abort()
  }, [vista, refrescarSugerida])

  const reintentar = () => {
    setEstado((e) => ({ ...e, cargando: true, error: '' }))
    setRecargar((n) => n + 1)
  }
  const { cargando, error, actividades, cruces, errorCruces } = estado

  const idsEnCruce = useMemo(() => actividadesEnCruce(cruces), [cruces])
  const hoy = hoyISO()
  const manana = (() => { const d = new Date(`${hoy}T12:00:00`); d.setDate(d.getDate() + 1); return d.toISOString().slice(0, 10) })()
  const visibles = useMemo(() => filtrarAgenda(actividades, filtro, hoy), [actividades, filtro, hoy])
  const grupos = useMemo(() => agruparPorDia(visibles), [visibles])

  if (vista === 'libres') {
    return <div className="agenda">
      <div className="agenda-vistas" role="group" aria-label="Tipo de agenda">
        <button type="button" aria-pressed="false" onClick={() => setVista('inscritas')}>Mi agenda</button>
        <button type="button" aria-pressed="false" onClick={() => setVista('sugerida')}>Agenda sugerida</button>
        <button type="button" aria-pressed="true">Mis horas libres</button>
      </div>
      <HorarioLibre />
    </div>
  }

  if (vista === 'sugerida') {
    const lista = sugerida.actividades || []
    const gruposSugeridos = agruparPorDia(lista.filter((a) => a.fecha))
    return (
      <div className="agenda">
        <div className="agenda-vistas" role="group" aria-label="Tipo de agenda">
          <button type="button" aria-pressed="false" onClick={() => setVista('inscritas')}>Mi agenda</button>
          <button type="button" aria-pressed="true">Agenda sugerida</button>
          <button type="button" aria-pressed="false" onClick={() => setVista('libres')}>Mis horas libres</button>
        </div>
        <div className="agenda-sugerida__hero">
          <div>
            <h2>Agenda sugerida</h2>
            <p>Actividades que puedes sumar sin que se crucen con tus inscripciones.</p>
          </div>
          <button type="button" className="boton-secundario" disabled={sugerida.cargando} onClick={() => setRefrescarSugerida((n) => n + 1)}>
            <Icono nombre="actualizar" tamano={16} /> Actualizar propuesta
          </button>
        </div>
        {sugerida.cargando && <div role="status" className="agenda-esqueleto">Preparando tu propuesta…</div>}
        {!sugerida.cargando && sugerida.error && <EstadoPantalla icono="alerta" tono="error" titulo="No pudimos preparar tu agenda" texto={sugerida.error} accion={<button className="boton-secundario" onClick={() => setRefrescarSugerida((n) => n + 1)}>Reintentar</button>} />}
        {!sugerida.cargando && !sugerida.error && (
          <>
            <div className="agenda-sugerida__resumen">
              <span className="agenda-sugerida__dato agenda-sugerida__dato--azul"><Icono nombre="calendario" tamano={16} /><strong>{lista.length}</strong> {lista.length === 1 ? 'actividad sugerida' : 'actividades sugeridas'}</span>
              <span className="agenda-sugerida__dato agenda-sugerida__dato--verde"><Icono nombre="check" tamano={16} /><strong>{sugerida.inscripciones.length}</strong> {sugerida.inscripciones.length === 1 ? 'inscripción tuya' : 'inscripciones tuyas'}</span>
              <span className="agenda-sugerida__dato agenda-sugerida__dato--celeste"><Icono nombre="reloj" tamano={16} />Sin cruces de horario</span>
            </div>
            {sugerida.aviso && (
              <div className={`agenda-sugerida__aviso agenda-sugerida__aviso--${sugerida.origen === 'ia' ? 'ia' : 'reglas'}`} role="status">
                <span className="agenda-sugerida__aviso-icono" aria-hidden="true"><Icono nombre={sugerida.origen === 'ia' ? 'chispa' : 'alerta'} tamano={20} /></span>
                <p><strong>{sugerida.origen === 'ia' ? 'Propuesta con IA.' : sugerida.origen === 'sin_actividades' ? 'Sin actividades compatibles.' : 'Propuesta sin IA por ahora.'}</strong> {sugerida.aviso}</p>
              </div>)}
            {lista.length === 0 && <EstadoPantalla icono="calendario" titulo="Sin sugerencias compatibles" texto="No encontramos actividades sin cruces. Vuelve a intentarlo cuando haya nuevas publicaciones." />}
            {gruposSugeridos.map((g) => (
              <section className="dia dia--agenda" key={g.fecha}>
                <div className="dia__bloque" aria-hidden="true"><strong>{bloqueDia(g.fecha)?.numero}</strong><span>{bloqueDia(g.fecha)?.mes}</span></div>
                <div className="dia__contenido"><header className="dia__cabecera"><h2>{nombreDia(g.fecha)}</h2><span>{cantidad(g.items.length, 'sugerencia', 'sugerencias')}</span></header>
                  <ul className="agenda__lista">{g.items.map((a) => <Item key={a.id} actividad={a} sugerida />)}</ul>
                </div>
              </section>
            ))}
          </>
        )}
      </div>
    )
  }

  if (error) {
    return (
      <div className="agenda">
        <div className="agenda-vistas" role="group" aria-label="Tipo de agenda">
          <button type="button" aria-pressed="true">Mi agenda</button>
          <button type="button" aria-pressed="false" onClick={() => setVista('sugerida')}>Agenda sugerida</button>
          <button type="button" aria-pressed="false" onClick={() => setVista('libres')}>Mis horas libres</button>
        </div>
      <EstadoPantalla
        icono="alerta"
        tono="error"
        titulo="No pudimos cargar tu agenda"
        texto={error}
        accion={
          <button type="button" className="boton-secundario" onClick={reintentar}>
            <Icono nombre="actualizar" tamano={16} /> Reintentar
          </button>
        }
      />
      </div>
    )
  }

  return (
    <div className="agenda">
      <div className="agenda-vistas" role="group" aria-label="Tipo de agenda">
        <button type="button" aria-pressed="true">Mi agenda</button>
        <button type="button" aria-pressed="false" onClick={() => setVista('sugerida')}>Agenda sugerida</button>
        <button type="button" aria-pressed="false" onClick={() => setVista('libres')}>Mis horas libres</button>
      </div>
      <div className="lista-barra">
        <p>{cargando ? 'Cargando tu agenda…' : cantidad(actividades.length, 'actividad inscrita', 'actividades inscritas')}</p>
        <div className="segmentos" role="group" aria-label="Filtrar la agenda">
          <button type="button" aria-pressed={filtro === 'proximas'} onClick={() => setFiltro('proximas')}>
            Próximas
          </button>
          <button type="button" aria-pressed={filtro === 'pasadas'} onClick={() => setFiltro('pasadas')}>
            Pasadas
          </button>
          <button type="button" aria-pressed={filtro === 'todas'} onClick={() => setFiltro('todas')}>
            Todas
          </button>
        </div>
      </div>

      <AvisoCruces cruces={cruces} error={errorCruces} />

      {cargando && actividades.length === 0 && <div className="agenda-esqueleto" aria-busy="true" />}

      {!cargando && visibles.length === 0 && (
        <EstadoPantalla
          icono="calendario"
          titulo="Tu agenda está vacía"
          texto={filtro === 'proximas' ? 'No tienes actividades próximas. Revisa «Pasadas» o busca algo en «Para ti».'
            : filtro === 'pasadas' ? 'Todavía no tienes actividades pasadas.' : 'Cuando te inscribas en una actividad, aparecerá aquí.'}
        />
      )}

      {grupos.map((g) => {
        const bloque = bloqueDia(g.fecha)
        return (
          <section className="dia dia--agenda" key={g.fecha ?? 'sin-fecha'}>
            {bloque && (
              <div className="dia__bloque" aria-hidden="true">
                <strong>{bloque.numero}</strong>
                <span>
                  {bloque.diaSemana} · {bloque.mes}
                </span>
              </div>
            )}
            <div className="dia__contenido">
              <header className="dia__cabecera">
                <h2>{g.fecha === hoy ? `Hoy · ${nombreDia(g.fecha)}` : g.fecha === manana ? `Mañana · ${nombreDia(g.fecha)}` : nombreDia(g.fecha)}</h2>
                <span>{cantidad(g.items.length, 'actividad', 'actividades')}</span>
              </header>
              <ul className="agenda__lista">
                {g.items.map((a) => (
                  <Item key={a.id || a.actividadId} actividad={a} conflicto={idsEnCruce.has(a.actividadId)} pasada={a.fecha < hoy} />
                ))}
              </ul>
            </div>
          </section>
        )
      })}
    </div>
  )
}
