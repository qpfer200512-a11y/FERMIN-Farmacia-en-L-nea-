import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import {
  BrowserRouter,
  Link,
  Navigate,
  Route,
  Routes,
  useLocation,
  useNavigate
} from "react-router-dom";

type Permission = "USERS_CRUD" | "ROLES_CRUD" | "ASSIGN_ROLES";

type Role = {
  id: string;
  name: string;
  permissions: Permission[];
};

type UserAdmin = {
  id: string;
  email: string;
  enabled: boolean;
  roles: string[];
};

type LoginResponse = {
  mfaRequired: boolean;
  mfaToken: string;
  mfaCode?: string;
};

type TokenResponse = {
  tokenType: string;
  accessToken: string;
};

type MeResponse = {
  id: string;
  email: string;
  roles: string[];
  permissions: Permission[];
};

type Cliente = {
  id: string;
  nombre: string;
  apellido: string;
  nombreCompleto: string;
  email: string;
  telefono: string;
  direccionPrincipal: string;
  activo: boolean;
  fechaRegistro: string;
};

type RegistrarClienteCommand = {
  nombre: string;
  apellido: string;
  email: string;
  telefono: string;
  calle: string;
  numero?: string;
  distrito: string;
  ciudad: string;
  referencia?: string;
};

type ActualizarClienteCommand = {
  nombre: string;
  apellido: string;
  telefono: string;
  calle: string;
  numero?: string;
  distrito: string;
  ciudad: string;
  referencia?: string;
  activo?: boolean;
};

const TOKEN_KEY = "fd_access_token_v1";

function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

function setToken(token: string | null) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const token = getToken();
  const headers = new Headers(init?.headers ?? {});
  headers.set("Content-Type", "application/json");
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const res = await fetch(path, { ...init, headers });
  if (!res.ok) {
    const contentType = res.headers.get("content-type") ?? "";
    if (contentType.includes("application/json")) {
      const data = (await res.json().catch(() => null)) as { message?: string; code?: string } | null;
      const msg = data?.message ?? data?.code;
      throw new Error(msg ? `${msg}` : `HTTP ${res.status}`);
    }
    const text = await res.text().catch(() => "");
    throw new Error(text || `HTTP ${res.status}`);
  }
  return (await res.json()) as T;
}

type AuthContextValue = {
  token: string | null;
  me: MeResponse | null;
  pendingMfa: { mfaToken: string; mfaCode?: string } | null;
  isAdmin: boolean;
  hasPermission: (p: Permission) => boolean;
  refreshMe: () => Promise<void>;
  login: (email: string, password: string) => Promise<void>;
  verifyMfa: (code: string) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("AuthContext no disponible");
  return ctx;
}

