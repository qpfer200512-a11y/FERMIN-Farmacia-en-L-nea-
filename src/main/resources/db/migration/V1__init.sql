-- ============================================================
-- V1__init.sql
-- Esquema inicial - Farmacia Delivery
-- ============================================================

-- ── Extensiones PostgreSQL ────────────────────────────────────
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";    -- Para búsquedas por similitud de texto

-- ============================================================
-- TABLA: proveedores
-- ============================================================
CREATE TABLE IF NOT EXISTS proveedores (
    id               UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    razon_social     VARCHAR(200) NOT NULL,
    ruc              VARCHAR(11)  NOT NULL UNIQUE,
    email            VARCHAR(150) NOT NULL,
    telefono         VARCHAR(20),
    dir_calle        VARCHAR(200),
    dir_numero       VARCHAR(20),
    dir_distrito     VARCHAR(100),
    dir_ciudad       VARCHAR(100),
    dir_referencia   VARCHAR(300),
    contacto_nombre  VARCHAR(150),
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_proveedor_ruc    ON proveedores(ruc);
CREATE INDEX idx_proveedor_activo ON proveedores(activo);

-- ============================================================
-- TABLA: productos
-- ============================================================
CREATE TABLE IF NOT EXISTS productos (
    id               UUID           PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre           VARCHAR(200)   NOT NULL,
    descripcion      VARCHAR(500),
    codigo_barras    VARCHAR(50)    UNIQUE,
    categoria        VARCHAR(50)    NOT NULL,
    precio           NUMERIC(10,2)  NOT NULL CHECK (precio > 0),
    stock_actual     INTEGER        NOT NULL DEFAULT 0 CHECK (stock_actual >= 0),
    stock_minimo     INTEGER        NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
    fecha_vencimiento DATE,
    laboratorio      VARCHAR(100),
    principio_activo VARCHAR(200),
    requiere_receta  BOOLEAN        NOT NULL DEFAULT FALSE,
    activo           BOOLEAN        NOT NULL DEFAULT TRUE,
    proveedor_id     UUID           NOT NULL REFERENCES proveedores(id),
    created_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_producto_nombre        ON productos USING gin(nombre gin_trgm_ops);
CREATE INDEX idx_producto_codigo_barras ON productos(codigo_barras);
CREATE INDEX idx_producto_categoria     ON productos(categoria);
CREATE INDEX idx_producto_proveedor     ON productos(proveedor_id);
CREATE INDEX idx_producto_activo        ON productos(activo);
CREATE INDEX idx_producto_vencimiento   ON productos(fecha_vencimiento)
    WHERE fecha_vencimiento IS NOT NULL;

-- ============================================================
-- TABLA: clientes
-- ============================================================
CREATE TABLE IF NOT EXISTS clientes (
    id              UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre          VARCHAR(100) NOT NULL,
    apellido        VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    telefono        VARCHAR(20),
    dir_calle       VARCHAR(200),
    dir_numero      VARCHAR(20),
    dir_distrito    VARCHAR(100),
    dir_ciudad      VARCHAR(100),
    dir_referencia  VARCHAR(300),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_registro  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_cliente_email  ON clientes(email);
CREATE INDEX idx_cliente_activo ON clientes(activo);
CREATE INDEX idx_cliente_nombre ON clientes USING gin(nombre gin_trgm_ops);

-- ============================================================
-- TABLA: pedidos
-- ============================================================
CREATE TABLE IF NOT EXISTS pedidos (
    id                      UUID           PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id              UUID           NOT NULL REFERENCES clientes(id),
    estado                  VARCHAR(30)    NOT NULL DEFAULT 'PENDIENTE',
    dir_entrega_calle       VARCHAR(200),
    dir_entrega_numero      VARCHAR(20),
    dir_entrega_distrito    VARCHAR(100),
    dir_entrega_ciudad      VARCHAR(100),
    dir_entrega_referencia  VARCHAR(300),
    costo_delivery          NUMERIC(10,2)  NOT NULL DEFAULT 0.00,
    total                   NUMERIC(10,2)  NOT NULL DEFAULT 0.00 CHECK (total >= 0),
    notas_adicionales       VARCHAR(500),
    fecha_creacion          TIMESTAMP      NOT NULL DEFAULT NOW(),
    fecha_actualizacion     TIMESTAMP      NOT NULL DEFAULT NOW(),
    fecha_entrega_estimada  TIMESTAMP,
    motivo_cancelacion      VARCHAR(300),

    CONSTRAINT chk_estado_pedido CHECK (
        estado IN ('PENDIENTE','CONFIRMADO','EN_PREPARACION','EN_CAMINO','ENTREGADO','CANCELADO')
    )
);

CREATE INDEX idx_pedido_cliente    ON pedidos(cliente_id);
CREATE INDEX idx_pedido_estado     ON pedidos(estado);
CREATE INDEX idx_pedido_fecha      ON pedidos(fecha_creacion DESC);
CREATE INDEX idx_pedido_cli_estado ON pedidos(cliente_id, estado);

-- ============================================================
-- TABLA: detalle_pedidos
-- ============================================================
CREATE TABLE IF NOT EXISTS detalle_pedidos (
    id               BIGSERIAL      PRIMARY KEY,
    pedido_id        UUID           NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id      UUID           NOT NULL REFERENCES productos(id),
    nombre_producto  VARCHAR(200)   NOT NULL,
    cantidad         INTEGER        NOT NULL CHECK (cantidad > 0),
    precio_unitario  NUMERIC(10,2)  NOT NULL CHECK (precio_unitario > 0),
    subtotal         NUMERIC(10,2)  NOT NULL CHECK (subtotal > 0)
);

CREATE INDEX idx_detalle_pedido   ON detalle_pedidos(pedido_id);
CREATE INDEX idx_detalle_producto ON detalle_pedidos(producto_id);

-- ============================================================
-- DATOS INICIALES (seed data)
-- ============================================================

-- Proveedor de prueba
INSERT INTO proveedores (id, razon_social, ruc, email, telefono,
    dir_calle, dir_distrito, dir_ciudad, contacto_nombre, activo)
VALUES
    ('a0000000-0000-0000-0000-000000000001',
     'Laboratorios Lima S.A.C.',    '20123456781', 'ventas@lablima.com',
     '014441234', 'Av. Industria', 'San Juan de Lurigancho', 'Lima',
     'Jorge Quispe', TRUE),

    ('a0000000-0000-0000-0000-000000000002',
     'Distribuidora Farma Peru S.A.', '20567890123', 'pedidos@farmaperu.com',
     '016543210', 'Jr. Comercio', 'Surquillo', 'Lima',
     'Ana Torres', TRUE);

-- Productos de prueba
INSERT INTO productos (id, nombre, descripcion, codigo_barras, categoria,
    precio, stock_actual, stock_minimo, fecha_vencimiento,
    laboratorio, principio_activo, requiere_receta, activo, proveedor_id)
VALUES
    ('b0000000-0000-0000-0000-000000000001',
     'Paracetamol 500mg x 20 tabs', 'Analgésico y antipirético', '7751234560001',
     'MEDICAMENTO_GENERICO', 8.50, 200, 20, '2026-12-31',
     'Laboratorios Lima', 'Paracetamol', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000002',
     'Ibuprofeno 400mg x 10 caps', 'Antiinflamatorio no esteroideo', '7751234560002',
     'MEDICAMENTO_GENERICO', 12.00, 150, 15, '2026-10-15',
     'Laboratorios Lima', 'Ibuprofeno', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000003',
     'Vitamina C 1000mg x 30 tabs', 'Suplemento vitamínico', '7752345670003',
     'SUPLEMENTO_VITAMINA', 25.00, 100, 10, '2027-06-30',
     'Farma Peru', 'Ácido Ascórbico', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000004',
     'Amoxicilina 500mg x 21 caps', 'Antibiótico de amplio espectro', '7752345670004',
     'MEDICAMENTO_GENERICO', 35.00, 8, 10, '2025-08-20',
     'Farma Peru', 'Amoxicilina', TRUE, TRUE,
     'a0000000-0000-0000-0000-000000000002');

-- Cliente de prueba
INSERT INTO clientes (id, nombre, apellido, email, telefono,
    dir_calle, dir_numero, dir_distrito, dir_ciudad, dir_referencia, activo)
VALUES
    ('c0000000-0000-0000-0000-000000000001',
     'Juan', 'Pérez García', 'juan.perez@gmail.com', '987654321',
     'Av. Los Álamos', '234', 'Miraflores', 'Lima',
     'Frente al parque', TRUE);

-- ============================================================
-- FUNCIÓN: actualizar updated_at automáticamente
-- ============================================================
CREATE OR REPLACE FUNCTION fn_update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_proveedores_updated_at
    BEFORE UPDATE ON proveedores
    FOR EACH ROW EXECUTE FUNCTION fn_update_updated_at();

CREATE TRIGGER trg_productos_updated_at
    BEFORE UPDATE ON productos
    FOR EACH ROW EXECUTE FUNCTION fn_update_updated_at();

CREATE TRIGGER trg_clientes_updated_at
    BEFORE UPDATE ON clientes
    FOR EACH ROW EXECUTE FUNCTION fn_update_updated_at();

CREATE TRIGGER trg_pedidos_updated_at
    BEFORE UPDATE ON pedidos
    FOR EACH ROW EXECUTE FUNCTION fn_update_updated_at();
