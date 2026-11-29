import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './estilos/fuentes.css'
import './estilos/base.css'
import './estilos/panel.css'
import './estilos/login.css'
import './estilos/pantallas.css'
import './estilos/formularios.css'
import './estilos/torneos.css'
import App from './App.jsx'
import ErrorPantalla from './components/ErrorPantalla.jsx'
import { instalarFetchAmigable } from './services/errores'
import './estilos/error-pantalla.css'

// «Failed to fetch» → «No hay conexión con el servidor…» en todas las pantallas.
instalarFetchAmigable()

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ErrorPantalla>
      <App />
    </ErrorPantalla>
  </StrictMode>,
)
