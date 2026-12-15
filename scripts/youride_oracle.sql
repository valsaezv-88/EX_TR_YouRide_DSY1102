:::::::::::::::::::::::::::::::::::::
-- Generación de Tablas YouRide
:::::::::::::::::::::::::::::::::::
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE medio_transporte';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE tipo_transporte';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE cliente';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

CREATE TABLE cliente (
    rut VARCHAR2(10) PRIMARY KEY,
    nombre VARCHAR2(50) NOT NULL
);

CREATE TABLE tipo_transporte (
    id_tipo NUMBER(2) PRIMARY KEY,
    descripcion VARCHAR2(30) NOT NULL UNIQUE
);

:::::::::::::::::::::::::::::::::::::::::::::
--Creación tabla de medio de transporte
::::::::::::::::::::::::::::::::::::::::::::
CREATE TABLE medio_transporte (
    codigo VARCHAR2(6) PRIMARY KEY,
    id_tipo NUMBER(2) NOT NULL,
    rut_cliente VARCHAR2(10) NOT NULL,
    condicion VARCHAR2(20) NOT NULL,
    precio_base NUMBER(12, 2) NOT NULL,
    garantia_meses NUMBER(2) NOT NULL,
    estado VARCHAR2(20) NOT NULL,
    modelo_bicicleta VARCHAR2(20) NULL,
    forro_recambio NUMBER(1) NULL,
    kit_seguridad NUMBER(1) NULL,
    botella_agua NUMBER(1) NULL,
    CONSTRAINT fk_transporte_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_transporte(id_tipo),
    CONSTRAINT fk_transporte_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

::::::::::::::::::::::::::::::::::::::::::::::::::::::
--Poblado de Tipo de transporte (Bicicleta - Scooter)
:::::::::::::::::::::::::::::::::::::::::::::::::::::

INSERT INTO tipo_transporte (id_tipo, descripcion) VALUES (1, 'Bicicleta');
INSERT INTO tipo_transporte (id_tipo, descripcion) VALUES (2, 'Scooter');

::::::::::::::::::::::::::::::::::::::::::::::::::::::
--Poblado del resto de tablas
:::::::::::::::::::::::::::::::::::::::::::::::::::::
INSERT INTO cliente (rut, nombre) VALUES ('12345678-9', 'Camila Rojas');
INSERT INTO cliente (rut, nombre) VALUES ('18765432-1', 'Matias Contreras');

INSERT INTO medio_transporte (
    codigo, id_tipo, rut_cliente, condicion, precio_base, garantia_meses, estado,
    modelo_bicicleta, forro_recambio, kit_seguridad, botella_agua
) VALUES ('YR0013', 1, '12345678-9', 'Eléctrico', 800000, 12, 'Reservada', 'Pro', 1, NULL, NULL);

INSERT INTO medio_transporte (
    codigo, id_tipo, rut_cliente, condicion, precio_base, garantia_meses, estado,
    modelo_bicicleta, forro_recambio, kit_seguridad, botella_agua
) VALUES ('YR0015', 2, '18765432-1', 'Tradicional', 600000, 6, 'Pagada', NULL, NULL, 1, 1);

COMMIT;
