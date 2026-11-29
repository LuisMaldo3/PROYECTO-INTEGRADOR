import Escudo from './Escudo'
import { claveArea } from '../services/areas'
import Icono from './Iconos'
import { departamentoPorId } from '../services/departamentos'

/** Nombre corto en las llaves (como los países en un mundial); el completo queda al pasar el mouse. */
const corto = (eq) => departamentoPorId(eq?.departamento)?.nombre ?? eq?.nombre ?? ''
import { dividirLlaves, etiquetaEstado, podioTorneo, puntajeDeLado, textoResultado } from '../services/torneos'
import { formatearFechaActividad } from '../services/formatoActividad'

function Lado({ equipo, puntaje, gana, descansa }) {
  return (
    <div className={`cruce__lado${gana ? ' cruce__lado--gana' : ''}${!equipo ? ' cruce__lado--vacio' : ''}`} data-area={equipo ? claveArea(equipo.area) : undefined}>
      <Escudo id={equipo?.departamento} tam={24} decorativo />
      <span className="cruce__nombre">{equipo ? equipo.nombre : descansa ? '—' : 'Por definir'}</span>
      {puntaje != null && <strong className="cruce__puntaje">{puntaje}</strong>}
    </div>
  )
}

/** Enfrentamiento: dos departamentos, marcador, estado y horario. Si `onElegir` existe, es un botón. */
export function TarjetaPartido({ partido: p, modo, onElegir, activo }) {
  const gana = (lado) => p.ganador && p[lado]?.id === p.ganador
  const contenido = p.descanso ? (
    <>
      <Lado equipo={p.a ?? p.b} gana descansa />
      <div className="cruce__pie"><span className="cruce__estado cruce__estado--descanso">Descansa</span><small>Avanza sin jugar</small></div>
    </>
  ) : (
    <>
      <Lado equipo={p.a} puntaje={puntajeDeLado(p, 'a')} gana={gana('a')} />
      <Lado equipo={p.b} puntaje={puntajeDeLado(p, 'b')} gana={gana('b')} />
      <div className="cruce__pie">
        <span className={`cruce__estado cruce__estado--${p.estado}`}>{etiquetaEstado(p)}</span>
        {p.resultado && modo === 'ganador' && <small>{textoResultado(p, modo)}</small>}
        {p.resultado?.ganadorPenales && <small>Ganó en el desempate</small>}
        {p.fecha && p.hora ? <small>{formatearFechaActividad(p.fecha)} · {p.hora}{p.lugar ? ` · ${p.lugar}` : ''}</small> : !p.resultado && <small>{p.a && p.b ? 'Sin horario' : 'Esperando rivales'}</small>}
        {p.estado === 'finalizado' && !p.validado && <span className="cruce__sello cruce__sello--aviso">Por validar</span>}
        {p.validado && <span className="cruce__sello cruce__sello--ok">Validado</span>}
      </div>
    </>
  )
  const titulo = p.tercerPuesto ? <p className="cruce__titulo">Tercer puesto</p> : null
  const clase = `cruce${activo ? ' cruce--activo' : ''}${p.descanso ? ' cruce--descanso' : ''}`
  if (!onElegir || p.descanso) return <article className={clase}>{titulo}{contenido}</article>
  return <button type="button" className={`${clase} cruce--boton`} onClick={() => onElegir(p)} aria-label={`${p.nombreRonda}: ${p.a?.nombre ?? 'por definir'} contra ${p.b?.nombre ?? 'por definir'}. Abrir`}>{titulo}{contenido}</button>
}

