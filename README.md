# VYNK

Plataforma inteligente para la gestión de actividades del **T&C Week de Tecsup**.
Curso: Diseño y Desarrollo de Software · Docente: Farfan Madariaga, Jaime

**Equipo:** Maldonado Linares, Luis Miguel · Ponce Huarancca, Jordy · Rojas Tuesta, Mishel

---

## 1. Descripción

VYNK reúne en un solo lugar todo lo que un estudiante necesita para vivir el T&C Week: ver las actividades, armar su agenda sin cruces de horario e inscribirse, con ayuda de inteligencia artificial. También permite a los organizadores gestionar inscritos, cupos y equipos, y a los administradores controlar usuarios, actividades y avisos.

El proyecto se desarrolló con Scrum: **84 historias de usuario, 230 puntos de historia y 4 sprints de 2 semanas**.

## 2. Perfiles y partes del sistema

| Parte | Perfil | Tecnología | Carpeta |
|---|---|---|---|
| Web de administrador | Administrador | React (Vite) | `Admi-Fron` |
| Servidor del administrador | Administrador | Django | `Admin-back` |
| Web de usuario | Estudiante y organizador | React (Vite) | `Usuario-fron` |
| Servidor de usuario | Estudiante y organizador | Spring Boot | `Usuario-back` |
| App móvil | Estudiante | Kotlin + Jetpack Compose (MVVM) | `App` |
| Base de datos | Todos | MongoDB (base `vynk`) | — |
| Inteligencia artificial | Todos | Google Gemini | — |
| Notificaciones | Móvil | Firebase Cloud Messaging | — |

## 3. Arquitectura

```
 ┌────────────────────┐   ┌────────────────────┐   ┌──────────────────┐
 │ Web administrador  │   │ Web usuario        │   │ App móvil        │
 │ React + Vite       │   │ React + Vite       │   │ Kotlin + Compose │
 └─────────┬──────────┘   └─────────┬──────────┘   └────────┬─────────┘
           │ HTTPS / REST           │ HTTPS / REST          │ HTTPS / REST
 ┌─────────▼──────────┐   ┌─────────▼───────────────────────▼─────────┐
 │ Servidor admin     │   │ Servidor de usuario                       │
 │ Django             │   │ Spring Boot (JWT) ──────► Google Gemini   │
 └─────────┬──────────┘   └─────────┬─────────────────────────────────┘
           │                        │
           └──────────┬─────────────┘
                      ▼
              ┌───────────────┐
              │   MongoDB     │  base de datos compartida: vynk
              └───────────────┘
```

Los dos servidores comparten la misma base de datos MongoDB. El acceso está restringido a correos `@tecsup.edu.pe` y cada función depende del rol (estudiante, organizador o administrador).

## 4. Estructura del repositorio

```
PROYECTO-INTEGRADOR/
├── Admi-Fron/       # Web de administrador (React + Vite)
├── Admin-back/      # Servidor del administrador (Django)
├── Usuario-fron/    # Web de usuario (React + Vite)
├── Usuario-back/    # Servidor de usuario (Spring Boot)
├── App/             # App móvil Android (Kotlin + Jetpack Compose)
└── docs/            # Documento del proyecto, diagramas MER, arquitectura y GANTT
```

## 5. Requisitos

| Herramienta | Versión recomendada |
|---|---|
| Node.js | 20 o superior |
| Python | 3.11 o superior |
| Java (JDK) | 17 o superior |
| Maven | 3.9 o superior |
| MongoDB | 7.x (o una base en MongoDB Atlas) |
| Android Studio | Última versión estable |
| Git | Cualquier versión reciente |

Cuentas y claves necesarias:

- **Google Gemini:** una clave de API (`GEMINI_API_KEY`). Para generar portadas de actividades con IA la clave debe tener **facturación activa**; con el plan gratuito esa función no está disponible y las consultas están limitadas.
- **Firebase:** un proyecto con el archivo `google-services.json` (acceso con Google y notificaciones push).

## 6. Variables de entorno

> Los nombres exactos deben coincidir con los que lee cada servidor. Se muestran los usados en el proyecto; ajusta los demás a tu configuración.

**`Usuario-back/.env`**

```env
SERVER_PORT=8081
MONGODB_URI=mongodb://localhost:27017/vynk
JWT_SECRET=cambia-esto-por-una-clave-larga-y-secreta
GEMINI_API_KEY=tu_clave_de_gemini
GEMINI_MODEL=gemini-3.5-flash
```

**`Admin-back/.env`**

