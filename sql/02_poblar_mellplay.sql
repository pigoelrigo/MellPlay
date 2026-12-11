SET NAMES utf8mb4;
USE mellplay_db;
-- Datos ficticios de ejemplo.
INSERT INTO cliente (rut, nombre_completo, telefono, correo, direccion)
SELECT '12345678-5', 'Ana González', '912345678',
       'ana@example.com', 'Calle Ficticia 123'
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE rut = '12345678-5');

INSERT INTO cliente (rut, nombre_completo, telefono, correo, direccion)
SELECT '98765432-1', 'Pedro Muñoz', '987654321',
       'pedro@example.com', 'Pasaje Ficticio 456'
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE rut = '98765432-1');

-- Las tres órdenes de ejemplo se insertan únicamente si su código no existe.
INSERT INTO equipo
(codigo_orden, id_cliente, tipo_equipo, fecha_ingreso, marca, modelo,
 descripcion_falla, tarifa_base, estado)
SELECT 'OT-00127', c.id_cliente, 'CONSOLA', CURRENT_DATE - INTERVAL 3 DAY,
       'Sony', 'PlayStation 5', 'No enciende al presionar el botón', 45000, 'INGRESADO'
FROM cliente c
WHERE c.rut = '12345678-5'
  AND NOT EXISTS (SELECT 1 FROM equipo WHERE codigo_orden = 'OT-00127');

INSERT INTO equipo
(codigo_orden, id_cliente, tipo_equipo, fecha_ingreso, marca, modelo,
 descripcion_falla, tarifa_base, estado)
SELECT 'OT-00128', c.id_cliente, 'COMPUTADOR', CURRENT_DATE - INTERVAL 2 DAY,
       'Lenovo', 'ThinkPad E14', 'Reemplazo de teclado y mantenimiento', 60000, 'INGRESADO'
FROM cliente c
WHERE c.rut = '98765432-1'
  AND NOT EXISTS (SELECT 1 FROM equipo WHERE codigo_orden = 'OT-00128');

INSERT INTO equipo
(codigo_orden, id_cliente, tipo_equipo, fecha_ingreso, marca, modelo,
 descripcion_falla, tarifa_base, estado)
SELECT 'OT-00129', c.id_cliente, 'CONSOLA', CURRENT_DATE - INTERVAL 1 DAY,
       'Nintendo', 'Switch', 'Problema de carga de batería', 35000, 'INGRESADO'
FROM cliente c
WHERE c.rut = '12345678-5'
  AND NOT EXISTS (SELECT 1 FROM equipo WHERE codigo_orden = 'OT-00129');

INSERT INTO consola_videojuegos (id_equipo, plataforma, cantidad_controles)
SELECT e.id_equipo, 'PLAYSTATION', 2
FROM equipo e
WHERE e.codigo_orden = 'OT-00127'
  AND NOT EXISTS (SELECT 1 FROM consola_videojuegos c WHERE c.id_equipo = e.id_equipo);

INSERT INTO computador (id_equipo, tipo, gb_respaldar)
SELECT e.id_equipo, 'NOTEBOOK', 250
FROM equipo e
WHERE e.codigo_orden = 'OT-00128'
  AND NOT EXISTS (SELECT 1 FROM computador c WHERE c.id_equipo = e.id_equipo);

INSERT INTO consola_videojuegos (id_equipo, plataforma, cantidad_controles)
SELECT e.id_equipo, 'NINTENDO', 1
FROM equipo e
WHERE e.codigo_orden = 'OT-00129'
  AND NOT EXISTS (SELECT 1 FROM consola_videojuegos c WHERE c.id_equipo = e.id_equipo);

-- Estado inicial registrado en el historial.
INSERT INTO historial_estado (id_equipo, estado_anterior, estado_nuevo, observacion)
SELECT e.id_equipo, NULL, 'INGRESADO', 'Ingreso inicial de la orden'
FROM equipo e
WHERE e.codigo_orden IN ('OT-00127', 'OT-00128', 'OT-00129')
  AND NOT EXISTS (
      SELECT 1 FROM historial_estado h
      WHERE h.id_equipo = e.id_equipo AND h.estado_anterior IS NULL
  );