function AuthProvider({ children }: { children: React.ReactNode }) {
  const [me, setMe] = useState<MeResponse | null>(null);
  const [pendingMfa, setPendingMfa] = useState<{ mfaToken: string; mfaCode?: string } | null>(null);
  const [token, setTokenState] = useState<string | null>(() => getToken());

  const refreshMe = useCallback(async () => {
    const t = getToken();
    if (!t) {
      setMe(null);
      setTokenState(null);
      return;
    }
    const data = await api<MeResponse>("/api/v1/auth/me", { method: "GET" });
    setMe(data);
    setTokenState(t);
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const data = await api<LoginResponse>("/api/v1/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password })
    });
    setPendingMfa({ mfaToken: data.mfaToken, mfaCode: data.mfaCode });
    setToken(null);
    setTokenState(null);
    setMe(null);
  }, []);

  const verifyMfa = useCallback(
    async (code: string) => {
      const mfaToken = pendingMfa?.mfaToken;
      if (!mfaToken) throw new Error("No hay MFA pendiente");

      const data = await api<TokenResponse>("/api/v1/auth/mfa/verify", {
        method: "POST",
        body: JSON.stringify({ mfaToken, code })
      });
      setToken(data.accessToken);
      setTokenState(data.accessToken);
      setPendingMfa(null);
      await refreshMe();
    },
    [pendingMfa?.mfaToken, refreshMe]
  );

  const logout = useCallback(() => {
    setToken(null);
    setTokenState(null);
    setPendingMfa(null);
    setMe(null);
  }, []);

  useEffect(() => {
    refreshMe().catch(() => {
      setMe(null);
      setToken(null);
      setTokenState(null);
    });
  }, [refreshMe]);

  const isAdmin = !!me?.roles?.includes("ADMIN");

  const hasPermission = useCallback(
    (p: Permission) => {
      return !!me?.permissions?.includes(p);
    },
    [me?.permissions]
  );

  const value: AuthContextValue = useMemo(
    () => ({
      token,
      me,
      pendingMfa,
      isAdmin,
      hasPermission,
      refreshMe,
      login,
      verifyMfa,
      logout
    }),
    [token, me, pendingMfa, isAdmin, hasPermission, refreshMe, login, verifyMfa, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

function useBackendHealth() {
  const [status, setStatus] = useState<"loading" | "up" | "down">("loading");

  useEffect(() => {
    let canceled = false;
    async function run() {
      try {
        const res = await fetch("/actuator/health");
        if (!res.ok) throw new Error("bad status");
        const data = (await res.json()) as { status?: string };
        if (canceled) return;
        setStatus(data.status === "UP" ? "up" : "down");
      } catch {
        if (canceled) return;
        setStatus("down");
      }
    }
    run();
    const id = window.setInterval(run, 5000);
    return () => {
      canceled = true;
      window.clearInterval(id);
    };
  }, []);

  return status;
}

function TopBar() {
  const auth = useAuth();
  const nav = useNavigate();
  const backend = useBackendHealth();

  const badge =
    backend === "loading" ? (
      <span className="badge">Backend: ...</span>
    ) : backend === "up" ? (
      <span className="badge badge-ok">Backend: UP</span>
    ) : (
      <span className="badge badge-bad">Backend: DOWN</span>
    );

  return (
    <div className="topbar">
      <div className="navlinks">
        <Link to="/">Inicio</Link>
        <Link to="/clientes">Clientes</Link>
        <Link to="/admin">Admin</Link>
        {badge}
      </div>
      <div className="navlinks">
        {auth.me ? (
          <>
            <span className="badge">
              {auth.me.email} · {auth.me.roles.join(", ")}
            </span>
            <button
              className="btn-secondary"
              onClick={() => {
                auth.logout();
                nav("/login");
              }}
            >
              Salir
            </button>
          </>
        ) : (
          <Link to="/login">Login</Link>
        )}
      </div>
    </div>
  );
}

function Protected({ children }: { children: React.ReactNode }) {
  const auth = useAuth();
  const location = useLocation();
  if (!auth.token) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  return <>{children}</>;
}

function RequireAdmin({ children }: { children: React.ReactNode }) {
  const auth = useAuth();
  if (!auth.isAdmin) return <Navigate to="/" replace />;
  return <>{children}</>;
}

function HomePage() {
  const auth = useAuth();

  return (
    <div className="container">
      <TopBar />
      <div className="row">
        <div className="card">
          <h2>Full-stack: Auth + MFA + RBAC</h2>
          <div className="muted">
            El frontend consume endpoints reales del backend: /api/v1/auth/* y /api/v1/admin/*
          </div>
          <div style={{ marginTop: 10 }}>
            <div className="muted">Cuentas seed (backend):</div>
            <ul>
              <li>admin@demo.com / Admin123</li>
              <li>user@demo.com / User123</li>
            </ul>
          </div>
        </div>
        <div className="card">
          <h3>Sesión</h3>
          {auth.me ? (
            <>
              <div>Email: {auth.me.email}</div>
              <div>Roles: {auth.me.roles.join(", ")}</div>
              <div>Permisos: {auth.me.permissions.join(", ") || "—"}</div>
              <div style={{ marginTop: 10 }}>
                <Link to="/admin">Ir a Admin</Link>
              </div>
              <div style={{ marginTop: 6 }}>
                <Link to="/clientes">Ir a Clientes</Link>
              </div>
            </>
          ) : (
            <div className="muted">No has iniciado sesión.</div>
          )}
        </div>
      </div>
    </div>
  );
}

function ClientesPage() {
  const [items, setItems] = useState<Cliente[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const [viewMode, setViewMode] = useState<"todos" | "activos">("todos");

  const [searchEmail, setSearchEmail] = useState("");
  const [searchId, setSearchId] = useState("");

  const [createForm, setCreateForm] = useState<RegistrarClienteCommand>({
    nombre: "",
    apellido: "",
    email: "",
    telefono: "",
    calle: "",
    numero: "",
    distrito: "",
    ciudad: "",
    referencia: ""
  });

  const [editing, setEditing] = useState<Cliente | null>(null);
  const [editForm, setEditForm] = useState<ActualizarClienteCommand>({
    nombre: "",
    apellido: "",
    telefono: "",
    calle: "",
    numero: "",
    distrito: "",
    ciudad: "",
    referencia: "",
    activo: true
  });

  async function load(mode: "todos" | "activos") {
    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const path = mode === "activos" ? "/api/v1/clientes/activos" : "/api/v1/clientes";
      const data = await api<Cliente[]>(path, { method: "GET" });
      setItems(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load(viewMode);
  }, []);

  function beginEdit(c: Cliente) {
    setEditing(c);
    setEditForm({
      nombre: c.nombre,
      apellido: c.apellido,
      telefono: c.telefono ?? "",
      calle: "",
      numero: "",
      distrito: "",
      ciudad: "",
      referencia: "",
      activo: c.activo
    });
  }

  return (
    <div className="container">
      <TopBar />
      <div className="card">
        <h2>Clientes</h2>
        <div className="muted">CRUD sobre /api/v1/clientes (requiere estar logueado).</div>
      </div>
      <div style={{ height: 16 }} />
      {error ? <div className="error">{error}</div> : null}
      {success ? <div className="success">{success}</div> : null}

      <div className="row">
        <div className="card">
          <h3>Crear cliente</h3>
          <div className="field">
            <label>Nombre</label>
            <input value={createForm.nombre} onChange={(e) => setCreateForm((p) => ({ ...p, nombre: e.target.value }))} />
          </div>
          <div className="field">
            <label>Apellido</label>
            <input value={createForm.apellido} onChange={(e) => setCreateForm((p) => ({ ...p, apellido: e.target.value }))} />
          </div>
          <div className="field">
            <label>Email</label>
            <input value={createForm.email} onChange={(e) => setCreateForm((p) => ({ ...p, email: e.target.value }))} />
          </div>
          <div className="field">
            <label>Teléfono</label>
            <input value={createForm.telefono} onChange={(e) => setCreateForm((p) => ({ ...p, telefono: e.target.value }))} placeholder="+51987654321" />
          </div>
          <div className="field">
            <label>Calle</label>
            <input value={createForm.calle} onChange={(e) => setCreateForm((p) => ({ ...p, calle: e.target.value }))} />
          </div>
          <div className="field">
            <label>Número</label>
            <input value={createForm.numero ?? ""} onChange={(e) => setCreateForm((p) => ({ ...p, numero: e.target.value }))} />
          </div>
          <div className="field">
            <label>Distrito</label>
            <input value={createForm.distrito} onChange={(e) => setCreateForm((p) => ({ ...p, distrito: e.target.value }))} />
          </div>
          <div className="field">
            <label>Ciudad</label>
            <input value={createForm.ciudad} onChange={(e) => setCreateForm((p) => ({ ...p, ciudad: e.target.value }))} />
          </div>
          <div className="field">
            <label>Referencia</label>
            <input value={createForm.referencia ?? ""} onChange={(e) => setCreateForm((p) => ({ ...p, referencia: e.target.value }))} />
          </div>
          <button
            disabled={loading}
            onClick={async () => {
              setError(null);
              setSuccess(null);
              try {
                await api<Cliente>("/api/v1/clientes", { method: "POST", body: JSON.stringify(createForm) });
                setSuccess("Cliente creado");
                setCreateForm({
                  nombre: "",
                  apellido: "",
                  email: "",
                  telefono: "",
                  calle: "",
                  numero: "",
                  distrito: "",
                  ciudad: "",
                  referencia: ""
                });
                await load(viewMode);
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              }
            }}
          >
            Crear
          </button>
        </div>

        <div className="card">
          <h3>Listado</h3>
          <div className="navlinks">
            <button
              className={viewMode === "todos" ? "" : "btn-secondary"}
              onClick={async () => {
                setViewMode("todos");
                await load("todos");
              }}
              disabled={loading}
            >
              Todos
            </button>
            <button
              className={viewMode === "activos" ? "" : "btn-secondary"}
              onClick={async () => {
                setViewMode("activos");
                await load("activos");
              }}
              disabled={loading}
            >
              Activos
            </button>
            <button
              className="btn-secondary"
              onClick={() => {
                setEditing(null);
                setError(null);
                setSuccess(null);
                setSearchEmail("");
                setSearchId("");
                load(viewMode);
              }}
              disabled={loading}
            >
              Reset
            </button>
          </div>

          <div style={{ height: 10 }} />

          <div className="row">
            <div>
              <div className="field">
                <label>Buscar por email</label>
                <input value={searchEmail} onChange={(e) => setSearchEmail(e.target.value)} placeholder="correo@dominio.com" />
              </div>
              <button
                className="btn-secondary"
                disabled={loading || !searchEmail.trim()}
                onClick={async () => {
                  setLoading(true);
                  setError(null);
                  setSuccess(null);
                  try {
                    const data = await api<Cliente>(`/api/v1/clientes/email/${encodeURIComponent(searchEmail.trim())}`, { method: "GET" });
                    setItems([data]);
                  } catch (e) {
                    setError(e instanceof Error ? e.message : "Error");
                  } finally {
                    setLoading(false);
                  }
                }}
              >
                Buscar
              </button>
            </div>
            <div>
              <div className="field">
                <label>Buscar por ID</label>
                <input value={searchId} onChange={(e) => setSearchId(e.target.value)} placeholder="UUID" />
              </div>
              <button
                className="btn-secondary"
                disabled={loading || !searchId.trim()}
                onClick={async () => {
                  setLoading(true);
                  setError(null);
                  setSuccess(null);
                  try {
                    const data = await api<Cliente>(`/api/v1/clientes/${encodeURIComponent(searchId.trim())}`, { method: "GET" });
                    setItems([data]);
                  } catch (e) {
                    setError(e instanceof Error ? e.message : "Error");
                  } finally {
                    setLoading(false);
                  }
                }}
              >
                Buscar
              </button>
            </div>
          </div>

          <table className="table">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Email</th>
                <th>Teléfono</th>
                <th>Activo</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {items.map((c) => (
                <tr key={c.id}>
                  <td>{c.nombreCompleto}</td>
                  <td className="muted">{c.email}</td>
                  <td className="muted">{c.telefono ?? "—"}</td>
                  <td>{c.activo ? "sí" : "no"}</td>
                  <td style={{ width: 180 }}>
                    <div className="navlinks">
                      <button
                        className="btn-secondary"
                        onClick={() => beginEdit(c)}
                        disabled={loading}
                      >
                        Editar
                      </button>
                      <button
                        className="btn-danger"
                        onClick={async () => {
                          setError(null);
                          setSuccess(null);
                          try {
                            await api<void>(`/api/v1/clientes/${c.id}`, { method: "DELETE" });
                            setSuccess("Cliente desactivado");
                            await load(viewMode);
                          } catch (e) {
                            setError(e instanceof Error ? e.message : "Error");
                          }
                        }}
                        disabled={loading || !c.activo}
                      >
                        Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {!items.length ? (
                <tr>
                  <td colSpan={5} className="muted">
                    {loading ? "Cargando..." : "Sin resultados"}
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>

      {editing ? (
        <>
          <div style={{ height: 16 }} />
          <div className="card">
            <h3>Editar cliente</h3>
            <div className="muted">ID: {editing.id}</div>
            <div style={{ height: 10 }} />
            <div className="row">
              <div>
                <div className="field">
                  <label>Nombre</label>
                  <input value={editForm.nombre} onChange={(e) => setEditForm((p) => ({ ...p, nombre: e.target.value }))} />
                </div>
                <div className="field">
                  <label>Apellido</label>
                  <input value={editForm.apellido} onChange={(e) => setEditForm((p) => ({ ...p, apellido: e.target.value }))} />
                </div>
                <div className="field">
                  <label>Teléfono</label>
                  <input value={editForm.telefono} onChange={(e) => setEditForm((p) => ({ ...p, telefono: e.target.value }))} />
                </div>
                <div className="field">
                  <label>Activo</label>
                  <select
                    value={editForm.activo ? "true" : "false"}
                    onChange={(e) => setEditForm((p) => ({ ...p, activo: e.target.value === "true" }))}
                  >
                    <option value="true">sí</option>
                    <option value="false">no</option>
                  </select>
                </div>
              </div>
              <div>
                <div className="field">
                  <label>Calle</label>
                  <input value={editForm.calle} onChange={(e) => setEditForm((p) => ({ ...p, calle: e.target.value }))} placeholder="Requerido" />
                </div>
                <div className="field">
                  <label>Número</label>
                  <input value={editForm.numero ?? ""} onChange={(e) => setEditForm((p) => ({ ...p, numero: e.target.value }))} />
                </div>
                <div className="field">
                  <label>Distrito</label>
                  <input value={editForm.distrito} onChange={(e) => setEditForm((p) => ({ ...p, distrito: e.target.value }))} placeholder="Requerido" />
                </div>
                <div className="field">
                  <label>Ciudad</label>
                  <input value={editForm.ciudad} onChange={(e) => setEditForm((p) => ({ ...p, ciudad: e.target.value }))} placeholder="Requerido" />
                </div>
                <div className="field">
                  <label>Referencia</label>
                  <input value={editForm.referencia ?? ""} onChange={(e) => setEditForm((p) => ({ ...p, referencia: e.target.value }))} />
                </div>
              </div>
            </div>
            <div className="navlinks">
              <button
                disabled={loading}
                onClick={async () => {
                  setError(null);
                  setSuccess(null);
                  try {
                    const updated = await api<Cliente>(`/api/v1/clientes/${editing.id}`, {
                      method: "PUT",
                      body: JSON.stringify(editForm)
                    });
                    setSuccess("Cliente actualizado");
                    setEditing(updated);
                    await load(viewMode);
                  } catch (e) {
                    setError(e instanceof Error ? e.message : "Error");
                  }
                }}
              >
                Guardar cambios
              </button>
              <button className="btn-secondary" onClick={() => setEditing(null)} disabled={loading}>
                Cerrar
              </button>
            </div>
            <div style={{ marginTop: 10 }} className="muted">
              La dirección se actualiza con los campos de la derecha. Si lo dejas vacío, el backend lo validará como requerido.
            </div>
          </div>
        </>
      ) : null}
    </div>
  );
}

function LoginPage() {
  const auth = useAuth();
  const nav = useNavigate();
  const location = useLocation() as { state?: { from?: string } };
  const [email, setEmail] = useState("admin@demo.com");
  const [password, setPassword] = useState("Admin123");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (auth.token) nav("/");
    if (auth.pendingMfa) nav("/mfa");
  }, [auth.token, auth.pendingMfa]);

  return (
    <div className="container">
      <TopBar />
      <div className="card" style={{ maxWidth: 520 }}>
        <h2>Login</h2>
        {error ? <div className="error">{error}</div> : null}
        <div className="field">
          <label>Email</label>
          <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="email@dominio.com" />
        </div>
        <div className="field">
          <label>Password</label>
          <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" placeholder="••••••••" />
        </div>
        <button
          onClick={async () => {
            setError(null);
            try {
              await auth.login(email, password);
              const from = location.state?.from;
              nav("/mfa", { replace: true, state: { from } });
            } catch (e) {
              setError(e instanceof Error ? e.message : "Error");
            }
          }}
        >
          Continuar
        </button>
      </div>
    </div>
  );
}

function MfaPage() {
  const auth = useAuth();
  const nav = useNavigate();
  const [code, setCode] = useState("");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (auth.token) nav("/");
    if (!auth.pendingMfa) nav("/login");
  }, [auth.token, auth.pendingMfa]);

  return (
    <div className="container">
      <TopBar />
      <div className="card" style={{ maxWidth: 520 }}>
        <h2>MFA</h2>
        {error ? <div className="error">{error}</div> : null}
        {auth.pendingMfa?.mfaCode ? <div className="success">Código (demo): {auth.pendingMfa.mfaCode}</div> : null}
        <div className="field">
          <label>Código</label>
          <input value={code} onChange={(e) => setCode(e.target.value)} inputMode="numeric" placeholder="123456" />
        </div>
        <button
          onClick={async () => {
            setError(null);
            try {
              await auth.verifyMfa(code);
              nav("/", { replace: true });
            } catch (e) {
              setError(e instanceof Error ? e.message : "Error");
            }
          }}
          disabled={!auth.pendingMfa}
        >
          Verificar
        </button>
      </div>
    </div>
  );
}

function AdminLayout() {
  return (
    <div className="container">
      <TopBar />
      <div className="card">
        <h2>Admin</h2>
        <div className="navlinks" style={{ marginTop: 10 }}>
          <Link to="/admin/users">Usuarios</Link>
          <Link to="/admin/roles">Roles</Link>
          <Link to="/admin/assignments">Asignar roles</Link>
        </div>
      </div>
      <div style={{ height: 16 }} />
      <Routes>
        <Route index element={<div className="card muted">Selecciona un módulo.</div>} />
        <Route path="users" element={<AdminUsersPage />} />
        <Route path="roles" element={<AdminRolesPage />} />
        <Route path="assignments" element={<AdminAssignmentsPage />} />
      </Routes>
    </div>
  );
}

function AdminUsersPage() {
  const [users, setUsers] = useState<UserAdmin[]>([]);
  const [roles, setRoles] = useState<Role[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [roleId, setRoleId] = useState("");

  async function refresh() {
    const [u, r] = await Promise.all([
      api<UserAdmin[]>("/api/v1/admin/users", { method: "GET" }),
      api<Role[]>("/api/v1/admin/roles", { method: "GET" })
    ]);
    setUsers(u);
    setRoles(r);
    setRoleId(r[0]?.id ?? "");
  }

  useEffect(() => {
    refresh().catch((e) => setError(e instanceof Error ? e.message : "Error"));
  }, []);

  return (
    <div className="card">
      <h3>Usuarios</h3>
      {error ? <div className="error">{error}</div> : null}
      <div className="row">
        <div>
          <div className="field">
            <label>Email</label>
            <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="nuevo@demo.com" />
          </div>
          <div className="field">
            <label>Password</label>
            <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" />
          </div>
          <div className="field">
            <label>Rol</label>
            <select value={roleId} onChange={(e) => setRoleId(e.target.value)}>
              {roles.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))}
            </select>
          </div>
          <button
            onClick={async () => {
              setError(null);
              try {
                await api<UserAdmin>("/api/v1/admin/users", {
                  method: "POST",
                  body: JSON.stringify({ email, password, roleIds: roleId ? [roleId] : [] })
                });
                setEmail("");
                setPassword("");
                await refresh();
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              }
            }}
          >
            Crear usuario
          </button>
        </div>
        <div>
          <div className="muted">Usuarios actuales</div>
          <table className="table">
            <thead>
              <tr>
                <th>Email</th>
                <th>Roles</th>
                <th>Enabled</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.email}</td>
                  <td className="muted">{u.roles.join(", ") || "—"}</td>
                  <td>{u.enabled ? "sí" : "no"}</td>
                  <td style={{ width: 110 }}>
                    <button
                      className="btn-danger"
                      onClick={async () => {
                        setError(null);
                        try {
                          await fetch(`/api/v1/admin/users/${u.id}`, { method: "DELETE", headers: { Authorization: `Bearer ${getToken() ?? ""}` } });
                          await refresh();
                        } catch (e) {
                          setError(e instanceof Error ? e.message : "Error");
                        }
                      }}
                    >
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

function AdminRolesPage() {
  const [roles, setRoles] = useState<Role[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [name, setName] = useState("");
  const [permissions, setPermissions] = useState<Permission[]>(["USERS_CRUD"]);
  const perms: Permission[] = ["USERS_CRUD", "ROLES_CRUD", "ASSIGN_ROLES"];

  async function refresh() {
    const data = await api<Role[]>("/api/v1/admin/roles", { method: "GET" });
    setRoles(data);
  }

  useEffect(() => {
    refresh().catch((e) => setError(e instanceof Error ? e.message : "Error"));
  }, []);

  return (
    <div className="card">
      <h3>Roles</h3>
      {error ? <div className="error">{error}</div> : null}
      <div className="row">
        <div>
          <div className="field">
            <label>Nombre</label>
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder="EJ: SOPORTE" />
          </div>
          <div className="field">
            <label>Permisos</label>
            <div style={{ display: "flex", gap: 10, flexWrap: "wrap", marginTop: 8 }}>
              {perms.map((p) => {
                const checked = permissions.includes(p);
                return (
                  <label key={p} className="badge" style={{ cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={() => setPermissions((prev) => (prev.includes(p) ? prev.filter((x) => x !== p) : [...prev, p]))}
                    />
                    {p}
                  </label>
                );
              })}
            </div>
          </div>
          <button
            onClick={async () => {
              setError(null);
              try {
                await api<Role>("/api/v1/admin/roles", { method: "POST", body: JSON.stringify({ name, permissions }) });
                setName("");
                setPermissions([]);
                await refresh();
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              }
            }}
          >
            Crear rol
          </button>
        </div>
        <div>
          <div className="muted">Roles actuales</div>
          <table className="table">
            <thead>
              <tr>
                <th>Rol</th>
                <th>Permisos</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {roles.map((r) => (
                <tr key={r.id}>
                  <td>{r.name}</td>
                  <td className="muted">{r.permissions?.length ? r.permissions.join(", ") : "—"}</td>
                  <td style={{ width: 110 }}>
                    <button
                      className="btn-danger"
                      onClick={async () => {
                        setError(null);
                        try {
                          await fetch(`/api/v1/admin/roles/${r.id}`, { method: "DELETE", headers: { Authorization: `Bearer ${getToken() ?? ""}` } });
                          await refresh();
                        } catch (e) {
                          setError(e instanceof Error ? e.message : "Error");
                        }
                      }}
                      disabled={r.name === "ADMIN" || r.name === "USER"}
                    >
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

function AdminAssignmentsPage() {
  const [users, setUsers] = useState<UserAdmin[]>([]);
  const [roles, setRoles] = useState<Role[]>([]);
  const [error, setError] = useState<string | null>(null);

  const [userId, setUserId] = useState("");
  const [roleIds, setRoleIds] = useState<string[]>([]);

  async function refresh() {
    const [u, r] = await Promise.all([
      api<UserAdmin[]>("/api/v1/admin/users", { method: "GET" }),
      api<Role[]>("/api/v1/admin/roles", { method: "GET" })
    ]);
    setUsers(u);
    setRoles(r);
    setUserId(u[0]?.id ?? "");
    setRoleIds(r[0]?.id ? [r[0].id] : []);
  }

  useEffect(() => {
    refresh().catch((e) => setError(e instanceof Error ? e.message : "Error"));
  }, []);

  return (
    <div className="card">
      <h3>Asignar roles a usuarios</h3>
      {error ? <div className="error">{error}</div> : null}
      <div className="row">
        <div>
          <div className="field">
            <label>Usuario</label>
            <select value={userId} onChange={(e) => setUserId(e.target.value)}>
              {users.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.email}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Roles</label>
            <select
              multiple
              value={roleIds}
              onChange={(e) => {
                const values = Array.from(e.target.selectedOptions).map((o) => o.value);
                setRoleIds(values);
              }}
              style={{ minHeight: 120 }}
            >
              {roles.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))}
            </select>
          </div>
          <button
            onClick={async () => {
              setError(null);
              try {
                await api<UserAdmin>(`/api/v1/admin/assignments/users/${userId}/roles`, {
                  method: "POST",
                  body: JSON.stringify({ roleIds })
                });
                await refresh();
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              }
            }}
          >
            Asignar
          </button>
        </div>
        <div>
          <div className="muted">Vista rápida</div>
          <table className="table">
            <thead>
              <tr>
                <th>Email</th>
                <th>Roles</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.email}</td>
                  <td className="muted">{u.roles.join(", ") || "—"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route
            path="/clientes"
            element={
              <Protected>
                <ClientesPage />
              </Protected>
            }
          />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/mfa" element={<MfaPage />} />
          <Route
            path="/admin/*"
            element={
              <Protected>
                <RequireAdmin>
                  <AdminLayout />
                </RequireAdmin>
              </Protected>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
