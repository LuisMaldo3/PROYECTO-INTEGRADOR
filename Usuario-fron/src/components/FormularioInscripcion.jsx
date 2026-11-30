import { useEffect, useState } from 'react'
import { hoyISO } from '../services/presentacion'
import { cancelarInscripcion, inscribirme, verMiInscripcion } from '../services/inscripcionesService'
import Escudo from './Escudo'
import { departamentoPorId } from '../services/departamentos'

/** Tarjeta del equipo: en las competencias por equipos, cada departamento de Tecsup es un equipo (franja con su color). */
function EquipoDepartamento({ departamento, nombre, detalle }) {
  const dep = departamentoPorId(departamento)
  if (!dep) return (
    <div className="inscripcion-equipo">
      <span className="inscripcion-equipo__vacio" aria-hidden="true">?</span>
      <div>
        <small>Equipo por asignar</small>
        <strong>{nombre || 'Sin departamento todavía'}</strong>
        {detalle && <p>{detalle}</p>}
      </div>
    </div>
  )
  return (
    <div className="equipo-dep" style={{ '--dep': dep.hex }}>
      <div className="equipo-dep__franja">
        <span className="equipo-dep__escudo"><Escudo id={dep.id} tam={46} decorativo /></span>
        <div>
          <small>Tu equipo</small>
          <strong>{dep.area}</strong>
          <span>Compites por tu departamento</span>
        </div>
      </div>
      {detalle && <p className="equipo-dep__nota"><svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>{detalle}</p>}
    </div>
  )
}

/** Respuesta de «mi inscripción» → estado de pantalla (incluye el equipo previsto antes de inscribirse). */
const leer = (r) => ({
  inscrito: Boolean(r.inscrito),
  detalle: r.detalle || null,
  previsto: r.inscrito ? null : { departamento: r.departamento || null, departamentoNombre: r.departamentoNombre || null },
  // Sin área registrada: el servidor manda los cinco departamentos para que el estudiante elija el suyo.
  opciones: !r.inscrito && r.eligeDepartamento && Array.isArray(r.departamentos) ? r.departamentos : [],
})

/** Los cinco departamentos como tarjetas con escudo: el estudiante toca el suyo y entra a ese equipo al inscribirse. */
function ElegirDepartamento({ opciones, elegido, onElegir, deshabilitado }) {
  return (
    <fieldset className="inscripcion-deptos" disabled={deshabilitado}>
      <legend><strong>¿De qué departamento eres?</strong><small>Te unirás a su equipo al inscribirte. Elige el de tu carrera.</small></legend>
      <div className="inscripcion-deptos__lista" role="radiogroup">
        {opciones.map(o => (
          <label key={o.id} className={`inscripcion-depto${elegido === o.id ? ' is-elegido' : ''}`}>
            <input type="radio" name="departamento" value={o.id} checked={elegido === o.id} onChange={() => onElegir(o.id)} />
            <Escudo id={o.id} tam={32} decorativo />
            <span><strong>{o.nombre}</strong><small>{o.area}</small></span>
          </label>
        ))}
      </div>
    </fieldset>
  )
}

/**
 * Inscripción: solo se confirma cuando responde el servidor.
 * Competencias por equipos: el equipo es el departamento del estudiante (según su área de Tecsup); no hay que crear
 * equipos ni compartir códigos. Si aún no tiene área, elige uno de los cinco departamentos y entra a ese equipo al
 * momento. Si hace falta, el organizador de su departamento lo mueve o lo quita.
 */
