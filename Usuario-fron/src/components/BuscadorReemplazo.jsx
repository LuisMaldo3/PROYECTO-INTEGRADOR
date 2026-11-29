import { useEffect, useId, useRef, useState } from 'react'
import { buscarCandidatosReemplazo } from '../services/organizadorService'

const CORREO_TECSUP = /^[a-z0-9._%+-]+@tecsup\.edu\.pe$/i

const iniciales = (nombre = '') => nombre.split(/\s+/).filter(Boolean).slice(0, 2).map(p => p[0]).join('').toUpperCase() || '?'

/**
 * Elegir al estudiante de reemplazo: se escribe su nombre o su correo y aparecen los estudiantes activos más
 * parecidos (sin los que ya están en la actividad). Se elige con clic o con ↑ ↓ y Enter. Si no aparece, basta con
 * escribir su correo institucional completo.
 */
export function BuscadorReemplazo({ token, actividadId, elegido, onElegir, deshabilitado = false }) {
  const [texto, setTexto] = useState('')
  const [estado, setEstado] = useState({ cargando: false, error: '', lista: [], buscado: '' })
  const [abierto, setAbierto] = useState(false)
  const [activo, setActivo] = useState(-1)
  const idLista = useId()
  const entrada = useRef(null)

  useEffect(() => {
    const q = texto.trim()
    if (elegido || q.length < 2) { setEstado({ cargando: false, error: '', lista: [], buscado: '' }); return undefined }
    const ctrl = new AbortController()
    setEstado(e => ({ ...e, cargando: true, error: '' }))
    const espera = window.setTimeout(() => {
      buscarCandidatosReemplazo(token, actividadId, q, ctrl.signal)
        .then(lista => { if (!ctrl.signal.aborted) { setEstado({ cargando: false, error: '', lista, buscado: q }); setActivo(lista.length ? 0 : -1) } })
        .catch(e => { if (!ctrl.signal.aborted) setEstado({ cargando: false, error: e.message, lista: [], buscado: q }) })
    }, 250)
    return () => { window.clearTimeout(espera); ctrl.abort() }
  }, [texto, token, actividadId, elegido])

  function elegir(c) {
    onElegir(c)
    setAbierto(false)
    setTexto('')
  }

  function cambiar(valor) {
    setTexto(valor)
    setAbierto(true)
    // Un correo institucional completo también vale, aunque no salga en la lista.
    onElegir(CORREO_TECSUP.test(valor.trim()) ? { correo: valor.trim().toLowerCase(), nombre: '', manual: true } : null)
  }

  function teclas(e) {
    const n = estado.lista.length
    if (e.key === 'ArrowDown' && n) { e.preventDefault(); setAbierto(true); setActivo(i => (i + 1) % n) }
    else if (e.key === 'ArrowUp' && n) { e.preventDefault(); setActivo(i => (i - 1 + n) % n) }
    else if (e.key === 'Enter' && abierto && activo >= 0 && estado.lista[activo]) { e.preventDefault(); elegir(estado.lista[activo]) }
    else if (e.key === 'Escape') setAbierto(false)
  }

  // Ya elegido de la lista: se muestra como ficha, con opción de cambiar.
  if (elegido && !elegido.manual) {
    return <div className="org-buscador">
      <span className="org-buscador__etiqueta">Nuevo estudiante</span>
      <div className="org-buscador__ficha">
        <span className="org-buscador__avatar" aria-hidden="true">{iniciales(elegido.nombre)}</span>
        <span className="org-buscador__datos"><strong>{elegido.nombre}</strong><small>{elegido.correo}{elegido.area ? ` · ${elegido.area}` : ''}</small></span>
        <button type="button" className="org-boton org-boton--simple" disabled={deshabilitado}
          onClick={() => { onElegir(null); window.setTimeout(() => entrada.current?.focus(), 0) }}>Cambiar</button>
      </div>
    </div>
  }

  const q = texto.trim()
  const mostrarLista = abierto && q.length >= 2
  const sinResultados = mostrarLista && !estado.cargando && !estado.error && estado.buscado === q && estado.lista.length === 0
  return <div className="org-buscador">
    <label className="org-buscador__etiqueta" htmlFor={`${idLista}-entrada`}>Nuevo estudiante</label>
    <div className="org-buscador__campo">
      <svg className="org-buscador__lupa" viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" /></svg>
      <input
        id={`${idLista}-entrada`} ref={entrada} type="text" autoComplete="off" maxLength={254} disabled={deshabilitado}
        placeholder="Escribe su nombre o correo" value={texto}
        role="combobox" aria-expanded={mostrarLista} aria-controls={idLista} aria-autocomplete="list"
        aria-activedescendant={mostrarLista && activo >= 0 ? `${idLista}-${activo}` : undefined}
        onChange={e => cambiar(e.target.value)} onFocus={() => setAbierto(true)} onKeyDown={teclas}
        onBlur={() => window.setTimeout(() => setAbierto(false), 150)}
      />
      {estado.cargando && <span className="org-buscador__girando" aria-hidden="true" />}
    </div>
    {q.length > 0 && q.length < 2 && <small className="org-buscador__ayuda">Escribe al menos 2 letras.</small>}
    {mostrarLista && (estado.lista.length > 0 || sinResultados || estado.error) && <ul className="org-buscador__lista" id={idLista} role="listbox">
      {estado.lista.map((c, i) => <li key={c.id} id={`${idLista}-${i}`} role="option" aria-selected={i === activo}
        className={i === activo ? 'is-activo' : ''} onMouseEnter={() => setActivo(i)} onMouseDown={e => { e.preventDefault(); elegir(c) }}>
        <span className="org-buscador__avatar" aria-hidden="true">{iniciales(c.nombre)}</span>
        <span className="org-buscador__datos"><strong>{c.nombre}</strong><small>{c.correo}{c.area ? ` · ${c.area}` : ''}</small></span>
      </li>)}
      {sinResultados && <li className="org-buscador__vacio" role="option" aria-selected="false" aria-disabled="true">
        No encontramos a «{q}» entre los estudiantes con cuenta VYNK que aún no están en esta actividad.
        {CORREO_TECSUP.test(q) ? ' Se usará este correo; si no tiene cuenta, deberá registrarse primero.' : ' Prueba con otra parte de su nombre o escribe su correo @tecsup.edu.pe completo.'}
      </li>}
      {estado.error && <li className="org-buscador__vacio" role="option" aria-selected="false" aria-disabled="true">{estado.error}</li>}
    </ul>}
    {elegido?.manual && <small className="org-buscador__ayuda">Se usará el correo {elegido.correo}.</small>}
  </div>
}
