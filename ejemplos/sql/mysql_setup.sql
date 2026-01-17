-- Script de configuración para MySQL/MariaDB
-- ImportadorDB - Database Setup

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS importador_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE importador_db;

-- Tabla de ejemplo: Libros
CREATE TABLE IF NOT EXISTS libros (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(500) NOT NULL,
    autor VARCHAR(300),
    isbn VARCHAR(20),
    anio_publicacion INTEGER,
    editorial VARCHAR(200),
    precio DECIMAL(10,2),
    stock INTEGER DEFAULT 0,
    fecha_ingreso TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_autor (autor),
    INDEX idx_isbn (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de ejemplo: Empleados
CREATE TABLE IF NOT EXISTS empleados (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(200) NOT NULL,
    apellido VARCHAR(200) NOT NULL,
    email VARCHAR(255) UNIQUE,
    telefono VARCHAR(20),
    departamento VARCHAR(100),
    puesto VARCHAR(100),
    salario DECIMAL(12,2),
    fecha_contratacion DATE,
    activo TINYINT(1) DEFAULT 1,
    INDEX idx_departamento (departamento),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla de ejemplo: Productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(300) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(100),
    precio_compra DECIMAL(10,2),
    precio_venta DECIMAL(10,2),
    stock_actual INTEGER DEFAULT 0,
    stock_minimo INTEGER DEFAULT 0,
    proveedor VARCHAR(200),
    fecha_ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_codigo (codigo),
    INDEX idx_categoria (categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Usuario de ejemplo (opcional)
-- Ejecutar desde root:
-- CREATE USER 'importador_user'@'localhost' IDENTIFIED BY 'Import2024!';
-- GRANT ALL PRIVILEGES ON importador_db.* TO 'importador_user'@'localhost';
-- FLUSH PRIVILEGES;

-- Verificar tablas creadas
SHOW TABLES;

-- Ejemplo de consultas
-- SELECT * FROM libros;
-- SELECT * FROM empleados;
-- SELECT * FROM productos;
