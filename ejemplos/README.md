# Archivos de Ejemplo - ImportadorDB

Esta carpeta contiene archivos de ejemplo para probar el ImportadorDB.

## 📁 Contenido

### SQL Scripts
Scripts para configurar bases de datos de prueba:

- `sql/mysql_setup.sql` - Configuración para MySQL
- `sql/postgresql_setup.sql` - Configuración para PostgreSQL
- `sql/mariadb_setup.sql` - Configuración para MariaDB
- `sql/firebird_setup.sql` - Configuración para Firebird

### Archivos de Datos
- `libros_ejemplo.csv` - Catálogo de libros (20 registros)
- Puede crear archivos Excel (.xlsx) desde estos CSV usando Microsoft Excel o LibreOffice Calc

## 🚀 Cómo Usar

### 1. Configurar Base de Datos

#### MySQL/MariaDB
```bash
mysql -u root -p < sql/mysql_setup.sql
```

#### PostgreSQL
```bash
psql -U postgres -f sql/postgresql_setup.sql
```

#### Firebird
1. Crear base de datos con isql o FlameRobin
2. Ejecutar `sql/firebird_setup.sql`

### 2. Crear Archivo Excel de Ejemplo

Si no tienes Microsoft Excel, puedes usar LibreOffice Calc:

1. Abrir LibreOffice Calc
2. Abrir `libros_ejemplo.csv`
3. Guardar como `libros_ejemplo.xlsx`

O descargar el archivo Excel de ejemplo desde el repositorio.

### 3. Importar con ImportadorDB

1. Ejecutar ImportadorDB
2. Cargar `libros_ejemplo.xlsx`
3. Seleccionar hoja "Libros"
4. Inferir mapeo automático
5. Configurar conexión a tu base de datos
6. Importar!

## 📊 Estructura de Datos de Ejemplo

### Libros (20 registros)
- **titulo**: Título del libro
- **autor**: Autor del libro
- **isbn**: ISBN-13
- **anio_publicacion**: Año de publicación
- **editorial**: Casa editorial
- **precio**: Precio en USD
- **stock**: Cantidad en inventario

### Otros Ejemplos (Pueden Crearse)

#### Empleados
```csv
nombre,apellido,email,telefono,departamento,puesto,salario,fecha_contratacion,activo
Juan,Pérez,juan.perez@empresa.com,+34612345678,IT,Desarrollador Senior,45000,2020-01-15,1
María,García,maria.garcia@empresa.com,+34623456789,Marketing,Gerente,55000,2019-03-20,1
```

#### Productos
```csv
codigo,nombre,descripcion,categoria,precio_compra,precio_venta,stock_actual,stock_minimo,proveedor
PROD001,Laptop Dell XPS 13,Laptop ultrabook 13 pulgadas,Electrónica,800,1200,25,10,Dell Inc
PROD002,Mouse Logitech MX Master,Mouse inalámbrico ergonómico,Accesorios,45,80,150,50,Logitech
```

## 🧪 Casos de Prueba Sugeridos

### Test 1: Importación Básica
- Archivo: `libros_ejemplo.xlsx`
- Tabla: `libros`
- Opciones: Crear tabla + Transacciones
- Resultado esperado: 20 filas insertadas

### Test 2: Append Mode
- Ejecutar Test 1 primero
- Mismo archivo
- Opciones: Append (sin crear tabla)
- Resultado esperado: 40 filas en total

### Test 3: Overwrite Mode
- Con datos existentes
- Opciones: Sobrescribir
- Resultado esperado: Tabla recreada con 20 filas

### Test 4: Dry-Run
- Cualquier archivo
- Opciones: Dry-run activado
- Resultado esperado: SQL generado sin ejecutar

### Test 5: Mapeo Personalizado
- Cambiar nombres de columnas
- Cambiar tipos de datos
- Excluir algunas columnas
- Resultado esperado: Tabla con estructura personalizada

### Test 6: Múltiples Hojas
- Crear Excel con 3 hojas
- Seleccionar todas
- Resultado esperado: 3 tablas creadas

### Test 7: Archivo Grande
- Crear Excel con 10,000+ registros
- Batch size: 1000
- Resultado esperado: Importación exitosa con progreso

### Test 8: Manejo de Errores
- Incluir datos inválidos
- Transacciones activadas
- Resultado esperado: Rollback automático

## 📝 Notas

- Los archivos CSV usan codificación UTF-8
- Las fechas están en formato ISO (YYYY-MM-DD)
- Los precios usan punto decimal
- Los ISBN son válidos (formato ISBN-13)

## 🔧 Personalización

Puedes crear tus propios archivos de ejemplo:

1. Crear CSV o Excel con tus datos
2. Asegurar que la primera fila contenga encabezados
3. Usar nombres de columnas válidos (sin espacios ni caracteres especiales)
4. Mantener tipos de datos consistentes por columna

## ❓ Ayuda

Si tienes problemas con los archivos de ejemplo, verifica:

- ✅ Codificación de archivos (UTF-8)
- ✅ Formato de fechas
- ✅ Separadores de decimales
- ✅ Estructura de base de datos creada
- ✅ Credenciales de conexión correctas

---

**💡 Tip**: Comienza con el archivo `libros_ejemplo.csv` para familiarizarte con la herramienta antes de importar tus propios datos.
