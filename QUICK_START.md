# 🚀 GUÍA RÁPIDA - ImportadorDB

## ✅ Estado del Proyecto
El proyecto ha sido creado exitosamente con todas las funcionalidades solicitadas.

## 📦 Contenido Implementado

### ✓ Funcionalidades Principales
- ✅ Interfaz gráfica moderna con JavaFX + MaterialFX
- ✅ Importación de archivos Excel (.xlsx, .xls) usando Apache POI con streaming
- ✅ Soporte para 4 motores de base de datos: MySQL, PostgreSQL, MariaDB, Firebird
- ✅ Inferencia automática de tipos de datos (analiza 200 filas configurables)
- ✅ Mapeo de columnas editable
- ✅ Previsualización de datos
- ✅ Opciones avanzadas: crear tabla, sobrescribir, append, dry-run
- ✅ Transacciones con rollback automático
- ✅ Batch inserts configurables (default: 1000 registros)
- ✅ Reportes exportables en texto, JSON y HTML
- ✅ Sistema de logging completo

### ✓ Seguridad Implementada
- ✅ PreparedStatements (anti-SQL injection)
- ✅ Cifrado de credenciales con AES
- ✅ No se loggean contraseñas
- ✅ Pool de conexiones con HikariCP

### ✓ Estructura del Proyecto
```
src/main/java/com/lc/importador/
├── MainApp.java                        # Aplicación JavaFX principal
├── Main.java                           # Punto de entrada alternativo
├── controller/
│   └── MainController.java             # Controlador de la UI
├── model/
│   ├── DatabaseEngine.java             # Enum de motores DB
│   ├── DatabaseConfig.java             # Configuración de conexión
│   ├── SqlDataType.java                # Tipos de datos SQL
│   ├── ColumnMapping.java              # Mapeo de columnas
│   ├── ExcelSheet.java                 # Modelo de hoja Excel
│   ├── ImportOptions.java              # Opciones de importación
│   └── ImportResult.java               # Resultado de importación
└── service/
    ├── ExcelReaderService.java         # Lectura de Excel
    ├── DatabaseConnectionService.java  # Gestión de conexiones
    ├── ImportService.java              # Lógica de importación
    ├── ReportService.java              # Generación de reportes
    └── EncryptionService.java          # Cifrado de credenciales

src/main/resources/
├── fxml/main-view.fxml                 # Layout de la UI
├── styles/application.css              # Estilos modernos
├── database.properties                 # Configuración default
└── logback.xml                         # Configuración de logs

ejemplos/
├── sql/                                # Scripts SQL para cada motor
│   ├── mysql_setup.sql
│   ├── postgresql_setup.sql
│   ├── mariadb_setup.sql
│   └── firebird_setup.sql
└── ejemplo.csv                         # Datos de ejemplo (20 libros)
```

## 🎯 Cómo Ejecutar

### Opción 1: Modo Desarrollo (Recomendado para primera vez)
```bash
# Windows
run.bat

# Linux/Mac
mvn javafx:run
```

### Opción 2: Construir y Ejecutar JAR
```bash
# Windows
build.bat

# Linux/Mac
mvn clean package
java -jar target/importador-db-1.0.0.jar
```

### Opción 3: Solo Maven
```bash
mvn clean compile
mvn javafx:run
```

## 📋 Requisitos Previos
- Java 17+ (JDK instalado)
- Maven 3.6+ instalado
- Base de datos MySQL/PostgreSQL/MariaDB/Firebird configurada

## 🔧 Configuración Inicial

### 1. Configurar Base de Datos
Ejecutar uno de los scripts SQL en `ejemplos/sql/`:
```bash
# MySQL
mysql -u root -p < ejemplos/sql/mysql_setup.sql

# PostgreSQL
psql -U postgres -f ejemplos/sql/postgresql_setup.sql
```

### 2. Convertir CSV a Excel (Opcional)
El archivo `ejemplo.csv` contiene 20 libros de muestra.
Puedes abrirlo con Excel o LibreOffice y guardarlo como `.xlsx`

## 🎓 Tutorial de Uso

### Paso 1: Seleccionar Archivo
1. Click en "Examinar..."
2. Seleccionar archivo Excel
3. Click en "Cargar Hojas"

### Paso 2: Configurar Hojas
- Marcar las hojas a importar
- Indicar si tienen encabezado
- Previsualizar datos

### Paso 3: Mapear Columnas
- Click en "Inferir Mapeo Automático"
- Editar nombres de columnas SQL (doble click)
- Cambiar tipos de datos si es necesario
- Desmarcar columnas no deseadas

### Paso 4: Configurar Base de Datos
- Seleccionar motor (MySQL, PostgreSQL, etc.)
- Ingresar host, puerto, nombre BD
- Ingresar credenciales
- Click "Probar Conexión"

### Paso 5: Opciones de Importación
- Nombre de tabla
- Crear tabla / Sobrescribir / Append
- Activar transacciones
- Configurar batch size

