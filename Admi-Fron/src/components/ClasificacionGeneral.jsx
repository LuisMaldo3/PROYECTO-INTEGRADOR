import { Fragment, useEffect, useLayoutEffect, useRef, useState } from 'react'
import { consultarClasificacionAdmin } from '../services/competenciasService'
import { claveArea } from '../services/areas'
import { departamentoDeArea } from '../services/departamentos'
import { calcularMovimientos } from '../services/movimientos'
import CierreSemana from './CierreSemana'
import Escudo from './Escudo'
import Icono from './Iconos'

const CLAVE_MOVIMIENTOS = 'vynkAdmin.posiciones'
const MEDALLA = { 1: 'oro', 2: 'plata', 3: 'bronce' }

function leerGuardado() {
  try { return JSON.parse(window.localStorage.getItem(CLAVE_MOVIMIENTOS)) } catch { return null }
}

/** ▲ 2 / ▼ 1 / — */
function Movimiento({ valor }) {
  if (!valor) return <span className="movimiento movimiento--igual" title="Sin cambios">—</span>
  const sube = valor > 0
  return (
    <span className={`movimiento movimiento--${sube ? 'sube' : 'baja'}`} title={`${sube ? 'Subió' : 'Bajó'} ${Math.abs(valor)} ${Math.abs(valor) === 1 ? 'puesto' : 'puestos'}`}>
      {sube ? '▲' : '▼'} {Math.abs(valor)}
    </span>
  )
}

