-- ============================================================
-- V3__seed_more_productos.sql
-- Más productos de prueba para mejorar la visualización del frontend
-- ============================================================

INSERT INTO productos (id, nombre, descripcion, codigo_barras, categoria,
    precio, stock_actual, stock_minimo, fecha_vencimiento,
    laboratorio, principio_activo, requiere_receta, activo, proveedor_id)
VALUES
    ('b0000000-0000-0000-0000-000000000005',
     'Loratadina 10mg x 10 tabs', 'Antihistamínico para alergias', '7751234560005',
     'MEDICAMENTO_GENERICO', 9.90, 120, 15, '2027-03-31',
     'Laboratorios Lima', 'Loratadina', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000006',
     'Omeprazol 20mg x 14 caps', 'Protector gástrico', '7751234560006',
     'MEDICAMENTO_GENERICO', 14.50, 90, 12, '2027-01-15',
     'Laboratorios Lima', 'Omeprazol', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000007',
     'Acetaminofén pediátrico 160mg/5ml', 'Jarabe para fiebre y dolor', '7751234560007',
     'MEDICAMENTO_GENERICO', 18.90, 55, 10, '2026-11-30',
     'Laboratorios Lima', 'Paracetamol', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000008',
     'Suero fisiológico 0.9% 500ml', 'Solución salina estéril', '7751234560008',
     'PRIMEROS_AUXILIOS', 7.50, 70, 10, '2028-02-28',
     'Farma Peru', 'Cloruro de sodio', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000009',
     'Termómetro digital', 'Medición rápida de temperatura', '7751234560009',
     'PRIMEROS_AUXILIOS', 19.90, 40, 8, NULL,
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000010',
     'Alcohol en gel 250ml', 'Higiene de manos con rápida evaporación', '7751234560010',
     'CUIDADO_PERSONAL', 9.90, 60, 10, '2028-12-31',
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000011',
     'Shampoo anticaspa 250ml', 'Control de caspa y picazón', '7751234560011',
     'CUIDADO_PERSONAL', 24.90, 35, 8, '2028-08-31',
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000012',
     'Crema hidratante 200ml', 'Hidratación para piel seca', '7751234560012',
     'CUIDADO_PERSONAL', 32.50, 18, 10, '2027-09-30',
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000013',
     'Vitamina D3 2000 UI x 30 caps', 'Suplemento para sistema óseo', '7751234560013',
     'SUPLEMENTO_VITAMINA', 29.90, 80, 10, '2027-12-31',
     'Laboratorios Lima', 'Colecalciferol', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000014',
     'Complejo B x 30 tabs', 'Suplemento del complejo B', '7751234560014',
     'SUPLEMENTO_VITAMINA', 21.00, 65, 10, '2027-07-31',
     'Laboratorios Lima', 'Vitaminas B', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000015',
     'Zinc 20mg x 30 tabs', 'Suplemento mineral', '7751234560015',
     'SUPLEMENTO_VITAMINA', 19.90, 22, 10, '2027-05-31',
     'Laboratorios Lima', 'Zinc', FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000016',
     'Pañales talla M (pack)', 'Pañales para bebé', '7751234560016',
     'BEBE', 39.90, 45, 10, NULL,
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000017',
     'Toallitas húmedas bebé', 'Toallitas suaves para bebé', '7751234560017',
     'BEBE', 14.90, 80, 10, NULL,
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000018',
     'Crema para rozaduras bebé 100g', 'Protección y alivio', '7751234560018',
     'BEBE', 22.90, 12, 10, '2027-10-31',
     'Farma Peru', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000002'),

    ('b0000000-0000-0000-0000-000000000019',
     'Mascarillas KN95 (pack x 5)', 'Protección respiratoria', '7751234560019',
     'PRIMEROS_AUXILIOS', 16.90, 25, 10, NULL,
     'Laboratorios Lima', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001'),

    ('b0000000-0000-0000-0000-000000000020',
     'Guantes de nitrilo (pack)', 'Guantes desechables', '7751234560020',
     'PRIMEROS_AUXILIOS', 13.50, 14, 10, NULL,
     'Laboratorios Lima', NULL, FALSE, TRUE,
     'a0000000-0000-0000-0000-000000000001')
ON CONFLICT DO NOTHING;

