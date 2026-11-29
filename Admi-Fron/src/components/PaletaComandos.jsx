import { useEffect, useMemo, useRef, useState } from 'react'
import Icono from './Iconos'
import { GRUPOS, OPCIONES } from './menuOpciones'

const normalizar = (t) => t.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase()

/**
 * Paleta de comandos (Ctrl/⌘ + K): busca e ir a cualquier pantalla con el teclado.
 * El padre la monta solo cuando está abierta.
 * extras: acciones adicionales [{ id, titulo, icono, accion }]
 */
export default function PaletaComandos({ onCerrar, onIr, extras = [] }) {
  const [texto, setTexto] = useState('')
  const [activo, setActivo] = useState(0)
  const entrada = useRef(null)

  const resultados = useMemo(() => {
    const q = normalizar(texto.trim())
    const paginas = OPCIONES.map((op) => ({ ...op, grupoTitulo: GRUPOS.find((g) => g.id === op.grupo)?.titulo, tipo: 'pagina' }))
    const acciones = extras.map((a) => ({ ...a, grupoTitulo: 'Acciones', tipo: 'accion' }))
    return [...paginas, ...acciones].filter((r) => !q || normalizar(`${r.titulo} ${r.grupoTitulo}`).includes(q))
  }, [texto, extras])

  // La paleta se monta solo al abrirse, así siempre empieza vacía y con el foco en el buscador
  useEffect(() => { entrada.current?.focus() }, [])

  function elegir(r) {
    if (!r) return
    onCerrar()
    if (r.tipo === 'pagina') onIr(r.id)
    else r.accion()
  }

  function tecla(e) {
    if (e.key === 'ArrowDown') { e.preventDefault(); setActivo((i) => Math.min(i + 1, resultados.length - 1)) }
    if (e.key === 'ArrowUp') { e.preventDefault(); setActivo((i) => Math.max(i - 1, 0)) }
    if (e.key === 'Enter') { e.preventDefault(); elegir(resultados[activo]) }
    if (e.key === 'Escape') onCerrar()
  }

  let grupoAnterior = null
  return (
    <div className="paleta" role="presentation" onMouseDown={(e) => e.target === e.currentTarget && onCerrar()}>
      <div className="paleta__ventana" role="dialog" aria-modal="true" aria-label="Buscar pantalla o acción">
        <label className="paleta__buscar">
          <Icono nombre="buscar" tam={18} />
          <input
            ref={entrada}
            value={texto}
            onChange={(e) => { setTexto(e.target.value); setActivo(0) }}
            onKeyDown={tecla}
            placeholder="Buscar pantalla o acción…"
            aria-label="Buscar pantalla o acción"
            aria-controls="paleta-resultados"
            aria-activedescendant={resultados[activo] ? `paleta-${resultados[activo].id}` : undefined}
          />
          <kbd>Esc</kbd>
        </label>
        <ul className="paleta__lista" id="paleta-resultados" role="listbox">
          {resultados.length === 0 && <li className="paleta__vacio">Sin resultados para «{texto}»</li>}
          {resultados.map((r, i) => {
            const titulo = r.grupoTitulo !== grupoAnterior ? r.grupoTitulo : null
            grupoAnterior = r.grupoTitulo
            return (
              <li key={r.id} role="presentation">
                {titulo && <p className="paleta__grupo">{titulo}</p>}
                <button
                  type="button"
                  id={`paleta-${r.id}`}
                  role="option"
                  aria-selected={i === activo}
                  className="paleta__item"
                  style={{ '--c': r.color ?? 'var(--texto-2)' }}
                  onMouseMove={() => setActivo(i)}
                  onClick={() => elegir(r)}
                >
                  <span className="paleta__icono"><Icono nombre={r.icono} tam={16} /></span>
                  <span>{r.titulo}</span>
                  {i === activo && <Icono nombre="flecha-derecha" tam={15} />}
                </button>
              </li>
            )
          })}
        </ul>
        <p className="paleta__pie"><span><kbd>↑</kbd><kbd>↓</kbd> moverse</span><span><kbd>Enter</kbd> abrir</span></p>
      </div>
    </div>
  )
}
