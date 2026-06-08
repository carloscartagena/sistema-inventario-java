-- ============================================
-- Sistema de Inventario - Schema SQL
-- Autor: Carlos Cartagena
-- Base de datos: inventario_db
-- ============================================

CREATE DATABASE IF NOT EXISTS inventario_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventario_db;

-- ============================================
-- Tabla: categorias
-- ============================================
CREATE TABLE IF NOT EXISTS categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================
-- Tabla: proveedores
-- ============================================
CREATE TABLE IF NOT EXISTS proveedores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(20) NOT NULL UNIQUE,
    contacto VARCHAR(100),
    telefono VARCHAR(20),
    email VARCHAR(100),
    direccion VARCHAR(255),
    ciudad VARCHAR(100) DEFAULT 'Santa Cruz',
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================
-- Tabla: productos
-- ============================================
CREATE TABLE IF NOT EXISTS productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    descripcion VARCHAR(500),
    categoria_id INT NOT NULL,
    proveedor_id INT NOT NULL,
    precio_compra DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    precio_venta DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    stock_maximo INT NOT NULL DEFAULT 1000,
    ubicacion_almacen VARCHAR(50),
    unidad_medida VARCHAR(30) NOT NULL DEFAULT 'UNIDAD',
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id),
    FOREIGN KEY (proveedor_id) REFERENCES proveedores(id),
    INDEX idx_producto_codigo (codigo),
    INDEX idx_producto_categoria (categoria_id),
    INDEX idx_producto_proveedor (proveedor_id),
    INDEX idx_producto_stock (stock_actual)
) ENGINE=InnoDB;

-- ============================================
-- Tabla: movimientos_inventario
-- ============================================
CREATE TABLE IF NOT EXISTS movimientos_inventario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    producto_id INT NOT NULL,
    tipo ENUM('ENTRADA', 'SALIDA', 'AJUSTE', 'DEVOLUCION') NOT NULL,
    cantidad INT NOT NULL,
    stock_anterior INT NOT NULL,
    stock_nuevo INT NOT NULL,
    motivo VARCHAR(255),
    referencia VARCHAR(100),
    usuario VARCHAR(100) DEFAULT 'SISTEMA',
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (producto_id) REFERENCES productos(id),
    INDEX idx_movimiento_producto (producto_id),
    INDEX idx_movimiento_tipo (tipo),
    INDEX idx_movimiento_fecha (fecha)
) ENGINE=InnoDB;

-- ============================================
-- DATOS INICIALES
-- ============================================

-- Insertar 8 categorias
INSERT INTO categorias (nombre, descripcion) VALUES
('Electrónica', 'Componentes y dispositivos electrónicos'),
('Ferretería', 'Herramientas y materiales de construcción'),
('Alimentos', 'Productos alimenticios no perecederos'),
('Limpieza', 'Productos de limpieza e higiene'),
('Papelería', 'Artículos de oficina y papelería'),
('Textiles', 'Telas, hilos y productos textiles'),
('Automotriz', 'Repuestos y accesorios para vehículos'),
('Farmacia', 'Productos farmacéuticos y de salud');

-- Insertar 5 proveedores bolivianos
INSERT INTO proveedores (nombre, nit, contacto, telefono, email, direccion, ciudad) VALUES
('Distribuidora Boliviana S.R.L.', '1023456789', 'Juan Mamani', '+591 3 3456789', 'ventas@distboliviana.com.bo', 'Av. Cristo Redentor #500', 'Santa Cruz'),
('Importadora del Oriente S.A.', '2034567890', 'María Quispe', '+591 3 3567890', 'contacto@imporiente.com.bo', 'Zona Franca Industrial, Galpón 15', 'Santa Cruz'),
('Comercial Altiplano Ltda.', '3045678901', 'Roberto Choque', '+591 2 2345678', 'info@comercialaltiplano.bo', 'Av. Camacho #1234', 'La Paz'),
('Proveedora Vallegrande E.U.', '4056789012', 'Ana Suárez', '+591 4 4567890', 'pedidos@provallegrande.com', 'C. Bolívar esquina Sucre', 'Cochabamba'),
('Tecnología Cruceña S.R.L.', '5067890123', 'Carlos Peredo', '+591 3 3789012', 'soporte@techcruz.com.bo', 'Av. Santos Dumont, 3er Anillo', 'Santa Cruz');

