# ImportadorDB - Importador de Excel a Base de Datos

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://openjdk.java.net/)
[![Maven](https://img.shields.io/badge/Maven-3.6%2B-blue.svg)](https://maven.apache.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-green.svg)](https://openjfx.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Aplicación de escritorio con interfaz gráfica moderna (JavaFX) para importar archivos Excel (.xlsx, .xls) a bases de datos relacionales (MySQL, PostgreSQL, MariaDB, Firebird).

## 🚀 Características Principales

### Funcionalidades
- ✅ **Importación de Excel**: Soporte completo para archivos .xlsx y .xls (incluso archivos grandes con streaming)
- ✅ **Multi-motor**: MySQL, PostgreSQL, MariaDB y Firebird
- ✅ **Interfaz gráfica moderna**: JavaFX con MaterialFX y ControlsFX
- ✅ **Mapeo inteligente**: Inferencia automática de tipos de datos (analiza 200 filas por defecto)
- ✅ **Previsualización**: Vista previa de datos antes de importar
- ✅ **Múltiples opciones**: Crear tabla, sobrescribir, append, dry-run
- ✅ **Transacciones**: Soporte completo con rollback automático en errores
- ✅ **Batch inserts**: Inserción por lotes configurable (1000 registros por defecto)
- ✅ **Reportes**: Exportación de reportes en texto, JSON y HTML
- ✅ **Seguridad**: Cifrado de credenciales, PreparedStatements (anti-SQL injection)

### Tecnologías
- **Apache POI**: Lectura de archivos Excel con soporte de streaming
- **JDBC Drivers**: mysql-connector-j, postgresql, mariadb-java-client, jaybird (Firebird)
- **HikariCP**: Pool de conexiones de alto rendimiento
- **JavaFX 21**: Interfaz gráfica moderna
- **MaterialFX**: Componentes UI con Material Design
- **SLF4J + Logback**: Sistema de logging robusto
- **Gson**: Exportación de reportes JSON

## 📋 Requisitos

- **Java 17 o superior** (JDK recomendado: OpenJDK 17+)
- **Maven 3.6 o superior**
- **Base de datos**: MySQL 8.0+, PostgreSQL 12+, MariaDB 10.5+ o Firebird 3.0+

## 🛠️ Instalación y Construcción

### 1. Clonar el repositorio
```bash
git clone https://github.com/tu-usuario/importador-db.git
cd importador-db
```

### 2. Compilar el proyecto
```bash
mvn clean compile
```

### 3. Ejecutar pruebas
```bash
mvn test
```

### 4. Construir JAR ejecutable
```bash
mvn clean package
```

Esto generará un archivo `importador-db-1.0.0.jar` en la carpeta `target/`.

## ▶️ Ejecución

### Opción 1: Usando Maven
```bash
mvn javafx:run
```

### Opción 2: Usando el JAR generado
```bash
java -jar target/importador-db-1.0.0.jar
```

### Opción 3: En Windows (con script)
```cmd
run.bat
```

## 📖 Guía de Uso

### 1. Seleccionar Archivo Excel
1. Click en **"Examinar..."**
2. Seleccionar archivo `.xlsx` o `.xls`
3. Click en **"Cargar Hojas"**

### 2. Configurar Hojas
- Marcar las hojas que desea importar
- Indicar si cada hoja tiene encabezado
- Click en **"Previsualizar"** para ver los datos

### 3. Mapeo de Columnas
- Click en **"Inferir Mapeo Automático"**
- El sistema analiza 200 filas para detectar tipos de datos
- Editar nombres de columnas SQL haciendo doble clic
- Cambiar tipos de datos según sea necesario
- Desmarcar columnas que no desee importar

### 4. Configurar Base de Datos
1. Seleccionar motor de base de datos
2. Ingresar host, puerto, nombre de BD
3. Ingresar usuario y contraseña
4. Click en **"Probar Conexión"**

### 5. Opciones de Importación
- **Nombre de tabla**: Nombre de la tabla destino
- **Crear tabla**: Crea la tabla si no existe
- **Sobrescribir**: Elimina la tabla existente (DROP TABLE)
- **Append**: Agrega datos a tabla existente
- **Dry-run**: Solo genera el SQL sin ejecutarlo
- **Usar transacciones**: Habilita rollback automático
- **Tamaño de batch**: Registros por lote (default: 1000)

### 6. Importar
- Click en **"Iniciar Importación"**
- Monitorear el progreso en tiempo real
- Al finalizar, guardar el reporte (opcional)

## 📁 Estructura del Proyecto

```
importador-db/
├── src/
│   ├── main/
│   │   ├── java/com/lc/importador/
│   │   │   ├── MainApp.java                    # Aplicación principal JavaFX
│   │   │   ├── controller/
│   │   │   │   └── MainController.java         # Controlador de UI
│   │   │   ├── model/
│   │   │   │   ├── DatabaseEngine.java         # Enum de motores DB
│   │   │   │   ├── DatabaseConfig.java         # Config de conexión
│   │   │   │   ├── SqlDataType.java            # Tipos de datos SQL
│   │   │   │   ├── ColumnMapping.java          # Mapeo de columnas
│   │   │   │   ├── ExcelSheet.java             # Modelo de hoja
│   │   │   │   ├── ImportOptions.java          # Opciones de importación
│   │   │   │   └── ImportResult.java           # Resultado de importación
│   │   │   └── service/
│   │   │       ├── ExcelReaderService.java     # Lectura de Excel
│   │   │       ├── DatabaseConnectionService.java # Conexiones DB
│   │   │       ├── ImportService.java          # Importación principal
│   │   │       ├── ReportService.java          # Generación de reportes
│   │   │       └── EncryptionService.java      # Cifrado de credenciales
│   │   └── resources/
│   │       ├── fxml/
│   │       │   └── main-view.fxml              # Layout de UI
│   │       ├── styles/
│   │       │   └── application.css             # Estilos CSS
│   │       ├── database.properties             # Config default
│   │       └── logback.xml                     # Config de logging
│   └── test/
│       └── java/com/lc/importador/             # Tests unitarios
├── ejemplos/
│   ├── libros_ejemplo.xlsx                     # Archivo Excel de ejemplo
│   └── sql/
│       ├── mysql_setup.sql                     # Setup para MySQL
│       ├── postgresql_setup.sql                # Setup para PostgreSQL
│       ├── mariadb_setup.sql                   # Setup para MariaDB
│       └── firebird_setup.sql                  # Setup para Firebird
├── pom.xml                                     # Configuración Maven
└── README.md                                   # Este archivo
```

## 🗄️ Configuración de Base de Datos

### MySQL
```sql
CREATE DATABASE importador_db;
USE importador_db;
-- Las tablas se crean automáticamente
```

### PostgreSQL
```sql
CREATE DATABASE importador_db;
\c importador_db
-- Las tablas se crean automáticamente
```

### MariaDB
```sql
CREATE DATABASE importador_db;
USE importador_db;
-- Las tablas se crean automáticamente
```

### Firebird
```sql
CREATE DATABASE 'C:\datos\importador_db.fdb';
-- Las tablas se crean automáticamente
```

## 🔒 Seguridad

- ✅ **Sin SQL Injection**: Uso exclusivo de PreparedStatements
- ✅ **Credenciales cifradas**: Opción de cifrar contraseñas almacenadas
- ✅ **No logging de passwords**: Las contraseñas no se registran en logs
- ✅ **Conexiones seguras**: Uso de HikariCP con validación de conexiones

## 🧪 Política de Validación

### Inferencia de Tipos
- Analiza las primeras 200 filas (configurable)
- Si hay conflicto de tipos → marca como TEXT
- Registra advertencias en el log

### Hojas sin Encabezado
- Genera columnas automáticamente: `col_1`, `col_2`, `col_3`...

### Estructura de Tabla
Todas las tablas generadas incluyen:
- `id`: Columna autoincremental (BIGINT AUTO_INCREMENT, BIGSERIAL, etc.)
- Columnas de datos según el mapeo configurado

### Autoincremento por Motor
- **MySQL/MariaDB**: `BIGINT AUTO_INCREMENT`
- **PostgreSQL**: `BIGSERIAL` o `IDENTITY`
- **Firebird**: `BIGINT GENERATED BY DEFAULT AS IDENTITY`

## 📊 Ejemplos de Uso

### Ejemplo 1: Importar catálogo de libros
```
1. Abrir ejemplos/libros_ejemplo.xlsx
2. Cargar hojas → Seleccionar "Libros"
3. Inferir mapeo
4. Configurar MySQL local
5. Nombre tabla: "libros"
6. Crear tabla + Transacciones
7. Importar
```

### Ejemplo 2: Migración de datos
```
1. Archivo Excel con múltiples hojas
2. Seleccionar todas las hojas
3. Inferir mapeo individual
4. Configurar PostgreSQL
5. Modo: Append (agregar a tablas existentes)
6. Importar
```

### Ejemplo 3: Validación antes de importar
```
1. Cargar archivo Excel
2. Mapeo de columnas
3. Activar "Dry-run"
4. Importar → Solo genera SQL
5. Revisar SQL generado
6. Desactivar dry-run y ejecutar
```

## 🐛 Troubleshooting

### Error: "Driver no encontrado"
- Verificar que el driver JDBC esté incluido en el classpath
- Ejecutar: `mvn clean install`

### Error: "Conexión rechazada"
- Verificar que la base de datos esté ejecutándose
- Verificar host, puerto y credenciales
- Usar botón "Probar Conexión"

### Error de memoria con archivos grandes
- Aumentar heap de JVM: `java -Xmx4g -jar importador-db.jar`
- Reducir tamaño de batch

### Caracteres especiales no se importan correctamente
- Verificar encoding de la base de datos (UTF-8)
- Para MySQL: `ALTER DATABASE importador_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:
1. Fork el proyecto
2. Crear una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit de cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abrir un Pull Request

## 📝 Licencia

Este proyecto está bajo la Licencia MIT. Ver archivo `LICENSE` para más detalles.

## 👤 Autor

**RafaLopezZz**

## 🙏 Agradecimientos

- Apache POI por la excelente biblioteca de manejo de Excel
- JavaFX por la plataforma de UI
- HikariCP por el pool de conexiones de alto rendimiento
- Comunidad de código abierto

---

## 🎓 Tutorial de Construcción

¿Quieres aprender a construir este proyecto desde cero? Tenemos un **tutorial completo paso a paso** que te enseñará:

- ✅ Arquitectura MVC con JavaFX
- ✅ Procesamiento de archivos Excel con Apache POI
- ✅ Conexiones JDBC y connection pooling
- ✅ Diseño de interfaces con FXML y CSS
- ✅ Threading y programación concurrente
- ✅ Testing con JUnit 5
- ✅ Build automation con Maven

### 📚 Documentación del Tutorial

1. **[GUIA_TUTORIAL.md](./GUIA_TUTORIAL.md)** - 🗺️ Visión general y estructura completa
2. **[ROADMAP_TUTORIAL.md](./ROADMAP_TUTORIAL.md)** - 📊 Hoja de ruta visual y checklist
3. **[TUTORIAL_CONSTRUCCION.md](./TUTORIAL_CONSTRUCCION.md)** - 📘 Parte 1: Fundamentos
4. **[TUTORIAL_CONSTRUCCION_PARTE_2.md](./TUTORIAL_CONSTRUCCION_PARTE_2.md)** - 📗 Parte 2: Servicios e Interfaz
5. **[TUTORIAL_CONSTRUCCION_PARTE_3.md](./TUTORIAL_CONSTRUCCION_PARTE_3.md)** - 📕 Parte 3: Controlador y Finalización

### ⏱️ Información del Tutorial

- **Duración:** 20-24 horas
- **Nivel:** Intermedio-Avanzado
- **Líneas de código:** ~4,500
- **Archivos:** 20+ clases Java

### 🚀 Comenzar el Tutorial

```bash
# 1. Lee la guía general
code GUIA_TUTORIAL.md

# 2. Revisa la hoja de ruta
code ROADMAP_TUTORIAL.md

# 3. ¡Empieza a codificar!
code TUTORIAL_CONSTRUCCION.md
```

### 🎯 Lo Que Aprenderás

```
Arquitectura          →  MVC, Service Layer, Value Objects
JavaFX                →  FXML, CSS, Properties, Tasks
Procesamiento Excel   →  Apache POI, Type Inference
Bases de Datos        →  JDBC, HikariCP, Transactions
Calidad               →  Tests, Logging, Error Handling
Distribución          →  Maven Package, JAR Ejecutable
```

---

**⭐ Si este proyecto te fue útil, considera darle una estrella en GitHub!**
