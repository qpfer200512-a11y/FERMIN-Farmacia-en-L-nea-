# Frontend (React + Vite)

Frontend web para consumir el backend `farmacia-delivery` y demostrar:

- Login + MFA (2 pasos) con JWT
- RBAC (Admin) y panel de administración
- Cliente: perfil (clienteId) + compra (pedido) + email
- CRUD de Clientes (Admin)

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
- `/perfil`: perfil cliente (crea/actualiza Cliente por email)
- `/tienda`: catálogo + carrito + comprar (crea Pedido)
- `/mis-pedidos`: historial por `clienteId`
- `/admin`: panel admin (requiere rol ADMIN)
  - `/admin/users`: CRUD usuarios
  - `/admin/roles`: CRUD roles
  - `/admin/assignments`: asignación roles‑usuarios
- `/clientes`: CRUD clientes (solo admin)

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

Pedidos (requiere JWT):
- `POST /api/v1/pedidos`
- `GET /api/v1/pedidos/cliente/{clienteId}`

Integraciones (requiere JWT):
- `POST /api/v1/integrations/entidad/consultar` (proxy a servicio externo de consulta por documento)

## Notas

- El MFA es “demo”: el backend devuelve `mfaCode` en el `login` para que puedas validar el flujo localmente.
- Si estás en `login` y no avanza a `mfa`, revisa DevTools → Network para ver la respuesta de `POST /api/v1/auth/login`.
- El backend valida un monto mínimo de delivery (por defecto S/. 20.00). Si tu carrito no llega, verás un error `MONTO_MINIMO_NO_ALCANZADO`.
- En `/tienda` se intenta detectar automáticamente el `clienteId` por email; si no existe, completa `/perfil` y guarda tu perfil.
- Geolocalización: en `/perfil` y `/tienda` tienes “Usar mi ubicación”. Abre un cuadro con un mapa para seleccionar el punto exacto; al hacer click se autocompleta la dirección (OpenStreetMap Nominatim). Requiere permiso del navegador y funciona en `localhost` o HTTPS.
- Opcional (mejor precisión de dirección/número): configura `GOOGLE_MAPS_API_KEY` para que el backend use Google Geocoding en `/api/v1/geo/reverse`. Si no está configurada, se usa Nominatim como fallback.
- Búsqueda por documento: en `/perfil` puedes buscar Nombre/Apellido por documento. Requiere configurar en el backend `ENTIDAD_SERVICE_AUTHORIZATION=123456` (header `Authorization`) y `ENTIDAD_SERVICE_URL`.
