-- Script de configuración para PostgreSQL
-- ImportadorDB - Database Setup

-- Crear base de datos (ejecutar desde psql como superusuario)
-- CREATE DATABASE importador_db WITH ENCODING 'UTF8' LC_COLLATE='es_ES.UTF-8' LC_CTYPE='es_ES.UTF-8' TEMPLATE template0;

-- Conectar a la base de datos
\c importador_db

-- Tabla de ejemplo: Libros
CREATE TABLE IF NOT EXISTS libros (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(500) NOT NULL,
    autor VARCHAR(300),
    isbn VARCHAR(20),
    anio_publicacion INTEGER,
    editorial VARCHAR(200),
    precio DECIMAL(10,2),
    stock INTEGER DEFAULT 0,
    fecha_ingreso TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_libros_autor ON libros(autor);
CREATE INDEX IF NOT EXISTS idx_libros_isbn ON libros(isbn);

-- Tabla de ejemplo: Empleados
CREATE TABLE IF NOT EXISTS empleados (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    apellido VARCHAR(200) NOT NULL,
    email VARCHAR(255) UNIQUE,
    telefono VARCHAR(20),
    departamento VARCHAR(100),
    puesto VARCHAR(100),
    salario DECIMAL(12,2),
    fecha_contratacion DATE,
    activo BOOLEAN DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_empleados_departamento ON empleados(departamento);
CREATE INDEX IF NOT EXISTS idx_empleados_email ON empleados(email);

-- Tabla de ejemplo: Productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(300) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(100),
    precio_compra DECIMAL(10,2),
    precio_venta DECIMAL(10,2),
    stock_actual INTEGER DEFAULT 0,
    stock_minimo INTEGER DEFAULT 0,
    proveedor VARCHAR(200),
    fecha_ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_productos_codigo ON productos(codigo);
CREATE INDEX IF NOT EXISTS idx_productos_categoria ON productos(categoria);

-- Usuario de ejemplo (opcional)
-- CREATE USER importador_user WITH PASSWORD 'Import2024!';
-- GRANT ALL PRIVILEGES ON DATABASE importador_db TO importador_user;
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO importador_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO importador_user;

-- Verificar tablas creadas
\dt

-- Ejemplo de consultas
-- SELECT * FROM libros;
-- SELECT * FROM empleados;
-- SELECT * FROM productos;