```env
DJANGO_SECRET_KEY=cambia-esto-por-una-clave-larga-y-secreta
DJANGO_DEBUG=False
DJANGO_ALLOWED_HOSTS=tu-dominio.com,localhost
MONGODB_URI=mongodb://localhost:27017/vynk
GEMINI_API_KEY=tu_clave_de_gemini
GEMINI_MODEL=gemini-3.5-flash
CORS_ALLOWED_ORIGINS=https://admin.tu-dominio.com
```

**`Admi-Fron/.env` y `Usuario-fron/.env`**

```env
VITE_API_URL=https://api.tu-dominio.com
```

> Nunca subas los archivos `.env` ni claves al repositorio. Verifica que estén en `.gitignore`.

## 7. Ejecución en local (desarrollo)

### 7.1 Base de datos

```bash
# Con MongoDB instalado
mongod --dbpath ./data
# La base "vynk" se crea sola al guardar el primer dato.
```

### 7.2 Servidor de usuario (Spring Boot, puerto 8081)

```bash
cd Usuario-back
mvn spring-boot:run
```

Las colecciones se crean solas al iniciar Spring Boot.

### 7.3 Servidor del administrador (Django)

```bash
cd Admin-back
python -m venv venv
source venv/bin/activate        # en Windows: venv\Scripts\activate
pip install -r requirements.txt
python manage.py migrate
python manage.py runserver 8000
```

### 7.4 Webs (React + Vite)

```bash
# Web de administrador
cd Admi-Fron
npm install
npm run dev

# Web de usuario (en otra terminal)
cd Usuario-fron
npm install
npm run dev
```

Vite muestra en la terminal la dirección local (normalmente `http://localhost:5173`).

### 7.5 App móvil (Android)

1. Abre la carpeta `App` con Android Studio.
2. Copia tu `google-services.json` en `App/app/`.
3. Configura la URL base del servidor de usuario (en el emulador, `http://10.0.2.2:8081`).
4. Ejecuta con **Run ▶** en un emulador o en un celular con depuración USB.

## 8. Despliegue en un servidor (Ubuntu 22.04 o superior)

Esta guía publica todo en una sola máquina virtual con **Nginx** como puerta de entrada y **HTTPS** con Let's Encrypt. Reemplaza `tu-dominio.com` por tu dominio.

### 8.1 Preparar el servidor

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y git nginx openjdk-17-jdk maven python3-venv python3-pip \
                    certbot python3-certbot-nginx curl gnupg
# Node.js 20
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs
```

Abre solo los puertos necesarios:

```bash
sudo ufw allow OpenSSH
sudo ufw allow 'Nginx Full'
sudo ufw enable
```

### 8.2 MongoDB

Instala MongoDB 7 siguiendo la documentación oficial (https://www.mongodb.com/docs/manual/installation/) o usa una base en **MongoDB Atlas** y copia su cadena de conexión en `MONGODB_URI`. Si usas MongoDB local, déjalo escuchando solo en `127.0.0.1` y activa la autenticación.

### 8.3 Obtener el código

```bash
cd /opt
sudo git clone https://github.com/LuisMaldo3/PROYECTO-INTEGRADOR.git vynk
sudo chown -R $USER:$USER /opt/vynk
```

### 8.4 Servidor de usuario (Spring Boot) como servicio

```bash
cd /opt/vynk/Usuario-back
mvn clean package -DskipTests
```

Crea `/etc/systemd/system/vynk-usuario.service`:

```ini
[Unit]
Description=VYNK - Servidor de usuario (Spring Boot)
After=network.target

[Service]
User=www-data
WorkingDirectory=/opt/vynk/Usuario-back
EnvironmentFile=/opt/vynk/Usuario-back/.env
ExecStart=/usr/bin/java -jar target/NOMBRE-DEL-JAR.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

> Reemplaza `NOMBRE-DEL-JAR.jar` por el archivo que aparece en `Usuario-back/target/`.

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now vynk-usuario
sudo systemctl status vynk-usuario
```

### 8.5 Servidor del administrador (Django) con Gunicorn

```bash
cd /opt/vynk/Admin-back
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt gunicorn
python manage.py migrate
python manage.py collectstatic --noinput
deactivate
```

Crea `/etc/systemd/system/vynk-admin.service`:

```ini
[Unit]
Description=VYNK - Servidor del administrador (Django)
After=network.target

[Service]
User=www-data
WorkingDirectory=/opt/vynk/Admin-back
EnvironmentFile=/opt/vynk/Admin-back/.env
ExecStart=/opt/vynk/Admin-back/venv/bin/gunicorn NOMBRE_DEL_PROYECTO.wsgi:application --bind 127.0.0.1:8000
Restart=always

