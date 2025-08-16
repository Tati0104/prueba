-- Crear base de datos
CREATE DATABASE IF NOT EXISTS tienda_seguridad;
USE tienda_seguridad;

-- Tabla de categorías
CREATE TABLE categorias (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            nombre VARCHAR(100) NOT NULL UNIQUE,
                            descripcion TEXT,
                            activo BOOLEAN DEFAULT TRUE,
                            fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabla de productos
CREATE TABLE productos (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(200) NOT NULL,
                           descripcion TEXT,
                           precio DECIMAL(10,2) NOT NULL,
                           stock INT NOT NULL DEFAULT 0,
                           categoria_id BIGINT NOT NULL,
                           marca VARCHAR(100),
                           modelo VARCHAR(100),
                           activo BOOLEAN DEFAULT TRUE,
                           fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE
);

-- Tabla de ventas
CREATE TABLE ventas (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        cliente_nombre VARCHAR(200) NOT NULL,
                        cliente_email VARCHAR(150),
                        cliente_telefono VARCHAR(20),
                        total DECIMAL(10,2) NOT NULL,
                        fecha_venta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        estado ENUM('PENDIENTE', 'COMPLETADA', 'CANCELADA') DEFAULT 'PENDIENTE'
);

-- Tabla detalle de ventas (relación muchos a muchos entre ventas y productos)
CREATE TABLE venta_detalles (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                venta_id BIGINT NOT NULL,
                                producto_id BIGINT NOT NULL,
                                cantidad INT NOT NULL,
                                precio_unitario DECIMAL(10,2) NOT NULL,
                                subtotal DECIMAL(10,2) NOT NULL,
                                FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
                                FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
);

-- Insertar datos de ejemplo
INSERT INTO categorias (nombre, descripcion) VALUES
                                                 ('Sistemas de Alarma', 'Equipos y dispositivos para sistemas de seguridad con alarmas'),
                                                 ('CCTV', 'Equipos de circuito cerrado de televisión para videovigilancia'),
                                                 ('Accesorios', 'Accesorios y complementos para sistemas de seguridad');

INSERT INTO productos (nombre, descripcion, precio, stock, categoria_id, marca, modelo) VALUES
-- Productos de Alarma
('Panel de Alarma Central', 'Panel central para control de sistema de alarma residencial', 150.00, 25, 1, 'DSC', 'PC1832'),
('Sensor de Movimiento PIR', 'Sensor de movimiento por infrarrojo para interiores', 35.00, 50, 1, 'Honeywell', 'IS335'),
('Sensor Magnético', 'Sensor magnético para puertas y ventanas', 15.00, 100, 1, 'DSC', 'PG9945'),
('Botón de Pánico', 'Botón de emergencia inalámbrico', 25.00, 30, 1, 'Ajax', 'Button'),
('Sirena de Alarma', 'Sirena exterior con luz estroboscópica', 45.00, 20, 1, 'DSC', 'WS4945'),
('Batería Backup 12V', 'Batería de respaldo para sistema de alarma', 55.00, 40, 1, 'Yuasa', 'NP12-12'),

-- Productos CCTV
('DVR 8 Canales', 'Grabador digital de video para 8 cámaras', 180.00, 15, 2, 'Hikvision', 'DS-7208HGHI-F1'),
('Disco Duro 1TB', 'Disco duro especializado para videovigilancia', 75.00, 25, 2, 'Western Digital', 'WD Purple'),
('Cámara Tipo Bala', 'Cámara de seguridad tipo bala para exteriores', 85.00, 35, 2, 'Dahua', 'HAC-HFW1200T'),
('Cámara Tipo Domo', 'Cámara de seguridad tipo domo para interiores', 95.00, 30, 2, 'Hikvision', 'DS-2CE56D0T-IT3F'),
('Fuente de Poder 12V 5A', 'Fuente de alimentación para cámaras de seguridad', 25.00, 50, 2, 'Mean Well', 'RS-75-12'),
('Video Balun', 'Balun para transmisión de video por cable UTP', 8.00, 60, 2, 'Dahua', 'PFM800-4MP'),

-- Accesorios
('Cable UTP Cat6', 'Cable de red categoría 6 para instalaciones (metro)', 2.50, 500, 3, 'Panduit', 'PUC6004'),
('Conectores BNC', 'Conectores BNC para cable coaxial (paquete 10 unidades)', 12.00, 80, 3, 'Amphenol', 'BNC-75'),
('Gabinete Metálico', 'Gabinete metálico para equipos de seguridad', 65.00, 20, 3, 'Bticino', 'G40806');