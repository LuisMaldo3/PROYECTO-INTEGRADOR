import { useEffect, useRef } from 'react'
import { normalizarUbicaciones, normalizarActividadesMomento, normalizarRequisitos } from '../services/asistenteService'
import { fechaCorta, formatearRespuesta, segmentosEnLinea } from '../services/formatoRespuesta'

const trazo = { fill: 'none', stroke: 'currentColor', strokeWidth: 1.9, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true }
export function IconoIA({ nombre, tamaño = 16 }) {
  const p = { ...trazo, width: tamaño, height: tamaño, viewBox: '0 0 24 24' }
  switch (nombre) {
    case 'reloj': return <svg {...p}><circle cx="12" cy="12" r="9" /><path d="M12 7v5l3 2" /></svg>
    case 'persona': return <svg {...p}><circle cx="12" cy="8" r="4" /><path d="M4 21a8 8 0 0 1 16 0" /></svg>
    case 'lugar': return <svg {...p}><path d="M20 10c0 5-8 12-8 12S4 15 4 10a8 8 0 1 1 16 0Z" /><circle cx="12" cy="10" r="2.5" /></svg>
    case 'check': return <svg {...p}><path d="m5 12.5 4.5 4.5L19 7.5" /></svg>
    case 'escudo': return <svg {...p}><path d="M12 2 20 6v6c0 5-3.4 8-8 10-4.6-2-8-5-8-10V6l8-4Z" /><path d="m8.5 12 2.3 2.3 4.7-5" /></svg>
    case 'enviar': return <svg {...p}><path d="M5 12h14M13 6l6 6-6 6" /></svg>
    case 'grupo': return <svg {...p}><circle cx="9" cy="8" r="3.5" /><path d="M2.5 20a6.5 6.5 0 0 1 13 0M16 4.5a3.5 3.5 0 0 1 0 7M21.5 20a6.5 6.5 0 0 0-4-6" /></svg>
    default: return <svg {...p}><path d="m12 3 2.2 6.3L20.5 12l-6.3 2.2L12 20.5l-2.2-6.3L3.5 12l6.3-2.2L12 3Z" /></svg>
  }
}

const ICONO_DATO = { horario: 'reloj', hora: 'reloj', organiza: 'persona', organizador: 'persona', lugar: 'lugar', sede: 'lugar', aula: 'lugar', pabellón: 'lugar', pabellon: 'lugar' }

function Texto({ children }) {
  return segmentosEnLinea(children).map((s, i) => s.negrita ? <strong key={i}>{s.texto}</strong> : <span key={i}>{s.texto}</span>)
}

/** Ficha de una actividad: la fecha a la izquierda y los datos en una línea. */
function Ficha({ titulo, fecha, datos = [], notas = [], pie, icono }) {
  const dia = fechaCorta(fecha)
  return <li className="ia-ficha">
    {dia ? <span className="ia-ficha__dia" aria-label={dia.completa}><b>{dia.dia}</b><small>{dia.mes}</small></span>
      : <span className="ia-ficha__dia ia-ficha__dia--icono" aria-hidden="true"><IconoIA nombre={icono || 'chispa'} tamaño={18} /></span>}
    <div className="ia-ficha__info">
      <strong className="ia-ficha__titulo">{titulo}</strong>
      {datos.length > 0 && <ul className="ia-ficha__datos">
        {datos.map((d, i) => <li key={i}>
          {ICONO_DATO[d.etiqueta.toLowerCase()] ? <IconoIA nombre={ICONO_DATO[d.etiqueta.toLowerCase()]} tamaño={14} /> : <span className="ia-ficha__etiqueta">{d.etiqueta}:</span>}
          <span>{d.valor}</span>
        </li>)}
      </ul>}
      {notas.map((n, i) => <p className="ia-ficha__nota" key={i}>{n}</p>)}
      {pie}
    </div>
  </li>
}

/** Ficha a partir de un bloque de texto: separa la fecha del resto de datos. */
function FichaTexto({ bloque }) {
  const fecha = bloque.datos.find(d => d.etiqueta.toLowerCase() === 'fecha')?.valor
  const datos = fechaCorta(fecha) ? bloque.datos.filter(d => d.etiqueta.toLowerCase() !== 'fecha') : bloque.datos
  return <Ficha titulo={bloque.titulo} fecha={fecha} datos={datos} notas={bloque.notas} />
}

