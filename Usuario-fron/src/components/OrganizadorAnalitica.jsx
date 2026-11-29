import { useEffect, useState } from 'react'
import { generarResumenOrganizadorIA, obtenerParticipacionOrganizador } from '../services/organizadorService'
import './OrganizadorAnalitica.css'

/** US-60/US-61: análisis basado en inscripciones reales, sin registrar asistencia. */
export function OrganizadorAnalitica({ token, actividadId, revision = 0 }) {
  const [indicadores, setIndicadores] = useState({ cargando: true, error: '', datos: null })
  const [ia, setIa] = useState({ cargando: false, texto: '', origen: '', aviso: '', error: '' })

  useEffect(() => {
    const control = new AbortController()
    setIndicadores({ cargando: true, error: '', datos: null })
    setIa({ cargando: false, texto: '', origen: '', aviso: '', error: '' })
    obtenerParticipacionOrganizador(token, actividadId, control.signal)
      .then(datos => {
        if (!control.signal.aborted) setIndicadores({ cargando: false, error: '', datos })
      })
      .catch(error => {
        if (!control.signal.aborted) setIndicadores({ cargando: false, error: error.message, datos: null })
      })
    return () => control.abort()
  }, [token, actividadId, revision])

  async function generar() {
    if (ia.cargando) return
    setIa({ cargando: true, texto: '', origen: '', aviso: '', error: '' })
    try {
      const respuesta = await generarResumenOrganizadorIA(token, actividadId)
      setIa({ cargando: false, texto: respuesta.resumen || '', origen: respuesta.origen || '',
        aviso: respuesta.aviso || '', error: '' })
      if (respuesta.datos) setIndicadores({ cargando: false, error: '', datos: respuesta.datos })
    } catch (error) {
      setIa({ cargando: false, texto: '', origen: '', aviso: '', error: error.message })
    }
  }

  const d = indicadores.datos
  const porcentaje = d?.porcentajeParticipacion == null ? null : Number(d.porcentajeParticipacion)

  return <section className="org-analitica org-ocupacion__panel" aria-labelledby="org-analitica-titulo">
    <div className="org-analitica__cabecera">
      <div>
        <h3 id="org-analitica-titulo">Resumen con IA</h3>
        <p>Basado en inscripciones activas, no en asistencia.</p></div>
      <button className="org-boton org-boton--primario" type="button" disabled={!d || ia.cargando}
        onClick={generar}>{ia.cargando ? 'Generando resumen…' : 'Generar con IA'}</button>
    </div>
    {indicadores.cargando && <p role="status">Consultando estadísticas actuales…</p>}
    {indicadores.error && <p className="org-ocupacion__alerta" role="alert">{indicadores.error}</p>}
    {d && <div className="org-analitica__estadisticas">
      <div><span>Nivel de participación</span><strong>{porcentaje == null ? '—' : `${porcentaje}%`}</strong>
        <small>{porcentaje == null ? 'Sin capacidad definida' : d.nivel === 'alto' ? 'Ocupación alta' : d.nivel === 'medio' ? 'Ocupación media' : 'Ocupación baja'}</small></div>
      <div><span>Reemplazos registrados</span><strong>{d.reemplazosRegistrados ?? 0}</strong></div>
    </div>}
    <div className="org-analitica__respuesta" aria-live="polite">
      {ia.cargando && <p role="status">Gemini está analizando las estadísticas agrupadas…</p>}
      {ia.error && <p className="org-ocupacion__alerta" role="alert">{ia.error}</p>}
      {ia.texto && ia.origen === 'gemini' && <p className="org-analitica__texto">{ia.texto}</p>}
      {ia.aviso && <p className="org-analitica__nota" role={ia.texto ? 'status' : 'alert'}>{ia.aviso}</p>}
      {!ia.cargando && !ia.texto && !ia.error && !ia.aviso && <p className="org-analitica__pista">Pulsa «Generar con IA» para obtener el resumen.</p>}
    </div>
  </section>
}
