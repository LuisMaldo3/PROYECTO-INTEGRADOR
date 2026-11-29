import { useEffect, useState } from 'react'
import { actividadSeleccionada, moverDepartamento, obtenerInscritos, obtenerHistorialReemplazos, quitarInscrito, reemplazarInscrito } from '../services/organizadorService'
import { OrganizadorAlumno, OrganizadorSinInscritos } from './OrganizadorAlumno'
import { BuscadorReemplazo } from './BuscadorReemplazo'

export function OrganizadorInscritos({ token }) {
  const actividadId = actividadSeleccionada(window.location.hash)
  const [datos, setDatos] = useState({ cargando: true, error: '', actividad: null, inscritos: [] })
  const [revision, setRevision] = useState(0)
  const [historial, setHistorial] = useState({ cargando: true, error: '', historial: [], total: 0 })
  const [busqueda, setBusqueda] = useState('')
  const [consulta, setConsulta] = useState('')
  const [seleccionado, setSeleccionado] = useState(null)
  const [nuevo, setNuevo] = useState(null)
  const [motivo, setMotivo] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [errorCambio, setErrorCambio] = useState('')
  useEffect(() => {
    const temporizador = window.setTimeout(() => setConsulta(busqueda.trim()), 350)
    return () => window.clearTimeout(temporizador)
  }, [busqueda])
  useEffect(() => {
    const ctrl = new AbortController()
    obtenerInscritos(token, actividadId, ctrl.signal, consulta)
      .then(res => { if (!ctrl.signal.aborted) setDatos({ cargando: false, error: '', ...res }) })
      .catch(e => { if (!ctrl.signal.aborted) setDatos({ cargando: false, error: e.message, actividad: null, inscritos: [] }) })
    return () => ctrl.abort()
  }, [token, actividadId, revision, consulta])
  useEffect(() => {
    const ctrl = new AbortController()
    setHistorial(previo => ({ ...previo, cargando: true, error: '' }))
    obtenerHistorialReemplazos(token, actividadId, ctrl.signal)
      .then(res => { if (!ctrl.signal.aborted) setHistorial({ cargando: false, error: '', ...res }) })
      .catch(error => { if (!ctrl.signal.aborted) setHistorial({ cargando: false, error: error.message, historial: [], total: 0 }) })
    return () => ctrl.abort()
  }, [token, actividadId, revision])
  function fechaLegible(valor) {
    if (!valor) return 'Fecha no disponible'
    const fecha = new Date(valor)
    return Number.isNaN(fecha.getTime()) ? 'Fecha no disponible'
      : new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' }).format(fecha)
  }
  function elegir(alumno) {
    setSeleccionado(alumno)
    setNuevo(null)
    setMotivo('')
    setMensaje('')
    setErrorCambio('')
  }
  function cerrar() { if (!guardando) setSeleccionado(null) }
  async function confirmar(evento) {
    evento.preventDefault()
    if (!seleccionado || guardando) return
    setGuardando(true)
    setErrorCambio('')
    setMensaje('')
    try {
      await reemplazarInscrito(token, actividadId, seleccionado.inscripcionId, nuevo?.correo, motivo)
      setMensaje(`Listo: ${nuevo?.nombre || nuevo?.correo} reemplaza a ${seleccionado.nombre}. El límite de cupos no cambió.`)
      setSeleccionado(null)
      setBusqueda('')
      setRevision(n => n + 1)
    } catch (error) {
      setErrorCambio(error.message)
    } finally { setGuardando(false) }
  }
  async function mover(alumno, departamento) {
    const destino = (datos.departamentos || []).find(d => d.id === departamento)
    if (!destino || guardando) return
    if (!window.confirm(`¿Mover a ${alumno.nombre} al equipo de ${destino.nombre}?`)) { setRevision(n => n + 1); return }
    setGuardando(true); setMensaje(''); setErrorCambio('')
    try {
      await moverDepartamento(token, actividadId, alumno.inscripcionId, departamento)
      setMensaje(`${alumno.nombre} ahora está en el equipo de ${destino.nombre}.`)
    } catch (error) { setErrorCambio(error.message) }
    finally { setGuardando(false); setRevision(n => n + 1) }
  }
  async function quitar(alumno) {
    if (guardando || !window.confirm(`¿Quitar a ${alumno.nombre} de esta competencia? Su cupo quedará libre.`)) return
    setGuardando(true); setMensaje(''); setErrorCambio('')
    try {
      await quitarInscrito(token, actividadId, alumno.inscripcionId)
      setMensaje(`${alumno.nombre} ya no está inscrito en esta competencia.`)
    } catch (error) { setErrorCambio(error.message) }
    finally { setGuardando(false); setRevision(n => n + 1) }
  }
  const activa = datos.actividad?.estado === 'programada'
  return (
    <div className="org-pagina">
      <a className="org-regresar" href="#/organizador-actividades">Volver a mis actividades</a>
      <div className="org-seccion-titulo org-seccion-titulo--lista org-inscritos__cabecera">
        <div>
          <h2>{datos.actividad?.nombre || 'Participantes'}</h2>
          <span className="org-contador">{consulta ? `${datos.inscritos.length} de ${datos.totalInscritos ?? '—'} participantes` : `${datos.totalInscritos ?? datos.inscritos.length} participantes inscritos`}</span>
        </div>
        <div className="org-acciones"><button type="button" className="org-boton org-boton--suave" onClick={() => setRevision(n => n + 1)}>Actualizar</button></div>
      </div>
      <ul className="org-inscritos__datos" aria-label="Resumen de cupos">
        <li><span>Cupo máximo</span><strong>{datos.actividad?.maximoParticipantes ?? '—'} {datos.actividad?.unidadCupo === 'equipos' ? 'equipos' : 'estudiantes'}</strong></li>
        {datos.actividad?.modalidad === 'equipos' && !datos.cargando && !datos.error && (datos.inscritos.some(x => x.porDepartamento)
          ? <li><span>Departamentos con inscritos</span><strong>{new Set(datos.inscritos.map(x => x.departamento).filter(Boolean)).size} de 5</strong></li>
          : <li><span>Equipos habilitados</span><strong>{datos.equiposConfirmados ?? 0} de {datos.equiposRegistrados ?? 0}</strong></li>)}
        <li><span>Reemplazos</span><strong>{activa ? 'Permitidos' : 'Cerrados'}</strong></li>
      </ul>
      <div className="org-filtros org-inscritos__filtros">
        <label className="org-buscar"><span aria-hidden="true">⌕</span><input type="search" value={busqueda} maxLength={100} onChange={e => setBusqueda(e.target.value)} placeholder="Buscar estudiante, correo, equipo o área" aria-label="Buscar participantes por nombre, correo, equipo o área" /></label>
        {busqueda && <button className="org-boton org-boton--simple" type="button" onClick={() => setBusqueda('')}>Limpiar búsqueda</button>}
      </div>
      {mensaje && <div className="org-exito" role="status">{mensaje}</div>}
      {errorCambio && !seleccionado && <div className="org-alerta" role="alert">{errorCambio}</div>}
      {datos.areaEncargada && <p className="org-nota">Eres el encargado de <strong>{datos.areaEncargada}</strong>: ves a los estudiantes de tu departamento y puedes quitarlos. Para cambiar a alguien de departamento, habla con el organizador general de la actividad.</p>}
      {datos.cargando && <div className="org-cargando" role="status">Buscando estudiantes inscritos…</div>}
      {datos.error && <div className="org-alerta" role="alert">{datos.error}<p><button onClick={() => setRevision(n => n + 1)} type="button">Reintentar</button></p></div>}
      {!datos.cargando && !datos.error && datos.inscritos.length === 0 && (consulta
        ? <div className="org-vacio" role="status"><div className="org-vacio__icono">⌕</div><h3>No encontramos participantes</h3><p>No hay resultados para «{consulta}».</p><button type="button" className="org-boton org-boton--suave" onClick={() => setBusqueda('')}>Mostrar todos</button></div>
        : <OrganizadorSinInscritos />)}
      {!datos.cargando && !datos.error && datos.inscritos.length > 0 && <div className="org-lista"><div className="org-lista__encabezado"><span>Estudiante</span><span>Acción</span></div>{datos.inscritos.map((a, i) => <OrganizadorAlumno alumno={a} key={a.inscripcionId || a.estudianteId} indice={i} onReemplazar={elegir} bloqueado={!activa || guardando}
          departamentos={datos.departamentos} onMover={mover} onQuitar={quitar} />)}</div>}
      <section className="org-historial" aria-labelledby="org-titulo-historial">
        <div className="org-historial__encabezado">
          <div>
            <h3 id="org-titulo-historial">Historial de reemplazos</h3>
          </div>
          <span className="org-contador">{historial.total} {historial.total === 1 ? 'reemplazo' : 'reemplazos'}</span>
        </div>
        {historial.cargando && <p role="status">Cargando historial de reemplazos…</p>}
        {historial.error && <div className="org-alerta" role="alert">{historial.error}<button className="org-boton org-boton--simple" type="button" onClick={() => setRevision(n => n + 1)}>Reintentar</button></div>}
        {!historial.cargando && !historial.error && historial.historial.length === 0 && <p className="org-historial__vacio">Sin reemplazos por ahora. El cupo máximo no cambia al reemplazar.</p>}
        {!historial.cargando && !historial.error && historial.historial.length > 0 && <div className="org-historial__lista">
          {historial.historial.map((cambio, i) => <article className="org-historial__fila" key={`${cambio.inscripcionId}-${cambio.fecha}-${i}`}>
            <div className="org-historial__fecha">{fechaLegible(cambio.fecha)}</div>
            <div className="org-historial__personas"><strong>{cambio.estudianteRetirado || 'Estudiante anterior'}</strong><span aria-label="sustituido por">→</span><strong>{cambio.estudianteNuevo || 'Estudiante nuevo'}</strong></div>
            {cambio.nombreEquipo && <p><b>Equipo:</b> {cambio.nombreEquipo}</p>}
            <p><b>Motivo:</b> {cambio.motivo || 'No registrado'}</p>
          </article>)}
          {historial.total > historial.historial.length && <p className="org-historial__vacio">Se muestran los últimos {historial.historial.length} de {historial.total} reemplazos.</p>}
        </div>}
      </section>
      {seleccionado && <div className="org-reemplazo-fondo" role="presentation" onClick={cerrar}>
        <section className="org-reemplazo" role="dialog" aria-modal="true" aria-labelledby="titulo-reemplazo" onClick={e => e.stopPropagation()}>
          <div className="org-reemplazo__encabezado"><div><h3 id="titulo-reemplazo">Reemplazar inscrito</h3></div><button type="button" aria-label="Cerrar" className="org-boton org-boton--simple" disabled={guardando} onClick={cerrar}>✕</button></div>
          <p>Sale <strong>{seleccionado.nombre}</strong> y entra en su lugar el estudiante que elijas. Solo aparecen estudiantes con cuenta VYNK activa que aún no están en esta actividad. <strong>El cupo máximo no cambia.</strong></p>
          {seleccionado.nombreEquipo && <p className="org-reemplazo__equipo">Equipo: {seleccionado.nombreEquipo}. El nuevo estudiante ocupará su lugar en este mismo equipo.</p>}
          <form onSubmit={confirmar} className="org-reemplazo__formulario">
            <BuscadorReemplazo token={token} actividadId={actividadId} elegido={nuevo} onElegir={c => { setNuevo(c); setErrorCambio('') }} deshabilitado={guardando} />
            <label>Motivo del reemplazo<textarea required minLength={5} maxLength={400} rows={3} placeholder="Explica brevemente el cambio" value={motivo} onChange={e => setMotivo(e.target.value)} /></label>
            {errorCambio && <p className="org-alerta" role="alert">{errorCambio}</p>}
            <div className="org-reemplazo__acciones"><button type="button" className="org-boton org-boton--simple" disabled={guardando} onClick={cerrar}>Cancelar</button><button type="submit" disabled={guardando || !nuevo?.correo || motivo.trim().length < 5} className="org-boton org-boton--primario">{guardando ? 'Reemplazando…' : 'Confirmar reemplazo'}</button></div>
          </form>
        </section>
      </div>}
    </div>
  )
}
