import { useEffect, useMemo, useState } from 'react'
import Icono from './Iconos'
import { visualCategoria } from '../services/categoriasVisual'
import Escudo from './Escudo'
import { departamentoDeArea } from '../services/departamentos'
import { claveArea } from '../services/areas'

const MEDALLA = { 1: 'oro', 2: 'plata', 3: 'bronce' }
import { consultarComparacionCategorias } from '../services/comparacionCategoriasService'
import { categoriasComparadas, clasificacionComparada, CINCO_AREAS } from '../services/comparacionCategorias'
import './PantallaComparacionCategorias.css'

const formato = n => Number(n || 0).toLocaleString('es-PE')

export default function PantallaComparacionCategorias({ token, onSesionExpirada }) {
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)
  const [revision, setRevision] = useState(0)
  const [categorias, setCategorias] = useState([])
  const [area, setArea] = useState('')

  useEffect(() => {
    const ctrl = new AbortController()
    setCargando(true)
    setError('')
    consultarComparacionCategorias(token, { signal: ctrl.signal })
      .then(d => { if (!ctrl.signal.aborted) setDatos(d) })
      .catch(e => {
        if (ctrl.signal.aborted) return
        if (e.estado === 401) { onSesionExpirada?.(e.detalle); return }
        setError(e.message || 'No se pudieron cargar las estadísticas.')
      }).finally(() => { if (!ctrl.signal.aborted) setCargando(false) })
    return () => ctrl.abort()
  }, [token, onSesionExpirada, revision])

  const elegidas = useMemo(() => categoriasComparadas(datos, categorias), [datos, categorias])
  const ranking = useMemo(() => clasificacionComparada(datos, categorias, area), [datos, categorias, area])
  const maximo = Math.max(1, ...elegidas.map(c => c.personasInscritas))
  const cambiar = id => setCategorias(prev => prev.includes(id) ? prev.filter(x => x !== id) : [...prev, id])
  const limitar = categorias.length > 0
  const participacionesFiltradas = elegidas.reduce((s, c) => s + c.personasInscritas, 0)

  return <section className="comparacion-categorias">
    <header className="pagina__cabecera"><div>
      <h1>Comparación por categorías</h1>
      <p>Participación por categoría y puntos de las cinco áreas.</p>
    </div><div className="pagina__acciones">
      <button type="button" className="boton boton--claro" onClick={() => setRevision(v => v + 1)} disabled={cargando}>
        <Icono nombre="actualizar" tam={18} /> {cargando ? 'Actualizando…' : 'Actualizar'}
      </button>
    </div></header>
    {error && <p className="aviso aviso--error" role="alert">{error}</p>}
    {cargando && !datos && <p className="cargando" role="status">Consultando las estadísticas de VYNK…</p>}
    {datos && <>
      <div className="comparacion-categorias__indicadores">
        <div><span><span className="cifra__icono" data-icono="inscritos" aria-hidden="true"><Icono nombre="inscritos" tam={16} /></span>Participaciones activas</span><strong>{formato(datos.totales.participaciones)}</strong></div>
        <div><span><span className="cifra__icono" data-icono="grafico" aria-hidden="true"><Icono nombre="grafico" tam={16} /></span>Categorías</span><strong>{formato(datos.totales.categorias)}</strong></div>
        <div><span><span className="cifra__icono" data-icono="usuarios" aria-hidden="true"><Icono nombre="usuarios" tam={16} /></span>Equipos completos</span><strong>{formato(datos.totales.equiposCompletos)}</strong></div>
        <div><span><span className="cifra__icono" data-icono="trofeo" aria-hidden="true"><Icono nombre="trofeo" tam={16} /></span>Puntos oficiales</span><strong>{formato(datos.totales.puntosOficiales)}</strong></div>
      </div>
      <section className="tarjeta comparacion-categorias__tarjeta">
        <div className="comparacion-categorias__cabecera"><div><h2>Participación por categoría</h2>
          <p>{formato(participacionesFiltradas)} participaciones{limitar ? ' en la selección' : ''}</p></div>
          <button className="boton boton--claro" type="button" onClick={() => setCategorias([])} disabled={!limitar}>Ver todas</button>
        </div>
        <fieldset className="comparacion-categorias__filtros"><legend className="sr-only">Categorías a comparar</legend>
          {datos.categorias.map((c, i) => <label key={c.id} style={{ '--cat': visualCategoria(c.id, i).color }} className={categorias.includes(c.id) ? 'comparacion-categorias__filtro elegido' : 'comparacion-categorias__filtro'}>
            <input type="checkbox" checked={categorias.includes(c.id)} onChange={() => cambiar(c.id)} />{c.nombre}
          </label>)}
        </fieldset>
        {!elegidas.length ? <p className="comparacion-categorias__vacio">Aún no hay categorías registradas.</p> :
          <div className="comparacion-categorias__barras" role="list" aria-label="Comparación de participaciones">
            {elegidas.map((c, i) => <div role="listitem" key={c.id} className="comparacion-categorias__barra-fila" style={{ '--cat': visualCategoria(c.id, i).color }}>
              <div className="comparacion-categorias__barra-dato"><strong><span className="categoria-rango">{i + 1}</span><span className="categoria-icono"><Icono nombre={visualCategoria(c.id, i).icono} tam={14} /></span>{c.nombre}</strong><span><b>{formato(c.personasInscritas)}</b> participaciones · {c.actividades} {c.actividades === 1 ? 'actividad' : 'actividades'}</span></div>
              <div className="comparacion-categorias__pista" role="img" aria-label={`${c.personasInscritas} participaciones de ${c.nombre}`}>
                <span style={{ width: `${100 * c.personasInscritas / maximo}%` }} />
              </div>
              <div className="comparacion-categorias__detalles">
                {c.equiposCompletos + c.equiposIncompletos > 0 && <span>{c.equiposCompletos} de {c.equiposCompletos + c.equiposIncompletos} equipos completos</span>}
              </div>
            </div>)}</div>}
      </section>
      <section className="tarjeta comparacion-categorias__tarjeta">
        <div className="comparacion-categorias__cabecera"><div><h2>Puntos de las cinco áreas</h2>
          <p>{ranking.totalCompetencias} competencias con resultados · {formato(ranking.puntosTotales)} puntos</p></div>
          <label className="comparacion-categorias__selector">Filtrar área
            <select value={area} onChange={e => setArea(e.target.value)}>
              <option value="">Todas las áreas</option>
              {CINCO_AREAS.map(nombre => <option value={nombre} key={nombre}>{nombre}</option>)}
            </select>
          </label>
        </div>
        <div className="comparacion-categorias__tabla-wrap"><table className="comparacion-categorias__tabla"><thead><tr><th>Puesto</th><th>Área</th><th>Puntos</th><th>Primeros puestos</th><th>Desglose</th></tr></thead><tbody>
          {ranking.areas.map(a => <tr key={a.area} data-area={claveArea(a.area)}><td><span className={`posicion${a.puntos > 0 && MEDALLA[a.posicion] ? ` posicion--${MEDALLA[a.posicion]}` : ''}`}>{a.posicion}</span></td><th scope="row"><span className="tabla-copa__area"><Escudo id={departamentoDeArea(a.area)?.id} tam={26} decorativo /><strong>{a.area}</strong></span></th><td><strong className="comparacion-categorias__pts">{formato(a.puntos)}</strong></td><td>{a.primerosPuestos}</td>
            <td>{a.desglose.length ? <details><summary>Ver {a.desglose.length} resultados</summary><ul>
              {a.desglose.map((p, i) => <li key={`${p.actividadId}-${p.puesto}-${i}`}>{p.competencia} · {p.categoria}: puesto {p.puesto}, {p.puntos} pts</li>)}
            </ul></details> : <span className="comparacion-categorias__sin-puntos">Sin puntos</span>}</td></tr>)}
        </tbody></table></div>
      </section>
      <details className="nota-plegable">
        <summary>¿Cómo se calcula?</summary>
        <p>Las participaciones son inscripciones por actividad, no estudiantes únicos. Los puntos vienen solo de competencias publicadas y respetan el filtro de categorías; si una categoría no tiene resultados, suma cero.</p>
        <p>{datos.aclaracion}</p>
      </details>
    </>}
  </section>
}