[Install]
WantedBy=multi-user.target
```

> Reemplaza `NOMBRE_DEL_PROYECTO` por la carpeta que contiene `wsgi.py`.

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now vynk-admin
sudo systemctl status vynk-admin
```

### 8.6 Compilar las dos webs

```bash
cd /opt/vynk/Admi-Fron
npm install && npm run build      # genera la carpeta dist/

cd /opt/vynk/Usuario-fron
npm install && npm run build      # genera la carpeta dist/
```

Antes de compilar, define `VITE_API_URL` en cada `.env` con la dirección pública de su servidor.

### 8.7 Nginx

Crea `/etc/nginx/sites-available/vynk`:

```nginx
# Web de usuario
server {
    listen 80;
    server_name tu-dominio.com;
    root /opt/vynk/Usuario-fron/dist;
    index index.html;
    location / { try_files $uri /index.html; }
}

# Web de administrador
server {
    listen 80;
    server_name admin.tu-dominio.com;
    root /opt/vynk/Admi-Fron/dist;
    index index.html;
    location / { try_files $uri /index.html; }
}

# API del servidor de usuario (Spring Boot)
server {
    listen 80;
    server_name api.tu-dominio.com;
    location / {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}

# API del administrador (Django)
server {
    listen 80;
    server_name admin-api.tu-dominio.com;
    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

```bash
sudo ln -s /etc/nginx/sites-available/vynk /etc/nginx/sites-enabled/
sudo nginx -t && sudo systemctl reload nginx
```

### 8.8 HTTPS

```bash
sudo certbot --nginx \
  -d tu-dominio.com -d admin.tu-dominio.com \
  -d api.tu-dominio.com -d admin-api.tu-dominio.com
```

Certbot renueva los certificados automáticamente.

### 8.9 Notificaciones al celular (Firebase Cloud Messaging)

Configura en el servidor de producción las credenciales de Firebase Cloud Messaging (archivo de cuenta de servicio). Sin ellas, los avisos solo llegan cuando la app los consulta por su cuenta.

### 8.10 App móvil en producción

1. En `App`, cambia la URL base del servidor por `https://api.tu-dominio.com`.
2. Registra en Firebase la huella **SHA-1** de la firma de publicación y la de cada computadora que compile la app; si no, el acceso con Google falla en esos equipos.
3. Genera el APK firmado: **Build → Generate Signed Bundle / APK**.

## 9. Verificación después del despliegue

| Prueba | Resultado esperado |
|---|---|
| Abrir `https://tu-dominio.com` | Carga la web de usuario |
| Abrir `https://admin.tu-dominio.com` | Carga la web de administrador |
| Iniciar sesión con un correo `@tecsup.edu.pe` | Entra según su rol |
| Iniciar sesión con un correo de otro dominio | Mensaje de acceso denegado |
| Preguntar algo al asistente con IA | Responde con fichas de actividades |
| `sudo systemctl status vynk-usuario vynk-admin` | Ambos servicios en `active (running)` |

Registros para diagnosticar fallas:

```bash
sudo journalctl -u vynk-usuario -f
sudo journalctl -u vynk-admin -f
sudo tail -f /var/log/nginx/error.log
```

## 10. Pruebas automáticas

```bash
# Web de usuario y panel de administrador
cd Usuario-fron && npm test
cd Admi-Fron && npm test

# Servidor de usuario
cd Usuario-back && mvn test

# Servidor del administrador
cd Admin-back && python manage.py test
```

## 11. Inteligencia artificial

VYNK usa Gemini en cinco funciones: recomendaciones, agenda sugerida, asistente en lenguaje natural, resúmenes para organizadores y portadas de actividades. Si el servicio de IA no responde, el sistema sigue funcionando con reglas propias y se lo indica al usuario.

## 12. Recomendaciones para producción

- Usar una clave de Gemini con facturación activa.
- Mantener los servidores detrás de HTTPS y no exponer los puertos 8081 y 8000 al exterior.
- Probar la carga con varios usuarios a la vez antes del T&C Week.
- Hacer copias de seguridad periódicas de la base `vynk` (`mongodump`).

## 13. Documentación

En la carpeta `docs/` están el documento del proyecto, el diagrama MER (colecciones de MongoDB), el diagrama de arquitectura y el GANTT.

## 14. Autores

| Integrante | Participación |
|---|---|
| Maldonado Linares, Luis Miguel | Backend, web de administrador, web de usuario y app móvil |
| Ponce Huarancca, Jordy | Backend, web de administrador, web de usuario y app móvil |
| Rojas Tuesta, Mishel | Backend, web de administrador, web de usuario y app móvil |
