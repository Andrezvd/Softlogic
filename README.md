# 🏥 Sistema de Gestión de Citas Médicas

Aplicación full-stack para la gestión de citas médicas con **Spring Boot 3** (Backend) y **React + Vite + TypeScript** (Frontend).

---

## 📋 Stack Tecnológico

| Capa       | Tecnología                          | Versión |
|------------|-------------------------------------|---------|
| Backend    | Java Spring Boot                    | 3.4.4   |
| Backend    | Java JDK                            | 21      |
| Backend    | Spring Data JPA (Hibernate)         | -       |
| Backend    | Spring Security + JWT (jjwt)        | 0.12.6  |
| Backend    | H2 Database (en memoria)            | -       |
| Backend    | SpringDoc OpenAPI (Swagger)         | 2.8.6   |
| Backend    | Lombok                              | -       |
| Backend    | Maven Wrapper                       | -       |
| Frontend   | React                               | 19      |
| Frontend   | Vite                                | 6       |
| Frontend   | TypeScript                          | 5.7     |
| Frontend   | React Router DOM                    | 7       |
| Frontend   | Axios                               | 1.7     |
| Frontend   | Tailwind CSS                        | 4       |
| Frontend   | Lucide React (iconos)               | -       |

---

## 📋 Requisitos Previos

| Herramienta | Versión Mínima | Verificar Instalación |
|-------------|---------------|----------------------|
| Java JDK    | 17+           | `java -version` |
| Node.js     | 18+           | `node -v` |
| npm         | 9+            | `npm -v` |
| Git         | Cualquiera    | `git --version` |

---

## 🚀 Cómo Levantar el Backend (Spring Boot)

### 1. Abrir una terminal en la carpeta del Backend

```bash
cd Backend
```

### 2. Compilar y ejecutar

```bash
.\mvnw.cmd spring-boot:run
```

> ⏳ La primera vez descargará dependencias (puede tomar 2-5 minutos).
> ✅ El backend se levantará en: **http://localhost:8080**

### 3. Verificar que el backend funciona

Abre en tu navegador o usa curl:

```bash
curl http://localhost:8080/api/especialidades
```

Deberías ver una respuesta JSON con las especialidades médicas precargadas.

### 4. Documentación de la API (OpenAPI/Swagger)

Una vez el backend esté corriendo, abre:

```
http://localhost:8080/api/docs
```

---

## 🚀 Cómo Levantar el Frontend (React + Vite)

### 1. Abrir OTRA terminal en la carpeta del Frontend

```bash
cd Frontend\frontend-app
```

### 2. Instalar dependencias (solo la primera vez)

```bash
npm install
```

### 3. Iniciar el servidor de desarrollo

```bash
npm run dev
```

> ✅ El frontend se levantará en: **http://localhost:5173**

### 4. Verificar que el frontend funciona

Abre **http://localhost:5173** en tu navegador. Deberías ver la página de inicio de sesión.

---

## 🔗 Cómo se Conectan Frontend y Backend

El frontend usa un **proxy de Vite** configurado en `vite.config.ts`:

- Toda petición a `/api/*` desde el frontend se redirige automáticamente a `http://localhost:8080/api/*`
- Esto evita problemas de CORS durante el desarrollo

---

## 👤 Usuarios de Prueba

| Rol      | Email              | Contraseña | Descripción                        |
|----------|--------------------|------------|------------------------------------|
| Admin    | admin@clinica.com  | admin123   | Usuario administrador precargado   |
| Paciente | *(registrarse)*    | *libre*    | Registrarse desde el frontend      |

> El admin se crea automáticamente al iniciar el backend vía `DataInitializer.java`.
> Los pacientes deben registrarse desde el formulario de registro en el frontend.

---

## 🌐 Variables de Entorno

### Backend (`Backend/.env.example`)

```env
SERVER_PORT=8080
DB_URL=jdbc:h2:mem:clinica
DB_USERNAME=sa
DB_PASSWORD=
JWT_SECRET=PruebaTecnicaSoftlogic2026SecretKeyParaFirmarJWTTokenClinica
JWT_EXPIRATION=86400000
H2_CONSOLE_ENABLED=true
H2_CONSOLE_PATH=/h2-console
JPA_DDL_AUTO=update
JPA_SHOW_SQL=true
```

### Frontend (`Frontend/frontend-app/.env.example`)

