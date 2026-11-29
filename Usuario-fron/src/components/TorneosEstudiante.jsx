import { useEffect, useMemo, useState } from 'react'
import Escudo from './Escudo'
import Icono from './Iconos'
import { consultarTorneos } from '../services/inscripcionesService'
import { claveDepartamento } from '../services/departamentos'
import { claveArea } from '../services/areas'
import { avance, calendario, deTipo, dividirLlaves, etiquetaEstado, fechaCorta, frasePorGanador, podio, porcentajeAvance, porDia, puntajeDeLado, equipo, normalizarTorneo } from '../services/torneos'
import { hoyISO, nombreDia } from '../services/presentacion'

/** Color del área (o del departamento) para pintar el borde de cada equipo. */
const areaDe = (e) => (e ? claveArea(e.area) || claveDepartamento(e.departamento) : undefined)

function Lado({ e, puntaje, gana, descansa }) {
  return (
    <div className={`cruce__lado${gana ? ' cruce__lado--gana' : ''}${!e ? ' cruce__lado--vacio' : ''}`} data-area={areaDe(e)}>
      <Escudo id={e?.departamento} tam={24} decorativo />
      <span className="cruce__textos"><span className="cruce__nombre">{e ? e.nombre : descansa ? '—' : 'Por definir'}</span>{e?.area && e.area !== e.nombre && <small className="cruce__area">{e.area}</small>}</span>
      {puntaje != null && <span className="cruce__puntaje">{puntaje}</span>}
    </div>
  )
}

/** Enfrentamiento completo (calendario): equipos, marcador, estado, resultado y horario. */
export function TarjetaPartido({ partido: p, torneo }) {
  const titulo = p.tercerPuesto ? <p className="cruce__titulo">Tercer puesto</p> : null
  if (p.descanso) {
    return (
      <article className="cruce cruce--descanso">
        <Lado e={equipo(torneo, p.a ?? p.b)} gana descansa />
        <div className="cruce__pie"><span className="cruce__estado cruce__estado--descanso">Descansa</span><small>Avanza sin jugar</small></div>
      </article>
    )
  }
  const gana = (lado) => p.ganador && p[lado] === p.ganador
  return (
    <article className="cruce" aria-label={`${p.nombreRonda}: ${p.a ? equipo(torneo, p.a).nombre : 'por definir'} contra ${p.b ? equipo(torneo, p.b).nombre : 'por definir'}`}>
      {titulo}
      <Lado e={equipo(torneo, p.a)} puntaje={puntajeDeLado(p, 'a')} gana={gana('a')} />
      <Lado e={equipo(torneo, p.b)} puntaje={puntajeDeLado(p, 'b')} gana={gana('b')} />
      <div className="cruce__pie">
        <span className={`cruce__estado cruce__estado--${p.estado}`}>{etiquetaEstado(p)}</span>
        {p.resultado && <small>{frasePorGanador(p, (id) => equipo(torneo, id)?.nombre ?? id)}</small>}
        {p.fecha && p.hora ? <small>{nombreDia(p.fecha)} · {p.hora}{p.lugar ? ` · ${p.lugar}` : ''}</small> : !p.resultado && <small>{p.a && p.b ? 'Horario por confirmar' : 'Esperando rivales'}</small>}
        {p.provisional && <span className="cruce__sello" title="Todavía no lo valida la organización">Provisional</span>}
      </div>
    </article>
  )
}

/** Enfrentamiento compacto dentro de las llaves (estilo mundial, como en el panel de administración). */
function CruceLlave({ partido: p, torneo, onElegir, activo }) {
  if (p.descanso) {
    const e = equipo(torneo, p.a ?? p.b)
    return (
      <div className="arena-llave arena-llave--pase" data-area={areaDe(e)}>
        <Escudo id={e?.departamento} tam={20} decorativo />
        <span className="arena-llave__nombre" title={e?.nombre}>{e ? e.nombre : '—'}</span>
        <small>Pase directo</small>
      </div>
    )
  }
  const gana = (lado) => Boolean(p.ganador) && p[lado] === p.ganador
  const fila = (lado) => {
    const e = equipo(torneo, p[lado])
    const pierde = Boolean(p.ganador) && Boolean(e) && !gana(lado)
    const puntaje = puntajeDeLado(p, lado)
    return (
      <div className={`arena-llave__equipo${gana(lado) ? ' arena-llave__equipo--gana' : ''}${pierde ? ' arena-llave__equipo--pierde' : ''}${!e ? ' arena-llave__equipo--vacio' : ''}`} data-area={areaDe(e)}>
        <Escudo id={e?.departamento} tam={22} decorativo />
        <span className="arena-llave__nombre" title={e?.nombre}>{e ? e.nombre : 'Por definir'}</span>
        {puntaje != null && <strong className="arena-llave__marcador">{puntaje}</strong>}
      </div>
    )
  }
  const estado = p.estado === 'finalizado'
    ? (p.provisional ? 'Por validar' : 'Final del partido')
    : p.estado === 'en_curso' ? 'En juego'
    : p.fecha && p.hora ? `${fechaCorta(p.fecha)} · ${p.hora}` : p.a && p.b ? etiquetaEstado(p) : 'Esperando rivales'
  const nombreA = p.a ? equipo(torneo, p.a)?.nombre : 'por definir'
  const nombreB = p.b ? equipo(torneo, p.b)?.nombre : 'por definir'
  const contenido = (
    <>
      {fila('a')}
      {fila('b')}
      <div className={`arena-llave__pie arena-llave__pie--${p.estado}${p.provisional ? ' arena-llave__pie--validar' : ''}`}>
        {p.estado === 'en_curso' && <span className="arena-llave__vivo" aria-hidden="true" />}
        <span>{estado}</span>
        {p.resultado?.ganadorPenales && <span>Penales</span>}
      </div>
    </>
  )
  const clase = `arena-llave${activo ? ' arena-llave--activa' : ''}`
  if (!onElegir) return <article className={clase} aria-label={`${p.nombreRonda}: ${nombreA} contra ${nombreB}. ${estado}`}>{contenido}</article>
  return <button type="button" className={`${clase} arena-llave--boton`} onClick={() => onElegir(p)} aria-label={`${p.nombreRonda}: ${nombreA} contra ${nombreB}. Abrir`}>{contenido}</button>
}

