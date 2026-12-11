-- Base de datos MellPlay
-- MySQL 8.x
-- Este script se ejecuta automáticamente al crear por primera vez el volumen Docker.

CREATE DATABASE IF NOT EXISTS mellplay_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE mellplay_db;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente BIGINT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(10) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS equipo (
    id_equipo BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_orden CHAR(8) NOT NULL,
    id_cliente BIGINT NOT NULL,
    tipo_equipo ENUM('CONSOLA', 'COMPUTADOR') NOT NULL,
    fecha_ingreso DATE NOT NULL,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    descripcion_falla VARCHAR(500) NOT NULL,
    tarifa_base DECIMAL(12,2) NOT NULL,
    estado ENUM(
        'INGRESADO',
        'EN_DIAGNOSTICO',
        'EN_REPARACION',
        'LISTO_PARA_RETIRO',
        'ENTREGADO'
    ) NOT NULL DEFAULT 'INGRESADO',
    CONSTRAINT uk_equipo_codigo_orden UNIQUE (codigo_orden),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente(id_cliente),
    CONSTRAINT ck_equipo_codigo CHECK (codigo_orden REGEXP '^OT-[0-9]{5}$'),
    CONSTRAINT ck_equipo_tarifa CHECK (tarifa_base BETWEEN 15000 AND 200000),
    INDEX idx_equipo_cliente (id_cliente),
    INDEX idx_equipo_estado (estado)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS consola_videojuegos (
    id_equipo BIGINT PRIMARY KEY,
    plataforma ENUM('PLAYSTATION', 'XBOX', 'NINTENDO', 'RETRO') NOT NULL,
    cantidad_controles TINYINT UNSIGNED NOT NULL,
    CONSTRAINT fk_consola_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipo(id_equipo) ON DELETE CASCADE,
    CONSTRAINT ck_consola_controles CHECK (cantidad_controles BETWEEN 0 AND 4)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS computador (
    id_equipo BIGINT PRIMARY KEY,
    tipo ENUM('NOTEBOOK', 'ESCRITORIO', 'ALL_IN_ONE') NOT NULL,
    gb_respaldar SMALLINT UNSIGNED NOT NULL,
    CONSTRAINT fk_computador_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipo(id_equipo) ON DELETE CASCADE,
    CONSTRAINT ck_computador_gb CHECK (gb_respaldar BETWEEN 0 AND 2000)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS historial_estado (
    id_historial BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_equipo BIGINT NOT NULL,
    estado_anterior ENUM(
        'INGRESADO',
        'EN_DIAGNOSTICO',
        'EN_REPARACION',
        'LISTO_PARA_RETIRO',
        'ENTREGADO'
    ) NULL,
    estado_nuevo ENUM(
        'INGRESADO',
        'EN_DIAGNOSTICO',
        'EN_REPARACION',
        'LISTO_PARA_RETIRO',
        'ENTREGADO'
    ) NOT NULL,
    fecha_cambio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion VARCHAR(250),
    CONSTRAINT fk_historial_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipo(id_equipo) ON DELETE CASCADE,
    INDEX idx_historial_equipo_fecha (id_equipo, fecha_cambio)
) ENGINE=InnoDB;

