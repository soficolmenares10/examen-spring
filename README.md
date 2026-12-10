# CampusTech Hub

Plataforma web para la administración, publicación e inscripción de talleres prácticos y mentorías técnicas en un entorno académico.

## Arquitectura

Aplicación full-stack desacoplada:

- **Backend:** API RESTful en Spring Boot (carpeta `/backend`). Contiene la lógica de negocio, la persistencia, la seguridad con JWT por roles y la documentación Swagger.
- **Frontend:** cliente web estático en HTML, CSS y JavaScript puro (carpeta `/frontend`), que consume la API con `fetch`.
- **Base de datos:** PostgreSQL (esquema en `/database`).

```
Navegador (frontend) --HTTP/JSON + JWT--> API Spring Boot --JPA--> PostgreSQL
```

## Tecnologías

| Capa | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0, Spring Web, Spring Data JPA, Spring Security + JWT, Bean Validation, SpringDoc OpenAPI |
| Base de datos | PostgreSQL |
| Frontend | HTML5, CSS3, JavaScript (ES6+, fetch API) |
| Control de versiones | Git y GitHub |

## Arranque rápido con Docker Compose

Requisitos: Git y Docker con Compose (incluido en Docker Desktop). Inicia Docker antes de ejecutar los comandos.

1. Clona el repositorio y entra en su carpeta.

```bash
git clone https://github.com/oscarluxz/campustech-hub.git
cd campustech-hub
```

2. Copia `backend/.env.example` a `backend/.env`. Si ya tienes un `.env` local, reutilízalo.

```powershell
Copy-Item backend/.env.example backend/.env
```

En macOS o Linux, usa `cp backend/.env.example backend/.env`. Abre el archivo y completa `DB_PASSWORD`, `JWT_SECRET` (aleatorio, de al menos 32 caracteres ASCII) y `ADMIN_PASSWORD` (al menos 8 caracteres y hasta 72 bytes UTF-8). Git ignora el archivo `.env`.

3. Arranca los tres servicios desde la raíz del repositorio.

```bash
docker compose --env-file backend/.env up --build -d
```

- Frontend: http://127.0.0.1:5500/. Inicia sesión con `ADMIN_EMAIL` y `ADMIN_PASSWORD` de tu `.env`.
- Swagger: http://localhost:8080/swagger-ui.html
- DBeaver: `jdbc:postgresql://127.0.0.1:55433/campustech`. Usa `DB_USER` y `DB_PASSWORD` del archivo; si omites el usuario, Compose usa `campustech_app`.

PostgreSQL crea una base nueva en un volumen de Docker. La instancia local del puerto `55432` conserva sus datos por separado. Usa `docker compose --env-file backend/.env logs -f backend` para ver el arranque y `docker compose --env-file backend/.env down` para detener los servicios conservando el volumen.

## Puesta en marcha manual

Para ejecutar el backend fuera de Docker necesitas Java 21, PostgreSQL y un servidor para el frontend, como Live Server de VS Code.

### 1. Clonar el repositorio
```bash
git clone https://github.com/oscarluxz/campustech-hub.git
cd campustech-hub
```

### 2. Crear la base de datos
```bash
psql -U postgres -c "CREATE DATABASE campustech;"
```

### 3. Configurar variables de entorno
Crea el archivo `backend/.env` (no se sube a Git) tomando como guía `backend/src/main/resources/application-example.properties`:
```
DB_PASSWORD=tu_password_de_postgres
JWT_SECRET=una_cadena_larga_y_aleatoria_de_minimo_32_caracteres
ADMIN_PASSWORD=elige_una_contrasena_para_el_primer_arranque
```

Variables opcionales (tienen valor por defecto):

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/campustech` |
| `DB_USER` | `postgres` |
| `JWT_EXPIRATION_MS` | `86400000` (24 horas) |
| `ADMIN_NAME` | `Administrador` |
| `ADMIN_EMAIL` | `admin@campustech.com` |

### 4. Ejecutar el backend
```bash
cd backend
./mvnw spring-boot:run
```
La API queda en `http://localhost:8080`.

### 5. Abrir el frontend
Abre la carpeta `/frontend` con Live Server (puerto `5500`) y entra a `index.html`. Los orígenes permitidos por CORS son `http://localhost:5500`, `http://127.0.0.1:5500` y `http://localhost:3000`.

## Credenciales del administrador inicial

Se crea automáticamente al arrancar el backend si no existe:

| Campo | Valor |
|---|---|
| Correo | `admin@campustech.com` |
| Contraseña | `elige_una_contrasena_para_el_primer_arranque` (debe coincidir con `ADMIN_PASSWORD` en tu `.env` al primer arranque; mínimo 8 caracteres y máximo 72 bytes UTF-8) |

No hay registro público: este administrador crea al resto de usuarios desde el módulo de Gestión de Usuarios.

## Documentación de la API (Swagger)

Con el backend en ejecución: http://localhost:8080/swagger-ui.html

Para probar endpoints protegidos: ejecuta `POST /api/auth/login`, copia el token, pulsa **Authorize** y pégalo.

## Endpoints principales

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Inicio de sesión, devuelve el JWT |
| POST | `/api/users` | ADMIN | Crear usuario (USER o ADMIN) |
| POST | `/api/workshops` | ADMIN | Crear taller |
| GET | `/api/workshops` | ADMIN, USER | Listar talleres (filtros por estado y categoría) |
| GET | `/api/workshops/{id}` | ADMIN, USER | Detalle de un taller |
| PUT | `/api/workshops/{id}` | ADMIN | Actualizar taller |
| PATCH | `/api/workshops/{id}/status` | ADMIN | Cambiar estado del taller |
| POST | `/api/workshops/{workshopId}/enroll` | USER | Inscribirse a un taller |
| DELETE | `/api/workshops/{workshopId}/enroll` | USER | Cancelar inscripción |
| GET | `/api/enrollments/my` | USER | Mis inscripciones |
| GET | `/api/workshops/{workshopId}/enrollments` | ADMIN | Asistentes de un taller |

## Reglas de negocio

- Solo se puede inscribir a talleres en estado `PROGRAMADO` con cupos disponibles.
- Un usuario no puede inscribirse dos veces al mismo taller (409).
- Un taller `CANCELADO` o `FINALIZADO` no admite inscripciones.
- La cancelación solo es posible mientras el taller está `PROGRAMADO` y libera el cupo.

## Estructura del repositorio

```
campustech-hub/
├── backend/      API Spring Boot
├── frontend/     Cliente web estático
├── database/     Esquema SQL y diagrama ER
├── AI_USAGE.md   Registro de uso de inteligencia artificial
└── README.md
```

## Equipo y ramas

| Integrante | Responsabilidad | Rama |
|---|---|---|
| Jhohan Hernández | Seguridad, JWT y gestión de usuarios | `feat/jhohan-security` |
| Sofía Colmenares | Talleres, inscripciones y excepciones | `feat/sofia-workshops` |
| Kamilo Jiménez | Frontend | `feat/kamilo-frontend` |
| Oscar Corredor | Documentación, base de datos, Swagger y pruebas | `feat/oscar-docs` |


## Uso de inteligencia artificial

El registro de modelos, prompts, archivos intervenidos y validaciones está en [AI_USAGE.md](AI_USAGE.md).

<img width="1460" height="1057" alt="image" src="https://github.com/user-attachments/assets/4f502797-0ba5-4f22-8e26-9e6682152cc0" />

