<p align="center">
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 25"/>
  <img src="https://img.shields.io/badge/JavaFX-25-1a73e8?style=for-the-badge&logo=java&logoColor=white" alt="JavaFX 25"/>
  <img src="https://img.shields.io/badge/Maven-3.6+-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white" alt="Maven"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="License MIT"/>
</p>

<h1 align="center">📊 ImportadorDB</h1>

<p align="center">
  <strong>Herramienta profesional para importar archivos Excel a bases de datos relacionales</strong>
  La herramienta nace de la necesidad de simplificar y agilizar el proceso de migración de datos desde hojas de cálculo Excel hacia bases de datos relacionales populares como MySQL, PostgreSQL, MariaDB y Firebird. Muchas organizaciones manejan grandes volúmenes de datos en formatos Excel y requieren una solución eficiente, segura y fácil de usar para transferir estos datos a sus sistemas de gestión de bases de datos.
</p>

<p align="center">
  <em>Importa archivos .xlsx y .xls a MySQL, PostgreSQL, MariaDB y Firebird con una interfaz moderna y amigable</em>
</p>

---

## ✨ Características

| Característica | Descripción |
|----------------|-------------|
| 📁 **Multi-formato** | Soporte completo para archivos Excel (.xlsx, .xls) incluyendo archivos grandes con streaming |
| 🗄️ **Multi-motor** | Compatible con MySQL, PostgreSQL, MariaDB y Firebird |
| 🎨 **UI Moderna** | Interfaz gráfica JavaFX con componentes Material Design |
| 🔍 **Mapeo Inteligente** | Inferencia automática de tipos de datos analizando el contenido |
| 👁️ **Previsualización** | Vista previa de datos antes de importar |
| ⚡ **Alto Rendimiento** | Batch inserts configurables y pool de conexiones HikariCP |
| 🔒 **Seguridad** | Cifrado AES de credenciales y PreparedStatements anti-SQL injection |
| 📋 **Reportes** | Exportación de resultados en TXT, JSON y HTML |

---

## 🚀 Inicio Rápido

### Requisitos

- **Java 25+** ([Microsoft OpenJDK](https://learn.microsoft.com/es-es/java/openjdk/download) o [Eclipse Adoptium](https://adoptium.net/))
- **Maven 3.6+** ([Descargar](https://maven.apache.org/download.cgi))
- **Base de datos**: MySQL 8.0+ | PostgreSQL 12+ | MariaDB 10.5+ | Firebird 3.0+

### Instalación

```bash
# Clonar el repositorio
git clone https://github.com/tu-usuario/importador-db.git
cd importador-db

# Compilar y generar JAR ejecutable
mvn clean package -DskipTests

# Ejecutar la aplicación
java -jar target/importador-db-1.0.0.jar
```

### Scripts de Conveniencia (Windows)

```batch
:: Compilar el proyecto
build.bat

:: Ejecutar la aplicación
run.bat
```

---

## 📖 Guía de Uso

### 1. Cargar Archivo Excel

1. Haz clic en **"Examinar..."** y selecciona tu archivo `.xlsx` o `.xls`
2. Haz clic en **"Cargar Hojas"** para listar las hojas disponibles
3. Selecciona las hojas que deseas importar

### 2. Configurar Mapeo

1. Haz clic en **"Inferir Mapeo Automático"** para detectar tipos de datos
2. El sistema analiza las primeras 200 filas para una inferencia precisa
3. Puedes editar manualmente los nombres y tipos de columnas
4. Usa **"Previsualizar"** para ver los datos antes de importar

### 3. Configurar Base de Datos

| Campo | Descripción |
|-------|-------------|
| **Motor** | MySQL, PostgreSQL, MariaDB o Firebird |
| **Host** | Dirección del servidor (ej: `localhost`) |
| **Puerto** | Puerto de conexión (ej: `3306` para MySQL) |
| **Base de datos** | Nombre de la base de datos destino |
| **Usuario/Contraseña** | Credenciales de acceso |

### 4. Opciones de Importación

| Opción | Descripción |
|--------|-------------|
| **Crear tabla** | Crea la tabla si no existe |
| **Sobrescribir** | Elimina datos existentes antes de importar |
| **Append** | Agrega datos a la tabla existente |
| **Dry Run** | Simula la importación sin escribir en la BD |
| **Batch Size** | Registros por lote (default: 1000) |

---

## 🏗️ Arquitectura

El proyecto sigue el patrón **MVC (Model-View-Controller)** con una arquitectura de capas bien definida:

```
src/main/java/com/lc/importador/
├── Main.java                    # Punto de entrada
├── MainApp.java                 # Aplicación JavaFX
├── controller/
│   └── MainController.java      # Controlador principal
├── model/
│   ├── DatabaseConfig.java      # Configuración de conexión
│   ├── DatabaseEngine.java      # Enum de motores soportados
│   ├── ColumnMapping.java       # Mapeo de columnas Excel → SQL
│   ├── ExcelSheet.java          # Modelo de hoja Excel
│   ├── ImportOptions.java       # Opciones de importación
│   ├── ImportResult.java        # Resultado de importación
│   └── SqlDataType.java         # Tipos de datos SQL
└── service/
    ├── ExcelReaderService.java         # Lectura de Excel (Apache POI)
    ├── DatabaseConnectionService.java  # Pool de conexiones (HikariCP)
    ├── ImportService.java              # Lógica de importación
    ├── ReportService.java              # Generación de reportes
    └── EncryptionService.java          # Cifrado de credenciales
```

Para más detalles técnicos, consulta la [documentación de arquitectura](docs/ARCHITECTURE.md).

---

## 🛠️ Stack Tecnológico

| Categoría | Tecnología | Versión |
|-----------|------------|---------|
| **UI** | JavaFX | 25.0.1 |
| **Componentes UI** | MaterialFX | 11.17.0 |
| **Excel** | Apache POI | 5.4.0 |
| **Conexiones** | HikariCP | 6.2.1 |
| **MySQL** | mysql-connector-j | 9.2.0 |
| **PostgreSQL** | postgresql | 42.7.5 |
| **MariaDB** | mariadb-java-client | 3.5.3 |
| **Firebird** | jaybird | 6.0.0 |
| **Logging** | SLF4J + Logback | 2.0.17 / 1.5.16 |
| **JSON** | Gson | 2.12.1 |
| **Testing** | JUnit 5 + Mockito | 5.12.0 / 5.15.2 |

---

## 🧪 Testing

```bash
# Ejecutar todas las pruebas
mvn test

# Ejecutar pruebas con reporte detallado
mvn test -Dsurefire.useFile=false
```

---

## 📁 Ejemplos

El directorio `ejemplos/` contiene scripts SQL para configurar bases de datos de prueba:

```bash
ejemplos/
├── README.md
└── sql/
    ├── mysql_setup.sql      # Setup para MySQL
    ├── postgresql_setup.sql # Setup para PostgreSQL
    ├── mariadb_setup.sql    # Setup para MariaDB
    └── firebird_setup.sql   # Setup para Firebird
```

---

## 🔧 Desarrollo

### Compilar sin tests
```bash
mvn clean compile
```

### Ejecutar en modo desarrollo
```bash
mvn javafx:run
```

### Generar JAR ejecutable
```bash
mvn clean package
```

El JAR generado incluye todas las dependencias y se encuentra en `target/importador-db-1.0.0.jar`.

---

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más detalles.

---

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Haz un fork del proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit de tus cambios (`git commit -m 'Add: AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

---

<p align="center">
  Desarrollado con ❤️ por RafaLopezZz
</p>