/** Un enfrentamiento compacto dentro de las llaves (estilo mundial). */
function CruceLlave({ partido: p, modo, onElegir, activo }) {
  if (p.descanso) {
    const eq = p.a ?? p.b
    return (
      <div className="llave llave--pase" data-area={eq ? claveArea(eq.area) : undefined}>
        <Escudo id={eq?.departamento} tam={20} decorativo />
        <span className="llave__nombre" title={eq?.nombre}>{eq ? corto(eq) : '—'}</span>
        <small>Pase directo</small>
      </div>
    )
  }
  const gana = (lado) => p.ganador && p[lado]?.id === p.ganador
  const fila = (lado) => {
    const eq = p[lado]
    const pierde = p.ganador && !gana(lado)
    return (
      <div className={`llave__equipo${gana(lado) ? ' llave__equipo--gana' : ''}${pierde ? ' llave__equipo--pierde' : ''}${!eq ? ' llave__equipo--vacio' : ''}`} data-area={eq ? claveArea(eq.area) : undefined}>
        <Escudo id={eq?.departamento} tam={22} decorativo />
        <span className="llave__nombre" title={eq?.nombre}>{eq ? corto(eq) : 'Por definir'}</span>
        {puntajeDeLado(p, lado) != null && <strong className="llave__marcador">{puntajeDeLado(p, lado)}</strong>}
      </div>
    )
  }
  const estado = p.estado === 'finalizado'
    ? (p.validado ? 'Final del partido' : 'Por validar')
    : p.fecha && p.hora ? `${formatearFechaActividad(p.fecha)} · ${p.hora}` : p.a && p.b ? etiquetaEstado(p) : 'Esperando rivales'
  const contenido = (
    <>
      {fila('a')}
      {fila('b')}
      <div className={`llave__pie llave__pie--${p.estado}${p.estado === 'finalizado' && !p.validado ? ' llave__pie--validar' : ''}`}>
        {p.estado === 'en_curso' && <span className="llave__vivo" aria-hidden="true" />}
        <span>{estado}</span>
        {p.resultado && modo !== 'marcador' && <span>{textoResultado(p, modo)}</span>}
        {p.resultado?.ganadorPenales && <span>Penales</span>}
      </div>
    </>
  )
  const clase = `llave${activo ? ' llave--activa' : ''}`
  if (!onElegir) return <article className={clase}>{contenido}</article>
  return <button type="button" className={`${clase} llave--boton`} onClick={() => onElegir(p)} aria-label={`${p.nombreRonda}: ${p.a?.nombre ?? 'por definir'} contra ${p.b?.nombre ?? 'por definir'}. Abrir`}>{contenido}</button>
}

/** Agrupa los partidos de dos en dos: cada pareja alimenta un partido de la ronda siguiente. */
const pares = (lista) => lista.reduce((acc, p, i) => (i % 2 ? acc[acc.length - 1].push(p) : acc.push([p]), acc), [])

function Columna({ ronda, lado, ...props }) {
  return (
    <section className={`llaves__ronda llaves__ronda--${lado}`} aria-label={`${ronda.nombre} (${lado === 'izq' ? 'lado izquierdo' : 'lado derecho'})`}>
      <h3>{ronda.nombre}</h3>
      <div className="llaves__partidos">
        {pares(ronda.partidos).map((par) => (
          <div className={`llaves__par${par.length > 1 ? ' llaves__par--doble' : ''}`} key={par[0].id}>
            {par.map((p) => (
              <div className="llaves__celda" key={p.id}>
                <CruceLlave partido={p} modo={props.modo} onElegir={props.onElegir} activo={props.seleccionadoId === p.id} />
              </div>
            ))}
          </div>
        ))}
      </div>
    </section>
  )
}

/** Llaves de eliminación directa como en un mundial: dos mitades enfrentadas y la copa al centro. */
export default function LlavesTorneo({ torneo, onElegir, seleccionadoId }) {
  const { izquierda, derecha, final, tercero, nombreFinal } = dividirLlaves(torneo.partidos)
  const [campeon] = podioTorneo(torneo)
  const comun = { modo: torneo.modoResultado, onElegir, seleccionadoId }
  return (
    <div className="llaves-mundial" role="group" aria-label={`Llaves de ${torneo.deporte}`}>
      <div className="llaves">
        {izquierda.map((r) => <Columna key={`i${r.ronda}`} ronda={r} lado="izq" {...comun} />)}
        <section className="llaves__centro" aria-label={nombreFinal}>
          <div className={`copa${campeon && torneo.estado === 'finalizado' ? ' copa--ganada' : ''}`}>
            <span className="copa__icono" aria-hidden="true"><Icono nombre="trofeo" tam={30} /></span>
            <h3>{nombreFinal}</h3>
            {campeon && torneo.estado === 'finalizado' && <p className="copa__campeon" data-area={claveArea(campeon.area)}><Escudo id={campeon.departamento} tam={18} decorativo />{campeon.nombre}</p>}
          </div>
          {final && <div className="llaves__celda llaves__celda--final"><CruceLlave partido={final} {...comun} activo={seleccionadoId === final.id} /></div>}
          {tercero && (
            <div className="llaves__tercero">
              <h4>Tercer puesto</h4>
              <CruceLlave partido={tercero} {...comun} activo={seleccionadoId === tercero.id} />
            </div>
          )}
        </section>
        {[...derecha].reverse().map((r) => <Columna key={`d${r.ronda}`} ronda={r} lado="der" {...comun} />)}
      </div>
    </div>
  )
}
