CREATE DATABASE IF NOT EXISTS youride_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE youride_db;

DROP TABLE IF EXISTS medio_transporte;
DROP TABLE IF EXISTS tipo_transporte;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    rut VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
);

CREATE TABLE tipo_transporte (
    id_tipo INT PRIMARY KEY,
    descripcion VARCHAR(30) NOT NULL UNIQUE
);

INSERT INTO tipo_transporte (id_tipo, descripcion) VALUES
(1, 'Bicicleta'),
(2, 'Scooter');

CREATE TABLE medio_transporte (
    codigo VARCHAR(6) PRIMARY KEY,
    id_tipo INT NOT NULL,
    rut_cliente VARCHAR(10) NOT NULL,
    condicion VARCHAR(20) NOT NULL,
    precio_base DOUBLE NOT NULL,
    garantia_meses INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    modelo_bicicleta VARCHAR(20) NULL,
    forro_recambio TINYINT(1) NULL,
    kit_seguridad TINYINT(1) NULL,
    botella_agua TINYINT(1) NULL,
    CONSTRAINT fk_transporte_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_transporte(id_tipo),
    CONSTRAINT fk_transporte_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

INSERT INTO cliente (rut, nombre) VALUES
('12345678-9', 'Camila Rojas'),
('18765432-1', 'Matias Contreras');

INSERT INTO medio_transporte (
    codigo, id_tipo, rut_cliente, condicion, precio_base, garantia_meses, estado,
    modelo_bicicleta, forro_recambio, kit_seguridad, botella_agua
) VALUES
('YR0013', 1, '12345678-9', 'Eléctrico', 800000, 12, 'Reservada', 'Pro', 1, NULL, NULL),
('YR0015', 2, '18765432-1', 'Tradicional', 600000, 6, 'Pagada', NULL, NULL, 1, 1);