function Contenido({ texto, ocultarFichas, ocultarListas }) {
  const bloques = formatearRespuesta(texto)
  const salida = []
  let grupo = []
  const cerrarGrupo = () => {
    if (grupo.length && !ocultarFichas) salida.push(<ul className="ia-fichas" key={`g${salida.length}`}>{grupo}</ul>)
    grupo = []
  }
  bloques.forEach((b, i) => {
    if (b.tipo === 'actividad') { grupo.push(<FichaTexto key={i} bloque={b} />); return }
    cerrarGrupo()
    if (b.tipo === 'lista') { if (!ocultarListas) salida.push(<div className="ia-lista" key={i}>
      {b.titulo && <p><Texto>{b.titulo}</Texto></p>}
      <ul>{b.items.map((item, j) => <li key={j}><IconoIA nombre="check" tamaño={15} /><span><Texto>{item}</Texto></span></li>)}</ul>
    </div>) }
    else salida.push(<p className="ia-parrafo" key={i}><Texto>{b.texto}</Texto></p>)
  })
  cerrarGrupo()
  return salida
}

function RespuestaAsistente({ mensaje }) {
  const lugares = normalizarUbicaciones(mensaje.ubicaciones)
  const momento = ['momento', 'tema_horario'].includes(mensaje.tipoConsulta) ? normalizarActividadesMomento(mensaje.actividades) : []
  const requisitos = mensaje.tipoConsulta === 'requisitos' ? normalizarRequisitos(mensaje.requisitos) : []
  return <>
    <Contenido texto={mensaje.contenido} ocultarFichas={lugares.length > 0 || momento.length > 0} ocultarListas={requisitos.length > 0} />
    {momento.length > 0 && <ul className="ia-fichas" aria-label="Actividades en el horario consultado">
      {momento.map((a, i) => <Ficha key={`${a.id}-${i}`} titulo={a.nombre} fecha={a.fecha}
        datos={[{ etiqueta: 'Horario', valor: [a.horaInicio, a.horaFin].filter(Boolean).join(' – ') }, ...(a.organizador ? [{ etiqueta: 'Organiza', valor: a.organizador }] : [])]}
        pie={<span className={`ia-chip${a.cuposDisponibles === null ? '' : a.cuposDisponibles > 0 ? ' ia-chip--ok' : ' ia-chip--lleno'}`}><IconoIA nombre="grupo" tamaño={13} />{a.cuposDisponibles === null ? 'Cupos por confirmar' : a.cuposDisponibles > 0 ? `${a.cuposDisponibles} cupos libres` : 'Sin cupos'}</span>} />)}
    </ul>}
    {lugares.length > 0 && <ul className="ia-fichas" aria-label="Ubicaciones de actividades">
      {lugares.map((l, i) => <Ficha key={`${l.actividadId}-${i}`} titulo={l.nombre || 'Actividad publicada'} fecha={l.fecha} icono="lugar"
        datos={[
          { etiqueta: 'Lugar', valor: [l.lugar, l.sede, l.pabellon, l.aula].filter(Boolean).join(' · ') },
          ...(l.horaInicio ? [{ etiqueta: 'Horario', valor: l.horaInicio }] : []),
          ...(l.direccion ? [{ etiqueta: 'Dirección', valor: l.direccion }] : []),
          ...(l.referencia ? [{ etiqueta: 'Referencia', valor: l.referencia }] : []),
        ]}
        pie={<span className={`ia-chip${l.confirmada ? ' ia-chip--ok' : ' ia-chip--aviso'}`}>{l.confirmada ? 'Lugar confirmado' : 'Lugar por confirmar'}</span>} />)}
    </ul>}
    {requisitos.length > 0 && <ul className="ia-fichas" aria-label="Requisitos de la actividad">
      {requisitos.map((r, i) => {
        const ok = r.confirmados && r.items.length > 0
        return <Ficha key={`${r.actividadId}-${i}`} titulo={r.nombre} icono="check"
          pie={<>
            {ok && <ul className="ia-ficha__requisitos">{r.items.map((x, j) => <li key={j}><IconoIA nombre="check" tamaño={14} />{x}</li>)}</ul>}
            <span className={`ia-chip${ok ? ' ia-chip--ok' : ' ia-chip--aviso'}`}>{ok ? 'Requisitos confirmados' : 'Por confirmar con el organizador'}</span>
          </>} />
      })}
    </ul>}
    {mensaje.origen && <p className="ia-fuente"><IconoIA nombre="escudo" tamaño={13} />{mensaje.aviso || 'Según el cronograma oficial'}</p>}
  </>
}

