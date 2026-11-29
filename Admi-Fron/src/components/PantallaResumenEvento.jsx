import { useEffect, useMemo, useState } from 'react'
import Icono from './Iconos'
import { consultarResumenEvento } from '../services/resumenEventoService'
import { filtrarResultados } from '../services/resumenEvento'
import Escudo from './Escudo'
import { departamentoDeArea } from '../services/departamentos'
import { claveArea } from '../services/areas'
import './PantallaResumenEvento.css'

const fecha = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' })
const fechaCorta = new Intl.DateTimeFormat('es-PE', { day: 'numeric', month: 'short' })
const MEDALLA = { 1: 'oro', 2: 'plata', 3: 'bronce' }
/** «Tecnología Digital» o «Ana Pérez · Tecnología Digital» (sin repetir el nombre cuando el participante es el área). */
const nombreParticipante = (p) => (p.areaTecsup && p.areaTecsup !== p.nombre ? `${p.nombre} · ${p.areaTecsup}` : p.nombre)

function Cifra({ nombre, valor, detalle, icono }) {
  return <div className="reporte-evento__cifra"><dt><span className="cifra__icono" data-icono={icono} aria-hidden="true"><Icono nombre={icono} tam={16} /></span>{nombre}</dt><dd>{valor}</dd>{detalle && <small>{detalle}</small>}</div>
}