function Columna({ ronda, lado, torneo, onElegir, seleccionadoId }) {
  return (
    <section className={`arena-llaves__ronda arena-llaves__ronda--${lado}`} aria-label={`${ronda.nombre} (${lado === 'izq' ? 'lado izquierdo' : 'lado derecho'})`}>
      <h3>{ronda.nombre}</h3>
      <div className="arena-llaves__partidos">
        {ronda.partidos.map((p) => (
          <div className="arena-llaves__celda" key={p.id}>
            <CruceLlave partido={p} torneo={torneo} onElegir={onElegir} activo={seleccionadoId === p.id} />
          </div>
        ))}
      </div>
    </section>
  )
}

/**
 * Llaves como en un mundial: dos mitades enfrentadas y la copa al centro con la final y el tercer puesto.
 * Con `onElegir` (organizador) cada enfrentamiento es un botón.
 */
export function Llaves({ torneo, onElegir, seleccionadoId }) {
  const { izquierda, derecha, final, tercero, nombreFinal } = dividirLlaves(torneo.partidos)
  const campeon = equipo(torneo, podio(torneo)[0])
  const comun = { torneo, onElegir, seleccionadoId }
  return (
    <div className="arena-llaves" role="group" aria-label={`Llaves de ${torneo.deporte}`}>
      {izquierda.map((r) => <Columna key={`i${r.ronda}`} ronda={r} lado="izq" {...comun} />)}
      <section className="arena-llaves__centro" aria-label={nombreFinal}>
        <div className={`arena-copa${campeon ? ' arena-copa--ganada' : ''}`}>
          <span className="arena-copa__icono" aria-hidden="true"><Icono nombre="trofeo" tamano={28} /></span>
          <h3>{nombreFinal}</h3>
          {campeon && <p className="arena-copa__campeon" data-area={areaDe(campeon)}><Escudo id={campeon.departamento} tam={18} decorativo />{campeon.nombre}</p>}
        </div>
        {final && <div className="arena-llaves__celda arena-llaves__final"><CruceLlave partido={final} {...comun} activo={seleccionadoId === final.id} /></div>}
        {tercero && (
          <div className="arena-llaves__tercero">
            <h4>Tercer puesto</h4>
            <CruceLlave partido={tercero} {...comun} activo={seleccionadoId === tercero.id} />
          </div>
        )}
      </section>
      {[...derecha].reverse().map((r) => <Columna key={`d${r.ronda}`} ronda={r} lado="der" {...comun} />)}
    </div>
  )
}

function Calendario({ torneo }) {
  const dias = useMemo(() => porDia(calendario(torneo)), [torneo])
  if (!dias.length) return <div className="tc-vacio">Todavía no hay horarios publicados. Cuando la organización programe los enfrentamientos, aparecerán aquí.</div>
  return (
    <div className="calendario-torneo">
      {dias.map(([fecha, ps]) => (
        <section key={fecha}><h3>{nombreDia(fecha)}</h3><div className="calendario-torneo__lista">{ps.map((p) => <TarjetaPartido key={p.id} partido={p} torneo={torneo} />)}</div></section>))}
    </div>
  )
}

const MEDALLAS = ['Campeón', 'Subcampeón', 'Tercer puesto']

