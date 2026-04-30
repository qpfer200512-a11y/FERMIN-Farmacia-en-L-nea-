import React, { useEffect, useMemo, useState } from "react";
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

type User = {
  id: string;
  email: string;
  password: string;
  roleId: string;
};

type MfaPending = {
  userId: string;
  code: string;
  expiresAt: number;
};

type Session = {
  userId: string;
  mfaVerified: boolean;
  issuedAt: number;
};

type DemoState = {
  roles: Role[];
  users: User[];
  mfaPending: MfaPending | null;
  session: Session | null;
};

const STORAGE_KEY = "fd_demo_state_v1";

function randomId() {
  return Math.random().toString(16).slice(2) + Date.now().toString(16);
}

function generateMfaCode() {
  return Math.floor(100000 + Math.random() * 900000).toString();
}

function ensureSeeded(): DemoState {
  const existing = localStorage.getItem(STORAGE_KEY);
  if (existing) {
    const parsed = JSON.parse(existing) as DemoState;
    return parsed;
  }

  const adminRole: Role = {
    id: randomId(),
    name: "ADMIN",
    permissions: ["USERS_CRUD", "ROLES_CRUD", "ASSIGN_ROLES"]
  };
  const userRole: Role = { id: randomId(), name: "USER", permissions: [] };

  const adminUser: User = {
    id: randomId(),
    email: "admin@demo.com",
    password: "Admin123",
    roleId: adminRole.id
  };
  const normalUser: User = {
    id: randomId(),
    email: "user@demo.com",
    password: "User123",
    roleId: userRole.id
  };

  const seeded: DemoState = {
    roles: [adminRole, userRole],
    users: [adminUser, normalUser],
    mfaPending: null,
    session: null
  };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(seeded));
  return seeded;
}

function loadState(): DemoState {
  const seeded = ensureSeeded();
  return seeded;
}

function saveState(next: DemoState) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
}

function useDemoState() {
  const [state, setState] = useState<DemoState>(() => loadState());

  const api = useMemo(() => {
    function update(updater: (prev: DemoState) => DemoState) {
      setState((prev) => {
        const next = updater(prev);
        saveState(next);
        return next;
      });
    }

    function login(email: string, password: string): { ok: true } | { ok: false; error: string } {
      const user = state.users.find((u) => u.email.toLowerCase() === email.toLowerCase());
      if (!user || user.password !== password) return { ok: false, error: "Credenciales inválidas" };
      const code = generateMfaCode();
      update((prev) => ({
        ...prev,
        session: { userId: user.id, mfaVerified: false, issuedAt: Date.now() },
        mfaPending: { userId: user.id, code, expiresAt: Date.now() + 5 * 60_000 }
      }));
      return { ok: true };
    }

    function logout() {
      update((prev) => ({ ...prev, session: null, mfaPending: null }));
    }

    function verifyMfa(code: string): { ok: true } | { ok: false; error: string } {
      const pending = state.mfaPending;
      const session = state.session;
      if (!pending || !session) return { ok: false, error: "No hay MFA pendiente" };
      if (Date.now() > pending.expiresAt) return { ok: false, error: "El código expiró" };
      if (pending.userId !== session.userId) return { ok: false, error: "Sesión inválida" };
      if (pending.code !== code.trim()) return { ok: false, error: "Código incorrecto" };
      update((prev) => ({ ...prev, session: prev.session ? { ...prev.session, mfaVerified: true } : null, mfaPending: null }));
      return { ok: true };
    }

    function currentUser(): User | null {
      const session = state.session;
      if (!session) return null;
      return state.users.find((u) => u.id === session.userId) ?? null;
    }

    function currentRole(): Role | null {
      const user = currentUser();
      if (!user) return null;
      return state.roles.find((r) => r.id === user.roleId) ?? null;
    }

    function hasPermission(permission: Permission): boolean {
      const session = state.session;
      if (!session?.mfaVerified) return false;
      const role = currentRole();
      return !!role?.permissions.includes(permission);
    }

    function isAdmin(): boolean {
      const session = state.session;
      if (!session?.mfaVerified) return false;
      const role = currentRole();
      return role?.name === "ADMIN";
    }

    function addRole(name: string, permissions: Permission[]): { ok: true } | { ok: false; error: string } {
      const trimmed = name.trim();
      if (!trimmed) return { ok: false, error: "Nombre requerido" };
      if (state.roles.some((r) => r.name.toLowerCase() === trimmed.toLowerCase())) return { ok: false, error: "El rol ya existe" };
      update((prev) => ({ ...prev, roles: [...prev.roles, { id: randomId(), name: trimmed, permissions }] }));
      return { ok: true };
    }

    function deleteRole(roleId: string) {
      const fallback = state.roles.find((r) => r.name === "USER")?.id ?? state.roles[0]?.id;
      update((prev) => ({
        ...prev,
        roles: prev.roles.filter((r) => r.id !== roleId),
        users: prev.users.map((u) => (u.roleId === roleId ? { ...u, roleId: fallback } : u))
      }));
    }

    function addUser(email: string, password: string, roleId: string): { ok: true } | { ok: false; error: string } {
      const e = email.trim().toLowerCase();
      if (!e.includes("@")) return { ok: false, error: "Email inválido" };
      if (!password.trim()) return { ok: false, error: "Password requerido" };
      if (!state.roles.some((r) => r.id === roleId)) return { ok: false, error: "Rol inválido" };
      if (state.users.some((u) => u.email.toLowerCase() === e)) return { ok: false, error: "El usuario ya existe" };
      update((prev) => ({ ...prev, users: [...prev.users, { id: randomId(), email: e, password, roleId }] }));
      return { ok: true };
    }

    function deleteUser(userId: string) {
      update((prev) => {
        const nextUsers = prev.users.filter((u) => u.id !== userId);
        const nextSession = prev.session?.userId === userId ? null : prev.session;
        const nextPending = prev.mfaPending?.userId === userId ? null : prev.mfaPending;
        return { ...prev, users: nextUsers, session: nextSession, mfaPending: nextPending };
      });
    }

    function assignRole(userId: string, roleId: string) {
      update((prev) => ({ ...prev, users: prev.users.map((u) => (u.id === userId ? { ...u, roleId } : u)) }));
    }

    function resetDemo() {
      localStorage.removeItem(STORAGE_KEY);
      setState(loadState());
    }

    return {
      state,
      login,
      logout,
      verifyMfa,
      currentUser,
      currentRole,
      hasPermission,
      isAdmin,
      addRole,
      deleteRole,
      addUser,
      deleteUser,
      assignRole,
      resetDemo
    };
  }, [state]);

  return api;
}

