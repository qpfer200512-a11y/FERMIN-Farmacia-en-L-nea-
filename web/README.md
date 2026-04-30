# Frontend (React + Vite)

Frontend web para consumir el backend `farmacia-delivery` y demostrar:

- Login + MFA (2 pasos) con JWT
- RBAC (Admin) y panel de administración
- CRUD de Clientes (protegido con JWT)

## Requisitos

- Node.js (incluye npm)
- Backend corriendo en `http://localhost:8080`

## Ejecutar

En `web/`:

```bash
npm install
npm run dev
```

Abrir:
- `http://localhost:5173`

## Proxy a backend

Para evitar CORS y simplificar desarrollo, Vite hace proxy:
- `/api` → `http://localhost:8080`
- `/actuator` → `http://localhost:8080`
- `/api-docs`, `/v3`, `/swagger-ui` → `http://localhost:8080`

Config: `vite.config.ts`.

Si levantas el backend en otro puerto (ej. 8082), cambia el `target` del proxy.

## Rutas principales

- `/login`: login (email/password)
- `/mfa`: verificación MFA
- `/`: home (sesión + permisos)
- `/admin`: panel admin (requiere rol ADMIN)
  - `/admin/users`: CRUD usuarios
  - `/admin/roles`: CRUD roles
  - `/admin/assignments`: asignación roles‑usuarios
- `/clientes`: CRUD clientes

## Credenciales demo

Se generan en el backend al arrancar:
- Admin: `admin@demo.com` / `Admin123`
- Usuario: `user@demo.com` / `User123`

## Endpoints consumidos

Auth:
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/mfa/verify`
- `GET /api/v1/auth/me`

Admin (requiere ADMIN + permisos):
- `GET/POST/PUT/DELETE /api/v1/admin/users`
- `GET/POST/PUT/DELETE /api/v1/admin/roles`
- `POST /api/v1/admin/assignments/users/{id}/roles`

Clientes (requiere JWT):
- `GET/POST /api/v1/clientes`
- `GET /api/v1/clientes/activos`
- `GET /api/v1/clientes/{id}`
- `GET /api/v1/clientes/email/{email}`
- `PUT/DELETE /api/v1/clientes/{id}`

## Notas

- El MFA es “demo”: el backend devuelve `mfaCode` en el `login` para que puedas validar el flujo localmente.
- Si estás en `login` y no avanza a `mfa`, revisa DevTools → Network para ver la respuesta de `POST /api/v1/auth/login`.

