# Arquitectura de la app VYNK (TC Week)

La app sigue **MVVM por capas**. Cada capa solo conoce a la que está debajo:

```
  ui  (pantallas y ViewModels)  ──►  domain  (reglas puras)  ──►  data  (servidor y teléfono)
```

* **ui** dibuja y reacciona al usuario. No arma peticiones HTTP ni guarda archivos.
* **domain** decide: horarios, cruces, filtros, reglas del chat. Es Kotlin puro y se prueba sin emulador.
* **data** trae y guarda: llamadas al backend (`remote`) y lo que vive en el teléfono (`repository`).

## Paquetes (`app/src/main/java/com/tecsup/tcweek`)

```
com.tecsup.tcweek
│
├── MainActivity.kt              Arranque: tema, barras del sistema y navegación raíz
│                                (entrada animada → login → app)
│
├── data/                        ── CAPA DE DATOS ──
│   ├── remote/                  Una clase …Api por recurso del backend
│   │   ├── Servidor.kt          URL base y cliente HTTP común
│   │   ├── BackendApi.kt        Login y sesión
│   │   ├── CatalogoApi.kt       Actividades y filtros
│   │   ├── InscripcionApi.kt    Inscribirse y retirarse
│   │   ├── AgendaApi.kt, AgendaInteligenteApi.kt, AgendaSugeridaApi.kt
│   │   ├── AsistenteApi.kt      Chat con IA
│   │   ├── RecomendacionesApi.kt, RecomendacionesApp.kt
│   │   ├── ProgramacionApi.kt, ProximasApi.kt, MiProximaApi.kt, InicioApi.kt
│   │   ├── ClasificacionApi.kt, ResultadosCompetenciasApi.kt, TorneosApi.kt
│   │   ├── InteresesApi.kt, DisponibilidadApi.kt
│   │   ├── AvisosApi.kt, NotificacionesApi.kt, DispositivosApi.kt
│   │   └── AlternativasAsistenciaApi.kt, AlternativasCruceApi.kt
│   │
│   └── repository/              Lo que se guarda en el teléfono
│       ├── AuthRepository.kt    Sesión del estudiante (token, nombre, rol)
│       ├── SesionGuardada.kt    Lectura rápida de la sesión
│       ├── CargaProgramada.kt   Caché de pantallas (se ve algo aunque no haya red)
│       ├── HistorialAsistente.kt Conversación del chat guardada
│       └── PreferenciasTema.kt  Tema elegido: Sistema / Claro / Oscuro
│
├── domain/                      ── REGLAS DE NEGOCIO (Kotlin puro) ──
│   ├── ReglasHorario.kt, CompatibilidadHorario.kt   Cruces y horas libres
│   ├── FiltrosCatalogo.kt       Franjas, categorías y áreas
│   ├── ConversacionChat.kt, ConversacionReglas.kt   Flujo del chat
│   ├── EjemplosConsultasNaturales.kt                Preguntas sugeridas
│   ├── ActividadMomentoAsistente.kt, UbicacionAsistente.kt, RequisitosAsistente.kt
│   ├── AvisoActividad.kt        Avisos y recordatorios
│   ├── DescarteRecomendacion.kt «No me interesa»
│   ├── UbicacionActividad.kt    Cómo llegar
│   ├── PortadaRespaldo.kt       Ilustración local si no hay foto
│   ├── PlanRecordatorios.kt     Qué recordatorios programar y cuándo (con prueba)
│   └── AgendaSugeridaReglas.kt, AlternativasCruceReglas.kt   Reglas de la agenda
│
├── recordatorios/               Notificaciones
│   ├── ServicioMensajes.kt, RegistroDispositivo.kt   Push desde el servidor (Firebase)
│   ├── NotificadorAvisos.kt     Dibuja todas las notificaciones (canales, iconos, al tocar)
│   ├── RecordatoriosLocales.kt  Alarmas locales: 30 min antes y la víspera, sin internet
│   ├── AvisosLocales.kt         Avisos nuevos del campus (solo los no vistos)
│   └── ReceptorRecordatorio.kt  Muestra la alarma, revisa cada ~2 h y reprograma al reiniciar
│
└── ui/                          ── CAPA DE PRESENTACIÓN ──
    ├── theme/                   Diseño: colores claro/oscuro, tipografía, formas
    │   ├── Color.kt             Tokens Vynk* y colores por sección y área
    │   ├── TemaApp.kt           Estado del tema (se cambia sin reiniciar)
    │   ├── Theme.kt, Type.kt, Departamentos.kt
    ├── components/              Piezas reutilizables por todas las pantallas
    │   ├── VynkUi.kt            Logo, franja de áreas, títulos, tarjetas, píldoras
    │   ├── ComponentesProfesionales.kt  Cabeceras, accesos rápidos, cifras
    │   ├── Movimiento.kt        Animaciones, esqueletos de carga, sombras
    │   ├── ImagenRemota.kt      Portadas y fotos de avisos: una descarga por imagen, guardada en memoria
    │   └── EstadoVacio.kt, PantallaVacia.kt, CargaProgramadaUi.kt
    ├── navigation/              MainScreen (NavHost), barra inferior, menú lateral
    ├── splash/                  EntradaScreen: animación de TC Week
    ├── login/                   LoginScreen + LoginViewModel + LoginUiState  (MVVM completo)
    ├── denied/                  Acceso denegado
    ├── home/                    Inicio: portada, mi próxima, secciones
    ├── catalog/                 Actividades: CatalogoScreen (lista y filtros), DetalleActividad, PortadaActividad,
    │                            reglas de torneos (TorneosReglas) e inscripción
    ├── agenda/                  Mi agenda, agenda inteligente, horas libres, cruces
    ├── programacion/            Programación por día y ubicación
    ├── assistant/               Chat con IA
    ├── recommendations/         Para ti
    ├── results/                 Clasificación y T&C ARENA (TorneosVista + TorneosViewModel, MVVM completo)
    └── profile/                 Perfil, intereses, notificaciones, apariencia
```

