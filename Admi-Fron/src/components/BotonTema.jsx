import { useEffect, useState } from 'react'
import Icono from './Iconos'
import { aplicarTema, leerTema } from '../services/tema'

/** Interruptor de modo claro / oscuro. */
export default function BotonTema({ className = '' }) {
  const [tema, setTema] = useState(() => (typeof document !== 'undefined' && document.documentElement.dataset.tema) || leerTema())
  const oscuro = tema === 'oscuro'

  // Se mantiene al día si el tema cambia desde otro lugar (por ejemplo, la paleta Ctrl + K)
  useEffect(() => {
    const cambio = (e) => setTema(e.detail)
    window.addEventListener('vynk-tema', cambio)
    return () => window.removeEventListener('vynk-tema', cambio)
  }, [])

  function cambiar() {
    const nuevo = oscuro ? 'claro' : 'oscuro'
    aplicarTema(nuevo)
    setTema(nuevo)
  }

  return (
    <button
      type="button"
      className={`boton-tema ${className}`.trim()}
      onClick={cambiar}
      aria-pressed={oscuro}
      title={oscuro ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro'}
    >
      <Icono nombre={oscuro ? 'sol' : 'luna'} tam={17} />
      <span className="sr-only">{oscuro ? 'Modo claro' : 'Modo oscuro'}</span>
    </button>
  )
}
