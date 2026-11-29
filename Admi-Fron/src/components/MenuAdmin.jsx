import Icono from './Iconos'
import Logo from './Logo'
import { GRUPOS, OPCIONES } from './menuOpciones'

/** Menú lateral del panel (las opciones y sus grupos están en menuOpciones.js). */
export default function MenuAdmin({ activa, onElegir }) {
  return (
    <aside className="menu">
      <div className="menu__marca"><Logo /></div>

      <nav className="menu__lista" aria-label="Menú de administración">
        {GRUPOS.map((grupo) => (
          <div className="menu__grupo" key={grupo.id} role="group" aria-labelledby={`menu-grupo-${grupo.id}`}>
            <p className="menu__grupo-titulo" id={`menu-grupo-${grupo.id}`}>{grupo.titulo}</p>
            {OPCIONES.filter((op) => op.grupo === grupo.id).map((op) => (
              <button
                key={op.id}
                type="button"
                className="menu__item"
                data-vista={op.id}
                title={op.titulo}
                aria-current={op.id === activa ? 'page' : undefined}
                onClick={() => onElegir(op.id)}
              >
                <span className="menu__icono"><Icono nombre={op.icono} tam={16} /></span> <span className="menu__texto">{op.titulo}</span>
              </button>
            ))}
          </div>
        ))}
      </nav>

      <div className="menu__pie">
        <span className="menu__evento"><span className="menu__evento-punto" aria-hidden="true" />T&amp;C Week 2026</span>
        <span className="menu__version">Tecsup · Panel v2</span>
      </div>
    </aside>
  )
}