/** Resultado final del torneo en una fila: 1.º, 2.º y 3.º con medalla y escudo. */
export function Campeon({ torneo }) {
  const puestos = podio(torneo)
  if (!puestos[0]) return null
  return (
    <section className="arena-podio" aria-label="Podio del torneo">
      <ol>
        {puestos.map((id, i) => {
          const e = equipo(torneo, id)
          return e && (
            <li key={i} className={`arena-podio__puesto arena-podio__puesto--${i + 1}`} data-area={areaDe(e)}>
              <span className={`arena-medalla arena-medalla--${i + 1}`} aria-hidden="true">{i + 1}</span>
              <Escudo id={e.departamento} tam={i === 0 ? 34 : 28} decorativo />
              <span><strong>{e.nombre}</strong><small>{MEDALLAS[i]}</small></span>
            </li>
          )
        })}
      </ol>
      {torneo.campeonValidado === false && <p className="arena-podio__aviso">Resultado de la final por validar</p>}
    </section>
  )
}

const TEXTOS = {
  arena: { vacio: 'Todavía no hay torneos deportivos publicados.', intro: 'Eliminación directa entre los equipos inscritos: los ganadores avanzan hasta la final.' },
  karaduo: { vacio: 'Todavía no se publicó el torneo de Karadúo.', intro: 'Enfrentamientos entre los participantes inscritos hasta la final.' },
}

const MODOS = { sets: 'Por sets', marcador: 'Por marcador', ganador: 'Solo ganador' }

/** T&C ARENA (tipo «arena») o Karadúo (tipo «karaduo») para estudiantes: mismo diseño que el panel de administración. */
export default function TorneosEstudiante({ tipo }) {
  const [estado, setEstado] = useState({ cargando: true, error: '', torneos: [] })
  const [version, setVersion] = useState(0)
  const [elegido, setElegido] = useState(null)
  const [vista, setVista] = useState('llaves')

  useEffect(() => {
    const control = new AbortController()
    consultarTorneos(control.signal)
      .then((r) => { if (!control.signal.aborted) setEstado({ cargando: false, error: '', torneos: (r.torneos ?? []).map(normalizarTorneo) }) })
      .catch((e) => { if (!control.signal.aborted) setEstado({ cargando: false, error: e.message || 'No se pudieron cargar los torneos.', torneos: [] }) })
    return () => control.abort()
  }, [version])

  const lista = deTipo(estado.torneos, tipo)
  const torneo = lista.find((t) => t.id === elegido) ?? lista[0] ?? null
  const av = torneo ? avance(torneo) : null
  const proximo = torneo ? calendario(torneo, { hoyISO: hoyISO(), soloProximos: true })[0] : null

  if (estado.cargando) return <div className="tc-vacio" role="status">Cargando…</div>
  if (estado.error) return <div className="tc-error" role="alert">{estado.error} <button className="tc-accion" type="button" onClick={() => { setEstado((e) => ({ ...e, cargando: true, error: '' })); setVersion((v) => v + 1) }}>Reintentar</button></div>
  if (!torneo) return <div className="tc-vacio">{TEXTOS[tipo].vacio}</div>

  const modo = MODOS[torneo.modoResultado]
  return (
    <div className="torneo-est">
      <p className="torneo-est__intro">{TEXTOS[tipo].intro}</p>
      {lista.length > 1 && (
        <div className="segmentos" role="group" aria-label="Deporte">
          {lista.map((t) => <button key={t.id} type="button" aria-pressed={t.id === torneo.id} onClick={() => setElegido(t.id)}>{t.deporte}</button>)}
        </div>)}

      <section className="arena-panel" aria-label={`Torneo ${torneo.deporte}`}>
        <div className="arena-panel__cabecera">
          <div>
            <h2>{torneo.deporte}</h2>
            <p>{torneo.participantes.length} participantes{modo ? ` · ${modo}` : ''}</p>
          </div>
          <ul className="arena-escudos" aria-label="Participantes">
            {torneo.participantes.map((id) => <li key={id} title={equipo(torneo, id)?.nombre}><Escudo id={equipo(torneo, id)?.departamento} tam={30} /></li>)}
          </ul>
          <div className="arena-avance" aria-label={`${av.jugados} de ${av.total} enfrentamientos jugados`}>
            <strong>{av.jugados}/{av.total}</strong>
            <small>jugados</small>
            <span className="arena-avance__barra" aria-hidden="true"><span style={{ width: `${porcentajeAvance(av)}%` }} /></span>
          </div>
          {proximo && (
            <p className="arena-proximo">
              <span className="arena-proximo__etiqueta">Próximo</span>
              <strong>{equipo(torneo, proximo.a)?.nombre} vs {equipo(torneo, proximo.b)?.nombre}</strong>
              <span>{nombreDia(proximo.fecha)} · {proximo.hora}{proximo.lugar ? ` · ${proximo.lugar}` : ''}</span>
            </p>)}
        </div>

        <Campeon torneo={torneo} />

        <div className="segmentos arena-panel__pestanas" role="group" aria-label="Vista">
          <button type="button" aria-pressed={vista === 'llaves'} onClick={() => setVista('llaves')}>Llaves</button>
          <button type="button" aria-pressed={vista === 'calendario'} onClick={() => setVista('calendario')}>Calendario</button>
        </div>
        <div className="arena-panel__cuerpo">{vista === 'llaves' ? <Llaves torneo={torneo} /> : <Calendario torneo={torneo} />}</div>
      </section>
    </div>
  )
}
