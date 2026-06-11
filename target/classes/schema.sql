-- ============================================================
-- Esquema de base de datos: Flores Lulu
-- Sistema de Gestion de Floristerraa
-- ============================================================

CREATE DATABASE IF NOT EXISTS flores_lulu
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE flores_lulu;

-- -------------------------------------------------------
-- Tabla: productos
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS productos (
    id_producto     INT           AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100)  NOT NULL,
    tipo            VARCHAR(50)   NOT NULL,
    descripcion     TEXT,
    precio_compra   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    precio_venta    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    imagen_url      VARCHAR(255),
    activo          TINYINT(1)    NOT NULL DEFAULT 1,
    fecha_creacion  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------
-- Tabla: inventario
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventario (
    id_inventario        INT  AUTO_INCREMENT PRIMARY KEY,
    id_producto          INT  NOT NULL,
    cantidad_actual      INT  NOT NULL DEFAULT 0,
    cantidad_minima      INT  NOT NULL DEFAULT 5,
    ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- -------------------------------------------------------
-- Tabla: clientes
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente         INT          AUTO_INCREMENT PRIMARY KEY,
    nombre             VARCHAR(100) NOT NULL,
    apellido           VARCHAR(100) NOT NULL,
    telefono           VARCHAR(20),
    email              VARCHAR(100),
    direccion          VARCHAR(200),
    fecha_cumpleanios  DATE,
    fecha_registro     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    activo             TINYINT(1)   NOT NULL DEFAULT 1
);

-- -------------------------------------------------------
-- Tabla: ventas
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS ventas (
    id_venta    INT           AUTO_INCREMENT PRIMARY KEY,
    id_cliente  INT,
    fecha_venta TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    subtotal    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    descuento   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total       DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    metodo_pago VARCHAR(30)   NOT NULL DEFAULT 'EFECTIVO',
    estado      VARCHAR(20)   NOT NULL DEFAULT 'COMPLETADA',
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

-- -------------------------------------------------------
-- Tabla: detalle_ventas
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS detalle_ventas (
    id_detalle     INT           AUTO_INCREMENT PRIMARY KEY,
    id_venta       INT           NOT NULL,
    id_producto    INT           NOT NULL,
    cantidad       INT           NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    subtotal       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_det_venta    FOREIGN KEY (id_venta)    REFERENCES ventas(id_venta),
    CONSTRAINT fk_det_producto FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- -------------------------------------------------------
-- Tabla: costos
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS costos (
    id_costo       INT           AUTO_INCREMENT PRIMARY KEY,
    descripcion    VARCHAR(200)  NOT NULL,
    tipo_costo     VARCHAR(50)   NOT NULL,
    monto          DECIMAL(12,2) NOT NULL,
    fecha_costo    DATE          NOT NULL,
    observaciones  TEXT,
    fecha_registro TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------
-- Indices
-- -------------------------------------------------------
CREATE INDEX idx_productos_tipo     ON productos(tipo);
CREATE INDEX idx_inventario_prod    ON inventario(id_producto);
CREATE INDEX idx_ventas_cliente     ON ventas(id_cliente);
CREATE INDEX idx_ventas_fecha       ON ventas(fecha_venta);
CREATE INDEX idx_detalle_venta      ON detalle_ventas(id_venta);
CREATE INDEX idx_costos_fecha       ON costos(fecha_costo);

-- -------------------------------------------------------
-- Datos de prueba
-- -------------------------------------------------------
INSERT INTO productos (nombre, tipo, descripcion, precio_compra, precio_venta) VALUES
('Rosa Roja',        'Flores',   'Rosa roja tallo largo',            2500.00,  5000.00),
('Girasol',          'Flores',   'Girasol fresco nacional',          1800.00,  3500.00),
('Lirio Blanco',     'Flores',   'Lirio blanco de temporada',        3000.00,  6000.00),
('Arreglo Nupcial',  'Arreglos', 'Arreglo floral para bodas',       80000.00,150000.00),
('Centro de Mesa',   'Arreglos', 'Centro de mesa para eventos',     45000.00, 90000.00),
('Hortensia',        'Flores',   'Hortensia en variedad de colores', 4000.00,  8000.00);

INSERT INTO inventario (id_producto, cantidad_actual, cantidad_minima) VALUES
(1, 50, 10),
(2, 30,  8),
(3, 20,  5),
(4,  5,  2),
(5,  8,  2),
(6,  4, 10);

INSERT INTO clientes (nombre, apellido, telefono, email, direccion) VALUES
('Maria',   'Garcia',   '3001234567', 'maria@email.com',   'Calle 10 #20-30'),
('Carlos',  'Lopez',    '3109876543', 'carlos@email.com',  'Carrera 5 #15-20'),
('Ana',     'Martinez', '3204567890', 'ana@email.com',     'Avenida 8 #30-40');

INSERT INTO costos (descripcion, tipo_costo, monto, fecha_costo) VALUES
('Compra flores proveedor Bogota', 'Proveedores', 350000.00, CURDATE()),
('Servicio de internet',           'Servicios',    80000.00, CURDATE()),
('Transporte entregas semana',     'Transporte',   50000.00, CURDATE());
