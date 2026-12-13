SET NAMES utf8mb4;

DROP DATABASE IF EXISTS bruma_austral_db;
CREATE DATABASE bruma_austral_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE bruma_austral_db;

CREATE TABLE cliente (
    rut VARCHAR(10) NOT NULL,
    nombre_completo VARCHAR(80) NOT NULL,
    telefono CHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
) ENGINE=InnoDB;

CREATE TABLE pedido (
    codigo CHAR(8) NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    variedad VARCHAR(60) NOT NULL,
    origen VARCHAR(20) NOT NULL,
    intensidad INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Recibido',
    rut_cliente VARCHAR(10) NOT NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (codigo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_pedido_tipo CHECK ( tipo IN ('Grano', 'Molido', 'Cápsulas') ),
    CONSTRAINT ck_pedido_origen CHECK ( origen IN ('Colombia', 'Brasil', 'Etiopía', 'Perú', 'Guatemala')),
    CONSTRAINT ck_pedido_intensidad CHECK ( intensidad BETWEEN 1 AND 10),
    CONSTRAINT ck_pedido_estado CHECK ( estado IN ('Recibido', 'En preparación', 'Listo', 'Entregado') )
) ENGINE=InnoDB;

CREATE TABLE pedido_grano (
    codigo CHAR(8) NOT NULL,
    gramos INT NOT NULL,
    tueste VARCHAR(10) NOT NULL,
    CONSTRAINT pk_pedido_grano PRIMARY KEY (codigo),
    CONSTRAINT fk_grano_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_grano_gramos CHECK ( gramos BETWEEN 250 AND 5000),
    CONSTRAINT ck_grano_tueste CHECK ( tueste IN ('Claro', 'Medio', 'Oscuro') )
) ENGINE=InnoDB;

CREATE TABLE pedido_molido (
    codigo CHAR(8) NOT NULL,
    bolsas INT NOT NULL,
    molienda VARCHAR(20) NOT NULL,
    CONSTRAINT pk_pedido_molido PRIMARY KEY (codigo),
    CONSTRAINT fk_molido_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_molido_bolsas CHECK ( bolsas BETWEEN 1 AND 20),
    CONSTRAINT ck_molido_molienda CHECK ( molienda IN ('Espresso', 'Filtrado', 'Prensa francesa', 'Moka') )
) ENGINE=InnoDB;

CREATE TABLE pedido_capsulas (
    codigo CHAR(8) NOT NULL,
    cajas INT NOT NULL,
    compatibilidad VARCHAR(20) NOT NULL,
    CONSTRAINT pk_pedido_capsulas PRIMARY KEY (codigo),
    CONSTRAINT fk_capsulas_pedido FOREIGN KEY (codigo) REFERENCES pedido (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_capsulas_cajas CHECK ( cajas BETWEEN 1 AND 15),
    CONSTRAINT ck_capsulas_compat CHECK ( compatibilidad IN ('Nespresso', 'Dolce Gusto', 'Compostable Pro') )
) ENGINE=InnoDB;

INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES ('11111111-1', 'Valentina Rojas Fuentes', '911111111', 'valentina.rojas@correo.cl'),
                                                                    ('22222222-2', 'Matías Pizarro Lagos',    '922222222', 'matias.pizarro@correo.cl'),
                                                                    ('33333333-3', 'Camila Herrera Soto',     '933333333', 'camila.herrera@correo.cl');

INSERT INTO pedido (codigo, tipo, variedad, origen, intensidad, estado, rut_cliente) VALUES ('CAF-1001', 'Grano',    'Geisha Lavado',     'Etiopía',   7, 'Recibido',       '11111111-1'),
                                                                                            ('CAF-1002', 'Molido',   'Bourbon Amarillo',  'Brasil',    6, 'En preparación', '11111111-1'),
                                                                                            ('CAF-1003', 'Cápsulas', 'Caturra Andino',    'Colombia',  8, 'Listo',          '11111111-1'),
                                                                                            ('CAF-2001', 'Grano',    'Typica de Altura',  'Perú',      5, 'Entregado',      '22222222-2'),
                                                                                            ('CAF-2002', 'Cápsulas', 'Pacamara Volcánico','Guatemala', 9, 'Recibido',       '22222222-2'),
                                                                                            ('CAF-3001', 'Molido',   'Castillo Suave',    'Colombia',  4, 'Recibido',       '33333333-3');
INSERT INTO pedido_grano (codigo, gramos, tueste) VALUES ('CAF-1001', 500,  'Oscuro'),
                                                         ('CAF-2001', 1000, 'Medio');

INSERT INTO pedido_molido (codigo, bolsas, molienda) VALUES ('CAF-1002', 2, 'Espresso'),
                                                            ('CAF-3001', 4, 'Prensa francesa');

INSERT INTO pedido_capsulas (codigo, cajas, compatibilidad) VALUES ('CAF-1003', 3, 'Dolce Gusto'),
                                                                   ('CAF-2002', 2, 'Compostable Pro');