function Mensaje({ mensaje }) {
  if (mensaje.rol === 'usuario') return <div className="ia-msg ia-msg--yo"><p className="ia-burbuja">{mensaje.contenido}</p></div>
  return <div className="ia-msg ia-msg--bot">
    <span className="ia-avatar" aria-hidden="true"><IconoIA nombre="chispa" tamaño={15} /></span>
    <div className="ia-msg__cuerpo"><span className="ia-sr">Asistente:</span><RespuestaAsistente mensaje={mensaje} /></div>
  </div>
}

/** Las preguntas y respuestas son las reales del servicio; aquí solo se decide cómo se ven. */
export function MensajesChat({ mensajes, texto, onTexto, onEnviar, cargando, deshabilitado, sugerencias = [], onSugerencia, error, onCerrarError }) {
  const listaRef = useRef(null)
  const campoRef = useRef(null)
  useEffect(() => {
    const lista = listaRef.current
    if (lista) lista.scrollTo({ top: lista.scrollHeight, behavior: 'smooth' })
  }, [mensajes.length, cargando])
  useEffect(() => {
    const campo = campoRef.current
    if (!campo) return
    campo.style.height = 'auto'
    campo.style.height = `${Math.min(campo.scrollHeight, 160)}px`
  }, [texto])
  const puedeEnviar = !cargando && !deshabilitado && texto.trim()
  const enviar = (e) => { e.preventDefault(); if (puedeEnviar) onEnviar() }
  const vacio = mensajes.length === 0 && !cargando

  return <>
    <div className="ia-hilo" ref={listaRef} role="log" aria-label="Conversación con el asistente" aria-live="polite" aria-relevant="additions text">
      {vacio ? <div className="ia-bienvenida">
        <span className="ia-bienvenida__marca" aria-hidden="true"><IconoIA nombre="chispa" tamaño={26} /></span>
        <h3>¿Qué quieres saber de las actividades?</h3>
        <p>Pregunta por fechas, horarios, lugares, cupos o requisitos. Respondo solo con lo que Tecsup publicó.</p>
        {sugerencias.length > 0 && <div className="ia-bienvenida__ideas">
          {sugerencias.map(s => <button key={s} type="button" onClick={() => onSugerencia?.(s)} disabled={cargando || deshabilitado}>{s}</button>)}
        </div>}
      </div> : <div className="ia-hilo__dentro">
        {mensajes.map((m, i) => <Mensaje key={`${i}-${m.rol}`} mensaje={m} />)}
        {cargando && <div className="ia-msg ia-msg--bot">
          <span className="ia-avatar" aria-hidden="true"><IconoIA nombre="chispa" tamaño={15} /></span>
          <div className="ia-escribiendo" role="status" aria-label="El asistente está respondiendo"><i /><i /><i /></div>
        </div>}
      </div>}
    </div>
    <form className="ia-redactor" onSubmit={enviar}>
      {error && <div className="ia-error" role="alert"><span>{error}</span><button type="button" onClick={onCerrarError}>Cerrar</button></div>}
      <label htmlFor="ia-pregunta" className="ia-sr">Escribe tu pregunta</label>
      <div className="ia-redactor__campo">
        <textarea ref={campoRef} id="ia-pregunta" rows={1} maxLength={600} placeholder="Pregunta, por ejemplo: ¿a qué hora es la charla de programación?" value={texto}
          onChange={e => onTexto(e.target.value)}
          onKeyDown={e => { if (e.key === 'Enter' && !e.shiftKey && !e.nativeEvent.isComposing) { e.preventDefault(); if (puedeEnviar) onEnviar() } }}
          disabled={deshabilitado} />
        <button type="submit" className="ia-enviar" disabled={!puedeEnviar} aria-label={cargando ? 'Enviando pregunta' : 'Enviar pregunta'}><IconoIA nombre="enviar" tamaño={19} /></button>
      </div>
      <p className="ia-redactor__ayuda"><kbd>Enter</kbd> envía · <kbd>Shift</kbd> + <kbd>Enter</kbd> agrega una línea</p>
    </form>
  </>
}
