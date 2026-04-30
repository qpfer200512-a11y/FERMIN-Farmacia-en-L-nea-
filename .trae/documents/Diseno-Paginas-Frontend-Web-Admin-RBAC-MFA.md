# Diseño de páginas (desktop-first) — Frontend Admin con Login + MFA + RBAC

## Estilos globales (aplican a todas las páginas)
- **Layout base:** contenedor centrado `max-width: 1200px`, padding 24px; grillas con CSS Grid para tablas y formularios.
- **Tipografía:** Inter/Roboto; escala 12/14/16/20/24/32.
- **Colores (tokens):**
  - `--bg: #0B1220` (fondo app), `--surface: #111B2E` (cards), `--text: #E6EAF2`
  - `--primary: #4F8CFF` (acciones), `--danger: #FF5A6A`, `--success: #35C28D`, `--border: #22304A`
- **Componentes base:** Button (primary/secondary/danger), Input, Select, Modal, Toast, Spinner.
- **Estados:** hover con +6% luminosidad; disabled con 40% opacidad; focus ring `2px --primary`.
- **Responsive (secundario):**
  - >=1200: 3 columnas en grids de panel
  - 768–1199: 2 columnas
  - <768: 1 columna (stack)

---

## 1) Página: Acceso (Login + MFA)

### Layout
- **Sistema:** Flexbox vertical + card centrada.
- **Estructura:** fondo completo + card (420–480px ancho) centrada, con pasos (Login → MFA).

### Meta Information
- **Title:** Acceso | Farmacia Delivery Admin
- **Description:** Inicio de sesión con verificación en dos pasos.
- **Open Graph:** `og:title=Acceso`, `og:type=website`.

### Estructura de página
1. **Header mínimo (dentro de card):** logo/nombre del sistema.
2. **Stepper de autenticación:**
   - Paso 1: Credenciales
   - Paso 2: Código MFA
3. **Footer pequeño:** versión/entorno (local).

### Secciones & Componentes
- **Card Auth**
  - **Formulario Login**
    - Input: Email/Usuario
    - Input: Contraseña (con toggle mostrar/ocultar)
    - Botón: “Continuar”
    - Mensajes de error: credenciales inválidas / usuario inactivo
  - **Formulario MFA** (aparece cuando `mfaRequired=true`)
    - Texto guía: “Ingresa el código enviado”
    - Input: Código (6 dígitos)
    - Botón: “Verificar”
    - Link/botón secundario: “Reenviar código” (solo si backend lo soporta)
    - Indicador: tiempo restante / expiración
- **Estados clave**
  - Cargando: Spinner en botón
  - Error MFA: contador de intentos (si el backend devuelve esa info)
  - Éxito: redirección a `/admin`

---

## 2) Página: Panel de Administración (RBAC)

### Layout
- **Sistema:** layout 2 columnas (sidebar fija + contenido) usando CSS Grid.
- **Grid:** `grid-template-columns: 260px 1fr` en desktop.

### Meta Information
- **Title:** Administración | Farmacia Delivery
- **Description:** Gestión de usuarios, roles y asignaciones.
- **Open Graph:** `og:title=Administración`.

### Estructura de página
1. **Sidebar (izquierda):** navegación.
2. **Topbar (contenido):** título de sección + acciones rápidas.
3. **Área principal:** vistas tipo tabla con filtros.

### Secciones & Componentes
- **Sidebar**
  - Ítems (visibilidad por RBAC): Usuarios, Roles, Asignaciones
  - Botón “Cerrar sesión”
  - Badge del usuario actual (email) + roles

- **Protección RBAC (nivel UI)**
  - Guard de ruta: si no tienes rol/permiso requerido → vista “No autorizado” dentro del layout.
  - Ocultar acciones no permitidas (p.ej. eliminar rol) manteniendo consistencia visual.

- **Vista: Usuarios (CRUD)**
  - Toolbar:
    - Search input (email/nombre)
    - Botón primary: “Crear usuario”
  - Tabla:
    - Columnas: Email, Nombre, Activo, MFA, Roles, Acciones
    - Acciones: Editar, Activar/Desactivar, Gestionar roles
  - Modal “Crear/Editar usuario”:
    - Campos: Email, Nombre visible, Activo
    - (Opcional si backend lo define) checkbox “MFA habilitado”

- **Vista: Roles (CRUD)**
  - Toolbar: botón “Crear rol”
  - Tabla:
    - Columnas: Nombre, Descripción, Acciones
    - Acciones: Editar, Eliminar (con confirm modal)
  - Modal “Crear/Editar rol”:
    - Campos: Nombre (único), Descripción

- **Vista: Asignación rol-usuario**
  - Layout split horizontal:
    - Panel A: selector de usuario (tabla o autocomplete)
    - Panel B: lista de roles asignados + selector para asignar nuevo rol
  - Acciones:
    - “Asignar rol” (Select + Button)
    - “Quitar” (icon button con confirmación)

- **Feedback y auditoría visual**
  - Toasts: creado/actualizado/eliminado
  - Empty states: sin usuarios / sin roles
  - Errores API: banner en la parte superior del contenido
