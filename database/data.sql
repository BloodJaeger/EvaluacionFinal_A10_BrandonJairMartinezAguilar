-- =====================================================================
-- Proyecto    : Sistema de Renta de Vehículos
-- Archivo     : data.sql (DML - datos semilla)
-- Motor       : PostgreSQL 17
-- Descripción : Datos de prueba para operar el sistema desde el primer
--               arranque: categorías, empleados, clientes, vehículos y
--               rentas (activa + históricas) coherentes entre sí.
-- Orden       : se ejecuta después de schema.sql
--
-- Credenciales de acceso de los empleados semilla:
--   Usuario: EMP001 / EMP002 / EMP003
--   Contraseña (texto plano): Empleado123*
--   (en la tabla se almacena el hash BCrypt correspondiente)
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Categorías de vehículos
-- ---------------------------------------------------------------------
INSERT INTO vehicle_category (code, name, description, base_daily_rate) VALUES
('ECONOMICO', 'Económico', 'Vehículos compactos de bajo consumo, ideales para la ciudad', 25.00),
('SEDAN',     'Sedán',     'Vehículos de cuatro puertas con mayor comodidad y espacio',  40.00),
('SUV',       'SUV',       'Vehículos utilitarios deportivos con mayor capacidad y altura', 65.00);

-- ---------------------------------------------------------------------
-- 2. Empleados (rol único EMPLOYEE)
--    password_hash = BCrypt de "Empleado123*" (verificado con la
--    librería bcrypt antes de generar este script).
-- ---------------------------------------------------------------------
INSERT INTO employee (employee_number, full_name, password_hash, birth_date, phone) VALUES
('EMP001', 'María Fernanda Torres Vega',
 '$2a$10$4NBRz.ZT4yHR9hHd4dZGuOr1DsPuDNxXhHqe9hX1CUgAFK2BV6vqa',
 DATE '1990-05-14', '0991112233'),
('EMP002', 'Luis Andrés Molina Castillo',
 '$2a$10$cHqdoeqVBXa8sjNKVDHIt.lfdF8UqA6X.pcAbABhy1H842Udg30xC',
 DATE '1987-11-02', '0982223344'),
('EMP003', 'Andrea Salazar Jiménez',
 '$2a$10$FnXnR0r0Tsp2tMKp0z2zae7v.G1k11vukt90OTbT40t6qu5jp2D/2',
 DATE '1995-02-27', '0973334455');

-- ---------------------------------------------------------------------
-- 3. Clientes
-- ---------------------------------------------------------------------
INSERT INTO client (full_name, address, birth_date, phone) VALUES
('Juan Carlos Pérez Morales',    'Av. Las Américas 123 y Calle Quito, Guayaquil',      DATE '1985-04-12', '0991234567'),
('María Gabriela Rodríguez León', 'Calle Bolívar 45-67, Cuenca',                        DATE '1992-09-23', '0987654321'),
('Carlos Andrés Mendoza Ruiz',   'Av. 6 de Diciembre N24-15, Quito',                    DATE '1978-01-30', '0976543210'),
('Ana Lucía Vargas Cordero',     'Ciudadela Los Almendros Mz 4 Villa 12, Guayaquil',   DATE '2000-11-05', '0965432109');

-- ---------------------------------------------------------------------
-- 4. Vehículos de la flotilla
--    Distribución de estados: 5 DISPONIBLE, 1 RENTADO, 2 MANTENIMIENTO
--    La categoría se resuelve por código con una subconsulta.
-- ---------------------------------------------------------------------
INSERT INTO vehicle (plate, model, characteristics, daily_rate, status, category_id) VALUES
('ABC-1234', 'Chevrolet Onix 2024',
 'Color blanco, transmisión automática, 5 pasajeros, aire acondicionado',
 28.00, 'DISPONIBLE', (SELECT id FROM vehicle_category WHERE code = 'ECONOMICO')),

('GHI-3456', 'Kia Picanto 2023',
 'Color rojo, transmisión mecánica, 4 pasajeros, aire acondicionado',
 25.00, 'DISPONIBLE', (SELECT id FROM vehicle_category WHERE code = 'ECONOMICO')),

('JKL-5678', 'Hyundai Grand i10 2023',
 'Color gris, transmisión mecánica, 5 pasajeros - en taller por cambio de pastillas de freno',
 27.00, 'MANTENIMIENTO', (SELECT id FROM vehicle_category WHERE code = 'ECONOMICO')),

('DEF-2345', 'Toyota Corolla 2024',
 'Color plateado, transmisión automática, 5 pasajeros, cámara de reversa',
 45.00, 'RENTADO', (SELECT id FROM vehicle_category WHERE code = 'SEDAN')),

