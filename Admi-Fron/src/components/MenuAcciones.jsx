import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import Icono from './Iconos'

/**
 * Menú «⋯» de acciones de una fila (patrón de tablas profesionales:
 * una acción principal visible y el resto agrupado aquí).
 * acciones: [{ texto, icono, onClick, peligro, deshabilitado, separador }]
 */
export default function MenuAcciones({ etiqueta, acciones }) {
  const [abierto, setAbierto] = useState(false)
  const [pos, setPos] = useState({ top: 0, left: 0 })
  const boton = useRef(null)
  const menu = useRef(null)
  const visibles = acciones.filter(Boolean)

  useLayoutEffect(() => {
    if (!abierto || !boton.current) return
    const r = boton.current.getBoundingClientRect()
    const alto = menu.current?.offsetHeight ?? 0
    const abajo = r.bottom + 6 + alto < window.innerHeight
    setPos({ top: abajo ? r.bottom + 6 : r.top - alto - 6, left: Math.max(8, r.right - 208) })
    menu.current?.querySelector('button:not(:disabled)')?.focus()
  }, [abierto])

  useEffect(() => {
    if (!abierto) return undefined
    const cerrar = (e) => {
      if (menu.current?.contains(e.target) || boton.current?.contains(e.target)) return
      setAbierto(false)
    }
    const tecla = (e) => {
      if (e.key === 'Escape') { setAbierto(false); boton.current?.focus() }
      if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault()
        const items = [...(menu.current?.querySelectorAll('button:not(:disabled)') ?? [])]
        const i = items.indexOf(document.activeElement)
        items[(i + (e.key === 'ArrowDown' ? 1 : -1) + items.length) % items.length]?.focus()
      }
    }
    const fuera = () => setAbierto(false)
    document.addEventListener('mousedown', cerrar)
    document.addEventListener('keydown', tecla)
    window.addEventListener('scroll', fuera, true)
    window.addEventListener('resize', fuera)
    return () => {
      document.removeEventListener('mousedown', cerrar)
      document.removeEventListener('keydown', tecla)
      window.removeEventListener('scroll', fuera, true)
      window.removeEventListener('resize', fuera)
    }
  }, [abierto])

  if (!visibles.length) return null

  return (
    <>
      <button
        ref={boton}
        type="button"
        className="menu-acciones__disparador"
        aria-haspopup="menu"
        aria-expanded={abierto}
        aria-label={etiqueta}
        title="Más acciones"
        onClick={() => setAbierto((v) => !v)}
      >
        <Icono nombre="mas-opciones" tam={18} />
      </button>
      {abierto && (
        <div ref={menu} className="menu-acciones" role="menu" style={{ top: pos.top, left: pos.left }}>
          {visibles.map((a, i) => a.separador
            ? <div key={`s${i}`} className="menu-acciones__separador" role="separator" />
            : (
              <button
                key={a.texto}
                type="button"
                role="menuitem"
                className={a.peligro ? 'menu-acciones__item menu-acciones__item--peligro' : 'menu-acciones__item'}
                disabled={a.deshabilitado}
                onClick={() => { setAbierto(false); a.onClick() }}
              >
                {a.icono && <Icono nombre={a.icono} tam={16} />}{a.texto}
              </button>
            ))}
        </div>
      )}
    </>
  )
}