## Cómo agregar una pantalla nueva

1. **data/remote/XxxApi.kt** — la llamada al backend. Devuelve los datos tal como llegan (sin adornar).
2. **domain/** — si hay reglas (ordenar, filtrar, validar), van aquí, con su prueba en `src/test`.
3. **ui/xxx/XxxViewModel.kt** — expone un `StateFlow<XxxUiState>` (cargando, datos, error).
4. **ui/xxx/XxxScreen.kt** — solo dibuja el estado. Usa `CabeceraColor`, `Tarjeta`, `EstadoVacio` y los colores `Vynk*`.
5. **ui/navigation/MainScreen.kt** — registra la ruta; si va al menú, agrégala en `MenuLateral.kt`.

## Pruebas

Las pruebas siguen la misma división: `src/test/.../domain` prueba las reglas puras y `src/test/.../ui`
las ayudas de presentación.

## Estado actual y siguiente paso

* **Login** y **T&C ARENA** tienen MVVM completo (`LoginViewModel`, `TorneosViewModel`): la pantalla solo observa
  un `StateFlow` y el ViewModel carga los datos. `TorneosViewModel` es el ejemplo a copiar en las demás.
* El resto de pantallas guarda su estado dentro del composable y llama a `data` directamente o vía
  `CargaProgramada`. Funciona, pero el siguiente paso recomendado es darle a cada una su `ViewModel`
  (empezar por Catálogo, Agenda y Asistente, que son las que más estado manejan). Así el estado sobrevive
  a la rotación y la pantalla queda más fácil de probar.

## Reglas de diseño

* Colores: siempre los tokens de `ui/theme/Color.kt` (`VynkNavy`, `VynkSurface`, `VynkMuted`…), nunca
  `Color.White` o `Color(0xFF…)` en una pantalla: así funciona el modo oscuro.
* Áreas de Tecsup: `colorArea(nombre)` da el color de cada departamento (fijo, igual en los dos temas).
* Espaciado en múltiplos de 4 dp (8, 12, 16, 24…); áreas táctiles de 48 dp como mínimo.

## Notificaciones: cómo llegan al teléfono

| Qué | Cómo llega | Funciona con la app cerrada |
|---|---|---|
| Recordatorio 15/30/60 min antes y la víspera a las 19:00 | Alarma local (`RecordatoriosLocales`) | Sí, y sin internet |
| Aviso nuevo de Tecsup | Push inmediato al publicarse (`EnviadorAvisosCampus` en Usuario-back) y, de respaldo, revisión local cada ~1 h (`AvisosLocales`) | Sí |
| Cambio de horario, de lugar, cancelación, recomendación | Push del backend (`ServicioMensajes`) | Sí |

Cuando administración publica un aviso (o llega la hora de uno programado), Usuario-back envía por FCM, a todos los
celulares registrados y una sola vez, este mensaje solo de datos:

```json
{ "tipo": "aviso_campus", "avisoId": "<id del aviso>", "titulo": "Feria de proyectos", "cuerpo": "Este viernes en el patio central." }
```

Requiere `FCM_CREDENCIALES` en el `.env` de Usuario-back. Sin Firebase, el teléfono igual lo notifica en su siguiente
revisión local (cada ~1 hora o al abrir la app).
Un aviso nunca se notifica dos veces: el que llega por push queda marcado como visto.
