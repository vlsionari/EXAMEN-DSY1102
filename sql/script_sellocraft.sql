DROP DATABASE IF EXISTS sellocraft_db;
CREATE DATABASE sellocraft_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE sellocraft_db;

CREATE TABLE comprador (
                           codigo_comprador VARCHAR(8) PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           correo VARCHAR(120) NOT NULL UNIQUE,
                           CONSTRAINT chk_codigo_comprador CHECK (codigo_comprador REGEXP '^ENT-[0-9]{4}$')
    ) ENGINE=InnoDB;

CREATE TABLE orden_sello (
                             codigo_orden VARCHAR(8) PRIMARY KEY,
                             descripcion VARCHAR(255) NOT NULL,
                             cantidad INT NOT NULL,
                             estado ENUM('Pendiente', 'En proceso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
                             tipo_sello ENUM('MANUAL', 'AUTOMATICO') NOT NULL,
                             codigo_comprador VARCHAR(8) NOT NULL,
                             CONSTRAINT chk_codigo_orden CHECK (codigo_orden REGEXP '^SEL-[0-9]{4}$'),
    CONSTRAINT chk_cantidad CHECK (cantidad BETWEEN 1 AND 100),
    CONSTRAINT fk_orden_comprador FOREIGN KEY (codigo_comprador)
        REFERENCES comprador(codigo_comprador)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE sello_manual (
                              codigo_orden VARCHAR(8) PRIMARY KEY,
                              cantidad_caracteres INT NOT NULL,
                              material ENUM('goma', 'polímero') NOT NULL,
                              CONSTRAINT chk_caracteres CHECK (cantidad_caracteres BETWEEN 1 AND 500),
                              CONSTRAINT fk_manual_orden FOREIGN KEY (codigo_orden)
                                  REFERENCES orden_sello(codigo_orden)
                                  ON UPDATE CASCADE
                                  ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE sello_automatico (
                                  codigo_orden VARCHAR(8) PRIMARY KEY,
                                  tamano ENUM('pequeño', 'grande') NOT NULL,
                                  tinta ENUM('negra', 'color') NOT NULL,
                                  CONSTRAINT fk_automatico_orden FOREIGN KEY (codigo_orden)
                                      REFERENCES orden_sello(codigo_orden)
                                      ON UPDATE CASCADE
                                      ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO comprador (codigo_comprador, nombre, correo) VALUES
                                                             ('ENT-0001', 'Estudio Jurídico Valdivia Ltda.', 'contacto@estudiovaldivia.cl'),
                                                             ('ENT-0002', 'Clínica Veterinaria Huellas', 'recepcion@vet-huellas.cl'),
                                                             ('ENT-0003', 'Librería y Papelería El Tintero', 'ventas@eltintero.cl');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0001', 'Timbre firma abogado titular', 2, 'Pendiente', 'MANUAL', 'ENT-0001');
INSERT INTO sello_manual (codigo_orden, cantidad_caracteres, material)
VALUES ('SEL-0001', 10, 'polímero');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0002', 'Timbre logotipo consulta médica', 3, 'En proceso', 'AUTOMATICO', 'ENT-0002');
INSERT INTO sello_automatico (codigo_orden, tamano, tinta)
VALUES ('SEL-0002', 'grande', 'color');

INSERT INTO orden_sello (codigo_orden, descripcion, cantidad, estado, tipo_sello, codigo_comprador)
VALUES ('SEL-0003', 'Timbre pagado y despachado', 5, 'Finalizada', 'MANUAL', 'ENT-0003');
INSERT INTO sello_manual (codigo_orden, cantidad_caracteres, material)
VALUES ('SEL-0003', 8, 'goma');