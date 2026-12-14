-- =====================================================================
-- Taller de Pintura y Desabolladura - Base de datos MySQL 8 / MariaDB (XAMPP)
-- Crea la base de datos tallerpintura, sus tablas y los datos iniciales.
-- =====================================================================

DROP DATABASE IF EXISTS tallerpintura;
CREATE DATABASE tallerpintura CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tallerpintura;

-- Catálogo de tipos de trabajo
CREATE TABLE tipo_trabajo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_trabajo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_trabajo_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados (el id indica el orden: 1 es el primero)
CREATE TABLE estado_trabajo (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_trabajo PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_trabajo_descripcion UNIQUE (descripcion)
);

-- Entidad relacionada: un cliente puede tener varios trabajos
CREATE TABLE cliente (
    rut              VARCHAR(10)  NOT NULL,
    nombre_completo  VARCHAR(80)  NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- Elemento principal: trabajo sobre un auto (la patente identifica el trabajo).
-- color, paneles                  -> Pintura y Ambos
-- garantia_extendida              -> solo Pintura
-- abolladuras                     -> Desabolladura y Ambos
-- tamano                          -> solo Desabolladura
CREATE TABLE trabajo (
    patente             VARCHAR(6)   NOT NULL,
    id_tipo             INT          NOT NULL,
    rut_cliente         VARCHAR(10)  NOT NULL,
    id_estado           INT          NOT NULL,
    marca               VARCHAR(40)  NOT NULL,
    modelo              VARCHAR(40)  NOT NULL,
    anio                INT          NOT NULL,
    color               VARCHAR(30)  NULL,
    paneles             INT          NULL,
    garantia_extendida  BOOLEAN      NULL,
    abolladuras         INT          NULL,
    tamano              VARCHAR(10)  NULL,
    CONSTRAINT pk_trabajo PRIMARY KEY (patente),
    CONSTRAINT fk_trabajo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_trabajo (id_tipo),
    CONSTRAINT fk_trabajo_estado FOREIGN KEY (id_estado) REFERENCES estado_trabajo (id_estado),
    CONSTRAINT fk_trabajo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_trabajo_anio CHECK (anio >= 1980),
    CONSTRAINT ck_trabajo_paneles CHECK (paneles IS NULL OR paneles BETWEEN 1 AND 12),
    CONSTRAINT ck_trabajo_abolladuras CHECK (abolladuras IS NULL OR abolladuras BETWEEN 1 AND 15)
);

-- Datos iniciales (catálogos)
INSERT INTO tipo_trabajo (id_tipo, descripcion) VALUES (1, 'Pintura');
INSERT INTO tipo_trabajo (id_tipo, descripcion) VALUES (2, 'Desabolladura');
INSERT INTO tipo_trabajo (id_tipo, descripcion) VALUES (3, 'Ambos');

INSERT INTO estado_trabajo (id_estado, descripcion) VALUES (1, 'Ingresado');
INSERT INTO estado_trabajo (id_estado, descripcion) VALUES (2, 'En proceso');
INSERT INTO estado_trabajo (id_estado, descripcion) VALUES (3, 'Listo');
INSERT INTO estado_trabajo (id_estado, descripcion) VALUES (4, 'Entregado');
