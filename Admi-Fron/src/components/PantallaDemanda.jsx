import { useEffect, useMemo, useRef, useState } from 'react'
import Icono from './Iconos'
import { consultarDemanda } from '../services/demandaService'
import { filtrarDemanda } from '../services/demanda'
import './PantallaDemanda.css'

const FECHA = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

/** US-37 · Ranking de demanda basado en inscripciones y cupos reales. */
/** Clave corta del nivel de demanda, para darle color. */
function nivelClave(texto = '') {
  const t = texto.toLowerCase()
  if (t.includes('sin')) return 'sin'
  if (t.includes('alta') || t.includes('cubierto') || t.includes('lleno')) return 'alta'
  if (t.includes('media') || t.includes('moderada')) return 'media'
  return 'baja'
}

export default function PantallaDemanda({ token, onSesionExpirada }) {
  const [datos, setDatos] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [analizando, setAnalizando] = useState(false)
  const [pidioIA, setPidioIA] = useState(false)
  const [tipo, setTipo] = useState('todas')
  const [busqueda, setBusqueda] = useState('')
  const [version, setVersion] = useState(0)
  const abort = useRef(null)

  useEffect(() => {
    const ctrl = new AbortController()
    abort.current = ctrl
    setCargando(true)
    setError('')
    consultarDemanda(token, { signal: ctrl.signal })
      .then((resultado) => { if (!ctrl.signal.aborted) setDatos(resultado) })
      .catch((e) => {
        if (ctrl.signal.aborted) return
        if (e.estado === 401) return onSesionExpirada?.(e.detalle)
        setError(e.message || 'No se pudo cargar la demanda.')
      })
      .finally(() => { if (!ctrl.signal.aborted) setCargando(false) })
    return () => ctrl.abort()
  }, [token, onSesionExpirada, version])

  const analizar = async () => {
    if (analizando) return
    setAnalizando(true)
    setPidioIA(true)
    setError('')
    try {
      const resultado = await consultarDemanda(token, { conIA: true })
      setDatos(resultado)
    } catch (e) {
      if (e.estado === 401) return onSesionExpirada?.(e.detalle)
      setError(e.message || 'No se pudo solicitar el análisis de IA.')
    } finally {
      setAnalizando(false)
    }
  }

  const lista = useMemo(() => filtrarDemanda(datos?.actividades || [], { tipo, consulta: busqueda }), [datos, tipo, busqueda])
  const resumen = datos?.totales
  const encabezado = (valor) => resumen ? valor : '—'
  const fecha = datos?.generadoEn ? new Date(datos.generadoEn) : null
  const fechaValida = fecha && !Number.isNaN(fecha.getTime())

  return (
    <section className="demanda">
      <header className="pagina__cabecera">
        <div>
          <h1>Demanda de actividades</h1>
          <p>Actividades ordenadas por ocupación de cupos.</p>
        </div>
        <div className="pagina__acciones">
          <button type="button" className="boton boton--claro" disabled={cargando || analizando} onClick={() => setVersion((v) => v + 1)}>
            <Icono nombre="actualizar" tam={18} /> {cargando ? 'Actualizando…' : 'Actualizar'}
          </button>
          <button type="button" className="boton boton--primario" disabled={cargando || analizando || !datos?.actividades.length} onClick={analizar}>
            <Icono nombre="grafico" tam={18} /> {analizando ? 'Analizando…' : 'Analizar con IA'}
          </button>
        </div>
      </header>

      <dl className="cifras" aria-label="Indicadores de demanda">
        <div><dt><span className="cifra__icono" data-icono="check" aria-hidden="true"><Icono nombre="check" tam={16} /></span>Actividades vigentes</dt><dd>{encabezado(resumen?.actividades)}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="tendencia" aria-hidden="true"><Icono nombre="tendencia" tam={16} /></span>Alta demanda</dt><dd>{encabezado(resumen?.conAltaDemanda)}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="tabla" aria-hidden="true"><Icono nombre="tabla" tam={16} /></span>Con cupo definido</dt><dd>{encabezado(resumen?.conCupo)}</dd></div>
        <div><dt><span className="cifra__icono" data-icono="alerta" aria-hidden="true"><Icono nombre="alerta" tam={16} /></span>Sin inscripciones</dt><dd>{encabezado(resumen?.sinInscripciones)}</dd></div>
      </dl>

      {error && <div className="aviso aviso--error" role="alert">{error} <button className="boton boton--chico" type="button" onClick={() => setVersion((v) => v + 1)}>Reintentar</button></div>}
      {cargando && !datos && <p className="cargando" role="status">Calculando demanda real de las actividades…</p>}

      {datos && <>
        {(datos.ia.texto || pidioIA) && <section className="demanda__analisis tarjeta" aria-label="Análisis de demanda">
          <div className="demanda__analisis-encabezado"><h2>Análisis con IA</h2><span>{datos.ia.estado === 'disponible' ? 'Generado con Gemini' : 'No disponible'}</span></div>
          {datos.ia.texto ? <p className="demanda__ia-texto">{datos.ia.texto}</p> : <p>{datos.ia.mensaje || 'La IA no está disponible en este momento.'}</p>}
        </section>}

        <div className="demanda__filtros filtros" role="search" aria-label="Filtrar ranking de demanda">
          <label className="buscador"><Icono nombre="buscar" tam={18} />
            <input type="search" placeholder="Buscar actividad o área" aria-label="Buscar actividad o área" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
          </label>
          <label className="demanda__selector">Tipo
            <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
              <option value="todas">Todas</option>
              <option value="actividades">Actividades</option>
              <option value="competencias">Competencias</option>
            </select>
          </label>
        </div>

        <section className="demanda__ranking tarjeta" aria-label="Ranking de actividades con mayor demanda">
          <div className="demanda__titulo"><h2>Ranking de demanda</h2><span>{lista.length} de {datos.actividades.length}</span></div>
          {lista.length === 0 ? <p className="demanda__vacio">No hay actividades que coincidan con estos filtros.</p> : (<>
            <div className="demanda__columnas" aria-hidden="true"><span>#</span><span>Actividad</span><span>Nivel</span><span>Ocupación</span><span>Inscritos / cupo</span></div>
            <ol className="demanda__lista demanda__lista--tabla">
              {lista.map((item) => <li className="demanda__fila" key={item.id}>
                <span className="demanda__posicion">{item.posicion}</span>
                <span className="demanda__actividad"><strong>{item.nombre}</strong><small>{item.areaTecsup || (item.tipoActividad === 'competencia' ? 'Competencia' : 'Actividad')}</small></span>
                <span className="demanda__nivel" data-nivel={nivelClave(item.nivelDemanda)}>{item.nivelDemanda}</span>
                <span className="demanda__ocupacion">
                  <span className="demanda__barra" role="img" aria-label={item.porcentajeOcupacion === null ? 'Sin límite definido' : `${item.porcentajeOcupacion}% de ocupación`}>
                    <span style={{ width: `${Math.min(100, item.porcentajeOcupacion ?? 0)}%` }} />
                  </span>
                  <strong>{item.porcentajeOcupacion === null ? '—' : `${item.porcentajeOcupacion}%`}</strong>
                </span>
                <span className="demanda__cupo">{item.ocupados} de {item.capacidad ?? 'sin límite'} {item.unidadCupo}</span>
              </li>)}
            </ol></>
          )}
        </section>
        <details className="nota-plegable">
          <summary>¿Cómo se calcula?{fechaValida ? ` · Actualizado ${FECHA.format(fecha)}` : ''}</summary>
          <p>{datos.criterio}</p>
          <p>{datos.aclaracion}</p>
        </details>
      </>}
    </section>
  )
}