/** Clasificación de la T&C Week, presentada como la tabla de una copa. */
export default function ClasificacionGeneral({ token }) {
  const [estado, setEstado] = useState({ cargando: true, error: '', tabla: null, movimientos: {} })
  const [version, setVersion] = useState(0)
  const [abierta, setAbierta] = useState(null)
  const filas = useRef(new Map())
  const posicionesPrevias = useRef(new Map())

  useEffect(() => {
    let activo = true
    consultarClasificacionAdmin(token)
      .then((tabla) => {
        if (!activo) return
        const { movimientos, guardar } = calcularMovimientos(leerGuardado(), tabla.areas || [])
        try { window.localStorage.setItem(CLAVE_MOVIMIENTOS, JSON.stringify(guardar)) } catch { /* sin almacenamiento */ }
        setEstado({ cargando: false, error: '', tabla, movimientos })
      })
      .catch((e) => { if (activo) setEstado({ cargando: false, error: e.message, tabla: null, movimientos: {} }) })
    return () => { activo = false }
  }, [token, version])

  // Al actualizar, las filas se deslizan a su nuevo puesto (técnica FLIP: solo transform)
  useLayoutEffect(() => {
    const previas = posicionesPrevias.current
    filas.current.forEach((el, area) => {
      const antes = previas.get(area)
      const ahora = el.getBoundingClientRect().top
      if (antes != null && antes !== ahora && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        el.animate([{ transform: `translateY(${antes - ahora}px)` }, { transform: 'none' }], { duration: 450, easing: 'cubic-bezier(.2,.8,.2,1)' })
      }
    })
  }, [estado.tabla])

  function actualizar() {
    const mapa = new Map()
    filas.current.forEach((el, area) => mapa.set(area, el.getBoundingClientRect().top))
    posicionesPrevias.current = mapa
    setEstado((s) => ({ ...s, cargando: true }))
    setVersion((n) => n + 1)
  }

  const areas = estado.tabla?.areas || []
  const max = Math.max(1, ...areas.map((f) => Number(f.puntos) || 0))
  const hayPuntos = areas.some((f) => Number(f.puntos) > 0)
  const podio = [areas[1], areas[0], areas[2]].filter(Boolean)

  return (
    <div className="clasificacion-admin">
      <header className="pagina__cabecera">
        <div><h1>Clasificación</h1><p>Tabla general de la T&amp;C Week con los puntos de las competencias publicadas.</p></div>
        <div className="pagina__acciones"><button className="boton boton--claro" type="button" onClick={actualizar} disabled={estado.cargando}><Icono nombre="actualizar" tam={16} />{estado.cargando ? 'Actualizando…' : 'Actualizar'}</button></div>
      </header>

      {estado.error && <p className="aviso aviso--error" role="alert">{estado.error}</p>}
      {estado.cargando && !estado.tabla && <p className="cargando" role="status">Cargando clasificación…</p>}

      {estado.tabla && hayPuntos && (
        <section className="podio podio--general" aria-label="Podio de la T&C Week">
          <ol className="podio__escalones">
            {podio.map((f) => {
              const dep = departamentoDeArea(f.area)
              return (
                <li key={f.area} className={`podio__puesto podio__puesto--${f.posicion}`} data-area={claveArea(f.area)}>
                  <span className="podio__medalla">{f.posicion}</span>
                  <Escudo id={dep?.id} tam={f.posicion === 1 ? 72 : 52} decorativo />
                  <strong>{f.area}</strong>
                  <span className="podio__puntos">{f.puntos} <small>pts</small></span>
                  <span className="podio__base" aria-hidden="true" />
                </li>
              )
            })}
          </ol>
        </section>
      )}

      {estado.tabla && (
        <section className="tarjeta tabla-copa" aria-labelledby="tabla-copa-titulo">
          <header className="tabla-copa__cabecera">
            <h2 id="tabla-copa-titulo">Tabla de posiciones</h2>
            <span>{estado.tabla.totalCompetencias} {estado.tabla.totalCompetencias === 1 ? 'competencia publicada' : 'competencias publicadas'}</span>
          </header>
          <table className="tabla-copa__tabla">
            <thead>
              <tr>
                <th scope="col" className="tabla-copa__num">#</th>
                <th scope="col">Área</th>
                <th scope="col" className="tabla-copa__centro">Mov.</th>
                <th scope="col" className="tabla-copa__centro" title="Primeros puestos"><Icono nombre="trofeo" tam={14} /> 1.º</th>
                <th scope="col" className="tabla-copa__puntos-col">Puntos</th>
                <th scope="col"><span className="sr-only">Detalle</span></th>
              </tr>
            </thead>
            <tbody>
              {areas.map((f) => {
                const dep = departamentoDeArea(f.area)
                const medalla = Number(f.puntos) > 0 ? MEDALLA[f.posicion] : null
                const abiertaFila = abierta === f.area
                return (
                  <Fragment key={f.area}>
                    <tr ref={(el) => { if (el) filas.current.set(f.area, el); else filas.current.delete(f.area) }} data-area={claveArea(f.area)} className={medalla ? `tabla-copa__fila--${medalla}` : undefined}>
                      <td className="tabla-copa__num"><span className={`posicion${medalla ? ` posicion--${medalla}` : ''}`}>{f.posicion}</span></td>
                      <td><span className="tabla-copa__area"><Escudo id={dep?.id} tam={28} decorativo /><strong>{f.area}</strong></span></td>
                      <td className="tabla-copa__centro"><Movimiento valor={estado.movimientos[f.area]} /></td>
                      <td className="tabla-copa__centro tabla-copa__cifra">{f.primerosPuestos}</td>
                      <td className="tabla-copa__puntos-col">
                        <span className="tabla-copa__puntos">
                          <span className="tabla-copa__barra" aria-hidden="true"><span style={{ width: `${Math.round(((Number(f.puntos) || 0) / max) * 100)}%` }} /></span>
                          <strong>{f.puntos}</strong>
                        </span>
                      </td>
                      <td className="tabla-copa__accion">
                        {f.desglose.length > 0 && (
                          <button type="button" className="menu-acciones__disparador" aria-expanded={abiertaFila} aria-label={`Ver de dónde salen los puntos de ${f.area}`} onClick={() => setAbierta(abiertaFila ? null : f.area)}>
                            <Icono nombre="flecha" tam={16} />
                          </button>
                        )}
                      </td>
                    </tr>
                    {abiertaFila && (
                      <tr className="tabla-copa__detalle">
                        <td />
                        <td colSpan={5}>
                          <ul>
                            {f.desglose.map((p, i) => (
                              <li key={`${p.actividadId}-${i}`}>
                                <span className={`posicion posicion--mini${MEDALLA[p.puesto] && p.puntos > 0 ? ` posicion--${MEDALLA[p.puesto]}` : ''}`}>{p.puesto}</span>
                                <span>{p.competencia}</span>
                                <strong>+{p.puntos} pts</strong>
                              </li>
                            ))}
                          </ul>
                        </td>
                      </tr>
                    )}
                  </Fragment>
                )
              })}
            </tbody>
          </table>
          <p className="tabla-copa__nota">Desempate: {estado.tabla.criterioDesempate}. Las flechas muestran el cambio desde la última actualización de la tabla.</p>
        </section>
      )}

      <CierreSemana token={token} />
    </div>
  )
}
