# 🏗️ Arquitectura de ImportadorDB

## Visión General

ImportadorDB es una aplicación JavaFX que sigue el patrón **MVC (Model-View-Controller)** con una clara separación de responsabilidades.

### Principios de Diseño

- ✅ Separación de responsabilidades (SRP)
- ✅ Inmutabilidad donde es posible
- ✅ Programación orientada a interfaces
- ✅ Manejo robusto de errores
- ✅ Logging comprehensivo

---

## Estructura del Proyecto

```
importador-db/
├── pom.xml                              # Configuración Maven
├── build.bat / run.bat                  # Scripts de utilidad
├── src/
│   ├── main/
│   │   ├── java/com/lc/importador/
│   │   │   ├── Main.java                # Punto de entrada
│   │   │   ├── MainApp.java             # Aplicación JavaFX
│   │   │   ├── controller/              # Controladores MVC
│   │   │   ├── model/                   # Modelos de dominio
│   │   │   └── service/                 # Lógica de negocio
│   │   └── resources/
│   │       ├── fxml/                    # Layouts de UI
│   │       ├── styles/                  # CSS
│   │       ├── database.properties      # Config por defecto
│   │       └── logback.xml              # Config de logging
│   └── test/                            # Tests unitarios
└── ejemplos/                            # Scripts SQL de ejemplo
```

---

## Capas de la Aplicación

### 1. Capa de Modelo (`model/`)

| Clase | Responsabilidad |
|-------|-----------------|
| `DatabaseEngine` | Enum con motores soportados (MySQL, PostgreSQL, MariaDB, Firebird) |
| `DatabaseConfig` | Configuración inmutable de conexión |
| `SqlDataType` | Enum de tipos de datos SQL con equivalencias entre motores |
| `ColumnMapping` | Mapeo columna Excel → columna SQL |
| `ExcelSheet` | Modelo de hoja Excel con metadatos |
| `ImportOptions` | Opciones de importación (batch size, dry-run, etc.) |
| `ImportResult` | Resultado de importación con estadísticas |

### 2. Capa de Servicios (`service/`)

| Servicio | Responsabilidad |
|----------|-----------------|
| `ExcelReaderService` | Lectura de archivos Excel con Apache POI (streaming para archivos grandes) |
| `DatabaseConnectionService` | Pool de conexiones HikariCP, test de conexión |
| `ImportService` | Lógica principal de importación con transacciones |
| `ReportService` | Generación de reportes (TXT, JSON, HTML) |
| `EncryptionService` | Cifrado AES-256 de credenciales |

### 3. Capa de Controlador (`controller/`)

| Controlador | Responsabilidad |
|-------------|-----------------|
| `MainController` | Controlador principal vinculado a `main-view.fxml`. Coordina UI y servicios |

### 4. Capa de Vista (`resources/fxml/` y `resources/styles/`)

- **main-view.fxml**: Layout principal de la aplicación
- **application.css**: Estilos personalizados con temática Material Design

---

## Flujo de Datos

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   Excel     │────▶│ ExcelReaderService│────▶│  List<Object[]> │
│   (.xlsx)   │     │  (Apache POI)     │     │   (raw data)    │
└─────────────┘     └──────────────────┘     └────────┬────────┘
                                                      │
                    ┌──────────────────┐              │
                    │  MainController   │◀─────────────┘
                    │  (coordinación)   │
                    └────────┬─────────┘
                             │
         ┌───────────────────┼───────────────────┐
         ▼                   ▼                   ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│ ColumnMapping   │  │  ImportOptions  │  │ DatabaseConfig  │
│ (mapeo columnas)│  │ (opciones)      │  │ (conexión)      │
└────────┬────────┘  └────────┬────────┘  └────────┬────────┘
         │                    │                    │
         └────────────────────┼────────────────────┘
                              ▼
                    ┌──────────────────┐
                    │  ImportService    │
                    │ (batch inserts)   │
                    └────────┬─────────┘
                             │
                             ▼
                    ┌──────────────────┐
                    │  Base de Datos   │
                    │ (via HikariCP)   │
                    └──────────────────┘
```

---

## Características Técnicas

### Importación Eficiente

- **Batch Inserts**: Los registros se insertan en lotes (default: 1000) para optimizar rendimiento
- **Streaming**: Archivos Excel grandes se procesan con `SXSSFWorkbook` para bajo consumo de memoria
- **Transacciones**: Soporte completo con rollback automático en caso de error

### Seguridad

- **PreparedStatements**: Prevención de SQL Injection
- **Cifrado AES-256**: Credenciales pueden cifrarse en memoria
- **Sin logging de passwords**: Las contraseñas nunca se escriben en logs

### Pool de Conexiones

HikariCP configurado con:
- Pool mínimo: 1 conexión
- Pool máximo: 10 conexiones
- Timeout de conexión: 30 segundos
- Tiempo máximo de vida: 30 minutos

---

## Configuración

### database.properties

```properties
db.engine=MYSQL
db.host=localhost
db.port=3306
db.database=importador_db
db.username=root
db.password=
```

### logback.xml

- **Nivel por defecto**: INFO
- **Salida**: Consola + archivo `logs/importador.log`
- **Rolling**: Archivos diarios con retención de 30 días

---

## Testing

- **JUnit 5**: Tests unitarios para servicios y modelos
- **Mockito**: Mocking de dependencias
- **TestFX**: Tests de integración para componentes JavaFX

---

## Extensibilidad

### Agregar Nuevo Motor de BD

1. Añadir entrada en `DatabaseEngine.java`:
   ```java
   ORACLE("Oracle", "jdbc:oracle:thin:@{host}:{port}:{database}", "oracle.jdbc.OracleDriver")
   ```

2. Implementar método `getAutoIncrementClause()` para el nuevo motor

3. Añadir dependencia JDBC en `pom.xml`

### Agregar Nuevo Tipo de Dato SQL

1. Añadir entrada en `SqlDataType.java` con equivalencias para cada motor

2. Actualizar lógica de inferencia en `ExcelReaderService.inferSqlType()`
