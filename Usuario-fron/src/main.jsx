import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './estilos/base.css'
import './estilos/shell.css'
import './estilos/acceso.css'
import './estilos/inicio.css'
import './estilos/actividades.css'
import './estilos/agenda.css'
import './estilos/asistente.css'
import './estilos/perfil.css'
import './estilos/elegir-departamento.css'
import './estilos/resultados.css'
import './estilos/torneos.css'
import './estilos/organizador-torneos.css'
import './estilos/organizador.css'
import App from './App.jsx'
import ErrorPantalla from './components/ErrorPantalla.jsx'
import { instalarFetchAmigable } from './services/errores'
import './estilos/error-pantalla.css'
import { aplicarTema, leerTemaGuardado, temaInicial } from './services/tema'
import './estilos/profesional.css'
import './estilos/asistente-ia.css'

// El tema se aplica antes de pintar para que no parpadee al abrir la web.
aplicarTema(temaInicial(leerTemaGuardado()))

// «Failed to fetch» → «No hay conexión con el servidor…» en todas las pantallas.
instalarFetchAmigable()

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ErrorPantalla>
      <App />
    </ErrorPantalla>
  </StrictMode>,
)
