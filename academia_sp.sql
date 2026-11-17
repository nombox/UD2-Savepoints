-- =====================================================================
-- UD2 · Ejercicios guiados de Savepoints
-- Base de datos: academia_sp (MySQL 8)
-- Ejecuta este script ANTES DE CADA EJERCICIO para partir siempre
-- del mismo estado inicial.
-- =====================================================================

DROP DATABASE IF EXISTS academia_sp;
CREATE DATABASE academia_sp CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE academia_sp;

-- ---------------------------------------------------------------------
-- Tablas
-- ---------------------------------------------------------------------
CREATE TABLE alumno (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    dni     CHAR(9)      NOT NULL UNIQUE,
    nombre  VARCHAR(80)  NOT NULL,
    email   VARCHAR(100) NOT NULL UNIQUE,
    saldo   DECIMAL(8,2) NOT NULL DEFAULT 0,      -- monedero del alumno
    CONSTRAINT ck_alumno_saldo CHECK (saldo >= 0)
);

CREATE TABLE curso (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(80)  NOT NULL,
    precio         DECIMAL(8,2) NOT NULL,
    plazas_libres  INT          NOT NULL,
    CONSTRAINT ck_curso_plazas CHECK (plazas_libres >= 0)
);

CREATE TABLE matricula (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno  INT  NOT NULL,
    id_curso   INT  NOT NULL,
    fecha      DATE NOT NULL,
    estado     ENUM('PENDIENTE_PAGO', 'PAGADA') NOT NULL DEFAULT 'PENDIENTE_PAGO',
    CONSTRAINT uq_matricula UNIQUE (id_alumno, id_curso),  -- no se repite alumno+curso
    CONSTRAINT fk_matricula_alumno FOREIGN KEY (id_alumno) REFERENCES alumno(id),
    CONSTRAINT fk_matricula_curso  FOREIGN KEY (id_curso)  REFERENCES curso(id)
);

CREATE TABLE pago (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_matricula  INT          NOT NULL,
    importe       DECIMAL(8,2) NOT NULL,
    fecha         DATE         NOT NULL,
    CONSTRAINT fk_pago_matricula FOREIGN KEY (id_matricula) REFERENCES matricula(id)
);

CREATE TABLE material (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    descripcion  VARCHAR(80) NOT NULL,
    stock        INT         NOT NULL,
    CONSTRAINT ck_material_stock CHECK (stock >= 0)
);

CREATE TABLE entrega_material (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_matricula  INT  NOT NULL,
    id_material   INT  NOT NULL,
    fecha         DATE NOT NULL,
    CONSTRAINT fk_entrega_matricula FOREIGN KEY (id_matricula) REFERENCES matricula(id),
    CONSTRAINT fk_entrega_material  FOREIGN KEY (id_material)  REFERENCES material(id)
);

CREATE TABLE solicitud (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno        INT  NOT NULL,
    id_curso         INT  NOT NULL,
    fecha_solicitud  DATE NOT NULL,
    estado           ENUM('PENDIENTE', 'ACEPTADA', 'RECHAZADA') NOT NULL DEFAULT 'PENDIENTE',
    motivo           VARCHAR(150) NULL,   -- solo se rellena si se rechaza
    CONSTRAINT fk_solicitud_alumno FOREIGN KEY (id_alumno) REFERENCES alumno(id),
    CONSTRAINT fk_solicitud_curso  FOREIGN KEY (id_curso)  REFERENCES curso(id)
);

-- ---------------------------------------------------------------------
-- Datos iniciales
-- ---------------------------------------------------------------------
INSERT INTO alumno (dni, nombre, email, saldo) VALUES
    ('11111111A', 'Ana López',    'ana@academia.gal',    200.00),
    ('22222222B', 'Brais Otero',  'brais@academia.gal',   50.00),
    ('33333333C', 'Carla Rey',    'carla@academia.gal',    0.00),
    ('44444444D', 'Diego Souto',  'diego@academia.gal',  300.00);

INSERT INTO curso (nombre, precio, plazas_libres) VALUES
    ('Java básico',        120.00, 2),
    ('SQL desde cero',      90.00, 0),   -- curso LLENO
    ('Git y GitHub',        60.00, 5),
    ('Python para datos',  150.00, 1);   -- queda UNA plaza

-- Ana ya está matriculada (y ha pagado) en Git y GitHub
INSERT INTO matricula (id_alumno, id_curso, fecha, estado) VALUES
    (1, 3, '2026-10-01', 'PAGADA');
INSERT INTO pago (id_matricula, importe, fecha) VALUES
    (1, 60.00, '2026-10-01');

INSERT INTO material (descripcion, stock) VALUES
    ('Kit de bienvenida', 1);            -- solo queda UNO

-- Solicitudes pendientes (Ejercicio 2)
INSERT INTO solicitud (id_alumno, id_curso, fecha_solicitud) VALUES
    (2, 1, '2026-11-02'),   -- Brais -> Java básico
    (3, 2, '2026-11-03'),   -- Carla -> SQL desde cero (lleno)
    (1, 3, '2026-11-04'),   -- Ana   -> Git y GitHub (ya matriculada)
    (4, 4, '2026-11-05'),   -- Diego -> Python para datos (última plaza)
    (3, 4, '2026-11-06'),   -- Carla -> Python para datos
    (4, 1, '2026-11-07');   -- Diego -> Java básico

-- ---------------------------------------------------------------------
-- Consultas útiles para comprobar el resultado de cada ejercicio
-- ---------------------------------------------------------------------
-- SELECT * FROM alumno;
-- SELECT * FROM curso;
-- SELECT * FROM matricula;
-- SELECT * FROM pago;
-- SELECT * FROM material;
-- SELECT * FROM entrega_material;
-- SELECT * FROM solicitud;
