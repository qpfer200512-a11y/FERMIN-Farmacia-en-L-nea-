## 1.Architecture design
Este repo ya incluye backend Spring Boot (REST) + PostgreSQL (Flyway). La seguridad actual permite `/api/v1/**` sin autenticación, pero existe configuración de JWT en `application.yml` y dependencias JWT en Maven; para el frontend de login+MFA+RBAC se asume que el backend expondrá endpoints de autenticación y administración protegidos.

```mermaid
graph TD
  A["User Browser"] --> B["React Frontend Application"]
  B --> C["REST API (Spring Boot)"]
  C --> D["PostgreSQL Database"]
  C --> E["Email (SMTP) para MFA"]

  subgraph "Frontend Layer"
    B
  end

  subgraph "Backend Layer"
    C
  end

  subgraph "Data Layer"
    D
  end

  subgraph "Infra (existente)"
    E
  end
```

## 2.Technology Description
- Frontend: React@18 + TypeScript + vite + tailwindcss
- Backend: Java 17 + Spring Boot 3.2 (spring-web, spring-security, spring-data-jpa) + OpenAPI (springdoc)
- Database: PostgreSQL + Flyway (migraciones)

## 3.Route definitions
| Route | Purpose |
|-------|---------|
| /login | Login (email/usuario + contraseña) |
| /mfa | Validación del segundo factor (código) |
| /admin | Shell del panel admin (navegación y acceso protegido por RBAC) |
| /admin/users | Gestión de usuarios (CRUD) |
| /admin/roles | Gestión de roles (CRUD) |
| /admin/assignments | Asignación rol-usuario |

## 4.API definitions (If it includes backend services)
> Nota: Estos endpoints no existen aún en el código actual; se documentan como contrato mínimo para soportar el frontend solicitado.

### 4.1 Tipos TypeScript compartidos
```ts
type UUID = string;

type Role = {
  id: UUID;
  name: string; // p.ej. "ADMIN", "RBAC_ADMIN"
  description?: string;
  createdAt: string; // ISO
};

type User = {
  id: UUID;
  email: string;
  displayName: string;
  isActive: boolean;
  mfaEnabled: boolean;
  createdAt: string; // ISO
};

type UserRole = { userId: UUID; roleId: UUID };

type LoginRequest = { email: string; password: string };

type LoginResponse =
  | { mfaRequired: true; challengeId: UUID }
  | { mfaRequired: false; accessToken: string; refreshToken?: string };

type MfaVerifyRequest = { challengeId: UUID; code: string };

type MfaVerifyResponse = { accessToken: string; refreshToken?: string };
```

### 4.2 Auth
**POST /api/v1/auth/login**

Request:
| Param Name| Param Type | isRequired | Description |
|---|---|---:|---|
| email | string | true | Email del usuario |
| password | string | true | Contraseña |

Response: `LoginResponse`

**POST /api/v1/auth/mfa/verify**

Request:
| Param Name| Param Type | isRequired | Description |
|---|---|---:|---|
| challengeId | string(UUID) | true | Identificador del desafío MFA |
| code | string | true | Código OTP recibido |

Response: `MfaVerifyResponse`

**GET /api/v1/auth/me**
- Devuelve el usuario autenticado y sus roles (para construir el menú y la protección de rutas).

**POST /api/v1/auth/logout**
- Invalida refresh token/cookie si aplica.

### 4.3 Admin RBAC (protegido por rol/permiso)
**GET /api/v1/admin/users?query=&page=&pageSize=**
**POST /api/v1/admin/users**
**PATCH /api/v1/admin/users/{id}**
**PATCH /api/v1/admin/users/{id}/status** (activar/desactivar)

**GET /api/v1/admin/roles**
**POST /api/v1/admin/roles**
**PATCH /api/v1/admin/roles/{id}**
**DELETE /api/v1/admin/roles/{id}**

**GET /api/v1/admin/users/{id}/roles**
**POST /api/v1/admin/users/{id}/roles** (asignar)
**DELETE /api/v1/admin/users/{id}/roles/{roleId}** (remover)

## 5.Server architecture diagram (If it includes backend services)
```mermaid
graph TD
  A["Client / Frontend"] --> B["Controller Layer (REST)"]
  B --> C["Application Services / UseCases"]
  C --> D["Repository / Adapters"]
  D --> E["PostgreSQL"]

  subgraph "Server"
    B
    C
    D
  end
```

## 6.Data model(if applicable)
### 6.1 Data model definition
```mermaid
erDiagram
  APP_USERS ||--o{ USER_ROLES : has
  ROLES ||--o{ USER_ROLES : assigned
  APP_USERS ||--o{ MFA_CHALLENGES : generates

  APP_USERS {
    uuid id PK
    varchar email
    varchar password_hash
    varchar display_name
    boolean is_active
    boolean mfa_enabled
    timestamp created_at
    timestamp updated_at
  }

  ROLES {
    uuid id PK
    varchar name
    varchar description
    timestamp created_at
  }

  USER_ROLES {
    uuid user_id
    uuid role_id
    timestamp created_at
  }

  MFA_CHALLENGES {
    uuid id PK
    uuid user_id
    varchar code_hash
    timestamp expires_at
    int attempts
    boolean used
    timestamp created_at
  }
```

### 6.2 Data Definition Language
```sql
-- Migración sugerida: V2__auth_rbac.sql

CREATE TABLE app_users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  email VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  display_name VARCHAR(150) NOT NULL,
  is_active BOOLEAN NOT NULL DEFAULT TRUE,
  mfa_enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE roles (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  name VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE user_roles (
  user_id UUID NOT NULL,
  role_id UUID NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE mfa_challenges (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL,
  code_hash VARCHAR(255) NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  attempts INT NOT NULL DEFAULT 0,
  used BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Índices mínimos
CREATE INDEX idx_app_users_email ON app_users(email);
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);
CREATE INDEX idx_mfa_user_expires ON mfa_challenges(user_id, expires_at DESC);
```