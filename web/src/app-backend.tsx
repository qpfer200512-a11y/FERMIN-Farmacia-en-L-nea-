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

type Producto = {
  id: string;
  nombre: string;
  descripcion?: string;
  categoria: string;
  precio: number;
  stockActual: number;
  stockBajo: boolean;
  requiereReceta: boolean;
  activo: boolean;
  nombreProveedor?: string;
};

type PedidoDetalle = {
  productoId: string;
  nombreProducto: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
};

type Pedido = {
  id: string;
  clienteId: string;
  nombreCliente: string;
  detalles: PedidoDetalle[];
  estado: string;
  direccionEntrega: string;
  subtotal: number;
  costoDelivery: number;
  total: number;
  notasAdicionales?: string;
  fechaCreacion: string;
  fechaEntregaEstimada?: string;
  motivoCancelacion?: string;
};

type CrearPedidoCommand = {
  clienteId: string;
  calleEntrega: string;
  numeroEntrega?: string;
  distritoEntrega: string;
  ciudadEntrega: string;
  referenciaEntrega?: string;
  items: { productoId: string; cantidad: number }[];
  notasAdicionales?: string;
  zonaLejana?: boolean;
};

type EntidadLookupResponse = {
  ok: boolean;
  nombres?: string | null;
  apellidos?: string | null;
  message?: string | null;
  raw?: unknown;
};

type CartItem = {
  productoId: string;
  nombre: string;
  precio: number;
  cantidad: number;
  requiereReceta: boolean;
};

const CART_KEY = "fd_cart_v1";
const CLIENTE_PROFILE_KEY = "fd_cliente_profile_v1";

const TOKEN_KEY = "fd_access_token_v1";

function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

function setToken(token: string | null) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeJson<T>(key: string, value: T) {
  localStorage.setItem(key, JSON.stringify(value));
}

function parseDireccionPrincipal(dir?: string | null): {
  calle: string;
  numero?: string;
  distrito: string;
  ciudad: string;
  referencia?: string;
} | null {
  if (!dir) return null;
  let base = dir.trim();
  if (!base) return null;

  let referencia: string | undefined;
  const refMatch = base.match(/\(Ref:\s*(.+)\)$/);
  if (refMatch) {
    referencia = refMatch[1]?.trim() || undefined;
    base = base.replace(/\s*\(Ref:\s*.+\)$/, "").trim();
  }

  const parts = base
    .split(",")
    .map((p) => p.trim())
    .filter((p) => p.length > 0);
  if (parts.length < 3) return null;

  const ciudad = parts.at(-1)!;
  const distrito = parts.at(-2)!;
  const calleNumero = parts.slice(0, -2).join(", ").trim();

  let calle = calleNumero;
  let numero: string | undefined;
  const m = calleNumero.match(/^(.*?)(?:\s+(\d+[A-Za-z0-9\-\/]*))$/);
  if (m) {
    calle = m[1]?.trim() || calleNumero;
    numero = m[2]?.trim() || undefined;
  }

  if (!calle) return null;
  return { calle, numero, distrito, ciudad, referencia };
}

function getBrowserLocation(): Promise<{ lat: number; lon: number }> {
  if (!("geolocation" in navigator)) {
    return Promise.reject(new Error("Geolocalización no disponible en este navegador"));
  }
  return new Promise((resolve, reject) => {
    navigator.geolocation.getCurrentPosition(
      (pos) => resolve({ lat: pos.coords.latitude, lon: pos.coords.longitude }),
      (err) => reject(new Error(err.message || "No se pudo obtener la ubicación")),
      { enableHighAccuracy: true, timeout: 12000, maximumAge: 30000 }
    );
  });
}

async function reverseGeocodeNominatim(
  lat: number,
  lon: number,
  opts?: { acceptLanguage?: string; email?: string }
): Promise<{
  calle?: string;
  numero?: string;
  distrito?: string;
  ciudad?: string;
  referencia?: string;
  displayName?: string;
}> {
  const controller = new AbortController();
  const id = window.setTimeout(() => controller.abort(), 12000);
  try {
    const url = new URL("https://nominatim.openstreetmap.org/reverse");
    url.searchParams.set("format", "jsonv2");
    url.searchParams.set("lat", String(lat));
    url.searchParams.set("lon", String(lon));
    url.searchParams.set("addressdetails", "1");
    if (opts?.email) url.searchParams.set("email", opts.email);

    const res = await fetch(url.toString(), {
      method: "GET",
      headers: { "Accept-Language": opts?.acceptLanguage ?? "es" },
      signal: controller.signal
    });
    if (!res.ok) throw new Error(`Reverse geocoding falló (HTTP ${res.status})`);

    const data = (await res.json()) as {
      display_name?: string;
      address?: Record<string, string | undefined>;
    };
    const a = data.address ?? {};

    const calle = a.road ?? a.pedestrian ?? a.footway ?? a.path;
    const numero = a.house_number;
    const ciudad = a.city ?? a.town ?? a.village ?? a.municipality ?? a.state;
    const distrito =
      a.city_district ?? a.suburb ?? a.neighbourhood ?? a.district ?? a.county ?? a.state_district ?? a.state;

    return {
      calle,
      numero,
      ciudad,
      distrito,
      referencia: data.display_name,
      displayName: data.display_name
    };
  } finally {
    window.clearTimeout(id);
  }
}

async function reverseGeocode(
  lat: number,
  lon: number,
  opts?: { acceptLanguage?: string; email?: string }
): Promise<{
  calle?: string;
  numero?: string;
  distrito?: string;
  ciudad?: string;
  referencia?: string;
  displayName?: string;
}> {
  try {
    return await api<{
      calle?: string;
      numero?: string;
      distrito?: string;
      ciudad?: string;
      referencia?: string;
      displayName?: string;
    }>(`/api/v1/geo/reverse?lat=${encodeURIComponent(String(lat))}&lon=${encodeURIComponent(String(lon))}&lang=es`, {
      method: "GET"
    });
  } catch {
    return await reverseGeocodeNominatim(lat, lon, opts);
  }
}

function lonToXNorm(lon: number) {
  return (lon + 180) / 360;
}

function latToYNorm(lat: number) {
  const rad = (lat * Math.PI) / 180;
  const y = Math.log(Math.tan(Math.PI / 4 + rad / 2));
  return (1 - y / Math.PI) / 2;
}

function xNormToLon(x: number) {
  return x * 360 - 180;
}

function yNormToLat(y: number) {
  const n = Math.PI * (1 - 2 * y);
  const latRad = Math.atan(Math.sinh(n));
  return (latRad * 180) / Math.PI;
}

function computeBbox(center: { lat: number; lon: number }, zoom: number) {
  const z = Math.max(0, Math.min(18, zoom));
  const deltaLat = 0.01 / Math.pow(2, z);
  const cos = Math.cos((center.lat * Math.PI) / 180) || 0.000001;
  const deltaLon = deltaLat / cos;
  return {
    west: center.lon - deltaLon,
    south: center.lat - deltaLat,
    east: center.lon + deltaLon,
    north: center.lat + deltaLat
  };
}

function formatMoney(value: number) {
  return `S/. ${Number(value || 0).toFixed(2)}`;
}