('MNO-7890', 'Hyundai Elantra 2023',
 'Color negro, transmisión automática, 5 pasajeros, sensores de parqueo',
 42.00, 'DISPONIBLE', (SELECT id FROM vehicle_category WHERE code = 'SEDAN')),

('PQR-3456', 'Mazda 3 2024',
 'Color azul, transmisión automática, 5 pasajeros, pantalla táctil',
 44.00, 'DISPONIBLE', (SELECT id FROM vehicle_category WHERE code = 'SEDAN')),

('STU-4567', 'Toyota RAV4 2024',
 'Color azul oscuro, transmisión automática, 5 pasajeros, tracción 4x4',
 68.00, 'DISPONIBLE', (SELECT id FROM vehicle_category WHERE code = 'SUV')),

('VWX-6789', 'Hyundai Tucson 2023',
 'Color blanco, transmisión automática, 5 pasajeros - en taller por ruido en la suspensión delantera',
 65.00, 'MANTENIMIENTO', (SELECT id FROM vehicle_category WHERE code = 'SUV'));

-- ---------------------------------------------------------------------
-- 5. Rentas de ejemplo
--    a) Una renta ACTIVA  -> su vehículo (DEF-2345) está en estado RENTADO.
--    b) Dos rentas FINALIZADAS -> histórico para los reportes; la segunda
--       reportó falla mecánica, por eso su vehículo (VWX-6789) quedó en
--       MANTENIMIENTO.
--    Cálculo aplicado: total = max(fin_real - inicio, 1) * tarifa diaria.
-- ---------------------------------------------------------------------

-- a) Renta activa: Juan Carlos Pérez con el Toyota Corolla (45.00/día)
INSERT INTO rental (client_id, vehicle_id, employee_id, start_date, estimated_end_date,
                    daily_rate, status)
VALUES (
    (SELECT id FROM client  WHERE full_name = 'Juan Carlos Pérez Morales'),
    (SELECT id FROM vehicle WHERE plate = 'DEF-2345'),
    (SELECT id FROM employee WHERE employee_number = 'EMP001'),
    CURRENT_DATE - 2,
    CURRENT_DATE + 3,
    (SELECT daily_rate FROM vehicle WHERE plate = 'DEF-2345'),
    'ACTIVA'
);

-- b.1) Renta finalizada sin novedades: 5 días x 28.00 = 140.00
INSERT INTO rental (client_id, vehicle_id, employee_id, start_date, estimated_end_date,
                    actual_end_date, daily_rate, total_amount, status, reported_fault,
                    return_notes, created_at)
VALUES (
    (SELECT id FROM client  WHERE full_name = 'María Gabriela Rodríguez León'),
    (SELECT id FROM vehicle WHERE plate = 'ABC-1234'),
    (SELECT id FROM employee WHERE employee_number = 'EMP002'),
    CURRENT_DATE - 20,
    CURRENT_DATE - 15,
    CURRENT_DATE - 15,
    28.00,
    140.00,
    'FINALIZADA',
    FALSE,
    'Devolución sin novedades; el vehículo se entregó en las mismas condiciones.',
    (CURRENT_DATE - 20)::timestamptz
);

-- b.2) Renta finalizada con falla mecánica: 5 días x 65.00 = 325.00
INSERT INTO rental (client_id, vehicle_id, employee_id, start_date, estimated_end_date,
                    actual_end_date, daily_rate, total_amount, status, reported_fault,
                    return_notes, created_at)
VALUES (
    (SELECT id FROM client  WHERE full_name = 'Carlos Andrés Mendoza Ruiz'),
    (SELECT id FROM vehicle WHERE plate = 'VWX-6789'),
    (SELECT id FROM employee WHERE employee_number = 'EMP003'),
    CURRENT_DATE - 12,
    CURRENT_DATE - 8,
    CURRENT_DATE - 7,
    65.00,
    325.00,
    'FINALIZADA',
    TRUE,
    'Se reportó ruido en la suspensión delantera; el vehículo pasó a mantenimiento.',
    (CURRENT_DATE - 12)::timestamptz
);

-- ---------------------------------------------------------------------
-- 6. Consultas de verificación (ejecutar manualmente si se desea)
-- ---------------------------------------------------------------------
-- SELECT code, name, base_daily_rate FROM vehicle_category ORDER BY id;
-- SELECT employee_number, full_name FROM employee ORDER BY id;
-- SELECT plate, model, status FROM vehicle ORDER BY id;
-- SELECT r.id, c.full_name AS cliente, v.plate AS placa, r.status,
--        r.start_date, r.estimated_end_date, r.actual_end_date, r.total_amount
--   FROM rental r
--   JOIN client  c ON c.id = r.client_id
--   JOIN vehicle v ON v.id = r.vehicle_id
--  ORDER BY r.id;