```env
VITE_API_BASE_URL=http://localhost:8080
```

> **Nota:** Actualmente las variables están hardcodeadas en `application.properties` y `vite.config.ts`.
> Para usar variables de entorno reales, renombrar `.env.example` a `.env` y ajustar según sea necesario.

---

## 🧪 Prueba Manual del Flujo Completo

Sigue estos pasos en orden para verificar que todo funciona:

### Paso 1: Registrar un usuario

1. Abre **http://localhost:5173**
2. Haz clic en **"Regístrate"**
3. Completa el formulario:
   - **Nombre:** `Juan Pérez`
   - **Documento:** `123456789`
   - **Correo:** `juan@email.com`
   - **Contraseña:** `123456`
4. Haz clic en **"Registrarse"**
5. ✅ Debería redirigir al **Dashboard**

### Paso 2: Agendar una cita

1. En el Dashboard, haz clic en **"Agendar Nueva Cita"**
2. Selecciona una **Especialidad** (ej: Cardiología)
3. Selecciona un **Médico** (ej: Dr. García)
4. Selecciona una **Fecha** (próximos 30 días)
5. Selecciona una **Hora disponible**
6. Escribe un **Motivo** (ej: "Control de rutina")
7. Haz clic en **"Agendar Cita"**
8. ✅ Debería mostrar "Cita agendada exitosamente" y redirigir a "Mis Citas"

### Paso 3: Ver las citas agendadas

1. En el menú, haz clic en **"Mis Citas"**
2. ✅ Deberías ver la cita recién creada con estado **PROGRAMADA**

### Paso 4: Confirmar una cita

1. En "Mis Citas", busca la cita con estado **PROGRAMADA**
2. Haz clic en el botón **"Confirmar"**
3. (Opcional) Agrega un comentario
4. Haz clic en **"Sí, confirmar"**
5. ✅ El estado debería cambiar a **CONFIRMADA**

### Paso 5: Ver detalle de la cita

1. Haz clic en **"Detalle"** en cualquier cita
2. ✅ Deberías ver el modal con:
   - Información del médico y especialidad
   - Fechas de inicio y fin
   - Estado actual
   - **Historial de cambios** (auditoría) mostrando los cambios de estado

### Paso 6: Reagendar una cita

1. En una cita con estado **CONFIRMADA**, haz clic en **"Reagendar"**
2. Selecciona una **nueva fecha** y **nueva hora**
3. Escribe el motivo del cambio
4. Haz clic en **"Reagendar"**
5. ✅ El estado debería cambiar a **PROGRAMADA** (vuelve a estado inicial)

### Paso 7: Cancelar una cita

1. Agenda una nueva cita (vuelve al paso 2)
2. En "Mis Citas", haz clic en **"Cancelar"**
3. Escribe el motivo de cancelación
4. Haz clic en **"Sí, cancelar"**
5. ✅ El estado debería cambiar a **CANCELADA**

### Paso 8: Cerrar sesión

1. En la barra de navegación, haz clic en **"Cerrar Sesión"**
2. ✅ Debería redirigir a la página de login
3. ✅ Si intentas acceder a **http://localhost:5173** directamente, te redirige al login

---

## 📁 Estructura del Proyecto

```
PruebaTecnica/
├── Backend/                          # Spring Boot 3
│   ├── src/main/java/com/softlogic/
│   │   ├── domain/
│   │   │   ├── model/                # Enums y modelos de dominio
│   │   │   └── Irepository/          # Interfaces de repositorio
│   │   ├── application/Services/     # Lógica de negocio
│   │   └── infraestructure/
│   │       ├── controller/rest/      # Controladores REST
│   │       ├── controller/rest/dto/  # DTOs de entrada/salida
│   │       ├── db/                   # Entidades JPA
│   │       ├── repository/           # Implementaciones de repositorios
│   │       ├── mappers/              # Mappers (JPA ↔ Dominio)
│   │       └── security/             # JWT, Security Config, Exception Handler
│   └── src/main/resources/
│       ├── application.properties    # Configuración (H2, JWT, etc.)
│       └── data.sql                  # Script SQL de referencia para seeders
│
├── Frontend/frontend-app/            # React + Vite + TypeScript
│   ├── src/
│   │   ├── types/                    # Interfaces TypeScript
│   │   ├── services/                 # Clientes Axios (API, Auth, Citas)
│   │   ├── context/                  # Contexto de autenticación
│   │   ├── components/               # Navbar, ProtectedRoute
│   │   └── pages/                    # Login, Registro, Dashboard, Agendar, Mis Citas
│   ├── vite.config.ts                # Proxy a backend
│   └── package.json
│
├── postman_collection.json           # Colección de Postman para probar la API
├── .env.example                      # Variables de entorno (raíz, referencia)
└── README.md                         # Este archivo
```

