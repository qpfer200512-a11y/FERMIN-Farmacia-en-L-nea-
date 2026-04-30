## 1. Product Overview
Frontend web local (desktop-first) para administrar accesos del sistema: login con MFA y panel de administración con RBAC.
Permite crear/editar usuarios y roles, y asignar roles a usuarios para controlar el acceso.

## 2. Core Features

### 2.1 User Roles
| Rol | Método de registro | Permisos principales |
|------|---------------------|---------------------|
| Administrador (con permiso de RBAC) | Creado desde Panel Admin | Gestiona usuarios, roles y asignaciones rol-usuario. Accede al panel admin. |
| Usuario autenticado (sin permiso de RBAC) | Creado desde Panel Admin | Puede iniciar sesión, completar MFA y ver “sin acceso” si intenta entrar al panel. |

### 2.2 Feature Module
Tu producto se compone de las siguientes páginas principales:
1. **Acceso (Login + MFA)**: formulario de login, verificación MFA por código, manejo de sesión.
2. **Panel de Administración (RBAC)**: navegación admin, CRUD de usuarios, CRUD de roles, asignación rol-usuario.

### 2.3 Page Details
| Page Name | Module Name | Feature description |
|-----------|-------------|---------------------|
| Acceso (Login + MFA) | Login | Iniciar sesión con email/usuario + contraseña; mostrar errores; iniciar desafío MFA si aplica. |
| Acceso (Login + MFA) | MFA (2º factor) | Solicitar código de verificación; validar código; permitir reintento y expiración; reenviar código si el backend lo soporta. |
| Acceso (Login + MFA) | Gestión de sesión | Guardar/renovar sesión (token/cookie según backend); cerrar sesión manualmente. |
| Panel de Administración (RBAC) | Protección de acceso | Restringir rutas admin según permisos/roles; mostrar estado “No autorizado” si no cumple RBAC. |
| Panel de Administración (RBAC) | Usuarios (CRUD) | Listar usuarios con búsqueda/paginación; crear usuario; editar datos; activar/desactivar; restablecer MFA del usuario si el backend lo permite. |
| Panel de Administración (RBAC) | Roles (CRUD) | Listar roles; crear/editar/eliminar roles; validar nombres únicos. |
| Panel de Administración (RBAC) | Asignación rol-usuario | Asignar y remover roles por usuario; visualizar roles actuales; evitar duplicados. |

## 3. Core Process
**Flujo Administrador (RBAC):**
1) Abres la web local y haces login con credenciales.
2) Si MFA está activo, ingresas el código recibido (p. ej. por email) para completar el acceso.
3) Entras al Panel Admin.
4) Gestionas usuarios (alta/edición/activación), gestionas roles y asignas roles a usuarios.
5) Cierras sesión.

**Flujo Usuario autenticado sin acceso a RBAC:**
1) Inicias sesión y completas MFA.
2) Si intentas entrar al panel, el sistema bloquea el acceso y muestra “No autorizado”.

```mermaid
graph TD
  A["Acceso (Login + MFA)"] -->|"Login OK"| B["Paso MFA"]
  B -->|"MFA OK"| C["Panel de Administración (RBAC)"]
  C --> D["Usuarios (CRUD)"]
  C --> E["Roles (CRUD)"]
  C --> F["Asignación Rol-Usuario"]
  C -->|"Cerrar sesión"| A
  B -->|"MFA inválido/expirado"| B
  C -->|"Sin permiso"| G["No autorizado"]
  G --> C
```