-- Insertar 20 productos
INSERT INTO productos (codigo, nombre, descripcion, categoria_id, proveedor_id, precio_compra, precio_venta, stock_actual, stock_minimo, stock_maximo, ubicacion_almacen, unidad_medida) VALUES
('ELEC-001', 'Cable UTP Cat6 305m', 'Cable de red categoría 6, caja 305 metros', 1, 5, 350.00, 480.00, 25, 5, 100, 'A1-EST01', 'CAJA'),
('ELEC-002', 'Router WiFi 6 Dual Band', 'Router inalámbrico WiFi 6 AX1800', 1, 5, 180.00, 265.00, 40, 10, 200, 'A1-EST02', 'UNIDAD'),
('ELEC-003', 'Disco SSD 500GB NVMe', 'Disco estado sólido NVMe M.2 500GB', 1, 5, 220.00, 320.00, 30, 8, 150, 'A1-EST03', 'UNIDAD'),
('FERR-001', 'Cemento Portland 50kg', 'Cemento gris uso general, bolsa 50kg', 2, 1, 55.00, 72.00, 200, 50, 500, 'B1-EST01', 'BOLSA'),
('FERR-002', 'Hierro Construcción 12mm', 'Varilla de hierro corrugado 12mm x 12m', 2, 1, 85.00, 110.00, 150, 30, 400, 'B1-EST02', 'BARRA'),
('FERR-003', 'Pintura Latex Blanca 20L', 'Pintura latex interior/exterior balde 20 litros', 2, 1, 180.00, 245.00, 45, 10, 100, 'B2-EST01', 'BALDE'),
('ALIM-001', 'Arroz Grano de Oro 50kg', 'Arroz blanco primera calidad, quintal', 3, 4, 280.00, 340.00, 80, 20, 200, 'C1-EST01', 'QUINTAL'),
('ALIM-002', 'Aceite de Soya 900ml', 'Aceite vegetal de soya, botella 900ml', 3, 4, 12.00, 16.50, 500, 100, 2000, 'C1-EST02', 'BOTELLA'),
('ALIM-003', 'Azúcar Blanca Refinada 50kg', 'Azúcar blanca refinada, quintal', 3, 4, 320.00, 390.00, 60, 15, 150, 'C1-EST03', 'QUINTAL'),
('LIMP-001', 'Detergente Industrial 5kg', 'Detergente en polvo uso industrial', 4, 3, 45.00, 62.00, 120, 25, 300, 'D1-EST01', 'BOLSA'),
('LIMP-002', 'Desinfectante Multiuso 5L', 'Desinfectante líquido concentrado 5 litros', 4, 3, 35.00, 48.00, 90, 20, 250, 'D1-EST02', 'BIDON'),
('PAPE-001', 'Resma Papel A4 75g', 'Papel bond A4 75 gramos, 500 hojas', 5, 2, 32.00, 45.00, 300, 50, 1000, 'E1-EST01', 'RESMA'),
('PAPE-002', 'Tóner HP 105A Negro', 'Cartucho tóner original HP W1105A', 5, 2, 180.00, 250.00, 20, 5, 50, 'E1-EST02', 'UNIDAD'),
('TEXT-001', 'Tela Algodón Crudo metro', 'Tela algodón 100% crudo por metro', 6, 3, 18.00, 28.00, 400, 50, 1000, 'F1-EST01', 'METRO'),
('TEXT-002', 'Hilo Poliéster Industrial', 'Cono de hilo poliéster 5000 yardas', 6, 3, 25.00, 38.00, 150, 30, 500, 'F1-EST02', 'CONO'),
('AUTO-001', 'Filtro de Aceite Universal', 'Filtro de aceite para motor gasolina', 7, 2, 35.00, 52.00, 80, 15, 200, 'G1-EST01', 'UNIDAD'),
('AUTO-002', 'Batería 12V 60Ah', 'Batería automotriz libre mantenimiento', 7, 2, 450.00, 620.00, 15, 5, 50, 'G1-EST02', 'UNIDAD'),
('AUTO-003', 'Aceite Motor 20W50 4L', 'Aceite lubricante motor 20W50, galón', 7, 2, 85.00, 120.00, 100, 20, 300, 'G1-EST03', 'GALON'),
('FARM-001', 'Alcohol en Gel 500ml', 'Alcohol en gel antibacterial 70%', 8, 4, 15.00, 22.00, 200, 40, 600, 'H1-EST01', 'FRASCO'),
('FARM-002', 'Mascarilla KN95 Caja x50', 'Mascarillas KN95 caja por 50 unidades', 8, 4, 80.00, 120.00, 3, 10, 100, 'H1-EST02', 'CAJA');

-- Insertar movimientos de ejemplo
INSERT INTO movimientos_inventario (producto_id, tipo, cantidad, stock_anterior, stock_nuevo, motivo, referencia, usuario) VALUES
(1, 'ENTRADA', 25, 0, 25, 'Compra inicial de inventario', 'OC-2024-001', 'admin'),
(2, 'ENTRADA', 40, 0, 40, 'Compra inicial de inventario', 'OC-2024-001', 'admin'),
(4, 'ENTRADA', 200, 0, 200, 'Compra mayorista cemento', 'OC-2024-002', 'admin'),
(7, 'ENTRADA', 100, 0, 100, 'Compra quintal arroz', 'OC-2024-003', 'admin'),
(7, 'SALIDA', 20, 100, 80, 'Venta a cliente mayorista', 'VT-2024-015', 'vendedor1'),
(12, 'ENTRADA', 350, 0, 350, 'Reposición de stock papel', 'OC-2024-004', 'admin'),
(12, 'SALIDA', 50, 350, 300, 'Venta corporativa', 'VT-2024-020', 'vendedor2'),
(20, 'SALIDA', 7, 10, 3, 'Venta emergencia mascarillas', 'VT-2024-025', 'vendedor1'),
(5, 'AJUSTE', -10, 160, 150, 'Ajuste por inventario físico', 'AJ-2024-001', 'supervisor'),
(8, 'DEVOLUCION', 20, 480, 500, 'Devolución por defecto de fábrica', 'DEV-2024-001', 'admin');
