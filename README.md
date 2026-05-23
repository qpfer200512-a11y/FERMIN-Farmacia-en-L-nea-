# Farmacia Delivery (Full‑Stack Demo)

Proyecto educativo con **backend Spring Boot** (Clean Architecture) + **frontend React/Vite** para demostrar:

- Autenticación: **Login + MFA (2 pasos)**
- Autorización: **RBAC (perfil ADMIN)**
- Gestión: **CRUD de usuarios/roles + asignación roles‑usuarios**
- Cliente: **perfil (Cliente) + CRUD de clientes (Admin)**
- Compra: **crear pedido desde la web** + **email de confirmación** (RabbitMQ → consumidor → Mail)

## Stack

**Backend**
- Java 17, Spring Boot 3.2
- Spring Security + JWT (jjwt)
- PostgreSQL + Flyway
- RabbitMQ (infra local)
- Swagger/OpenAPI (springdoc)

**Frontend**
- React + TypeScript
- Vite + React Router

## Requisitos

- Java 17
- Maven
- Node.js (incluye npm)
- Docker Desktop (para PostgreSQL y RabbitMQ con compose)

## Levantar el proyecto (modo local recomendado)

### 1) Infra (PostgreSQL + RabbitMQ)

En la raíz del repo:

```bash
docker compose up -d postgres rabbitmq
```

Opcional (admin DB): pgAdmin en `http://localhost:8081` (ver credenciales en `docker-compose.yml`).

### 2) Backend

```bash
mvn spring-boot:run
```

Validaciones rápidas:
- Health: `http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

Si el puerto **8080** está ocupado, puedes levantar en otro puerto:

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"
```

### 3) Frontend

```bash
cd web
npm install
npm run dev
```

Abre:
- Web: `http://localhost:5173`

El frontend usa un **proxy** para hablar con el backend (ver `web/vite.config.ts`). Si cambias el puerto del backend, ajusta el `target` del proxy.

## Credenciales demo (seed)

Al iniciar el backend se crean automáticamente:
- Admin: `admin@demo.com` / `Admin123`
- Usuario: `user@demo.com` / `User123`

Seeder: `IdentitySeeder` (se ejecuta al arrancar el backend).

## Flujo de autenticación (Login + MFA)

1) **Login**: `POST /api/v1/auth/login`
   - Responde con `mfaToken` y, para demo local, también `mfaCode`.
2) **Verificar MFA**: `POST /api/v1/auth/mfa/verify`
   - Responde con `accessToken` (JWT).
3) **Perfil**: `GET /api/v1/auth/me`
   - Retorna email, roles y permisos del usuario autenticado.

En el frontend:
- `/login` → `/mfa` → `/`

## RBAC (Admin)

Las rutas `admin/*` exigen:
- `ROLE_ADMIN`
- y permisos específicos por endpoint (p.ej. `PERM_USERS_CRUD`, `PERM_ROLES_CRUD`, `PERM_ASSIGN_ROLES`)

Endpoints principales:
- Roles: `/api/v1/admin/roles`
- Usuarios: `/api/v1/admin/users`
- Asignación roles‑usuarios: `/api/v1/admin/assignments/users/{id}/roles`

## CRUD de Clientes (protegido con JWT)

UI (admin): `http://localhost:5173/clientes`

Endpoints:
- `POST /api/v1/clientes` (crear)
- `GET /api/v1/clientes` (listar todos)
- `GET /api/v1/clientes/activos` (listar activos)
- `GET /api/v1/clientes/{id}` (buscar por id)
- `GET /api/v1/clientes/email/{email}` (buscar por email)
- `PUT /api/v1/clientes/{id}` (actualizar)
- `DELETE /api/v1/clientes/{id}` (eliminar / desactivar)

## Compra (pedido) + email (RabbitMQ)

UI (cliente):
- Perfil cliente: `http://localhost:5173/perfil`
- Tienda / compra: `http://localhost:5173/tienda`
- Mis pedidos: `http://localhost:5173/mis-pedidos`

Endpoints:
- `POST /api/v1/pedidos` (crear pedido)
- `GET /api/v1/pedidos/cliente/{clienteId}` (ver historial)

Flujo email:
1) `POST /api/v1/pedidos` publica un `PedidoCreadoEvent` en RabbitMQ
2) Un consumer procesa el mensaje y envía email (SMTP) a `emailCliente`

## Variables de entorno (backend)

Se pueden sobreescribir por variables de entorno:
- DB: `DB_USERNAME`, `DB_PASSWORD`
- RabbitMQ: `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASS`
- JWT: `JWT_SECRET`
- CORS: `CORS_ORIGINS`

Ver defaults en `src/main/resources/application.yml`.

## Reiniciar la base de datos (reset total)

Esto borra el volumen de Postgres (pierdes datos locales):

```bash
docker compose down -v
docker compose up -d postgres rabbitmq
```

Luego levanta backend de nuevo:

```bash
mvn spring-boot:run
```

## Troubleshooting

**1) “Port 8080 was already in use”**
- Detén el proceso que usa 8080 o arranca el backend en 8082 y actualiza el proxy del frontend.

**2) 401/403 en endpoints**
- Asegura que completaste MFA y tienes el JWT guardado (la UI lo hace automáticamente).
- Para admin, usa `admin@demo.com`.

**3) Flyway / migraciones**
- Si tu BD estaba “vieja”, aplica reset con `docker compose down -v`.
