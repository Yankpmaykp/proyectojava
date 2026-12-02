-- =====================================================================
--  Producto 4 - Sistema de gestión de una cadena de hoteles
--  Esquema relacional MySQL: tablas, claves y restricciones.
--
--  A diferencia del Producto 3 NO hay procedimientos almacenados: la lógica
--  de negocio (disponibilidad, estados de la reserva...) vive en la capa de
--  modelo Java y la persistencia la hace el ORM (JPA/Hibernate), que mapea
--  cada tabla con una entidad (hoteles.modelo.*).
--
--  Ejecución:  mysql -u root -p < sql/01_schema.sql   (es re-ejecutable)
-- =====================================================================

DROP DATABASE IF EXISTS hoteles;
CREATE DATABASE hoteles CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE hoteles;

-- Usuario de la aplicación con los mínimos privilegios necesarios
-- (la aplicación no necesita ser root).
CREATE USER IF NOT EXISTS 'hoteles_app'@'localhost' IDENTIFIED BY 'hoteles_app_2026';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON hoteles.* TO 'hoteles_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE, CREATE, DROP, ALTER, INDEX, REFERENCES, CREATE ROUTINE, ALTER ROUTINE ON hoteles_test.* TO 'hoteles_app'@'localhost';  -- solo para las pruebas JUnit

-- ---------------------------------------------------------------------
--  TABLAS
-- ---------------------------------------------------------------------

-- Catálogo de categorías: la capacidad máxima vive en la BD y no solo en el enum Java.
CREATE TABLE categoria_habitacion (
    nombre           VARCHAR(20) NOT NULL,
    capacidad_maxima TINYINT UNSIGNED NOT NULL,
    CONSTRAINT pk_categoria PRIMARY KEY (nombre),
    CONSTRAINT ck_categoria_capacidad CHECK (capacidad_maxima BETWEEN 1 AND 10)
) ENGINE = InnoDB;

INSERT INTO categoria_habitacion (nombre, capacidad_maxima) VALUES
    ('INDIVIDUAL', 1), ('DOBLE', 2), ('TRIPLE', 3), ('SUITE', 4);

CREATE TABLE hotel (
    id_hotel   INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(100) NOT NULL,
    direccion  VARCHAR(150) NULL,
    ciudad     VARCHAR(80)  NOT NULL,
    telefono   VARCHAR(20)  NULL,
    email      VARCHAR(100) NULL,
    estrellas  TINYINT UNSIGNED NOT NULL,
    CONSTRAINT pk_hotel PRIMARY KEY (id_hotel),
    CONSTRAINT ck_hotel_estrellas CHECK (estrellas BETWEEN 1 AND 5),
    INDEX idx_hotel_ciudad (ciudad)
) ENGINE = InnoDB;

CREATE TABLE habitacion (
    id_habitacion INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_hotel      INT UNSIGNED NOT NULL,
    numero        VARCHAR(10)  NOT NULL,
    planta        SMALLINT     NOT NULL,
    categoria     VARCHAR(20)  NOT NULL,
    precio_noche  DECIMAL(8,2) NOT NULL,
    en_servicio   BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_habitacion PRIMARY KEY (id_habitacion),
    CONSTRAINT uq_habitacion_numero UNIQUE (id_hotel, numero),
    CONSTRAINT fk_habitacion_hotel FOREIGN KEY (id_hotel) REFERENCES hotel (id_hotel)
        ON DELETE CASCADE ON UPDATE CASCADE,                      -- composición Hotel ◆ Habitacion
    CONSTRAINT fk_habitacion_categoria FOREIGN KEY (categoria) REFERENCES categoria_habitacion (nombre)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_habitacion_precio CHECK (precio_noche > 0)
) ENGINE = InnoDB;

-- Persona es abstracta: se mapea una tabla por clase concreta (cliente, empleado).
CREATE TABLE cliente (
    id_cliente     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    dni            VARCHAR(15)  NOT NULL,
    nombre         VARCHAR(60)  NOT NULL,
    apellidos      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL,
    telefono       VARCHAR(20)  NULL,
    direccion      VARCHAR(150) NULL,
    fecha_registro DATE         NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uq_cliente_dni UNIQUE (dni),
    INDEX idx_cliente_nombre (apellidos, nombre)
) ENGINE = InnoDB;

CREATE TABLE empleado (
    id_empleado INT UNSIGNED NOT NULL AUTO_INCREMENT,
    dni         VARCHAR(15)  NOT NULL,
    nombre      VARCHAR(60)  NOT NULL,
    apellidos   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL,
    telefono    VARCHAR(20)  NULL,
    usuario     VARCHAR(30)  NOT NULL,
    rol         ENUM ('RECEPCIONISTA', 'ADMINISTRADOR') NOT NULL,
    id_hotel    INT UNSIGNED NULL,
    CONSTRAINT pk_empleado PRIMARY KEY (id_empleado),
    CONSTRAINT uq_empleado_dni UNIQUE (dni),
    CONSTRAINT uq_empleado_usuario UNIQUE (usuario),
    CONSTRAINT fk_empleado_hotel FOREIGN KEY (id_hotel) REFERENCES hotel (id_hotel)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB;

CREATE TABLE reserva (
    id_reserva     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_cliente     INT UNSIGNED NOT NULL,
    id_hotel       INT UNSIGNED NOT NULL,
    fecha_entrada  DATE         NOT NULL,
    fecha_salida   DATE         NOT NULL,
    num_personas   TINYINT UNSIGNED NOT NULL,
    estado         ENUM ('PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_reserva PRIMARY KEY (id_reserva),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente)
        ON DELETE RESTRICT ON UPDATE CASCADE,           -- no se borra un cliente con reservas
    CONSTRAINT fk_reserva_hotel FOREIGN KEY (id_hotel) REFERENCES hotel (id_hotel)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_reserva_fechas CHECK (fecha_salida > fecha_entrada),
    CONSTRAINT ck_reserva_personas CHECK (num_personas > 0),
    INDEX idx_reserva_fechas (id_hotel, fecha_entrada, fecha_salida),
    INDEX idx_reserva_cliente (id_cliente)
) ENGINE = InnoDB;

-- Reserva ◆ 1..* LineaReserva. El precio de la noche queda congelado en la línea.
CREATE TABLE linea_reserva (
    id_reserva    INT UNSIGNED NOT NULL,
    id_habitacion INT UNSIGNED NOT NULL,
    precio_noche  DECIMAL(8,2) NOT NULL,
    CONSTRAINT pk_linea_reserva PRIMARY KEY (id_reserva, id_habitacion),
    CONSTRAINT fk_linea_reserva FOREIGN KEY (id_reserva) REFERENCES reserva (id_reserva)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_linea_habitacion FOREIGN KEY (id_habitacion) REFERENCES habitacion (id_habitacion)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_linea_precio CHECK (precio_noche > 0),
    INDEX idx_linea_habitacion (id_habitacion)
) ENGINE = InnoDB;