/** US-39 · Panel de solo lectura; publica únicamente resultados ya validados. */
export default function PantallaResumenEvento({ token, onSesionExpirada }) {
  const [datos, setDatos] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [generando, setGenerando] = useState(false)
  const [pidioIA, setPidioIA] = useState(false)
  const [error, setError] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [version, setVersion] = useState(0)

  useEffect(() => {
    const ctrl = new AbortController()
    setCargando(true)
    setError('')
    consultarResumenEvento(token, { signal: ctrl.signal })
      .then(resultado => { if (!ctrl.signal.aborted) setDatos(resultado) })
      .catch(e => {
        if (ctrl.signal.aborted) return
        if (e.estado === 401) return onSesionExpirada?.(e.detalle)
        setError(e.message || 'No se pudo cargar el resumen del evento.')
      })
      .finally(() => { if (!ctrl.signal.aborted) setCargando(false) })
    return () => ctrl.abort()
  }, [token, onSesionExpirada, version])

  const generar = async () => {
    if (generando) return
    setGenerando(true)
    setPidioIA(true)
    setError('')
    try {
      const respuesta = await consultarResumenEvento(token, { conIA: true })
      setDatos(respuesta)
    } catch (e) {
      if (e.estado === 401) return onSesionExpirada?.(e.detalle)
      setError(e.message || 'No se pudo generar el resumen del evento.')
    } finally {
      setGenerando(false)
    }
  }

  const totales = datos?.totales
  const maximo = Math.max(1, ...((datos?.areas || []).map(a => a.puntos)))
  const coincidencias = useMemo(() => filtrarResultados(datos?.resultados || [], busqueda), [datos, busqueda])
  const registro = datos?.generadoEn ? new Date(datos.generadoEn) : null
  const fechaValida = registro && !Number.isNaN(registro.getTime())

  return <section className="reporte-evento">
    <header className="pagina__cabecera">
      <div><h1>Resumen del T&C Week</h1><p>Clasificación oficial y resultados publicados del evento.</p></div>
      <div className="pagina__acciones">
        <button type="button" className="boton boton--claro" disabled={cargando || generando} onClick={() => setVersion(v => v + 1)}>
          <Icono nombre="actualizar" tam={18} /> {cargando ? 'Actualizando…' : 'Actualizar'}
        </button>
        <button type="button" className="boton boton--primario" onClick={generar}
          disabled={cargando || generando || !totales?.actividadesRegistradas}>
          <Icono nombre="grafico" tam={18} /> {generando ? 'Generando…' : 'Generar con IA'}
        </button>
      </div>
    </header>

    {error && <p className="aviso aviso--error" role="alert">{error}</p>}
    {cargando && !datos && <p className="cargando" role="status">Consultando los resultados oficiales de VYNK…</p>}

    {datos && <>
      <dl className="reporte-evento__totales" aria-label="Indicadores oficiales">
        <Cifra icono="calendario" nombre="Actividades vigentes" valor={totales.actividadesVigentes} detalle={`${totales.actividadesCanceladas} canceladas`} />
        <Cifra icono="trofeo" nombre="Competencias publicadas" valor={totales.competenciasConResultados} detalle={`${totales.competenciasSinResultados} sin resultados oficiales`} />
        <Cifra icono="inscritos" nombre="Inscripciones activas" valor={totales.inscripcionesActivas} detalle="Participaciones por actividad" />
        <Cifra icono="grafico" nombre="Puntos oficiales" valor={totales.puntosOficiales} detalle={`${totales.posicionesOficiales} posiciones validadas`} />
      </dl>

      {(datos.ia.texto || pidioIA) && <section className="tarjeta reporte-evento__resumen" aria-label="Resumen del evento con IA">
        <div className="reporte-evento__seccion-cabecera"><h2>Resumen con IA</h2><span>{datos.ia.estado === 'disponible' ? 'Generado con Gemini' : 'No disponible'}</span></div>
        {datos.ia.texto ? <p className="reporte-evento__texto">{datos.ia.texto}</p> :
          <p>{datos.ia.mensaje || 'La IA no está disponible en este momento.'}</p>}
      </section>}

      <div className="reporte-evento__columnas">

      <section className="tarjeta reporte-evento__areas" aria-label="Puntaje acumulado de las cinco áreas">
        <div className="reporte-evento__seccion-cabecera"><h2>Puntajes oficiales por área</h2><span>Las 5 áreas de Tecsup</span></div>
        <ol className="reporte-evento__ranking">
          {datos.areas.map(a => <li key={a.area} className="reporte-evento__area" data-area={claveArea(a.area)}>
            <span className={`posicion${a.puntos > 0 && MEDALLA[a.posicion] ? ` posicion--${MEDALLA[a.posicion]}` : ''}`}>{a.posicion}</span>
            <Escudo id={departamentoDeArea(a.area)?.id} tam={28} decorativo />
            <div className="reporte-evento__area-info"><strong>{a.area}</strong>{a.primerosPuestos > 0 && <small>{a.primerosPuestos} {a.primerosPuestos === 1 ? 'primer puesto' : 'primeros puestos'}</small>}
              <div className="reporte-evento__barra" role="img" aria-label={`${a.puntos} puntos`}><span style={{ width: `${100 * a.puntos / maximo}%` }} /></div>
            </div><strong className="reporte-evento__puntos">{a.puntos} <small>pts</small></strong>
          </li>)}
        </ol>
      </section>

      <section className="tarjeta reporte-evento__competencias" aria-label="Resultados por competencia">
        <div className="reporte-evento__seccion-cabecera"><h2>Resultados de competencias</h2><span>{coincidencias.length} de {datos.resultados.length}</span></div>
        {datos.resultados.length > 3 && <label className="reporte-evento__buscar"><Icono nombre="buscar" tam={18} /><input type="search" value={busqueda}
          onChange={e => setBusqueda(e.target.value)} placeholder="Buscar competencia, área o ganador" aria-label="Buscar resultados oficiales" /></label>}
        {coincidencias.length === 0 ? <p className="reporte-evento__vacio">{datos.resultados.length ? 'No hay competencias que coincidan con tu búsqueda.' : 'Aún no hay resultados publicados.'}</p> :
          <div className="reporte-evento__resultados">{coincidencias.map(r => <article className="reporte-evento__resultado" key={r.actividadId}>
            <div className="reporte-evento__resultado-cabecera"><div><h3>{r.nombre}</h3><small>{r.publicadoEn && !Number.isNaN(new Date(r.publicadoEn).getTime()) ? `Publicado el ${fechaCorta.format(new Date(r.publicadoEn))}` : 'Resultado oficial'}</small></div>
              <strong>{r.puntosDistribuidos} pts</strong></div>
            {r.posiciones.length ? (
              <ol className="mini-podio">
                {r.posiciones.slice(0, 3).map((p) => (
                  <li key={p.puesto} data-area={claveArea(p.areaTecsup)}>
                    <span className={`posicion posicion--mini posicion--${MEDALLA[p.puesto]}`}>{p.puesto}</span>
                    <Escudo id={departamentoDeArea(p.areaTecsup)?.id} tam={20} decorativo />
                    <span className="mini-podio__nombre">{nombreParticipante(p)}</span>
                    <strong>+{p.puntos}</strong>
                  </li>
                ))}
              </ol>
            ) : <p className="reporte-evento__aviso">Este resultado no registra posiciones válidas.</p>}
            {r.posiciones.length > 3 && <details><summary>Ver las {r.posiciones.length} posiciones</summary>
              <ol className="reporte-evento__posiciones">{r.posiciones.slice(3).map(p => <li key={`${r.actividadId}-${p.puesto}`}><span>{p.puesto}.º · {nombreParticipante(p)}</span><strong>{p.puntos} pts</strong></li>)}</ol>
            </details>}
          </article>)}</div>}
      </section>
      </div>
      <details className="nota-plegable">
        <summary>¿Cómo se calcula?{fechaValida ? ` · Consultado ${fecha.format(registro)}` : ''}</summary>
        <p>{datos.criterio}</p>
        <p>{datos.aclaracion}</p>
      </details>
    </>}
  </section>
}