export function FormularioInscripcion({ actividad }) {
  const [estado, setEstado] = useState({ cargando: true, inscrito: false, detalle: null, previsto: null, error: '', aviso: '' })
  const [procesando, setProcesando] = useState(false)
  const [departamento, setDepartamento] = useState('')
  const esEquipo = actividad.tipoActividad === 'competencia' && actividad.modalidad === 'equipos'
  const agotado = Number(actividad.cuposDisponibles) === 0 && actividad.cuposDisponibles != null
  const inscripcionCerrada = actividad.estado === 'cancelada' || (actividad.fecha && actividad.fecha < hoyISO())

  const faltaElegir = esEquipo && !estado.inscrito && !estado.previsto?.departamento && (estado.opciones || []).length > 0
  const faltaDepartamento = faltaElegir && !departamento
  const nombreElegido = (estado.opciones || []).find(o => o.id === departamento)?.nombre || ''

  useEffect(() => {
    const ctrl = new AbortController()
    setEstado({ cargando: true, inscrito: false, detalle: null, previsto: null, error: '', aviso: '' })
    verMiInscripcion(actividad.id, ctrl.signal)
      .then(r => { if (!ctrl.signal.aborted) setEstado({ cargando: false, ...leer(r), error: '', aviso: '' }) })
      .catch(e => { if (!ctrl.signal.aborted) setEstado(s => ({ ...s, cargando: false, error: e.message })) })
    return () => ctrl.abort()
  }, [actividad.id])

  async function ejecutar(accion, tipo) {
    setProcesando(true); setEstado(s => ({ ...s, error: '', aviso: '' }))
    try {
      await accion()
      const actual = await verMiInscripcion(actividad.id)
      setEstado(s => ({ ...s, ...leer(actual), error: '',
        aviso: tipo === 'cancelar' ? 'Tu inscripción se canceló correctamente.' : 'Inscripción confirmada. Ya puedes verla en Mi agenda.' }))
    } catch (e) { setEstado(s => ({ ...s, error: e.message })) }
    finally { setProcesando(false) }
  }

  const d = estado.detalle
  const companeros = Number(d?.companeros ?? 0)
  return <section className="vynk-detalle__registro" id="inscripcion" aria-labelledby="vynk-inscripcion-title">
    <div className="vynk-detalle__registro-head">
      <h2 id="vynk-inscripcion-title">{estado.inscrito ? 'Ya estás inscrito' : 'Inscripción'}</h2>
      {esEquipo && !estado.inscrito && !inscripcionCerrada && <p>Compites por tu departamento. Solo confirma tu inscripción.</p>}
    </div>

    {estado.cargando ? <p role="status" className="vynk-up-message">Comprobando tu inscripción…</p>

      : estado.inscrito ? <div className="vynk-detalle__registrado">
          {esEquipo
            ? <EquipoDepartamento departamento={d?.departamento} nombre={d?.departamentoNombre}
                detalle={d?.departamento
                  ? (companeros === 0 ? 'Eres el primer inscrito de tu departamento.' : `${companeros} ${companeros === 1 ? 'compañero inscrito' : 'compañeros inscritos'} en tu equipo.`)
                  : 'Tu inscripción está confirmada; el organizador revisará tu departamento.'} />
            : <><strong>Inscripción confirmada</strong><p>La verás en tu agenda.</p></>}
          <div className="vynk-detalle__registro-actions"><a className="vynk-up-btn vynk-up-btn--primary" href="#/agenda">Ir a mi agenda</a>
            <button type="button" className="vynk-up-btn vynk-up-btn--outline" disabled={procesando}
              onClick={() => { if (window.confirm('¿Seguro que deseas cancelar tu inscripción?')) ejecutar(() => cancelarInscripcion(actividad.id), 'cancelar') }}>Cancelar inscripción</button></div>
        </div>

      : inscripcionCerrada ? <div className="inscripcion-cerrada" role="status">
          <strong>Inscripciones cerradas</strong>
          <p>{actividad.estado === 'cancelada' ? 'Esta actividad fue cancelada.' : 'La fecha de esta actividad ya pasó.'}</p>
        </div>

      : <div className="vynk-detalle__registro-form">
          {esEquipo && (estado.previsto?.departamento
            ? <EquipoDepartamento departamento={estado.previsto.departamento} nombre={estado.previsto.departamentoNombre} detalle="No tienes que elegir nada: ya sabemos tu departamento." />
            : (estado.opciones || []).length > 0
              ? <ElegirDepartamento opciones={estado.opciones} elegido={departamento} onElegir={setDepartamento} deshabilitado={procesando} />
              : <EquipoDepartamento detalle="Elige tu departamento al inscribirte." />)}
          <button type="button" className="vynk-up-btn vynk-up-btn--primary vynk-up-btn--full" disabled={procesando || agotado || faltaDepartamento}
            onClick={() => ejecutar(() => inscribirme(actividad.id, '', faltaElegir ? departamento : ''), 'inscribir')}>
            {procesando ? 'Procesando tu inscripción…' : agotado ? 'Cupos agotados'
              : faltaDepartamento ? 'Elige tu departamento' : faltaElegir ? `Unirme al equipo ${nombreElegido}` : esEquipo && estado.previsto?.departamento ? `Unirme a ${departamentoPorId(estado.previsto.departamento)?.nombre ?? 'mi equipo'}` : 'Inscribirme'}
          </button>
        </div>}

    {estado.error && <p role="alert" className="vynk-up-message vynk-up-message--error">{estado.error}</p>}
    {estado.aviso && <p role="status" className="vynk-up-message vynk-up-message--ok">{estado.aviso}</p>}
  </section>
}
