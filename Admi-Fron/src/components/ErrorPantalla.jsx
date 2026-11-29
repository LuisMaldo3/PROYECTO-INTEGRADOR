import { Component } from 'react'
import campus from '../assets/campus.webp'

/** Código corto para que la persona lo reporte y se ubique el error en la consola (no revela nada interno). */
const nuevaReferencia = () => Date.now().toString(36).slice(-6).toUpperCase()

/**
 * Si una pantalla se rompe, en lugar de quedar todo en blanco se muestra este aviso con la opción de recargar.
 * El detalle técnico va a la consola del navegador junto con la referencia, nunca a la pantalla.
 */
export default class ErrorPantalla extends Component {
  constructor(props) {
    super(props)
    this.state = { referencia: '', copiada: false }
  }

  static getDerivedStateFromError() {
    return { referencia: nuevaReferencia() }
  }

  componentDidCatch(error, info) {
    console.error(`[VYNK ${this.state.referencia}] Error en la interfaz`, error, info?.componentStack)
  }

  copiar = async () => {
    try {
      await navigator.clipboard.writeText(this.state.referencia)
      this.setState({ copiada: true })
      setTimeout(() => this.setState({ copiada: false }), 2000)
    } catch { /* sin permiso de portapapeles: la referencia sigue visible para anotarla */ }
  }

  render() {
    const { referencia, copiada } = this.state
    if (!referencia) return this.props.children
    return (
      <main className="falla" role="alert" aria-labelledby="falla-titulo">
        <aside className="falla__visual" style={{ backgroundImage: `url(${campus})` }}>
          <span className="falla__logo" aria-label="VYNK">VYN<span>K</span></span>
          <div className="falla__lema">
            <strong>T&amp;C Week</strong>
            <span>Tecnología y cultura que nos une</span>
          </div>
          <span className="falla__franja" aria-hidden="true" />
        </aside>

        <section className="falla__panel">
          <div className="falla__contenido">
            <p className="falla__estado"><span className="falla__punto" aria-hidden="true" />Error de la aplicación</p>
            <h1 id="falla-titulo" className="falla__titulo">No pudimos mostrar esta pantalla</h1>
            <p className="falla__texto">
              Ocurrió un error al cargar esta sección. Tu información está a salvo y no se perdió ningún cambio guardado.
            </p>
            <div className="falla__acciones">
              <button type="button" className="falla__boton" onClick={() => window.location.reload()}>
                <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M21 12a9 9 0 1 1-2.64-6.36" /><path d="M21 4v5h-5" /></svg>
                Recargar la página
              </button>
              <button type="button" className="falla__secundario" onClick={() => { window.location.hash = ''; window.location.reload() }}>Volver al inicio</button>
            </div>
            <div className="falla__ayuda">
              <p>¿Sigue pasando? Comunícalo a la organización indicando esta referencia:</p>
              <button type="button" className="falla__referencia" onClick={this.copiar} aria-label={`Copiar referencia ${referencia}`}>
                <code>{referencia}</code>
                <span>{copiada ? 'Copiada' : 'Copiar'}</span>
              </button>
            </div>
          </div>
        </section>
      </main>
    )
  }
}
