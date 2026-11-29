# VYNK · Panel de administración (Tecsup T&C Week)

Web de administración del evento T&C Week, hecha con React 19 y Vite.
Permite gestionar usuarios, actividades, inscritos, avisos, competencias (T&C Arena, gymkanas y clasificación) y ver reportes.

## Requisitos

- Node.js 20 o superior
- Los dos backends en ejecución:
  - **Usuario-back** (Spring Boot, puerto `8081`): inicio y cierre de sesión.
  - **Admin-back** (Django, puerto `8000`): datos del panel.

## Cómo ejecutarlo

```powershell
cd Admi-Fron
npm install
Copy-Item .env.example .env.local   # en macOS o Linux: cp .env.example .env.local
npm run dev                         # http://localhost:5174
```

En `Usuario-back/.env`, agrega `http://localhost:5174` a `CORS_ORIGINS` y reinicia ese backend.

## Comandos

| Comando | Qué hace |
|---|---|
| `npm run dev` | Inicia el panel en modo desarrollo |
| `npm run build` | Genera la versión de producción en `dist/` |
| `npm run preview` | Sirve la versión de producción para probarla |
| `npm test` | Ejecuta las pruebas |
| `npm run lint` | Revisa el código |

## Configuración (`.env.local`)

| Variable | Valor por defecto | Para qué |
|---|---|---|
| `VITE_AUTH_URL` | `http://localhost:8081` | Usuario-back (inicio de sesión) |
| `VITE_ADMIN_URL` | `http://localhost:8000` | Admin-back (datos del panel) |

## Estructura

```
src/
  App.jsx            Estructura del panel (menú, barra superior y pantallas)
  main.jsx           Punto de entrada
  config.js          Direcciones de los backends
  components/        Pantallas y componentes (una pantalla = un archivo)
    MenuAcciones.jsx Menú «⋯» de acciones de una fila
    PaletaComandos.jsx Paleta Ctrl + K
    menuOpciones.js  Orden y colores del menú lateral
  services/          Llamadas a la API y lógica, con sus pruebas (*.test.js)
  hooks/             Hooks de React reutilizables
  estilos/           Hojas de estilo
    base.css         Colores, tipografía, modo oscuro y componentes base
    panel.css        Menú, barra superior, cabeceras, cifras y tablas
    login.css        Inicio de sesión
public/              Imágenes de departamentos y escudos
```

## Diseño

- **Modo claro y oscuro**: botón de sol o luna en la barra superior y en el inicio de sesión. La primera vez sigue la preferencia del sistema; después recuerda la elección.
- **Buscar o ir a… (Ctrl + K)**: abre una paleta para saltar a cualquier pantalla, cambiar de modo o cerrar sesión con el teclado.
- **Acciones por fila**: la acción principal (por ejemplo, Editar) queda visible y el resto se agrupa en el menú «⋯». Las acciones que borran o cancelan van al final y en rojo.
- **T&C Arena estilo mundial**: llaves en dos mitades enfrentadas (cuartos, semifinales) con la copa, la final y el tercer puesto al centro; podio de cada torneo (oro, plata y bronce) y, en la lista de competencias, el campeón o el avance «En juego 2/5».
- **Clasificación como tabla de copa**: podio de la semana, medallas para los tres primeros, escudo de cada área, flechas ▲▼ de quién subió o bajó desde la última actualización y reordenamiento animado al actualizar. Al publicar resultados, los puntos llegan a la tabla y a la web y la app de estudiantes.
- **Usuarios por importancia**: administradores, organizadores y estudiantes (activos primero), con filtros por rol que muestran cuántos hay.
- **Categorías con color propio** en Comparación, ordenadas de mayor a menor participación.
- **Menú por prioridad**: Principal (Usuarios, Actividades, Inscritos, Avisos, Reemplazos), Competencias, Reportes y Configuración. Al entrar se abre Usuarios.
- **Línea institucional**: un azul institucional predominante (menú, marca y botón de ingreso) y un azul de acción para botones y enlaces. El verde, el ámbar y el rojo se usan solo para estados; los colores de las cinco áreas, solo para identificarlas (escudos, barras y tabla). Cada pantalla termina con el pie institucional.
- **Tipografía**: Plus Jakarta Sans en títulos y cifras, Inter en textos y tablas. Las dos se sirven desde el propio proyecto, sin depender de Google Fonts.

Para usar los códigos exactos del manual de marca de Tecsup, cambia `--institucional`, `--institucional-2` y `--azul` al final de `src/estilos/base.css` (hay un bloque para el modo claro y otro para el oscuro).
