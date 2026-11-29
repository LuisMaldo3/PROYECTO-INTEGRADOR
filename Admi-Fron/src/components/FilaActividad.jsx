import Icono from './Iconos'
import MenuAcciones from './MenuAcciones'
import { urlPortada } from '../services/portadasService'
import { portadaTematica } from '../services/portadaTematica'
import { claveArea } from '../services/areas'
import { formatearFechaActividad, formatearHorario } from '../services/formatoActividad'

/**
 * Una fila de la tabla de actividades.
 * Nunca cambia el estado por sí misma: cuando se toca «Editar», «Resultados» o
 * «Cancelar», solo llama a la función que recibió por props. Quien decide qué
 * hacer con cada aviso es siempre el padre (PantallaActividades) o, para la
 * ventana de resultados, el listado que la contiene.
 */
export default function FilaActividad({ actividad: a, onEditar, onCancelar, onVerResultados }) {
  return (
    <tr className={a.estado === 'cancelada' ? 'fila--cancelada' : undefined} data-area={claveArea(a.areaTecsup)}>
      <td>
        <div className="actividad-admin__principal">
          <img className="actividad-admin__foto" src={a.portada?.url ? urlPortada(a.portada) : portadaTematica(a)} alt={`Portada de ${a.nombre}`} loading="lazy" referrerPolicy="no-referrer" />
          <div className="celda-principal" title={a.descripcion}>
            <strong>{a.nombre}</strong>
            {a.estado === 'cancelada' && <span className="estado-cancelada">Cancelada</span>}
          </div>
        </div>
      </td>
      <td>
        <span className={`etiqueta etiqueta--${a.tipoActividad === 'competencia' ? 'concurso' : a.categoria?.id ?? 'sin'}`}>{a.tipoActividad === 'competencia' ? 'Competencia' : a.categoria?.nombre ?? '—'}</span>
        {a.areaTecsup && <span className="area-punto" data-area={claveArea(a.areaTecsup)}>{a.areaTecsup}</span>}
      </td>
      <td>
        {a.ubicacion ? (
          <span className="hora">
            <Icono nombre="ubicacion" tam={16} /> {a.ubicacion.nombre}
          </span>
        ) : (
          <span className="sin-dato">Sin ubicación</span>
        )}
      </td>
      <td>
        <span className="fecha-hora">
          <strong className={a.fecha ? undefined : 'sin-dato'}>{formatearFechaActividad(a.fecha)}</strong>
          {a.horaInicio ? <small>{formatearHorario(a.horaInicio, a.horaFin)}</small> : <small className="sin-dato">Sin horario</small>}
        </span>
      </td>
      <td className="tabla__acciones-celda">
        <div className="acciones-actividad">
          <button type="button" className="boton boton--chico" disabled={a.estado === 'cancelada'} onClick={() => onEditar(a)}><Icono nombre="editar" tam={14} />Editar</button>
          <MenuAcciones
            etiqueta={`Más acciones de ${a.nombre}`}
            acciones={[
              a.tipoActividad === 'competencia' && { texto: 'Ver resultados', icono: 'trofeo', onClick: () => onVerResultados(a) },
              a.tipoActividad === 'competencia' && a.estado !== 'cancelada' && { separador: true },
              a.estado !== 'cancelada' && { texto: 'Cancelar actividad', icono: 'cerrar', peligro: true, onClick: () => onCancelar(a) },
            ]}
          />
        </div>
      </td>
    </tr>
  )
}