function productImageDataUri(p: { nombre: string; categoria: string }) {
  const cat = (p.categoria || "OTROS").toUpperCase();
  const colors: Record<string, { bg: string; fg: string }> = {
    MEDICAMENTO_GENERICO: { bg: "#dbeafe", fg: "#0b1b33" },
    SUPLEMENTO_VITAMINA: { bg: "#dcfce7", fg: "#0b1b33" },
    CUIDADO_PERSONAL: { bg: "#f5d0fe", fg: "#0b1b33" },
    PRIMEROS_AUXILIOS: { bg: "#fee2e2", fg: "#0b1b33" },
    BEBE: { bg: "#cffafe", fg: "#0b1b33" },
    OTROS: { bg: "#e0e7ff", fg: "#0b1b33" }
  };
  const c = colors[cat] ?? colors.OTROS;
  const title = (p.nombre || "Producto").trim();
  const shortTitle = title.length > 22 ? `${title.slice(0, 22).trim()}…` : title;
  const letter = title.trim().charAt(0).toUpperCase() || "F";
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="640" height="420" viewBox="0 0 640 420">
  <defs>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="${c.bg}"/>
      <stop offset="1" stop-color="#ffffff"/>
    </linearGradient>
  </defs>
  <rect width="640" height="420" rx="28" fill="url(#g)"/>
  <circle cx="520" cy="92" r="54" fill="rgba(11,27,51,0.06)"/>
  <circle cx="92" cy="330" r="72" fill="rgba(11,27,51,0.05)"/>
  <text x="72" y="160" font-size="86" font-family="system-ui,Segoe UI,Roboto,Arial" fill="${c.fg}" opacity="0.92" font-weight="800">${letter}</text>
  <text x="72" y="230" font-size="28" font-family="system-ui,Segoe UI,Roboto,Arial" fill="${c.fg}" opacity="0.92" font-weight="650">${escapeXml(shortTitle)}</text>
  <text x="72" y="270" font-size="18" font-family="system-ui,Segoe UI,Roboto,Arial" fill="${c.fg}" opacity="0.75">${escapeXml(cat.replaceAll("_", " "))}</text>
</svg>`;
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
}

function escapeXml(value: string) {
  return value
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&apos;");
}

function PromoCarousel(props: { compact?: boolean }) {
  const slides = useMemo(
    () => [
      {
        kicker: "Ahorra en tu compra",
        title: "Cupones semanales",
        subtitle: "Agrega productos al carrito y completa tu compra en minutos.",
        code: "MIFA20",
        accent: "linear-gradient(135deg, rgba(37,99,235,0.18), rgba(99,102,241,0.10))"
      },
      {
        kicker: "Cuidado personal",
        title: "Productos para tu rutina",
        subtitle: "Encuentra higiene, bienestar y más categorías destacadas.",
        code: "CUIDATE",
        accent: "linear-gradient(135deg, rgba(16,185,129,0.16), rgba(37,99,235,0.10))"
      },
      {
        kicker: "Vitaminas y suplementos",
        title: "Refuerza tus defensas",
        subtitle: "Explora productos seleccionados por categoría.",
        code: "VIT10",
        accent: "linear-gradient(135deg, rgba(245,158,11,0.18), rgba(37,99,235,0.10))"
      }
    ],
    []
  );

  const [idx, setIdx] = useState(0);
  const compact = !!props.compact;

  useEffect(() => {
    const id = window.setInterval(() => setIdx((p) => (p + 1) % slides.length), 4500);
    return () => window.clearInterval(id);
  }, [slides.length]);

  const s = slides[idx]!;
  return (
    <div className={`hero-banner${compact ? " hero-banner-compact" : ""}`} style={{ backgroundImage: s.accent }}>
      <div className="hero-kicker">{s.kicker}</div>
      <div className="hero-title">{s.title}</div>
      {!compact ? <div className="hero-subtitle">{s.subtitle}</div> : null}
      <div className="hero-code">
        <span className="pill">CUPÓN</span>
        <span className="hero-code-value">{s.code}</span>
      </div>
      <div className="hero-dots" aria-label="Promociones">
        {slides.map((_, i) => (
          <button
            key={i}
            type="button"
            className={`dot${i === idx ? " dot-active" : ""}`}
            onClick={() => setIdx(i)}
            aria-label={`Ir a promoción ${i + 1}`}
          />
        ))}
      </div>
    </div>
  );
}

function CategoryStrip(props: {
  items: { key: string; label: string }[];
  selected: string;
  onSelect: (key: string) => void;
}) {
  return (
    <div className="category-strip" role="tablist" aria-label="Categorías">
      {props.items.map((c) => (
        <button
          key={c.key}
          type="button"
          className={`category-chip${props.selected === c.key ? " category-chip-active" : ""}`}
          onClick={() => props.onSelect(c.key)}
          role="tab"
          aria-selected={props.selected === c.key}
        >
          <span className="category-dot" aria-hidden="true" />
          {c.label}
        </button>
      ))}
    </div>
  );
}

function MapPickerModal(props: {
  open: boolean;
  title: string;
  email?: string;
  initialCenter: { lat: number; lon: number };
  onClose: () => void;
  onPick: (data: {
    lat: number;
    lon: number;
    calle?: string;
    numero?: string;
    distrito?: string;
    ciudad?: string;
    referencia?: string;
    displayName?: string;
  }) => void;
}) {
  const { open, title, email, initialCenter, onClose, onPick } = props;
  const [center, setCenter] = useState<{ lat: number; lon: number }>(initialCenter);
  const [marker, setMarker] = useState<{ lat: number; lon: number }>(initialCenter);
  const [zoom, setZoom] = useState(2);
  const [busy, setBusy] = useState(false);
  const [hint, setHint] = useState<string | null>(null);
  const overlayRef = React.useRef<HTMLDivElement | null>(null);
  const seq = React.useRef(0);

  useEffect(() => {
    if (!open) return;
    setCenter(initialCenter);
    setMarker(initialCenter);
    setHint("Haz click en el mapa para ajustar el punto exacto.");
  }, [open, initialCenter.lat, initialCenter.lon]);

  async function applyPick(lat: number, lon: number) {
    setMarker({ lat, lon });
    setBusy(true);
    setHint(null);
    const current = ++seq.current;
    try {
      const geo = await reverseGeocode(lat, lon, { acceptLanguage: "es", email });
      if (seq.current !== current) return;
      onPick({ lat, lon, ...geo });
      setHint("Dirección actualizada. Si deseas, vuelve a hacer click para ajustar.");
    } catch (e) {
      if (seq.current !== current) return;
      onPick({ lat, lon });
      setHint(e instanceof Error ? e.message : "No se pudo resolver la dirección");
    } finally {
      if (seq.current === current) setBusy(false);
    }
  }

  if (!open) return null;

  const bbox = computeBbox(center, zoom);
  const bboxParam = `${bbox.west},${bbox.south},${bbox.east},${bbox.north}`;
  const markerParam = `${marker.lat},${marker.lon}`;
  const src = `https://www.openstreetmap.org/export/embed.html?bbox=${encodeURIComponent(bboxParam)}&layer=mapnik&marker=${encodeURIComponent(markerParam)}`;

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true">
      <div className="modal-card">
        <div className="navlinks" style={{ justifyContent: "space-between" }}>
          <div>
            <div style={{ fontSize: 16, fontWeight: 700 }}>{title}</div>
            <div className="muted">Click en el mapa para seleccionar el punto y autocompletar dirección.</div>
          </div>
          <button className="btn-secondary" onClick={onClose} disabled={busy}>
            Cerrar
          </button>
        </div>

        <div style={{ height: 12 }} />

        <div className="mapbox">
          <iframe title="Mapa" className="mapframe" src={src} />
          <div
            ref={overlayRef}
            className="mapoverlay"
            onClick={(e) => {
              const el = overlayRef.current;
              if (!el) return;
              const r = el.getBoundingClientRect();
              const x = Math.max(0, Math.min(r.width, e.clientX - r.left));
              const y = Math.max(0, Math.min(r.height, e.clientY - r.top));

              const xW = lonToXNorm(bbox.west);
              const xE = lonToXNorm(bbox.east);
              const yN = latToYNorm(bbox.north);
              const yS = latToYNorm(bbox.south);

              const xNorm = xW + ((xE - xW) * x) / Math.max(1, r.width);
              const yNorm = yN + ((yS - yN) * y) / Math.max(1, r.height);

              const lon = xNormToLon(xNorm);
              const lat = yNormToLat(yNorm);
              applyPick(lat, lon).catch(() => {});
            }}
          />
        </div>

        <div style={{ height: 12 }} />

        <div className="navlinks">
          <button
            className="btn-secondary"
            disabled={busy}
            onClick={async () => {
              setBusy(true);
              setHint(null);
              try {
                const loc = await getBrowserLocation();
                setCenter(loc);
                await applyPick(loc.lat, loc.lon);
              } catch (e) {
                setHint(e instanceof Error ? e.message : "Error");
              } finally {
                setBusy(false);
              }
            }}
          >
            Mi ubicación
          </button>
          <button className="btn-secondary" disabled={busy} onClick={() => setZoom((z) => Math.max(0, z - 1))}>
            Zoom -
          </button>
          <button className="btn-secondary" disabled={busy} onClick={() => setZoom((z) => Math.min(18, z + 1))}>
            Zoom +
          </button>
          <button
            className="btn-secondary"
            disabled={busy}
            onClick={() => {
              setCenter(marker);
            }}
          >
            Centrar marcador
          </button>
          <span className="badge">
            {marker.lat.toFixed(5)}, {marker.lon.toFixed(5)}
          </span>
          <a
            className="badge"
            href={`https://www.google.com/maps?q=${encodeURIComponent(`${marker.lat},${marker.lon}`)}`}
            target="_blank"
            rel="noreferrer"
          >
            Ver en mapa
          </a>
        </div>

        {hint ? (
          <div style={{ marginTop: 10 }} className="muted">
            {busy ? "Procesando..." : hint}
          </div>
        ) : busy ? (
          <div style={{ marginTop: 10 }} className="muted">
            Procesando...
          </div>
        ) : null}
      </div>
    </div>
  );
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
        {auth.me ? (
          <>
            <Link to="/tienda">Tienda</Link>
            <Link to="/perfil">Mi perfil</Link>
            <Link to="/mis-pedidos">Mis pedidos</Link>
            {auth.isAdmin ? <Link to="/admin">Admin</Link> : null}
          </>
        ) : null}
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
                nav("/");
              }}
            >
              Salir
            </button>
          </>
        ) : (
          <Link to="/login">Iniciar sesión</Link>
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
  const nav = useNavigate();
  const [selectedCat, setSelectedCat] = useState<string>("ALL");

  const categories = useMemo(
    () => [
      { key: "ALL", label: "Todos" },
      { key: "MEDICAMENTO_GENERICO", label: "Medicamentos" },
      { key: "SUPLEMENTO_VITAMINA", label: "Vitaminas" },
      { key: "CUIDADO_PERSONAL", label: "Cuidado personal" },
      { key: "PRIMEROS_AUXILIOS", label: "Primeros auxilios" },
      { key: "BEBE", label: "Bebé" }
    ],
    []
  );

  const featured = useMemo(
    () =>
      [
        { id: "f1", nombre: "Paracetamol 500mg x 20 tabs", categoria: "MEDICAMENTO_GENERICO", precio: 8.5, stockActual: 200, stockBajo: false, requiereReceta: false, activo: true },
        { id: "f2", nombre: "Ibuprofeno 400mg x 10 caps", categoria: "MEDICAMENTO_GENERICO", precio: 12, stockActual: 150, stockBajo: false, requiereReceta: false, activo: true },
        { id: "f3", nombre: "Vitamina C 1000mg x 30 tabs", categoria: "SUPLEMENTO_VITAMINA", precio: 25, stockActual: 100, stockBajo: false, requiereReceta: false, activo: true },
        { id: "f4", nombre: "Alcohol en gel 250ml", categoria: "CUIDADO_PERSONAL", precio: 9.9, stockActual: 60, stockBajo: false, requiereReceta: false, activo: true },
        { id: "f5", nombre: "Curitas adhesivas (pack)", categoria: "PRIMEROS_AUXILIOS", precio: 6.5, stockActual: 35, stockBajo: true, requiereReceta: false, activo: true },
        { id: "f6", nombre: "Toallitas húmedas bebé", categoria: "BEBE", precio: 14.9, stockActual: 80, stockBajo: false, requiereReceta: false, activo: true }
      ] as Producto[],
    []
  );

  const featuredFiltered = useMemo(() => {
    if (selectedCat === "ALL") return featured;
    return featured.filter((p) => p.categoria === selectedCat);
  }, [featured, selectedCat]);

  return (
    <div className="container">
      <TopBar />

      <div className="hero-grid">
        <PromoCarousel />
        <div className="hero-side">
          <PromoCarousel compact />
          <div className="hero-mini">
            <div style={{ fontWeight: 850, fontSize: 18 }}>Farmacia Delivery</div>
            <div className="muted" style={{ marginTop: 6 }}>
              Compra desde la web, completa tu dirección con geolocalización y recibe confirmación por email.
            </div>
            <div style={{ height: 12 }} />
            {auth.me ? (
              <div className="navlinks">
                <button className="btn-secondary" onClick={() => nav("/tienda")}>
                  Ver productos
                </button>
                <button className="btn-secondary" onClick={() => nav("/perfil")}>
                  Mi perfil
                </button>
                {auth.isAdmin ? (
                  <button className="btn-secondary" onClick={() => nav("/admin/roles")}>
                    Admin
                  </button>
                ) : null}
              </div>
            ) : (
              <div className="navlinks">
                <button onClick={() => nav("/login")}>Iniciar sesión</button>
                <button className="btn-secondary" onClick={() => nav("/login?mode=register")}>
                  Registrarme
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      <div style={{ height: 14 }} />

      <CategoryStrip items={categories} selected={selectedCat} onSelect={(k) => setSelectedCat(k)} />

      <div style={{ height: 16 }} />

      <div className="section-head">
        <div>
          <div className="section-title">Elegidos para ti</div>
          <div className="muted">Productos referenciales para mostrar el catálogo.</div>
        </div>
        <button className="btn-secondary" onClick={() => nav(auth.me ? "/tienda" : "/login")}>
          Ver más productos
        </button>
      </div>

      <div style={{ height: 12 }} />

      <div className="product-grid">
        {featuredFiltered.map((p) => (
          <div key={p.id} className="product-card">
            <div className="product-image-wrap">
              <img className="product-image" src={productImageDataUri(p)} alt={p.nombre} loading="lazy" />
              <div className="product-badges">
                {p.requiereReceta ? <span className="pill pill-warning">Receta</span> : <span className="pill">Sin receta</span>}
                {p.stockBajo ? <span className="pill pill-warning">Stock bajo</span> : null}
              </div>
            </div>
            <div className="product-body">
              <div className="product-title">{p.nombre}</div>
              <div className="product-meta">{p.categoria?.replaceAll("_", " ")}</div>
              <div className="product-footer">
                <div>
                  <div className="price">{formatMoney(p.precio)}</div>
                  <div className="muted">Stock: {p.stockActual}</div>
                </div>
                <button className="btn-secondary" onClick={() => nav(auth.me ? "/tienda" : "/login")}>
                  Ver
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div style={{ height: 16 }} />

      <div className="row">
        <div className="card">
          <h3>¿Cómo funciona?</h3>
          <ul>
            <li>Inicia sesión o regístrate.</li>
            <li>Completa tu perfil y dirección (puedes usar geolocalización).</li>
            <li>Agrega productos al carrito y compra.</li>
            <li>Recibirás un correo de confirmación (RabbitMQ + Email).</li>
          </ul>
        </div>
        <div className="card">
          <h3>Seguridad</h3>
          <div className="muted">
            Autenticación con MFA, autorización con RBAC y panel Admin para roles y permisos.
          </div>
          <div style={{ height: 10 }} />
          <div className="navlinks">
            <button className="btn-secondary" onClick={() => nav(auth.me ? "/tienda" : "/login")}>
              Empezar
            </button>
          </div>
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
  const [dni, setDni] = useState("");
  const [lookupBusy, setLookupBusy] = useState(false);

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
            <label>DNI</label>
            <div className="navlinks">
              <input value={dni} onChange={(e) => setDni(e.target.value)} placeholder="29733834" />
              <button
                className="btn-secondary"
                disabled={loading || lookupBusy || !dni.trim()}
                onClick={async () => {
                  setLookupBusy(true);
                  setError(null);
                  setSuccess(null);
                  try {
                    const data = await api<EntidadLookupResponse>("/api/v1/integrations/entidad/consultar", {
                      method: "POST",
                      body: JSON.stringify({ tpDocumento: 1, nroDocumento: dni.trim() })
                    });
                    if (!data.ok) throw new Error(data.message || "No se encontraron datos");
                    setCreateForm((p) => ({
                      ...p,
                      nombre: (data.nombres ?? "").toString() || p.nombre,
                      apellido: (data.apellidos ?? "").toString() || p.apellido
                    }));
                    setSuccess("Datos encontrados y cargados en Nombre/Apellido");
                  } catch (e) {
                    setError(e instanceof Error ? e.message : "Error");
                  } finally {
                    setLookupBusy(false);
                  }
                }}
              >
                Buscar
              </button>
            </div>
            <div className="muted">Usa el servicio externo para autocompletar nombres y apellidos.</div>
          </div>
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
                setDni("");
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

function PerfilClientePage() {
  const auth = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [geoBusy, setGeoBusy] = useState(false);

  const [cliente, setCliente] = useState<Cliente | null>(null);

  type ClienteProfileCache = {
    id?: string;
    email: string;
    nombre: string;
    apellido: string;
    telefono: string;
    calle: string;
    numero?: string;
    distrito: string;
    ciudad: string;
    referencia?: string;
    lat?: number;
    lon?: number;
    locationLabel?: string;
  };

  const [form, setForm] = useState<ClienteProfileCache>(() => {
    const cached = readJson<ClienteProfileCache | null>(CLIENTE_PROFILE_KEY, null);
    const email = auth.me?.email ?? "";
    if (cached && cached.email === email) return cached;
    return {
      email,
      nombre: "",
      apellido: "",
      telefono: "",
      calle: "",
      numero: "",
      distrito: "",
      ciudad: "",
      referencia: ""
    };
  });

  useEffect(() => {
    const email = auth.me?.email ?? "";
    setForm((p) => ({ ...p, email }));
  }, [auth.me?.email]);

  async function loadByEmail() {
    const email = auth.me?.email;
    if (!email) return;
    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const data = await api<Cliente>(`/api/v1/clientes/email/${encodeURIComponent(email)}`, { method: "GET" });
      setCliente(data);
      const parsed = parseDireccionPrincipal(data.direccionPrincipal);
      const next = (p: ClienteProfileCache): ClienteProfileCache => ({
        ...p,
        id: data.id,
        email: data.email,
        nombre: data.nombre,
        apellido: data.apellido,
        telefono: data.telefono ?? p.telefono,
        calle: parsed?.calle ?? p.calle,
        numero: parsed?.numero ?? p.numero,
        distrito: parsed?.distrito ?? p.distrito,
        ciudad: parsed?.ciudad ?? p.ciudad,
        referencia: parsed?.referencia ?? p.referencia
      });
      setForm((p) => {
        const merged = next(p);
        writeJson(CLIENTE_PROFILE_KEY, merged);
        return merged;
      });
    } catch (e) {
      setCliente(null);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadByEmail();
  }, [auth.me?.email]);

  const canSave = !!form.email && !!form.nombre && !!form.apellido && !!form.telefono && !!form.calle && !!form.distrito && !!form.ciudad;
  const [mapOpen, setMapOpen] = useState(false);
  const [mapCenter, setMapCenter] = useState<{ lat: number; lon: number }>(() => ({
    lat: form.lat ?? -12.0464,
    lon: form.lon ?? -77.0428
  }));

  return (
    <div className="container">
      <TopBar />
      <div className="card">
        <h2>Mi perfil (Cliente)</h2>
        <div className="muted">Este perfil se usa para asociar tu compra (clienteId) y enviar el correo de confirmación.</div>
      </div>
      <div style={{ height: 16 }} />
      {error ? <div className="error">{error}</div> : null}
      {success ? <div className="success">{success}</div> : null}

      <div className="card" style={{ maxWidth: 820 }}>
        <div className="muted">
          Email (de tu sesión): <b>{form.email || "—"}</b>
        </div>
        <div style={{ height: 10 }} />

        <div className="row">
          <div>
            <div className="field">
              <label>Nombre</label>
              <input value={form.nombre} onChange={(e) => setForm((p) => ({ ...p, nombre: e.target.value }))} />
            </div>
            <div className="field">
              <label>Apellido</label>
              <input value={form.apellido} onChange={(e) => setForm((p) => ({ ...p, apellido: e.target.value }))} />
            </div>
            <div className="field">
              <label>Teléfono</label>
              <input value={form.telefono} onChange={(e) => setForm((p) => ({ ...p, telefono: e.target.value }))} placeholder="+51987654321" />
            </div>
          </div>
          <div>
            <div className="field">
              <label>Calle</label>
              <input value={form.calle} onChange={(e) => setForm((p) => ({ ...p, calle: e.target.value }))} />
            </div>
            <div className="field">
              <label>Número</label>
              <input value={form.numero ?? ""} onChange={(e) => setForm((p) => ({ ...p, numero: e.target.value }))} />
            </div>
            <div className="field">
              <label>Distrito</label>
              <input value={form.distrito} onChange={(e) => setForm((p) => ({ ...p, distrito: e.target.value }))} />
            </div>
            <div className="field">
              <label>Ciudad</label>
              <input value={form.ciudad} onChange={(e) => setForm((p) => ({ ...p, ciudad: e.target.value }))} />
            </div>
            <div className="field">
              <label>Referencia</label>
              <input value={form.referencia ?? ""} onChange={(e) => setForm((p) => ({ ...p, referencia: e.target.value }))} />
            </div>
          </div>
        </div>

        <div className="navlinks">
          <button
            disabled={loading || !canSave}
            onClick={async () => {
              setLoading(true);
              setError(null);
              setSuccess(null);
              try {
                if (cliente?.id) {
                  const updated = await api<Cliente>(`/api/v1/clientes/${cliente.id}`, {
                    method: "PUT",
                    body: JSON.stringify({
                      nombre: form.nombre,
                      apellido: form.apellido,
                      telefono: form.telefono,
                      calle: form.calle,
                      numero: form.numero,
                      distrito: form.distrito,
                      ciudad: form.ciudad,
                      referencia: form.referencia,
                      activo: true
                    } satisfies ActualizarClienteCommand)
                  });
                  setCliente(updated);
                  setForm((p) => ({ ...p, id: updated.id }));
                  writeJson(CLIENTE_PROFILE_KEY, { ...form, id: updated.id });
                  setSuccess("Perfil actualizado");
                } else {
                  const created = await api<Cliente>("/api/v1/clientes", {
                    method: "POST",
                    body: JSON.stringify({
                      nombre: form.nombre,
                      apellido: form.apellido,
                      email: form.email,
                      telefono: form.telefono,
                      calle: form.calle,
                      numero: form.numero,
                      distrito: form.distrito,
                      ciudad: form.ciudad,
                      referencia: form.referencia
                    } satisfies RegistrarClienteCommand)
                  });
                  setCliente(created);
                  setForm((p) => ({ ...p, id: created.id }));
                  writeJson(CLIENTE_PROFILE_KEY, { ...form, id: created.id });
                  setSuccess("Perfil creado");
                }
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              } finally {
                setLoading(false);
              }
            }}
          >
            Guardar perfil
          </button>
          <button
            className="btn-secondary"
            disabled={loading || geoBusy}
            onClick={async () => {
              setGeoBusy(true);
              setError(null);
              setSuccess(null);
              setMapOpen(true);
              try {
                const fallback = { lat: form.lat ?? -12.0464, lon: form.lon ?? -77.0428 };
                setMapCenter(fallback);
                const loc = await getBrowserLocation();
                setMapCenter(loc);
              } catch (e) {
                setError(e instanceof Error ? e.message : "Error");
              } finally {
                setGeoBusy(false);
              }
            }}
          >
            Usar mi ubicación
          </button>
          <button className="btn-secondary" disabled={loading} onClick={() => loadByEmail()}>
            Recargar
          </button>
          <Link to="/tienda">Ir a Tienda</Link>
        </div>

        <div style={{ marginTop: 10 }} className="muted">
          {cliente?.id ? (
            <>
              clienteId: <b>{cliente.id}</b>
            </>
          ) : (
            <>Aún no existe un cliente asociado a tu email.</>
          )}
        </div>
      </div>
      <MapPickerModal
        open={mapOpen}
        title="Selecciona tu ubicación"
        email={auth.me?.email}
        initialCenter={mapCenter}
        onClose={() => setMapOpen(false)}
        onPick={(data) => {
          setForm((p) => {
            const next = {
              ...p,
              calle: data.calle ?? p.calle,
              numero: data.numero ?? p.numero,
              distrito: data.distrito ?? p.distrito,
              ciudad: data.ciudad ?? p.ciudad,
              referencia: data.referencia ?? p.referencia,
              lat: data.lat,
              lon: data.lon,
              locationLabel: data.displayName ?? p.locationLabel
            };
            writeJson(CLIENTE_PROFILE_KEY, next);
            return next;
          });
        }}
      />
    </div>
  );
}

function TiendaPage() {
  const auth = useAuth();
  const nav = useNavigate();

  const [productos, setProductos] = useState<Producto[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [purchaseNotice, setPurchaseNotice] = useState<{ pedidoId: string; email: string } | null>(null);
  const [q, setQ] = useState("");
  const [selectedCat, setSelectedCat] = useState<string>("ALL");
  const [geoBusy, setGeoBusy] = useState(false);
  const [cartOpen, setCartOpen] = useState(false);

  const [cart, setCart] = useState<CartItem[]>(() => readJson<CartItem[]>(CART_KEY, []));

  const [delivery, setDelivery] = useState<{
    calleEntrega: string;
    numeroEntrega?: string;
    distritoEntrega: string;
    ciudadEntrega: string;
    referenciaEntrega?: string;
    notasAdicionales?: string;
    lat?: number;
    lon?: number;
  }>(() => {
    const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
    return {
      calleEntrega: cached?.calle ?? "",
      numeroEntrega: cached?.numero ?? "",
      distritoEntrega: cached?.distrito ?? "",
      ciudadEntrega: cached?.ciudad ?? "",
      referenciaEntrega: cached?.referencia ?? "",
      notasAdicionales: "",
      lat: cached?.lat,
      lon: cached?.lon
    };
  });
  const [mapOpen, setMapOpen] = useState(false);
  const [mapCenter, setMapCenter] = useState<{ lat: number; lon: number }>(() => {
    const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
    return { lat: cached?.lat ?? -12.0464, lon: cached?.lon ?? -77.0428 };
  });

  useEffect(() => {
    const email = auth.me?.email;
    if (!email) return;
    const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
    if (cached?.email === email && cached?.id) return;

    let canceled = false;
    (async () => {
      try {
        const c = await api<Cliente>(`/api/v1/clientes/email/${encodeURIComponent(email)}`, { method: "GET" });
        const parsed = parseDireccionPrincipal(c.direccionPrincipal);
        const next = {
          id: c.id,
          email: c.email,
          nombre: c.nombre,
          apellido: c.apellido,
          telefono: c.telefono ?? "",
          calle: parsed?.calle ?? "",
          numero: parsed?.numero ?? "",
          distrito: parsed?.distrito ?? "",
          ciudad: parsed?.ciudad ?? "",
          referencia: parsed?.referencia ?? ""
        };
        if (canceled) return;
        writeJson(CLIENTE_PROFILE_KEY, next);
        setDelivery((p) => ({
          ...p,
          calleEntrega: p.calleEntrega || next.calle,
          numeroEntrega: p.numeroEntrega || next.numero,
          distritoEntrega: p.distritoEntrega || next.distrito,
          ciudadEntrega: p.ciudadEntrega || next.ciudad,
          referenciaEntrega: p.referenciaEntrega || next.referencia
        }));
      } catch {
      }
    })();

    return () => {
      canceled = true;
    };
  }, [auth.me?.email]);

  useEffect(() => {
    writeJson(CART_KEY, cart);
  }, [cart]);

  async function loadProductos() {
    setLoading(true);
    setError(null);
    try {
      const data = await api<Producto[]>("/api/v1/productos/activos", { method: "GET" });
      setProductos(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadProductos();
  }, []);

  const categories = useMemo(() => {
    const set = new Set<string>();
    for (const p of productos) {
      if (p.categoria) set.add(p.categoria);
    }
    const sorted = Array.from(set).sort((a, b) => a.localeCompare(b));
    return [{ key: "ALL", label: "Todos" }, ...sorted.map((k) => ({ key: k, label: k.replaceAll("_", " ") }))];
  }, [productos]);

  const filteredProductos = useMemo(() => {
    const needle = q.trim().toLowerCase();
    return productos.filter((p) => {
      if (selectedCat !== "ALL" && p.categoria !== selectedCat) return false;
      if (!needle) return true;
      return `${p.nombre} ${p.categoria}`.toLowerCase().includes(needle);
    });
  }, [productos, q, selectedCat]);

  const subtotal = cart.reduce((sum, it) => sum + it.precio * it.cantidad, 0);
  const cartCount = cart.reduce((sum, it) => sum + it.cantidad, 0);

  function addToCart(p: Producto) {
    setCart((prev) => {
      const idx = prev.findIndex((x) => x.productoId === p.id);
      if (idx >= 0) {
        const next = [...prev];
        next[idx] = { ...next[idx], cantidad: next[idx].cantidad + 1 };
        return next;
      }
      return [
        ...prev,
        { productoId: p.id, nombre: p.nombre, precio: p.precio, cantidad: 1, requiereReceta: p.requiereReceta }
      ];
    });
  }

  async function checkout(): Promise<Pedido | null> {
    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const email = auth.me?.email;
      if (!email) throw new Error("No hay sesión");

      const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
      const clienteId = cached?.id;
      if (!clienteId) {
        nav("/perfil");
        return null;
      }
      if (!cart.length) throw new Error("El carrito está vacío");
      if (!delivery.calleEntrega || !delivery.distritoEntrega || !delivery.ciudadEntrega) {
        throw new Error("Completa la dirección de entrega (calle, distrito y ciudad)");
      }

      const cmd: CrearPedidoCommand = {
        clienteId,
        calleEntrega: delivery.calleEntrega,
        numeroEntrega: delivery.numeroEntrega,
        distritoEntrega: delivery.distritoEntrega,
        ciudadEntrega: delivery.ciudadEntrega,
        referenciaEntrega: delivery.referenciaEntrega,
        notasAdicionales: delivery.notasAdicionales,
        zonaLejana: false,
        items: cart.map((c) => ({ productoId: c.productoId, cantidad: c.cantidad }))
      };

      const pedido = await api<Pedido>("/api/v1/pedidos", { method: "POST", body: JSON.stringify(cmd) });
      setCart([]);
      const msg = `Compra exitosa. Te estará llegando un correo de confirmación a ${email}.`;
      setSuccess(msg);
      setPurchaseNotice({ pedidoId: pedido.id, email });
      return pedido;
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
      return null;
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="container">
      <TopBar />
      <MapPickerModal
        open={mapOpen}
        title="Selecciona ubicación de entrega"
        email={auth.me?.email}
        initialCenter={mapCenter}
        onClose={() => setMapOpen(false)}
        onPick={(data) => {
          setDelivery((p) => ({
            ...p,
            calleEntrega: data.calle ?? p.calleEntrega,
            numeroEntrega: data.numero ?? p.numeroEntrega,
            distritoEntrega: data.distrito ?? p.distritoEntrega,
            ciudadEntrega: data.ciudad ?? p.ciudadEntrega,
            referenciaEntrega: data.referencia ?? p.referenciaEntrega,
            lat: data.lat,
            lon: data.lon
          }));

          const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
          if (cached?.email === auth.me?.email) {
            writeJson(CLIENTE_PROFILE_KEY, {
              ...cached,
              calle: data.calle ?? cached.calle,
              numero: data.numero ?? cached.numero,
              distrito: data.distrito ?? cached.distrito,
              ciudad: data.ciudad ?? cached.ciudad,
              referencia: data.referencia ?? cached.referencia,
              lat: data.lat,
              lon: data.lon,
              locationLabel: data.displayName ?? cached.locationLabel
            });
          }
        }}
      />
      <div className="row">
        <div className="card">
          <h2>Tienda</h2>
          <div className="muted">Selecciona productos y realiza una compra. El backend enviará un email usando RabbitMQ.</div>
          <div style={{ height: 10 }} />
          <div className="hero-grid">
            <PromoCarousel />
            <div className="hero-side">
              <PromoCarousel compact />
              <div className="hero-mini">
                <div style={{ fontWeight: 750 }}>Entrega y dirección</div>
                <div className="muted">Puedes autocompletar tu dirección con geolocalización.</div>
                <div style={{ height: 10 }} />
                <div className="navlinks">
                  <button
                    className="btn-secondary"
                    disabled={loading || geoBusy}
                    onClick={async () => {
                      setGeoBusy(true);
                      setError(null);
                      setSuccess(null);
                      setMapOpen(true);
                      try {
                        const fallback = {
                          lat: delivery.lat ?? readJson<any>(CLIENTE_PROFILE_KEY, null)?.lat ?? -12.0464,
                          lon: delivery.lon ?? readJson<any>(CLIENTE_PROFILE_KEY, null)?.lon ?? -77.0428
                        };
                        setMapCenter(fallback);
                        const loc = await getBrowserLocation();
                        setMapCenter(loc);
                      } catch (e) {
                        setError(e instanceof Error ? e.message : "Error");
                      } finally {
                        setGeoBusy(false);
                      }
                    }}
                  >
                    Usar mi ubicación
                  </button>
                  <button className="btn-secondary" onClick={() => nav("/perfil")} disabled={loading}>
                    Mi perfil
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div style={{ height: 10 }} />
          <CategoryStrip items={categories} selected={selectedCat} onSelect={(k) => setSelectedCat(k)} />
          <div style={{ height: 10 }} />
          <div className="store-toolbar">
            <div className="searchbar">
              <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Busca un producto..." />
            </div>
            <div className="navlinks">
            <button className="btn-secondary" onClick={() => loadProductos()} disabled={loading}>
              Recargar productos
            </button>
            <button
              className="btn-secondary"
              onClick={() => {
                setCart([]);
                setSuccess(null);
                setError(null);
              }}
              disabled={loading}
            >
              Vaciar carrito
            </button>
            </div>
          </div>
          {error ? <div className="error" style={{ marginTop: 10 }}>{error}</div> : null}
          {success ? <div className="success" style={{ marginTop: 10 }}>{success}</div> : null}
        </div>
      </div>

      {purchaseNotice ? (
        <div className="modal-backdrop" role="dialog" aria-modal="true" onMouseDown={(e) => (e.target === e.currentTarget ? setPurchaseNotice(null) : null)}>
          <div className="modal-card">
            <div style={{ fontSize: 18, fontWeight: 900 }}>Compra exitosa</div>
            <div style={{ height: 10 }} />
            <div className="success">
              Tu compra se registró correctamente (pedido {purchaseNotice.pedidoId}). Te estará llegando un correo a {purchaseNotice.email}.
            </div>
            <div className="navlinks" style={{ justifyContent: "flex-end" }}>
              <button className="btn-secondary" onClick={() => setPurchaseNotice(null)} disabled={loading}>
                Aceptar
              </button>
              <button
                onClick={() => {
                  setPurchaseNotice(null);
                  nav("/mis-pedidos");
                }}
                disabled={loading}
              >
                Ver mis pedidos
              </button>
            </div>
          </div>
        </div>
      ) : null}

      <div className="row">
        <div className="card">
          <h3>Productos</h3>
          <div className="product-grid" style={{ marginTop: 12 }}>
            {filteredProductos.map((p) => {
              const disabled = loading || !p.activo || p.stockActual <= 0;
              return (
                <div key={p.id} className={`product-card${disabled ? " product-card-disabled" : ""}`}>
                  <div className="product-image-wrap">
                    <img className="product-image" src={productImageDataUri(p)} alt={p.nombre} loading="lazy" />
                    <div className="product-badges">
                      {p.requiereReceta ? <span className="pill pill-warning">Receta</span> : <span className="pill">Sin receta</span>}
                      {p.stockBajo ? <span className="pill pill-warning">Stock bajo</span> : null}
                    </div>
                  </div>
                  <div className="product-body">
                    <div className="product-title">{p.nombre}</div>
                    <div className="product-meta">{p.categoria}</div>
                    <div className="product-footer">
                      <div>
                        <div className="price">{formatMoney(p.precio)}</div>
                        <div className="muted">Stock: {p.stockActual}</div>
                      </div>
                      <button onClick={() => addToCart(p)} disabled={disabled}>
                        Agregar
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
            {!filteredProductos.length ? (
              <div className="muted">{loading ? "Cargando..." : q.trim() ? "Sin resultados" : "Sin productos"}</div>
            ) : null}
          </div>
        </div>
      </div>

      {cartOpen ? (
        <div className="modal-backdrop" role="dialog" aria-modal="true" onMouseDown={(e) => (e.target === e.currentTarget ? setCartOpen(false) : null)}>
          <div className="cart-drawer-card">
            <div className="navlinks" style={{ justifyContent: "space-between" }}>
              <div>
                <div style={{ fontSize: 18, fontWeight: 900 }}>Carrito</div>
                <div className="muted">Subtotal: {formatMoney(subtotal)}</div>
              </div>
              <button className="btn-secondary" onClick={() => setCartOpen(false)} disabled={loading}>
                Cerrar
              </button>
            </div>

            <div style={{ height: 12 }} />

            <table className="table">
              <thead>
                <tr>
                  <th>Item</th>
                  <th>Cant</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {cart.map((c) => (
                  <tr key={c.productoId}>
                    <td>
                      <div>{c.nombre}</div>
                      <div className="muted">
                        {formatMoney(c.precio)} {c.requiereReceta ? "· Receta" : ""}
                      </div>
                    </td>
                    <td style={{ width: 130 }}>
                      <div className="navlinks">
                        <button
                          className="btn-secondary"
                          onClick={() => setCart((p) => p.map((x) => (x.productoId === c.productoId ? { ...x, cantidad: Math.max(1, x.cantidad - 1) } : x)))}
                          disabled={loading}
                        >
                          -
                        </button>
                        <span className="badge">{c.cantidad}</span>
                        <button
                          className="btn-secondary"
                          onClick={() => setCart((p) => p.map((x) => (x.productoId === c.productoId ? { ...x, cantidad: x.cantidad + 1 } : x)))}
                          disabled={loading}
                        >
                          +
                        </button>
                      </div>
                    </td>
                    <td style={{ width: 90 }}>
                      <button className="btn-danger" onClick={() => setCart((p) => p.filter((x) => x.productoId !== c.productoId))} disabled={loading}>
                        Quitar
                      </button>
                    </td>
                  </tr>
                ))}
                {!cart.length ? (
                  <tr>
                    <td colSpan={3} className="muted">
                      Carrito vacío
                    </td>
                  </tr>
                ) : null}
              </tbody>
            </table>

            <div style={{ height: 12 }} />

            <div style={{ fontSize: 18, fontWeight: 900 }}>Entrega</div>
            <div className="muted">Si no tienes clienteId, primero completa “Mi perfil”.</div>
            <div style={{ height: 10 }} />

            <div className="field">
              <label>Calle</label>
              <input value={delivery.calleEntrega} onChange={(e) => setDelivery((p) => ({ ...p, calleEntrega: e.target.value }))} />
            </div>
            <div className="field">
              <label>Número</label>
              <input value={delivery.numeroEntrega ?? ""} onChange={(e) => setDelivery((p) => ({ ...p, numeroEntrega: e.target.value }))} />
            </div>
            <div className="field">
              <label>Distrito</label>
              <input value={delivery.distritoEntrega} onChange={(e) => setDelivery((p) => ({ ...p, distritoEntrega: e.target.value }))} />
            </div>
            <div className="field">
              <label>Ciudad</label>
              <input value={delivery.ciudadEntrega} onChange={(e) => setDelivery((p) => ({ ...p, ciudadEntrega: e.target.value }))} />
            </div>
            <div className="field">
              <label>Referencia</label>
              <input value={delivery.referenciaEntrega ?? ""} onChange={(e) => setDelivery((p) => ({ ...p, referenciaEntrega: e.target.value }))} />
            </div>
            <div className="field">
              <label>Notas</label>
              <input value={delivery.notasAdicionales ?? ""} onChange={(e) => setDelivery((p) => ({ ...p, notasAdicionales: e.target.value }))} placeholder="Opcional" />
            </div>

            <div className="navlinks">
              <button
                onClick={async () => {
                  const pedido = await checkout();
                  if (pedido) setCartOpen(false);
                }}
                disabled={loading || !cart.length || !delivery.calleEntrega || !delivery.distritoEntrega || !delivery.ciudadEntrega}
              >
                Comprar
              </button>
              <button
                className="btn-secondary"
                disabled={loading || geoBusy}
                onClick={async () => {
                  setGeoBusy(true);
                  setError(null);
                  setSuccess(null);
                  setMapOpen(true);
                  try {
                    const fallback = {
                      lat: delivery.lat ?? readJson<any>(CLIENTE_PROFILE_KEY, null)?.lat ?? -12.0464,
                      lon: delivery.lon ?? readJson<any>(CLIENTE_PROFILE_KEY, null)?.lon ?? -77.0428
                    };
                    setMapCenter(fallback);
                    const loc = await getBrowserLocation();
                    setMapCenter(loc);
                  } catch (e) {
                    setError(e instanceof Error ? e.message : "Error");
                  } finally {
                    setGeoBusy(false);
                  }
                }}
              >
                Usar mi ubicación
              </button>
              <button className="btn-secondary" onClick={() => nav("/perfil")} disabled={loading}>
                Mi perfil
              </button>
              <button className="btn-secondary" onClick={() => nav("/mis-pedidos")} disabled={loading}>
                Mis pedidos
              </button>
            </div>
          </div>
        </div>
      ) : null}

      <button
        type="button"
        className="fab-cart"
        aria-label="Abrir carrito"
        onClick={() => setCartOpen(true)}
      >
        <span className="fab-icon" aria-hidden="true">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path
              d="M6.2 6.5H20.4L19.2 12.8C19 13.9 18 14.7 16.9 14.7H9.2C8.1 14.7 7.1 13.9 6.9 12.8L5.6 5.7C5.5 5 4.9 4.5 4.2 4.5H2.8"
              stroke="currentColor"
              strokeWidth="1.8"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
            <path d="M9.5 19.5C10.1 19.5 10.6 19 10.6 18.4C10.6 17.8 10.1 17.3 9.5 17.3C8.9 17.3 8.4 17.8 8.4 18.4C8.4 19 8.9 19.5 9.5 19.5Z" fill="currentColor" />
            <path d="M16.7 19.5C17.3 19.5 17.8 19 17.8 18.4C17.8 17.8 17.3 17.3 16.7 17.3C16.1 17.3 15.6 17.8 15.6 18.4C15.6 19 16.1 19.5 16.7 19.5Z" fill="currentColor" />
          </svg>
        </span>
        {cartCount ? <span className="fab-badge">{cartCount}</span> : null}
      </button>
    </div>
  );
}

function MisPedidosPage() {
  const [items, setItems] = useState<Pedido[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const cached = readJson<any>(CLIENTE_PROFILE_KEY, null);
  const clienteId = cached?.id as string | undefined;

  async function load() {
    if (!clienteId) return;
    setLoading(true);
    setError(null);
    try {
      const data = await api<Pedido[]>(`/api/v1/pedidos/cliente/${encodeURIComponent(clienteId)}`, { method: "GET" });
      setItems(data);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, [clienteId]);

  return (
    <div className="container">
      <TopBar />
      <div className="card">
        <h2>Mis pedidos</h2>
        {clienteId ? <div className="muted">clienteId: {clienteId}</div> : <div className="muted">Primero completa “Mi perfil”.</div>}
      </div>
      <div style={{ height: 16 }} />
      {error ? <div className="error">{error}</div> : null}
      <div className="card">
        <div className="navlinks">
          <button className="btn-secondary" onClick={() => load()} disabled={loading || !clienteId}>
            Recargar
          </button>
          <Link to="/tienda">Ir a Tienda</Link>
        </div>
        <table className="table" style={{ marginTop: 10 }}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Estado</th>
              <th>Total</th>
              <th>Fecha</th>
            </tr>
          </thead>
          <tbody>
            {items.map((p) => (
              <tr key={p.id}>
                <td className="muted">{p.id.substring(0, 8).toUpperCase()}</td>
                <td>{p.estado}</td>
                <td>S/. {Number(p.total).toFixed(2)}</td>
                <td className="muted">{p.fechaCreacion?.toString().replace("T", " ").slice(0, 16)}</td>
              </tr>
            ))}
            {!items.length ? (
              <tr>
                <td colSpan={4} className="muted">
                  {loading ? "Cargando..." : "Sin pedidos"}
                </td>
              </tr>
            ) : null}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function AuthModalPage() {
  const auth = useAuth();
  const nav = useNavigate();
  const location = useLocation() as { state?: { from?: string } };

  const [mode, setMode] = useState<"login" | "register" | "mfa">(() => {
    if (auth.pendingMfa) return "mfa";
    const m = new URLSearchParams(window.location.search).get("mode");
    if (m === "register") return "register";
    return "login";
  });

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [dni, setDni] = useState("");
  const [nombre, setNombre] = useState("");
  const [apellido, setApellido] = useState("");
  const [telefono, setTelefono] = useState("");

  const [busy, setBusy] = useState(false);
  const [lookupBusy, setLookupBusy] = useState(false);
  const [code, setCode] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  useEffect(() => {
    if (auth.pendingMfa) setMode("mfa");
  }, [auth.pendingMfa?.mfaToken]);

  useEffect(() => {
    if (!auth.me) return;
    if (auth.me.roles?.includes("ADMIN")) nav("/admin/roles", { replace: true });
    else nav("/tienda", { replace: true });
  }, [auth.me?.id]);

  function close() {
    nav("/", { replace: true });
  }

  async function doLogin() {
    setBusy(true);
    setError(null);
    setSuccess(null);
    try {
      await auth.login(email.trim(), password);
      setMode("mfa");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setBusy(false);
    }
  }

  async function doRegister() {
    setBusy(true);
    setError(null);
    setSuccess(null);
    try {
      if (!email.trim()) throw new Error("El email es obligatorio");
      if (!password) throw new Error("La contraseña es obligatoria");
      if (password !== confirmPassword) throw new Error("Las contraseñas no coinciden");
      if (!nombre.trim()) throw new Error("El nombre es obligatorio");
      if (!apellido.trim()) throw new Error("El apellido es obligatorio");

      await api("/api/v1/auth/register", {
        method: "POST",
        body: JSON.stringify({
          email: email.trim(),
          password,
          nombre: nombre.trim(),
          apellido: apellido.trim(),
          telefono: telefono.trim(),
          calle: "",
          numero: "",
          distrito: "",
          ciudad: "",
          referencia: ""
        })
      });
      setSuccess("Registro exitoso. Continúa con MFA para ingresar.");
      await auth.login(email.trim(), password);
      setMode("mfa");
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setBusy(false);
    }
  }

  async function doVerifyMfa() {
    setBusy(true);
    setError(null);
    setSuccess(null);
    try {
      await auth.verifyMfa(code);
      const me = await api<MeResponse>("/api/v1/auth/me", { method: "GET" });
      const from = location.state?.from;
      if (from) {
        nav(from, { replace: true });
        return;
      }
      if (me.roles?.includes("ADMIN")) nav("/admin/roles", { replace: true });
      else nav("/tienda", { replace: true });
    } catch (e) {
      setError(e instanceof Error ? e.message : "Error");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="modal-backdrop" onMouseDown={(e) => (e.target === e.currentTarget ? close() : null)}>
      <div className="modal-card" style={{ maxWidth: 560 }}>
        <div className="navlinks" style={{ justifyContent: "space-between" }}>
          <div style={{ fontWeight: 700 }}>
            {mode === "login" ? "Iniciar sesión" : mode === "register" ? "Registro" : "MFA"}
          </div>
          <button className="btn-secondary" onClick={() => close()}>
            Cerrar
          </button>
        </div>
        <div style={{ height: 12 }} />

        {error ? <div className="error">{error}</div> : null}
        {success ? <div className="success">{success}</div> : null}

        {mode === "login" ? (
          <>
            <div className="field">
              <label>Email</label>
              <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="correo@dominio.com" />
            </div>
            <div className="field">
              <label>Contraseña</label>
              <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" placeholder="••••••••" />
            </div>
            <div className="navlinks">
              <button disabled={busy} onClick={doLogin}>
                Ingresar
              </button>
              <button
                className="btn-secondary"
                disabled={busy}
                onClick={() => {
                  setError(null);
                  setSuccess(null);
                  setMode("register");
                }}
              >
                Registrarme
              </button>
            </div>
            <div style={{ height: 8 }} />
            <div className="muted">
              Si tus credenciales son correctas, se solicitará el código MFA (demo).
            </div>
          </>
        ) : null}

        {mode === "register" ? (
          <>
            <div className="field">
              <label>DNI</label>
              <div className="navlinks">
                <input value={dni} onChange={(e) => setDni(e.target.value)} placeholder="29733834" />
                <button
                  className="btn-secondary"
                  disabled={lookupBusy || busy || !dni.trim()}
                  onClick={async () => {
                    setLookupBusy(true);
                    setError(null);
                    setSuccess(null);
                    try {
                      const data = await api<EntidadLookupResponse>("/api/v1/integrations/entidad/consultar", {
                        method: "POST",
                        body: JSON.stringify({ tpDocumento: 1, nroDocumento: dni.trim() })
                      });
                      if (!data.ok) throw new Error(data.message || "No se encontraron datos");
                      setNombre((data.nombres ?? "").toString());
                      setApellido((data.apellidos ?? "").toString());
                      setSuccess("Datos encontrados. Revisa y completa tu registro.");
                    } catch (e) {
                      setError(e instanceof Error ? e.message : "Error");
                    } finally {
                      setLookupBusy(false);
                    }
                  }}
                >
                  Buscar
                </button>
              </div>
            </div>
            <div className="row" style={{ gridTemplateColumns: "1fr 1fr" }}>
              <div className="field">
                <label>Nombres</label>
                <input value={nombre} onChange={(e) => setNombre(e.target.value)} placeholder="Nombres" />
              </div>
              <div className="field">
                <label>Apellidos</label>
                <input value={apellido} onChange={(e) => setApellido(e.target.value)} placeholder="Apellidos" />
              </div>
            </div>
            <div className="field">
              <label>Email</label>
              <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="correo@dominio.com" />
            </div>
            <div className="row" style={{ gridTemplateColumns: "1fr 1fr" }}>
              <div className="field">
                <label>Contraseña</label>
                <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" placeholder="••••••••" />
              </div>
              <div className="field">
                <label>Confirmar contraseña</label>
                <input
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                  type="password"
                  placeholder="••••••••"
                />
              </div>
            </div>
            <div className="field">
              <label>Teléfono (opcional)</label>
              <input value={telefono} onChange={(e) => setTelefono(e.target.value)} placeholder="+51987654321" />
            </div>
            <div className="navlinks">
              <button disabled={busy} onClick={doRegister}>
                Crear cuenta
              </button>
              <button
                className="btn-secondary"
                disabled={busy}
                onClick={() => {
                  setError(null);
                  setSuccess(null);
                  setMode("login");
                }}
              >
                Volver
              </button>
            </div>
            <div style={{ height: 8 }} />
            <div className="muted">
              Al registrarte se crea tu usuario (rol USER) y tu cliente. La dirección se completa luego en “Mi perfil” con geolocalización.
            </div>
          </>
        ) : null}

        {mode === "mfa" ? (
          <>
            {auth.pendingMfa?.mfaCode ? <div className="success">Código (demo): {auth.pendingMfa.mfaCode}</div> : null}
            <div className="field">
              <label>Código</label>
              <input value={code} onChange={(e) => setCode(e.target.value)} inputMode="numeric" placeholder="123456" />
            </div>
            <div className="navlinks">
              <button disabled={busy || !auth.pendingMfa} onClick={doVerifyMfa}>
                Verificar
              </button>
              <button
                className="btn-secondary"
                disabled={busy}
                onClick={() => {
                  auth.logout();
                  setMode("login");
                  setCode("");
                }}
              >
                Cancelar
              </button>
            </div>
          </>
        ) : null}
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
          <Link to="/clientes">Clientes</Link>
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
            path="/tienda"
            element={
              <Protected>
                <TiendaPage />
              </Protected>
            }
          />
          <Route
            path="/perfil"
            element={
              <Protected>
                <PerfilClientePage />
              </Protected>
            }
          />
          <Route
            path="/mis-pedidos"
            element={
              <Protected>
                <MisPedidosPage />
              </Protected>
            }
          />
          <Route
            path="/clientes"
            element={
              <Protected>
                <RequireAdmin>
                  <ClientesPage />
                </RequireAdmin>
              </Protected>
            }
          />
          <Route path="/login" element={<AuthModalPage />} />
          <Route path="/mfa" element={<AuthModalPage />} />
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
