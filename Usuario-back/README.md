# Usuario-back (Spring Boot) — VYNK[AuthControllerPreferenciasTest.class](target/test-classes/pe/tecsup/vynk/controller/AuthControllerPreferenciasTest.class)

API principal de VYNK: inicio de sesión (correo/contraseña y Google), catálogo de actividades,
inscripciones, agenda, asistente, recomendaciones y notificaciones al celular.
La usan **Usuario-fron** (web de estudiantes), **App** (Android) y **Admi-Fron** (solo para iniciar sesión).

- Puerto: **8081**
- Java 17 o superior · Spring Boot 4 · MongoDB

## Ejecutar (PowerShell)

```powershell
cd Usuario-back
Copy-Item .env.example .env     # completa MONGODB_URI y JWT_SECRET (mínimo 32 caracteres)
.\mvnw.cmd spring-boot:run
```

`JWT_SECRET` y `MONGODB_URI` deben ser **los mismos** que en `Admin-back/.env`, porque Admin-back valida
los tokens que emite este servidor.

## Variables de `.env`

| Variable | Obligatoria | Para qué |
|---|---|---|
| `MONGODB_URI` | Sí | Base de datos compartida con Admin-back |
| `JWT_SECRET` | Sí | Firma de los tokens de sesión |
| `CORS_ORIGINS` | No | Webs que pueden llamar a la API (por defecto `http://localhost:5173,http://localhost:5174`) |
| `GEMINI_API_KEY` | No | IA del asistente y recomendaciones |
| `FCM_CREDENCIALES` | No | Ruta al JSON de Firebase para enviar avisos al celular |

## Pruebas

```powershell
.\mvnw.cmd test
```