### Paso 6: Importar
- Click "Iniciar Importación"
- Monitorear progreso
- Guardar reporte al finalizar

## 🧪 Tests Incluidos
```bash
mvn test
```

Tests implementados:
- ✅ DatabaseConfigTest - Configuración de conexiones
- ✅ DatabaseEngineTest - Motores de BD
- ✅ EncryptionServiceTest - Cifrado de credenciales

## 📊 Ejemplos de Datos

El archivo `ejemplo.csv` contiene:
- 20 libros de literatura latinoamericana
- Campos: titulo, autor, isbn, año, editorial, precio, stock
- Listo para importar como ejemplo

## 🎨 Características de la UI

- ✅ Interfaz moderna con tabs organizados
- ✅ Tablas editables para mapeo
- ✅ Indicadores de progreso en tiempo real
- ✅ Log de actividad con formato console
- ✅ Validaciones y mensajes de error claros
- ✅ Soporte para cancelar importación
- ✅ Exportación de reportes

## 🔐 Seguridad

### Anti-SQL Injection
Todas las consultas usan PreparedStatements:
```java
pstmt.setString(1, value);  // ✅ Seguro
// Nunca: "INSERT INTO table VALUES ('" + value + "')"  // ❌ Inseguro
```

### Cifrado de Contraseñas
```java
EncryptionService encryption = new EncryptionService();
String encrypted = encryption.encrypt("password");
String decrypted = encryption.decrypt(encrypted);
```

### Logging Seguro
Las contraseñas NO aparecen en los logs.

## 📚 Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|-----------|---------|-----------|
| Java | 17+ | Lenguaje base |
| JavaFX | 21 | Interfaz gráfica |
| Maven | 3.6+ | Gestión de dependencias |
| Apache POI | 5.2.5 | Lectura de Excel |
| HikariCP | 5.1.0 | Pool de conexiones |
| MySQL Connector | 8.2.0 | Driver MySQL |
| PostgreSQL | 42.7.1 | Driver PostgreSQL |
| MariaDB | 3.3.1 | Driver MariaDB |
| Jaybird | 5.0.3 | Driver Firebird |
| Logback | 1.4.14 | Sistema de logging |
| Gson | 2.10.1 | Exportación JSON |
| JUnit 5 | 5.10.1 | Testing |

## 🐛 Solución de Problemas

### Error: "Driver no encontrado"
```bash
mvn clean install
```

### Error: "Conexión rechazada"
- Verificar que la BD esté corriendo
- Comprobar host, puerto, credenciales
- Usar botón "Probar Conexión"

### Archivos grandes (OutOfMemoryError)
```bash
java -Xmx4g -jar target/importador-db-1.0.0.jar
```

### Caracteres especiales incorrectos
- Verificar encoding UTF-8 en la BD
- MySQL: `ALTER DATABASE ... CHARACTER SET utf8mb4;`

## 📈 Rendimiento

- **Batch Inserts**: 1000 registros por defecto
- **Streaming**: Soporte para archivos Excel grandes
- **Pool de Conexiones**: 10 conexiones máximo
- **Transacciones**: Commit automático cada batch

## 🎯 Casos de Uso

### 1. Migración de Datos
Importar datos existentes desde Excel a una nueva base de datos.

### 2. Carga Inicial
Popular tablas nuevas con datos de catálogos o inventarios.

### 3. Actualizaciones Masivas
Importar actualizaciones de precios, stock, etc.

### 4. Integración de Datos
Consolidar datos de múltiples fuentes Excel en una BD centralizada.

### 5. Validación de Datos
Usar dry-run para validar estructura antes de importar.

## 📞 Soporte

Para reportar bugs o solicitar funcionalidades:
1. Crear issue en el repositorio
2. Incluir logs de `logs/importador.log`
3. Describir pasos para reproducir el problema

## 🙏 Créditos

Desarrollado por: **Alberto** - Desarrollador Senior Java
Versión: **1.0.0**
Fecha: **Octubre 2025**

## 📝 Licencia

Este proyecto está bajo licencia MIT.

---

## ✨ Próximos Pasos Recomendados

1. ✅ **Ejecutar la aplicación**: `run.bat` o `mvn javafx:run`
2. ✅ **Probar con datos de ejemplo**: `ejemplo.csv`
3. ✅ **Configurar tu base de datos**: Usar scripts en `ejemplos/sql/`
4. ✅ **Importar tus propios datos**: Crear tu archivo Excel
5. ✅ **Personalizar**: Ajustar colores, agregar funcionalidades

## 🎉 ¡Proyecto Completado!

Todos los requisitos funcionales y técnicos han sido implementados:
- ✅ GUI moderna con JavaFX
- ✅ Soporte multi-motor (4 bases de datos)
- ✅ Inferencia automática de tipos
- ✅ Manejo de autoincrement por motor
- ✅ Seguridad completa
- ✅ Tests unitarios
- ✅ Documentación completa
- ✅ Ejemplos y scripts SQL
- ✅ Sistema de reportes

**¡Disfruta usando ImportadorDB!** 🚀