function Protected({
  children,
  requireMfa,
  requireAdmin,
  requirePermission
}: {
  children: React.ReactNode;
  requireMfa?: boolean;
  requireAdmin?: boolean;
  requirePermission?: Permission;
}) {
  const demo = useDemoState();
  const location = useLocation();
  const session = demo.state.session;

  if (!session) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (requireMfa && !session.mfaVerified) return <Navigate to="/mfa" replace />;
  if (requireAdmin && !demo.isAdmin()) return <Navigate to="/" replace />;
  if (requirePermission && !demo.hasPermission(requirePermission)) return <Navigate to="/" replace />;
  return <>{children}</>;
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
  const demo = useDemoState();
  const nav = useNavigate();
  const user = demo.currentUser();
  const role = demo.currentRole();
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
        <Link to="/admin">Admin</Link>
        {badge}
      </div>
      <div className="navlinks">
        {user ? (
          <>
            <span className="badge">
              {user.email} · {role?.name ?? "sin rol"}
            </span>
            <button
              className="btn-secondary"
              onClick={() => {
                demo.logout();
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

function HomePage() {
  const demo = useDemoState();
  const user = demo.currentUser();
  const role = demo.currentRole();
  const session = demo.state.session;

  return (
    <div className="container">
      <TopBar />
      <div className="row">
        <div className="card">
          <h2>Demo: Login + MFA + RBAC</h2>
          <div className="muted">
            Este frontend guarda datos en localStorage para demostrar el flujo sin depender de endpoints de auth (en este backend todavía no existen).
          </div>
          <div style={{ marginTop: 10 }}>
            <div className="muted">Cuentas demo:</div>
            <ul>
              <li>admin@demo.com / Admin123</li>
              <li>user@demo.com / User123</li>
            </ul>
          </div>
        </div>
        <div className="card">
          <h3>Estado de sesión</h3>
          {user ? (
            <>
              <div>Email: {user.email}</div>
              <div>Rol: {role?.name ?? "sin rol"}</div>
              <div>MFA: {session?.mfaVerified ? "verificado" : "pendiente"}</div>
              <div style={{ marginTop: 10 }}>
                <Link to="/admin">Ir a Admin</Link>
              </div>
            </>
          ) : (
            <div className="muted">No has iniciado sesión.</div>
          )}
          <div style={{ marginTop: 12 }}>
            <button className="btn-secondary" onClick={() => demo.resetDemo()}>
              Reset demo (borra localStorage)
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

function LoginPage() {
  const demo = useDemoState();
  const nav = useNavigate();
  const location = useLocation() as { state?: { from?: string } };
  const [email, setEmail] = useState("admin@demo.com");
  const [password, setPassword] = useState("Admin123");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (demo.state.session) nav("/mfa");
  }, [demo.state.session, nav]);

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
          onClick={() => {
            setError(null);
            const result = demo.login(email, password);
            if (!result.ok) {
              setError(result.error);
              return;
            }
            const from = location.state?.from;
            if (from && from !== "/login") nav("/mfa", { replace: true });
            else nav("/mfa", { replace: true });
          }}
        >
          Continuar
        </button>
        <div className="muted" style={{ marginTop: 10 }}>
          Luego del login se solicita un código MFA (demo).
        </div>
      </div>
    </div>
  );
}

function MfaPage() {
  const demo = useDemoState();
  const nav = useNavigate();
  const [code, setCode] = useState("");
  const [error, setError] = useState<string | null>(null);

  const session = demo.state.session;
  const pending = demo.state.mfaPending;
  const user = demo.currentUser();

  useEffect(() => {
    if (!session) nav("/login");
    else if (session.mfaVerified) nav("/");
  }, [session, nav]);

  return (
    <div className="container">
      <TopBar />
      <div className="card" style={{ maxWidth: 520 }}>
        <h2>MFA</h2>
        {error ? <div className="error">{error}</div> : null}
        <div className="muted">
          Usuario: {user?.email ?? "—"} · Expira:{" "}
          {pending ? new Date(pending.expiresAt).toLocaleTimeString() : "—"}
        </div>
        {pending ? <div className="success" style={{ marginTop: 10 }}>Código (demo): {pending.code}</div> : null}
        <div className="field">
          <label>Ingresa el código</label>
          <input value={code} onChange={(e) => setCode(e.target.value)} inputMode="numeric" placeholder="123456" />
        </div>
        <button
          onClick={() => {
            setError(null);
            const result = demo.verifyMfa(code);
            if (!result.ok) {
              setError(result.error);
              return;
            }
            nav("/", { replace: true });
          }}
          disabled={!pending}
        >
          Verificar
        </button>
      </div>
    </div>
  );
}

function AdminLayout() {
  const demo = useDemoState();
  const role = demo.currentRole();
  return (
    <div className="container">
      <TopBar />
      <div className="card">
        <h2>Admin</h2>
        <div className="muted">Rol actual: {role?.name ?? "—"}</div>
        <div className="navlinks" style={{ marginTop: 10 }}>
          <Link to="/admin/users">Usuarios</Link>
          <Link to="/admin/roles">Roles</Link>
          <Link to="/admin/assignments">Asignar roles</Link>
        </div>
      </div>
      <div style={{ height: 16 }} />
      <Routes>
        <Route index element={<div className="card muted">Selecciona un módulo.</div>} />
        <Route
          path="users"
          element={
            <Protected requireMfa requirePermission="USERS_CRUD">
              <AdminUsersPage />
            </Protected>
          }
        />
        <Route
          path="roles"
          element={
            <Protected requireMfa requirePermission="ROLES_CRUD">
              <AdminRolesPage />
            </Protected>
          }
        />
        <Route
          path="assignments"
          element={
            <Protected requireMfa requirePermission="ASSIGN_ROLES">
              <AdminAssignmentsPage />
            </Protected>
          }
        />
      </Routes>
    </div>
  );
}

function AdminUsersPage() {
  const demo = useDemoState();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [roleId, setRoleId] = useState(demo.state.roles[0]?.id ?? "");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!demo.state.roles.some((r) => r.id === roleId)) setRoleId(demo.state.roles[0]?.id ?? "");
  }, [demo.state.roles, roleId]);

  return (
    <div className="card">
      <h3>Usuarios (CRUD)</h3>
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
              {demo.state.roles.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))}
            </select>
          </div>
          <button
            onClick={() => {
              setError(null);
              const result = demo.addUser(email, password, roleId);
              if (!result.ok) {
                setError(result.error);
                return;
              }
              setEmail("");
              setPassword("");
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
                <th>Rol</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {demo.state.users.map((u) => {
                const role = demo.state.roles.find((r) => r.id === u.roleId);
                return (
                  <tr key={u.id}>
                    <td>{u.email}</td>
                    <td>{role?.name ?? "—"}</td>
                    <td style={{ width: 110 }}>
                      <button className="btn-danger" onClick={() => demo.deleteUser(u.id)}>
                        Eliminar
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

function AdminRolesPage() {
  const demo = useDemoState();
  const [name, setName] = useState("");
  const [permissions, setPermissions] = useState<Permission[]>(["USERS_CRUD"]);
  const [error, setError] = useState<string | null>(null);

  const perms: Permission[] = ["USERS_CRUD", "ROLES_CRUD", "ASSIGN_ROLES"];

  return (
    <div className="card">
      <h3>Roles (CRUD)</h3>
      {error ? <div className="error">{error}</div> : null}
      <div className="row">
        <div>
          <div className="field">
            <label>Nombre</label>
            <input value={name} onChange={(e) => setName(e.target.value)} placeholder="EJ: SOPORTE" />
          </div>
          <div className="field">
            <label>Permisos</label>
            <div className="muted">Selecciona los permisos del rol</div>
            <div style={{ display: "flex", gap: 10, flexWrap: "wrap", marginTop: 8 }}>
              {perms.map((p) => {
                const checked = permissions.includes(p);
                return (
                  <label key={p} className="badge" style={{ cursor: "pointer" }}>
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={() => {
                        setPermissions((prev) => (prev.includes(p) ? prev.filter((x) => x !== p) : [...prev, p]));
                      }}
                    />
                    {p}
                  </label>
                );
              })}
            </div>
          </div>
          <button
            onClick={() => {
              setError(null);
              const result = demo.addRole(name, permissions);
              if (!result.ok) {
                setError(result.error);
                return;
              }
              setName("");
              setPermissions([]);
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
              {demo.state.roles.map((r) => (
                <tr key={r.id}>
                  <td>{r.name}</td>
                  <td className="muted">{r.permissions.length ? r.permissions.join(", ") : "—"}</td>
                  <td style={{ width: 110 }}>
                    <button className="btn-danger" onClick={() => demo.deleteRole(r.id)} disabled={r.name === "ADMIN" || r.name === "USER"}>
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="muted">ADMIN y USER están protegidos en la demo.</div>
        </div>
      </div>
    </div>
  );
}

function AdminAssignmentsPage() {
  const demo = useDemoState();
  const [userId, setUserId] = useState(demo.state.users[0]?.id ?? "");
  const [roleId, setRoleId] = useState(demo.state.roles[0]?.id ?? "");

  useEffect(() => {
    if (!demo.state.users.some((u) => u.id === userId)) setUserId(demo.state.users[0]?.id ?? "");
    if (!demo.state.roles.some((r) => r.id === roleId)) setRoleId(demo.state.roles[0]?.id ?? "");
  }, [demo.state.users, demo.state.roles, userId, roleId]);

  return (
    <div className="card">
      <h3>Asignar roles a usuarios</h3>
      <div className="row">
        <div>
          <div className="field">
            <label>Usuario</label>
            <select value={userId} onChange={(e) => setUserId(e.target.value)}>
              {demo.state.users.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.email}
                </option>
              ))}
            </select>
          </div>
          <div className="field">
            <label>Rol</label>
            <select value={roleId} onChange={(e) => setRoleId(e.target.value)}>
              {demo.state.roles.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))}
            </select>
          </div>
          <button onClick={() => demo.assignRole(userId, roleId)}>Asignar</button>
        </div>
        <div>
          <div className="muted">Vista rápida</div>
          <table className="table">
            <thead>
              <tr>
                <th>Email</th>
                <th>Rol</th>
              </tr>
            </thead>
            <tbody>
              {demo.state.users.map((u) => {
                const role = demo.state.roles.find((r) => r.id === u.roleId);
                return (
                  <tr key={u.id}>
                    <td>{u.email}</td>
                    <td>{role?.name ?? "—"}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/mfa"
          element={
            <Protected>
              <MfaPage />
            </Protected>
          }
        />
        <Route
          path="/admin/*"
          element={
            <Protected requireMfa requireAdmin>
              <AdminLayout />
            </Protected>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

