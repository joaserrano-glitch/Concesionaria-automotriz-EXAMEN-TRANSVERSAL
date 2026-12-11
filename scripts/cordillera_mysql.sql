-- =====================================================================
-- Cordillera Motors (concesionario) - Base de datos (MySQL 8 / MariaDB 10.5 o superior)
-- Crea la base de datos cordillera_motors, sus tablas y los datos iniciales.
-- Ejecuta el script completo.
-- =====================================================================

DROP DATABASE IF EXISTS cordillera_motors;
CREATE DATABASE cordillera_motors CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE cordillera_motors;

-- Catálogo de tipos de vehículo
CREATE TABLE tipo_vehiculo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_vehiculo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_vehiculo_descripcion UNIQUE (descripcion)
);

-- Clientes
CREATE TABLE cliente (
    rut              VARCHAR(12)  NOT NULL,
    nombre_completo  VARCHAR(120) NOT NULL,
    telefono         VARCHAR(9)   NOT NULL,
    correo           VARCHAR(120) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Vehículos en venta.
-- carroceria, transmision                -> solo Automóvil
-- traccion, corridas_asientos            -> solo SUV
-- tipo_cabina, capacidad_carga           -> solo Camioneta
-- Un vehículo tiene a lo sumo un cliente (rut_cliente); un cliente puede tener varios vehículos.
-- Disponible = sin cliente; Reservado / En facturación / Entregado = con cliente.
CREATE TABLE vehiculo (
    id                 INT            NOT NULL AUTO_INCREMENT,
    id_tipo            INT            NOT NULL,
    codigo             VARCHAR(8)     NOT NULL,
    marca              VARCHAR(50)    NOT NULL,
    modelo             VARCHAR(50)    NOT NULL,
    anio               INT            NOT NULL,
    kilometraje        INT            NOT NULL,
    precio_base        DECIMAL(12,2)  NOT NULL,
    estado             VARCHAR(20)    NOT NULL DEFAULT 'DISPONIBLE',
    rut_cliente        VARCHAR(12)    NULL,
    carroceria         VARCHAR(20)    NULL,
    transmision        VARCHAR(20)    NULL,
    traccion           VARCHAR(10)    NULL,
    corridas_asientos  INT            NULL,
    tipo_cabina        VARCHAR(10)    NULL,
    capacidad_carga    INT            NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (id),
    CONSTRAINT uq_vehiculo_codigo UNIQUE (codigo),
    CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo (id_tipo),
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_vehiculo_codigo CHECK (codigo COLLATE utf8mb4_bin REGEXP '^(AUT|SUV|CAM)-[0-9]{4}$'),
    CONSTRAINT ck_vehiculo_anio CHECK (anio >= 2015),
    CONSTRAINT ck_vehiculo_kilometraje CHECK (kilometraje >= 0),
    CONSTRAINT ck_vehiculo_precio_base CHECK (precio_base BETWEEN 5000000 AND 120000000),
    CONSTRAINT ck_vehiculo_estado CHECK (estado IN ('DISPONIBLE', 'RESERVADO', 'EN_FACTURACION', 'ENTREGADO')),
    CONSTRAINT ck_vehiculo_estado_cliente CHECK (
        (estado = 'DISPONIBLE' AND rut_cliente IS NULL)
        OR (estado <> 'DISPONIBLE' AND rut_cliente IS NOT NULL)),
    CONSTRAINT ck_vehiculo_carroceria CHECK (carroceria IN ('SEDAN', 'HATCHBACK', 'COUPE')),
    CONSTRAINT ck_vehiculo_transmision CHECK (transmision IN ('MANUAL', 'AUTOMATICA')),
    CONSTRAINT ck_vehiculo_traccion CHECK (traccion IN ('4X2', '4X4', 'AWD')),
    CONSTRAINT ck_vehiculo_corridas CHECK (corridas_asientos BETWEEN 2 AND 3),
    CONSTRAINT ck_vehiculo_cabina CHECK (tipo_cabina IN ('SIMPLE', 'DOBLE')),
    CONSTRAINT ck_vehiculo_carga CHECK (capacidad_carga BETWEEN 500 AND 1500)
);

-- Datos iniciales
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (1, 'Automóvil');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (2, 'SUV');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (3, 'Camioneta');
