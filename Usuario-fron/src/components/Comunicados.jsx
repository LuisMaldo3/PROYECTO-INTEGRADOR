import { useEffect, useRef, useState } from 'react'
import { tiempoRelativo } from '../services/tiempoRelativo'
import { urlImagenActividad } from '../services/portadaActividad'

const MINUTO = 60 * 1000
const fechaCompleta = (iso) => iso ? new Intl.DateTimeFormat('es-PE', { dateStyle: 'full', timeStyle: 'short' }).format(new Date(iso)) : ''
const fechaCorta = (iso) => iso ? new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(iso)) : ''
const esReciente = (iso) => Boolean(iso) && Date.now() - Date.parse(iso) < 3 * 24 * 60 * MINUTO
const cuando = (iso) => tiempoRelativo(iso) || fechaCorta(iso)

const IconoMegafono = () => <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true"><path d="M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1Z" /><path d="M15.5 8.5a5 5 0 0 1 0 7M18.5 5.5a9 9 0 0 1 0 13" /></svg>
const IconoCerrar = () => <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" aria-hidden="true"><path d="M6 6l12 12M18 6 6 18" /></svg>

function Portada({ aviso, fallida, onFalla, className }) {
  if (!aviso.portada?.url || fallida) return null
  return <img className={className} src={urlImagenActividad({ portada: aviso.portada })} alt="" referrerPolicy="no-referrer"
    ref={el => { if (el?.complete && el.naturalWidth === 0) onFalla(aviso.id) }} onError={() => onFalla(aviso.id)} />
}

/** Ventana para leer un comunicado completo. Usa <dialog>: foco atrapado, Escape y fondo bloqueado. */
function LecturaComunicado({ aviso, fallida, onFalla, onCerrar }) {
  const ref = useRef(null)
  useEffect(() => {
    const d = ref.current
    if (aviso && d && !d.open) d.showModal?.()
    if (!aviso && d?.open) d.close()
  }, [aviso])
  return (
    <dialog ref={ref} className="comunicado-lectura" aria-labelledby="comunicado-titulo" onClose={onCerrar}
      onClick={e => { if (e.target === ref.current) onCerrar() }}>
      {aviso && <article>
        <header className="comunicado-lectura__cabecera">
          <span className="comunicado-lectura__icono" aria-hidden="true"><IconoMegafono /></span>
          <div>
            <p className="comunicado-lectura__meta">Comunicado oficial de Tecsup · <time dateTime={aviso.publicadoEn}>{fechaCompleta(aviso.publicadoEn)}</time></p>
            <h2 id="comunicado-titulo">{aviso.titulo}</h2>
          </div>
          <button type="button" className="comunicado-lectura__cerrar" onClick={onCerrar} aria-label="Cerrar comunicado"><IconoCerrar /></button>
        </header>
        <Portada aviso={aviso} fallida={fallida} onFalla={onFalla} className="comunicado-lectura__foto" />
        <div className="comunicado-lectura__texto">{String(aviso.mensaje || '').split(/\n{2,}/).map((p, i) => <p key={i}>{p}</p>)}</div>
        {aviso.portada?.tipo === 'commons' && aviso.portada?.creditoUrl && <a className="vynk-credito-aviso" href={aviso.portada.creditoUrl} target="_blank" rel="noopener noreferrer">Foto: {aviso.portada.autor || 'Wikimedia Commons'}</a>}
        <footer><button type="button" className="vynk-up-btn vynk-up-btn--primary" onClick={onCerrar}>Entendido</button></footer>
      </article>}
    </dialog>
  )
}

/**
 * Comunicados de Tecsup: el más reciente destacado y los demás en una lista con vista previa.
 * Cada uno se lee completo en una ventana.
 */
export function Comunicados({ lista, cargando, error, onReintentar, imagenFallida, onImagenFallida }) {
  const [abierto, setAbierto] = useState(null)
  const [destacado, ...otros] = lista
  const nuevos = lista.filter(a => esReciente(a.publicadoEn)).length
  return (
    <section className="comunicados" aria-labelledby="comunicados-titulo">
      <div className="comunicados__cabecera">
        <h2 id="comunicados-titulo">Comunicados</h2>
        {lista.length > 0 && <span className="comunicados__total">{nuevos > 0 ? `${nuevos} ${nuevos === 1 ? 'nuevo' : 'nuevos'}` : `${lista.length} publicados`}</span>}
      </div>

      {cargando && <div className="comunicados__esqueleto" role="status" aria-label="Cargando comunicados"><span /><span /><span /></div>}
      {!cargando && error && lista.length === 0 && <div className="inicio-panel__error" role="alert">{error} <button type="button" onClick={onReintentar}>Reintentar</button></div>}
      {!cargando && !error && lista.length === 0 && <div className="comunicados__vacio">
        <span aria-hidden="true"><IconoMegafono /></span>
        <div><strong>No hay comunicados por ahora</strong><p>Cuando Tecsup publique uno, aparecerá aquí.</p></div>
      </div>}

      {destacado && <article className="comunicado-destacado">
        <div className="comunicado-destacado__cuerpo">
          <p className="comunicado-destacado__meta">
            <span className="comunicado-etiqueta">Comunicado oficial</span>
            {esReciente(destacado.publicadoEn) && <span className="comunicado-nuevo">Nuevo</span>}
            <time dateTime={destacado.publicadoEn} title={fechaCorta(destacado.publicadoEn)}>{cuando(destacado.publicadoEn)}</time>
          </p>
          <h3>{destacado.titulo}</h3>
          <p className="comunicado-destacado__texto">{destacado.mensaje}</p>
          <button type="button" className="comunicado-destacado__leer" onClick={() => setAbierto(destacado)}>Leer comunicado</button>
        </div>
        <Portada aviso={destacado} fallida={imagenFallida[destacado.id]} onFalla={onImagenFallida} className="comunicado-destacado__foto" />
      </article>}

      {otros.length > 0 && <ul className="comunicados__lista">{otros.slice(0, 5).map(aviso => <li key={aviso.id}>
        <button type="button" className="comunicado-fila" onClick={() => setAbierto(aviso)}>
          <span className="comunicado-fila__icono" aria-hidden="true"><IconoMegafono /></span>
          <span className="comunicado-fila__texto">
            <span className="comunicado-fila__titulo">{aviso.titulo}{esReciente(aviso.publicadoEn) && <span className="comunicado-nuevo">Nuevo</span>}</span>
            <span className="comunicado-fila__resumen">{aviso.mensaje}</span>
          </span>
          <time className="comunicado-fila__cuando" dateTime={aviso.publicadoEn} title={fechaCorta(aviso.publicadoEn)}>{cuando(aviso.publicadoEn)}</time>
        </button>
      </li>)}</ul>}

      <LecturaComunicado aviso={abierto} fallida={abierto ? imagenFallida[abierto.id] : false} onFalla={onImagenFallida} onCerrar={() => setAbierto(null)} />
    </section>
  )
}