---

## 🛠️ Comandos Útiles

### Backend

| Comando | Descripción |
|---------|-------------|
| `.\mvnw.cmd spring-boot:run` | Iniciar backend |
| `.\mvnw.cmd clean compile` | Solo compilar |
| `.\mvnw.cmd test` | Ejecutar tests |

### Frontend

| Comando | Descripción |
|---------|-------------|
| `npm run dev` | Iniciar servidor de desarrollo |
| `npm run build` | Compilar para producción |
| `npm run preview` | Vista previa de build producción |

---

## 📬 Colección de Postman

En la raíz del proyecto encontrarás `postman_collection.json` con todos los endpoints de la API:

1. Abre Postman
2. Importa el archivo `postman_collection.json`
3. Las variables `{{base_url}}` y `{{token}}` se configuran automáticamente
4. Ejecuta primero **Login** para obtener el token JWT
5. Luego prueba los demás endpoints

### Endpoints incluidos:

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/registro` | Registrar nuevo usuario |
| POST | `/api/auth/login` | Iniciar sesión (obtiene JWT) |
| GET | `/api/especialidades` | Listar especialidades |
| GET | `/api/medicos?especialidadId=` | Listar médicos por especialidad |
| POST | `/api/citas` | Agendar nueva cita |
| GET | `/api/citas/mis-citas` | Listar citas del usuario autenticado |
| GET | `/api/citas/{id}` | Ver detalle de una cita |
| PUT | `/api/citas/{id}/cambio-estado` | Cambiar estado (confirmar/cancelar) |
| PUT | `/api/citas/{id}/reagendar` | Reagendar cita |

---

## 🧠 Decisiones Técnicas

### 1. Arquitectura Hexagonal (Puertos y Adaptadores)
Se optó por una arquitectura hexagonal para separar claramente la lógica de negocio (dominio) de los detalles de infraestructura (bases de datos, frameworks). Esto permite:
- **Testabilidad**: La lógica de negocio puede probarse sin depender de la base de datos.
- **Mantenibilidad**: Los cambios en la infraestructura (ej: cambiar de H2 a MySQL) no afectan el dominio.
- **Separación de responsabilidades**: Cada capa tiene un rol bien definido.

### 2. H2 Database en Memoria
Se eligió H2 en lugar de MySQL/PostgreSQL por:
- **Rapidez de configuración**: No requiere instalar ni configurar un motor de base de datos externo.
- **Portabilidad**: El proyecto se levanta en cualquier máquina con solo Java y Node.js.
- **Propósito de la prueba técnica**: El foco está en la lógica de negocio y la arquitectura, no en la configuración de bases de datos.
- **Migración futura**: Cambiar a MySQL/PostgreSQL solo requiere modificar `application.properties` (URL, driver, dialect) y usar el `data.sql` como referencia.

### 3. JWT con jjwt (io.jsonwebtoken)
Se usó la biblioteca `jjwt` (versión 0.12.6) por ser la más utilizada y mantenida para JWT en Java. Proporciona:
- Generación y validación de tokens.
- Soporte para claims personalizados (email, rol).
- Fácil integración con Spring Security.

### 4. SpringDoc OpenAPI (Swagger)
Se integró SpringDoc para generar documentación automática de la API. Esto facilita:
- Pruebas de endpoints desde el navegador.
- Visualización de esquemas de request/response.
- Colaboración entre frontend y backend.

### 5. Máquina de Estados para Citas
Se implementó una máquina de estados (`MaquinaEstadosCita.java`) que define las transiciones válidas entre estados:
- `PROGRAMADA → CONFIRMADA → ATENDIDA`
- `PROGRAMADA → CANCELADA`
- `CONFIRMADA → CANCELADA`
- `CONFIRMADA → PROGRAMADA` (reagendar)
- Cualquier estado → `NO_SHOW` (solo admin)

Esto evita estados inconsistentes y centraliza la lógica de validación.

### 6. Auditoría de Cambios de Estado
Cada cambio de estado en una cita se registra en la tabla `auditoria_citas` con:
- Estado anterior y nuevo.
- Usuario que realizó el cambio.
- Fecha y hora.
- Comentario opcional.

Esto proporciona trazabilidad completa del ciclo de vida de cada cita.

### 7. Proxy de Vite para Desarrollo
Se configuró un proxy en `vite.config.ts` para redirigir peticiones `/api/*` al backend. Esto:
- Evita problemas de CORS en desarrollo.
- Simplifica la configuración del frontend (usa rutas relativas).
- No requiere configuración adicional en producción (se puede usar un reverse proxy como Nginx).

### 8. Tailwind CSS v4
Se eligió Tailwind CSS por su enfoque utility-first que permite:
- Desarrollo rápido de interfaces sin escribir CSS personalizado.
- Diseño responsive fácil de implementar.
- Bundle pequeño (purga de estilos no usados en producción).

---

## ⚠️ Pendientes / Mejoras Futuras

### 1. Base de datos persistente (MySQL/PostgreSQL)
Actualmente se usa H2 en memoria. Para producción, migrar a MySQL o PostgreSQL:
- Agregar dependencia del driver en `pom.xml`.
- Cambiar `spring.datasource.url`, `username` y `password` en `application.properties`.
- Usar `data.sql` como script de inicialización.

### 2. Pruebas unitarias y de integración
Se incluye una prueba básica (`DemoApplicationTests.java`), pero faltan:
- Tests unitarios para servicios (JUnit + Mockito).
- Tests de integración para controladores (Spring MockMvc).
- Tests de frontend (Vitest + React Testing Library).

### 3. Manejo de errores más granular
El `GlobalExceptionHandler` captura excepciones genéricas. Mejora:
- Agregar handlers específicos para `AccessDeniedException`, `AuthenticationException`, etc.
- Personalizar códigos de error HTTP según el tipo de error.

### 4. Paginación en listado de citas
El endpoint `GET /api/citas/mis-citas` devuelve todas las citas. Para producción:
- Agregar paginación con `Pageable` de Spring Data.
- Parámetros opcionales: `page`, `size`, `sort`.

### 5. Roles y permisos más granulares
Actualmente solo existen `ADMIN` y `PACIENTE`. Mejora:
- Agregar rol `MEDICO` con permisos para ver sus citas y cambiar estados.
- Implementar seguridad a nivel de método con `@PreAuthorize`.

### 6. Notificaciones (email/SMS)
No se implementaron notificaciones. Para producción:
- Integrar JavaMailSender para enviar correos de confirmación/recordatorio.
- Usar un servicio de SMS (Twilio, etc.) para notificaciones push.

### 7. Refresh Token
El JWT actual expira en 24 horas. Para mejor experiencia:
- Implementar refresh tokens con mayor duración.
- Rotación automática de tokens en el frontend.

### 8. Variables de entorno reales
Actualmente las configuraciones están hardcodeadas en `application.properties`. Para producción:
- Usar `application.yml` con perfiles (`dev`, `prod`).
- Cargar variables sensibles desde variables de entorno del sistema.

### 9. Dockerización
Crear `Dockerfile` para backend y frontend, y `docker-compose.yml` para orquestar:
- Backend + Base de datos.
- Frontend servido con Nginx.

---

## ✅ Checklist de Verificación

- [x] Backend compila sin errores (`.\mvnw.cmd spring-boot:run`)
- [x] Frontend compila sin errores (`npm run build`)
- [x] Backend responde en `http://localhost:8080/api/especialidades`
- [x] Frontend carga en `http://localhost:5173`
- [x] Registro de usuario funciona
- [x] Login funciona
- [x] Se puede agendar una cita
- [x] Se pueden ver las citas en "Mis Citas"
- [x] Se puede confirmar una cita
- [x] Se puede cancelar una cita
- [x] Se puede reagendar una cita
- [x] El detalle de cita muestra historial de auditoría
- [x] Cerrar sesión funciona y protege rutas
- [x] Swagger disponible en `http://localhost:8080/api/docs`
- [x] Colección de Postman incluida
- [x] Script SQL de seeders incluido
- [x] `.env.example` en backend y frontend
- [x] README con stack, variables de entorno, usuarios de prueba
- [x] Sección "Decisiones técnicas" documentada
- [x] Sección "Pendientes" documentada
