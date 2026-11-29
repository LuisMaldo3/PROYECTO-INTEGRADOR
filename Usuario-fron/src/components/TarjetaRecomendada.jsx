import { claveArea } from '../services/areas'
import { bloqueDia, estadoCupos, estiloCategoria, nombreDia, rangoHoras } from '../services/presentacion'
import { cabeEnHorario } from '../services/compatibilidadHorario'
import { urlImagenActividad, creditoPortada, imagenTematicaActividad } from '../services/portadaActividad'
import { enlaceActividad } from './DetalleActividad'
import Icono from './Iconos'

/**
 * Sugerencia de «Para ti» con el mismo diseño que el catálogo (portada, fecha, color del área), más el motivo
 * y un sello de horario: verde si cabe en tus horas libres, ámbar si hay que revisarlo.
 */
export function TarjetaRecomendada({ actividad: a, onDescartar, deshabilitado = false }) {
  const categoria = estiloCategoria({ id: a.categoriaId })
  const cupos = estadoCupos(a.cuposDisponibles)
  const foto = urlImagenActividad(a) || imagenTematicaActividad(a)
  const credito = creditoPortada(a)
  const lugar = typeof a.ubicacion === 'string' ? a.ubicacion : a.ubicacion?.nombre || 'Ubicación por confirmar'
  const cabe = cabeEnHorario(a)
  const esCompetencia = a.tipoActividad === 'competencia'
  return <article className="vynk-up-card rec-card" data-area={claveArea(a.areaTecsup)}>
    <a href={enlaceActividad(a.id)} className="vynk-up-card__media" tabIndex={-1} aria-hidden="true">
      <img src={foto} onError={e => { e.currentTarget.onerror = null; e.currentTarget.src = imagenTematicaActividad(a) }} alt="" loading="lazy" />
      <span className="vynk-up-card__date"><strong>{a.fecha?.slice(8, 10) || '—'}</strong>{bloqueDia(a.fecha)?.mes || ''}</span>
    </a>
    {credito && <a href={credito.url} className="vynk-up-card__credit" target="_blank" rel="noopener noreferrer">{credito.texto}</a>}
    <div className="vynk-up-card__cuerpo">
      <div className="vynk-up-card__top">
        <span className={`categoria categoria--${esCompetencia ? 'concurso' : categoria.clase}`}>{esCompetencia ? 'Competencia' : categoria.nombre}</span>
        <span className={`cupos cupos--${cupos.tono}`}>{cupos.texto}</span>
      </div>
      <h3><a className="vynk-up-card__link" href={enlaceActividad(a.id)}>{a.nombre}</a></h3>
      {a.areaTecsup && <span className="vynk-tarjeta-area">{a.areaTecsup}</span>}
      <div className="vynk-up-card__info">
        <span><Icono nombre="calendario" tamano={16}/>{nombreDia(a.fecha)} · {rangoHoras(a.horaInicio, a.horaFin)}</span>
        <span><Icono nombre="ubicacion" tamano={16}/>{lugar}</span>
      </div>
      <p className={`rec-card__sello ${cabe ? 'rec-card__sello--ok' : 'rec-card__sello--revisar'}`}>
        {cabe ? 'Cabe en tus horas libres' : 'Revisa tu horario'}
      </p>
      {a.motivo && <p className="rec-card__motivo">{a.motivo}</p>}
      <div className="rec-card__acciones">
        <a className="vynk-up-btn vynk-up-btn--primary" href={enlaceActividad(a.id)}>Ver detalles</a>
        <button type="button" className="rec-card__descartar" onClick={onDescartar} disabled={deshabilitado} aria-label={`No me interesa ${a.nombre}`}>
          No me interesa
        </button>
      </div>
    </div>
  </article>
}
