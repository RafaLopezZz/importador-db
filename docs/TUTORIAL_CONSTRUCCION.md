# 🎓 Tutorial: Construye ImportadorDB desde Cero

## 📚 Índice
- [Introducción](#introducción)
- [Requisitos Previos](#requisitos-previos)
- [Parte 1: Configuración del Proyecto](#parte-1-configuración-del-proyecto)
- [Parte 2: Modelos de Dominio](#parte-2-modelos-de-dominio)
- [Parte 3: Servicios de Negocio](#parte-3-servicios-de-negocio)
- [Parte 4: Interfaz Gráfica JavaFX](#parte-4-interfaz-gráfica-javafx)
- [Parte 5: Controlador y Lógica de UI](#parte-5-controlador-y-lógica-de-ui)
- [Parte 6: Pruebas Unitarias](#parte-6-pruebas-unitarias)
- [Parte 7: Empaquetado y Distribución](#parte-7-empaquetado-y-distribución)
- [Apéndices](#apéndices)

---

## 🎯 Introducción

Este tutorial te guiará paso a paso para construir **ImportadorDB**, una aplicación JavaFX profesional que importa datos de archivos Excel a bases de datos relacionales (MySQL, PostgreSQL, MariaDB, Firebird).

**¿Qué aprenderás?**
- ✅ Arquitectura MVC en JavaFX
- ✅ Manejo de archivos Excel con Apache POI
- ✅ Conexiones JDBC y connection pooling (HikariCP)
- ✅ Interfaces gráficas modernas con FXML y CSS
- ✅ Programación concurrente (Tasks y Threads)
- ✅ Logging con SLF4J/Logback
- ✅ Testing con JUnit 5 y Mockito
- ✅ Build automation con Maven
- ✅ Cifrado de contraseñas con AES

**Tiempo estimado:** 20-30 horas (distribuidas en 7 sesiones)

**Nivel:** Intermedio-Avanzado (requiere conocimientos de Java y POO)

---

## 🔧 Requisitos Previos

### Software Necesario
```
✓ JDK 17 o superior (https://adoptium.net/)
✓ Maven 3.8+ (https://maven.apache.org/)
✓ IDE (IntelliJ IDEA, Eclipse, o VS Code con extensiones Java)
✓ Git (opcional, para control de versiones)
✓ MySQL/PostgreSQL (para pruebas)
```

### Conocimientos Previos
- ☑️ Java básico (clases, herencia, interfaces)
- ☑️ Conceptos de bases de datos y SQL
- ☑️ Uso básico de Maven
- ☑️ (Opcional) JavaFX básico

### Verificar Instalación
```powershell
# Verificar Java
java -version
# Debe mostrar: openjdk version "17.x.x" o superior

# Verificar Maven
mvn -version
# Debe mostrar: Apache Maven 3.x.x
```

---

## 📦 Parte 1: Configuración del Proyecto

### Paso 1.1: Crear Estructura Maven

**Objetivo:** Crear la estructura básica del proyecto Maven.

1. **Crear directorio del proyecto:**
```powershell
mkdir importador-db
cd importador-db
```

2. **Crear estructura de directorios:**
```powershell
mkdir -p src/main/java/com/lc/importador
mkdir -p src/main/resources/fxml
mkdir -p src/main/resources/styles
mkdir -p src/test/java/com/lc/importador
mkdir -p logs
mkdir -p ejemplos/sql
```

3. **Crear `pom.xml`:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.lc.importador</groupId>
    <artifactId>importador-db</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>ImportadorDB</name>
    <description>Importador de Excel a Base de Datos con GUI JavaFX</description>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <javafx.version>21.0.1</javafx.version>
        <poi.version>5.2.5</poi.version>
    </properties>

    <dependencies>
        <!-- JavaFX Core -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>

        <!-- Apache POI para Excel -->
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi</artifactId>
            <version>${poi.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>${poi.version}</version>
        </dependency>

        <!-- Drivers JDBC -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.2.0</version>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <version>42.7.1</version>
        </dependency>
        <dependency>
            <groupId>org.mariadb.jdbc</groupId>
            <artifactId>mariadb-java-client</artifactId>
            <version>3.3.1</version>
        </dependency>
        <dependency>
            <groupId>org.firebirdsql.jdbc</groupId>
            <artifactId>jaybird</artifactId>
            <version>5.0.3.java11</version>
        </dependency>

        <!-- HikariCP - Connection Pooling -->
        <dependency>
            <groupId>com.zaxxer</groupId>
            <artifactId>HikariCP</artifactId>
            <version>5.1.0</version>
        </dependency>

        <!-- Logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>2.0.9</version>
        </dependency>
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>1.4.14</version>
        </dependency>

        <!-- Gson para JSON -->
        <dependency>
            <groupId>com.google.code.gson</groupId>
            <artifactId>gson</artifactId>
            <version>2.10.1</version>
        </dependency>

        <!-- Apache Commons Codec para cifrado -->
        <dependency>
            <groupId>commons-codec</groupId>
            <artifactId>commons-codec</artifactId>
            <version>1.16.0</version>
        </dependency>

        <!-- UI Libraries -->
        <dependency>
            <groupId>org.controlsfx</groupId>
            <artifactId>controlsfx</artifactId>
            <version>11.2.0</version>
        </dependency>
        <dependency>
            <groupId>io.github.palexdev</groupId>
            <artifactId>materialfx</artifactId>
            <version>11.17.0</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.1</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>5.8.0</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Compilador Java -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>

            <!-- Maven Shade para JAR ejecutable -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.5.1</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.lc.importador.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <!-- JavaFX Maven Plugin -->
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.lc.importador.MainApp</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Paso 1.2: Configurar Logging

**Objetivo:** Configurar el sistema de logs para debugging y monitoreo.

**Crear `src/main/resources/logback.xml`:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <file>logs/importador.log</file>
        <append>true</append>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

### Paso 1.3: Configuración de Base de Datos

**Crear `src/main/resources/database.properties`:**
```properties
# Configuración por defecto de base de datos
db.engine=MYSQL
db.host=localhost
db.port=3306
db.database=importador_db
db.username=root
db.password=
db.encrypt.password=false
```

**✅ Verificación:**
```powershell
mvn clean compile
# Debe compilar sin errores
```

**🎓 ¿Qué aprendiste?**
- Estructura estándar Maven (src/main/java, src/main/resources, src/test)
- Gestión de dependencias con Maven
- Configuración de logging con Logback
- Properties files para configuración

---

## 🎭 Parte 2: Modelos de Dominio

**Objetivo:** Crear las clases que representan las entidades de nuestro dominio.

### Paso 2.1: Enum DatabaseEngine

**Propósito:** Representar los motores de BD soportados.

**Crear `src/main/java/com/lc/importador/model/DatabaseEngine.java`:**
```java
package com.lc.importador.model;

/**
 * Enumeración de motores de base de datos soportados
 */
public enum DatabaseEngine {
    MYSQL("MySQL", "com.mysql.cj.jdbc.Driver", 
          "jdbc:mysql://{host}:{port}/{database}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", 
          3306),
    MARIADB("MariaDB", "org.mariadb.jdbc.Driver", 
            "jdbc:mariadb://{host}:{port}/{database}", 
            3306),
    POSTGRESQL("PostgreSQL", "org.postgresql.Driver", 
               "jdbc:postgresql://{host}:{port}/{database}", 
               5432),
    FIREBIRD("Firebird", "org.firebirdsql.jdbc.FBDriver", 
             "jdbc:firebirdsql://{host}:{port}/{database}?encoding=UTF8", 
             3050);

    private final String displayName;
    private final String driverClass;
    private final String urlTemplate;
    private final int defaultPort;

    DatabaseEngine(String displayName, String driverClass, String urlTemplate, int defaultPort) {
        this.displayName = displayName;
        this.driverClass = driverClass;
        this.urlTemplate = urlTemplate;
        this.defaultPort = defaultPort;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDriverClass() {
        return driverClass;
    }

    public String getUrlTemplate() {
        return urlTemplate;
    }

    public int getDefaultPort() {
        return defaultPort;
    }

    /**
     * Construye la URL JDBC reemplazando placeholders
     */
    public String buildUrl(String host, int port, String database) {
        return urlTemplate
                .replace("{host}", host)
                .replace("{port}", String.valueOf(port))
                .replace("{database}", database);
    }

    /**
     * Retorna el tipo de columna para ID según el motor
     */
    public String getIdColumnType() {
        return switch (this) {
            case MYSQL, MARIADB -> "BIGINT PRIMARY KEY AUTO_INCREMENT";
            case POSTGRESQL -> "BIGSERIAL PRIMARY KEY";
            case FIREBIRD -> "BIGINT PRIMARY KEY GENERATED BY DEFAULT AS IDENTITY";
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
```

**🎓 Conceptos clave:**
- **Enum con propiedades**: Cada constante tiene campos asociados
- **Template pattern**: URLs con placeholders (`{host}`, `{port}`)
- **Switch expressions**: Sintaxis moderna de Java 17
- **Abstracción de diferencias**: Cada BD tiene sintaxis diferente para autoincremento

### Paso 2.2: Clase DatabaseConfig

**Propósito:** Encapsular la configuración de conexión.

**Crear `src/main/java/com/lc/importador/model/DatabaseConfig.java`:**
```java
package com.lc.importador.model;

import java.util.Objects;

/**
 * Configuración de conexión a base de datos
 * Patrón: Value Object (inmutable)
 */
public class DatabaseConfig {
    private final DatabaseEngine engine;
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    private final boolean encryptPassword;

    public DatabaseConfig(DatabaseEngine engine, String host, int port, 
                         String database, String username, String password,
                         boolean encryptPassword) {
        this.engine = Objects.requireNonNull(engine, "Engine no puede ser null");
        this.host = Objects.requireNonNull(host, "Host no puede ser null");
        this.port = port;
        this.database = Objects.requireNonNull(database, "Database no puede ser null");
        this.username = Objects.requireNonNull(username, "Username no puede ser null");
        this.password = password != null ? password : "";
        this.encryptPassword = encryptPassword;
    }

    /**
     * Genera la URL JDBC completa
     */
    public String getJdbcUrl() {
        return engine.buildUrl(host, port, database);
    }

    // Getters
    public DatabaseEngine getEngine() { return engine; }
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getDatabase() { return database; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public boolean isEncryptPassword() { return encryptPassword; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DatabaseConfig that = (DatabaseConfig) o;
        return port == that.port &&
               engine == that.engine &&
               Objects.equals(host, that.host) &&
               Objects.equals(database, that.database) &&
               Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(engine, host, port, database, username);
    }

    @Override
    public String toString() {
        return String.format("DatabaseConfig{engine=%s, host=%s, port=%d, database=%s, username=%s}",
                engine, host, port, database, username);
    }
}
```

**🎓 Conceptos clave:**
- **Inmutabilidad**: Todos los campos son `final`
- **Value Object**: Se compara por valor, no por identidad
- **Defensive copying**: Validación de nulls en constructor
- **Security**: Password no aparece en `toString()`

### Paso 2.3: Enum SqlDataType

**Propósito:** Tipos de datos SQL con mapeos por motor.

**Crear `src/main/java/com/lc/importador/model/SqlDataType.java`:**
```java
package com.lc.importador.model;

/**
 * Tipos de datos SQL soportados con mapeos por motor de BD
 */
public enum SqlDataType {
    BIGINT("BIGINT", "Entero largo (64-bit)"),
    INTEGER("INTEGER", "Entero (32-bit)"),
    DECIMAL("DECIMAL(18,2)", "Decimal con 2 decimales"),
    VARCHAR("VARCHAR(255)", "Texto corto"),
    TEXT("TEXT", "Texto largo"),
    DATE("DATE", "Fecha sin hora"),
    TIMESTAMP("TIMESTAMP", "Fecha y hora"),
    BOOLEAN("BOOLEAN", "Verdadero/Falso");

    private final String defaultType;
    private final String description;

    SqlDataType(String defaultType, String description) {
        this.defaultType = defaultType;
        this.description = description;
    }

    /**
     * Retorna el tipo SQL apropiado según el motor de BD
     */
    public String getSqlType(DatabaseEngine engine) {
        return switch (this) {
            case BOOLEAN -> switch (engine) {
                case MYSQL, MARIADB -> "BOOLEAN";  // TINYINT(1)
                case POSTGRESQL -> "BOOLEAN";
                case FIREBIRD -> "SMALLINT";  // 0/1
            };
            case TEXT -> switch (engine) {
                case MYSQL, MARIADB -> "TEXT";
                case POSTGRESQL -> "TEXT";
                case FIREBIRD -> "BLOB SUB_TYPE TEXT";
            };
            case TIMESTAMP -> switch (engine) {
                case MYSQL, MARIADB -> "TIMESTAMP DEFAULT CURRENT_TIMESTAMP";
                case POSTGRESQL -> "TIMESTAMP DEFAULT CURRENT_TIMESTAMP";
                case FIREBIRD -> "TIMESTAMP DEFAULT CURRENT_TIMESTAMP";
            };
            default -> defaultType;
        };
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name() + " (" + description + ")";
    }
}
```

**🎓 Conceptos clave:**
- **Nested switch**: Switch dentro de otro switch
- **Abstracción de diferencias**: Firebird usa `BLOB SUB_TYPE TEXT` vs `TEXT`
- **Default fallback**: Si no hay caso especial, usa `defaultType`

### Paso 2.4: Clase ExcelSheet

**Propósito:** Metadatos de una hoja Excel.

**Crear `src/main/java/com/lc/importador/model/ExcelSheet.java`:**
```java
package com.lc.importador.model;

import javafx.beans.property.*;

/**
 * Representa una hoja de Excel con metadatos
 * Usa JavaFX Properties para binding con UI
 */
public class ExcelSheet {
    private final StringProperty sheetName;
    private final IntegerProperty sheetIndex;
    private final IntegerProperty rowCount;
    private final IntegerProperty columnCount;
    private final BooleanProperty selected;
    private final BooleanProperty hasHeader;

    public ExcelSheet(String sheetName, int sheetIndex, int rowCount, int columnCount) {
        this.sheetName = new SimpleStringProperty(sheetName);
        this.sheetIndex = new SimpleIntegerProperty(sheetIndex);
        this.rowCount = new SimpleIntegerProperty(rowCount);
        this.columnCount = new SimpleIntegerProperty(columnCount);
        this.selected = new SimpleBooleanProperty(false);
        this.hasHeader = new SimpleBooleanProperty(true); // Por defecto true
    }

    // Properties (para binding JavaFX)
    public StringProperty sheetNameProperty() { return sheetName; }
    public IntegerProperty sheetIndexProperty() { return sheetIndex; }
    public IntegerProperty rowCountProperty() { return rowCount; }
    public IntegerProperty columnCountProperty() { return columnCount; }
    public BooleanProperty selectedProperty() { return selected; }
    public BooleanProperty hasHeaderProperty() { return hasHeader; }

    // Getters tradicionales
    public String getSheetName() { return sheetName.get(); }
    public int getSheetIndex() { return sheetIndex.get(); }
    public int getRowCount() { return rowCount.get(); }
    public int getColumnCount() { return columnCount.get(); }
    public boolean isSelected() { return selected.get(); }
    public boolean isHasHeader() { return hasHeader.get(); }

    // Setters
    public void setSelected(boolean selected) { this.selected.set(selected); }
    public void setHasHeader(boolean hasHeader) { this.hasHeader.set(hasHeader); }

    @Override
    public String toString() {
        return String.format("ExcelSheet{name='%s', index=%d, rows=%d, cols=%d}",
                sheetName.get(), sheetIndex.get(), rowCount.get(), columnCount.get());
    }
}
```

**🎓 Conceptos clave:**
- **JavaFX Properties**: Permiten binding bidireccional con UI
- **Observer pattern**: Los cambios se propagan automáticamente
- **Convención**: Métodos `xxxProperty()` retornan la property

### Paso 2.5: Clase ColumnMapping

**Propósito:** Mapeo entre columna Excel y SQL.

**Crear `src/main/java/com/lc/importador/model/ColumnMapping.java`:**
```java
package com.lc.importador.model;

import javafx.beans.property.*;

/**
 * Mapeo entre columna Excel y columna SQL
 */
public class ColumnMapping {
    private final BooleanProperty included;
    private final StringProperty excelColumnName;
    private final StringProperty sqlColumnName;
    private final ObjectProperty<SqlDataType> sqlDataType;
    private final StringProperty sampleData;

    public ColumnMapping(String excelColumnName, String sqlColumnName, 
                        SqlDataType sqlDataType, String sampleData) {
        this.included = new SimpleBooleanProperty(true);
        this.excelColumnName = new SimpleStringProperty(excelColumnName);
        this.sqlColumnName = new SimpleStringProperty(sqlColumnName);
        this.sqlDataType = new SimpleObjectProperty<>(sqlDataType);
        this.sampleData = new SimpleStringProperty(sampleData);
    }

    // Properties
    public BooleanProperty includedProperty() { return included; }
    public StringProperty excelColumnNameProperty() { return excelColumnName; }
    public StringProperty sqlColumnNameProperty() { return sqlColumnName; }
    public ObjectProperty<SqlDataType> sqlDataTypeProperty() { return sqlDataType; }
    public StringProperty sampleDataProperty() { return sampleData; }

    // Getters
    public boolean isIncluded() { return included.get(); }
    public String getExcelColumnName() { return excelColumnName.get(); }
    public String getSqlColumnName() { return sqlColumnName.get(); }
    public SqlDataType getSqlDataType() { return sqlDataType.get(); }
    public String getSampleData() { return sampleData.get(); }

    // Setters
    public void setIncluded(boolean included) { this.included.set(included); }
    public void setSqlColumnName(String name) { this.sqlColumnName.set(name); }
    public void setSqlDataType(SqlDataType type) { this.sqlDataType.set(type); }
}
```

### Paso 2.6: Clase ImportOptions

**Propósito:** Opciones de importación.

**Crear `src/main/java/com/lc/importador/model/ImportOptions.java`:**
```java
package com.lc.importador.model;

/**
 * Opciones de configuración para la importación
 */
public class ImportOptions {
    private boolean createTable = true;
    private boolean overwrite = false;
    private boolean append = false;
    private boolean dryRun = false;
    private boolean useTransactions = true;
    private int batchSize = 1000;

    // Getters
    public boolean isCreateTable() { return createTable; }
    public boolean isOverwrite() { return overwrite; }
    public boolean isAppend() { return append; }
    public boolean isDryRun() { return dryRun; }
    public boolean isUseTransactions() { return useTransactions; }
    public int getBatchSize() { return batchSize; }

    // Setters con validación
    public void setCreateTable(boolean createTable) {
        this.createTable = createTable;
    }

    public void setOverwrite(boolean overwrite) {
        if (overwrite && append) {
            throw new IllegalStateException("No se puede usar overwrite y append simultáneamente");
        }
        this.overwrite = overwrite;
    }

    public void setAppend(boolean append) {
        if (append && overwrite) {
            throw new IllegalStateException("No se puede usar append y overwrite simultáneamente");
        }
        this.append = append;
    }

    public void setDryRun(boolean dryRun) {
        this.dryRun = dryRun;
    }

    public void setUseTransactions(boolean useTransactions) {
        this.useTransactions = useTransactions;
    }

    public void setBatchSize(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size debe ser mayor que 0");
        }
        this.batchSize = batchSize;
    }

    @Override
    public String toString() {
        return String.format("ImportOptions{createTable=%b, overwrite=%b, append=%b, dryRun=%b, batchSize=%d}",
                createTable, overwrite, append, dryRun, batchSize);
    }
}
```

**🎓 Conceptos clave:**
- **Validación en setters**: Previene estados inválidos
- **Business rules**: Overwrite y append son mutuamente exclusivos

### Paso 2.7: Clase ImportResult

**Propósito:** Resultado de una importación.

**Crear `src/main/java/com/lc/importador/model/ImportResult.java`:**
```java
package com.lc.importador.model;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de una operación de importación
 */
public class ImportResult {
    private String tableName;
    private boolean success = false;
    private long rowsProcessed = 0;
    private long rowsInserted = 0;
    private long rowsSkipped = 0;
    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private String executedSql;
    private Instant startTime;
    private Instant endTime;

    public ImportResult() {
        this.startTime = Instant.now();
    }

    /**
     * Marca la importación como finalizada
     */
    public void finish() {
        this.endTime = Instant.now();
    }

    /**
     * Retorna la duración de la importación
     */
    public Duration getDuration() {
        if (endTime == null) {
            return Duration.between(startTime, Instant.now());
        }
        return Duration.between(startTime, endTime);
    }

    /**
     * Retorna un resumen legible de la duración
     */
    public String getDurationSummary() {
        Duration duration = getDuration();
        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return String.format("%d segundos", seconds);
        } else if (seconds < 3600) {
            return String.format("%d minutos %d segundos", seconds / 60, seconds % 60);
        } else {
            return String.format("%d horas %d minutos", seconds / 3600, (seconds % 3600) / 60);
        }
    }

    // Métodos de utilidad
    public void addError(String error) {
        errors.add(error);
        success = false;
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }

    public void incrementRowsProcessed() {
        rowsProcessed++;
    }

    public void incrementRowsInserted() {
        rowsInserted++;
    }

    public void incrementRowsSkipped() {
        rowsSkipped++;
    }

    // Getters y Setters
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public long getRowsProcessed() { return rowsProcessed; }
    public long getRowsInserted() { return rowsInserted; }
    public long getRowsSkipped() { return rowsSkipped; }
    
    public List<String> getErrors() { return new ArrayList<>(errors); }
    public List<String> getWarnings() { return new ArrayList<>(warnings); }
    
    public String getExecutedSql() { return executedSql; }
    public void setExecutedSql(String sql) { this.executedSql = sql; }

    @Override
    public String toString() {
        return String.format("ImportResult{table=%s, success=%b, processed=%d, inserted=%d, duration=%s}",
                tableName, success, rowsProcessed, rowsInserted, getDurationSummary());
    }
}
```

**🎓 Conceptos clave:**
- **Instant y Duration**: API moderna de fecha/hora de Java 8+
- **Defensive copying**: `getErrors()` retorna copia para evitar modificaciones externas
- **Fluent API**: Métodos `increment*()` para uso conveniente

**✅ Verificación:**
```powershell
mvn clean compile
# Todos los modelos deben compilar sin errores
```

---

## 🔧 Parte 3: Servicios de Negocio

**Objetivo:** Implementar la lógica de negocio (lectura Excel, conexión BD, importación).

### Paso 3.1: EncryptionService

**Propósito:** Cifrar/descifrar contraseñas con AES.

**Crear `src/main/java/com/lc/importador/service/EncryptionService.java`:**
```java
package com.lc.importador.service;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Servicio de cifrado/descifrado de contraseñas usando AES
 */
public class EncryptionService {
    private static final Logger logger = LoggerFactory.getLogger(EncryptionService.class);
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY = "MySuperSecretKey1234567890123456"; // 32 bytes para AES-256
    
    /**
     * Cifra un texto plano
     */
    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            return plaintext;
        }
        
        try {
            // Generar IV aleatorio
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            // Preparar cipher
            SecretKeySpec secretKey = new SecretKeySpec(KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            // Cifrar
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            
            // Concatenar IV + datos cifrados
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            
            // Codificar en Base64
            return Base64.encodeBase64String(combined);
            
        } catch (Exception e) {
            logger.error("Error al cifrar", e);
            throw new RuntimeException("Error al cifrar contraseña", e);
        }
    }
    
    /**
     * Descifra un texto cifrado
     */
    public String decrypt(String ciphertext) {
        if (ciphertext == null || ciphertext.isEmpty()) {
            return ciphertext;
        }
        
        try {
            // Decodificar Base64
            byte[] combined = Base64.decodeBase64(ciphertext);
            
            // Extraer IV (primeros 16 bytes)
            byte[] iv = new byte[16];
            System.arraycopy(combined, 0, iv, 0, iv.length);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            // Extraer datos cifrados (resto)
            byte[] encrypted = new byte[combined.length - 16];
            System.arraycopy(combined, 16, encrypted, 0, encrypted.length);
            
            // Preparar cipher
            SecretKeySpec secretKey = new SecretKeySpec(KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            // Descifrar
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            logger.error("Error al descifrar", e);
            throw new RuntimeException("Error al descifrar contraseña", e);
        }
    }
}
```

**🎓 Conceptos clave:**
- **AES-256**: Algoritmo de cifrado simétrico estándar
- **CBC Mode**: Cipher Block Chaining con IV aleatorio
- **IV (Initialization Vector)**: Aleatorio para cada cifrado (seguridad)
- **Base64**: Codificación para almacenar bytes como texto

**⚠️ Nota de producción:**
```java
// En producción, la clave NO debe estar hardcodeada
// Opciones mejores:
// 1. Variables de entorno: System.getenv("ENCRYPTION_KEY")
// 2. Vault (HashiCorp Vault, AWS Secrets Manager)
// 3. PBKDF2 derivando de contraseña maestra
```

### Paso 3.2: DatabaseConnectionService

**Propósito:** Gestionar conexiones con pooling HikariCP.

**Crear `src/main/java/com/lc/importador/service/DatabaseConnectionService.java`:**
```java
package com.lc.importador.service;

import com.lc.importador.model.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio de gestión de conexiones con pooling HikariCP
 */
public class DatabaseConnectionService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionService.class);
    
    private final Map<String, HikariDataSource> dataSources = new HashMap<>();
    private final EncryptionService encryptionService = new EncryptionService();
    private DatabaseConfig currentConfig;
    
    /**
     * Prueba la conexión a la base de datos
     */
    public boolean testConnection(DatabaseConfig config) {
        logger.info("Probando conexión: {}", config);
        
        try (Connection conn = getConnection(config);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1")) {
            
            boolean hasResult = rs.next();
            logger.info("Conexión exitosa");
            return hasResult;
            
        } catch (SQLException e) {
            logger.error("Error al probar conexión", e);
            return false;
        }
    }
    
    /**
     * Obtiene una conexión del pool (o crea uno nuevo)
     */
    public Connection getConnection(DatabaseConfig config) throws SQLException {
        this.currentConfig = config;
        String key = buildKey(config);
        
        HikariDataSource dataSource = dataSources.get(key);
        if (dataSource == null || dataSource.isClosed()) {
            dataSource = createDataSource(config);
            dataSources.put(key, dataSource);
            logger.info("Pool de conexiones creado: {}", key);
        }
        
        return dataSource.getConnection();
    }
    
    /**
     * Obtiene conexión con configuración actual
     */
    public Connection getConnection() throws SQLException {
        if (currentConfig == null) {
            throw new IllegalStateException("No hay configuración de BD establecida");
        }
        return getConnection(currentConfig);
    }
    
    /**
     * Crea un nuevo DataSource HikariCP
     */
    private HikariDataSource createDataSource(DatabaseConfig config) {
        HikariConfig hikariConfig = new HikariConfig();
        
        // Configuración básica
        hikariConfig.setJdbcUrl(config.getJdbcUrl());
        hikariConfig.setUsername(config.getUsername());
        
        // Manejar contraseña cifrada si es necesario
        String password = config.getPassword();
        if (config.isEncryptPassword() && password != null && !password.isEmpty()) {
            password = encryptionService.decrypt(password);
        }
        hikariConfig.setPassword(password);
        
        // Driver class
        hikariConfig.setDriverClassName(config.getEngine().getDriverClass());
        
        // Pool settings
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);
        hikariConfig.setConnectionTimeout(30000); // 30 segundos
        hikariConfig.setIdleTimeout(600000); // 10 minutos
        hikariConfig.setMaxLifetime(1800000); // 30 minutos
        
        // Validación
        hikariConfig.setConnectionTestQuery("SELECT 1");
        
        return new HikariDataSource(hikariConfig);
    }
    
    /**
     * Construye clave única para identificar un pool
     */
    private String buildKey(DatabaseConfig config) {
        return String.format("%s_%s_%d_%s_%s",
                config.getEngine(),
                config.getHost(),
                config.getPort(),
                config.getDatabase(),
                config.getUsername());
    }
    
    /**
     * Cierra todos los pools de conexiones
     */
    public void closeAll() {
        logger.info("Cerrando {} pools de conexiones", dataSources.size());
        dataSources.values().forEach(HikariDataSource::close);
        dataSources.clear();
    }
    
    public DatabaseConfig getCurrentConfig() {
        return currentConfig;
    }
}
```

**🎓 Conceptos clave:**
- **Connection Pooling**: Reutiliza conexiones (mucho más rápido)
- **HikariCP**: El pool más rápido y eficiente de Java
- **Lazy initialization**: Pool se crea solo cuando se necesita
- **Cache de pools**: Reutiliza pools para misma configuración

### Paso 3.3: ExcelReaderService

**Propósito:** Leer archivos Excel con Apache POI.

**Crear `src/main/java/com/lc/importador/service/ExcelReaderService.java`:**
```java
package com.lc.importador.service;

import com.lc.importador.model.ColumnMapping;
import com.lc.importador.model.ExcelSheet;
import com.lc.importador.model.SqlDataType;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Servicio para leer archivos Excel
 */
public class ExcelReaderService {
    private static final Logger logger = LoggerFactory.getLogger(ExcelReaderService.class);
    private static final int MAX_SAMPLE_ROWS = 200;
    
    /**
     * Lee metadatos de todas las hojas del Excel
     */
    public List<ExcelSheet> readSheets(String filePath) throws IOException {
        logger.info("Leyendo hojas de: {}", filePath);
        List<ExcelSheet> sheets = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                int rowCount = sheet.getPhysicalNumberOfRows();
                int colCount = getColumnCount(sheet);
                
                ExcelSheet excelSheet = new ExcelSheet(
                    sheet.getSheetName(),
                    i,
                    rowCount,
                    colCount
                );
                sheets.add(excelSheet);
            }
        }
        
        logger.info("Total hojas leídas: {}", sheets.size());
        return sheets;
    }
    
    /**
     * Lee datos de una hoja para preview
     */
    public List<List<String>> readPreview(String filePath, int sheetIndex, int maxRows) 
            throws IOException {
        List<List<String>> data = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            int rowsRead = 0;
            
            for (Row row : sheet) {
                if (rowsRead >= maxRows) break;
                
                List<String> rowData = new ArrayList<>();
                for (int cn = 0; cn < row.getLastCellNum(); cn++) {
                    Cell cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.add(getCellValueAsString(cell));
                }
                
                data.add(rowData);
                rowsRead++;
            }
        }
        
        return data;
    }
    
    /**
     * Infiere tipos de datos SQL analizando el contenido
     */
    public List<ColumnMapping> inferColumnMappings(String filePath, ExcelSheet sheet, 
                                                   boolean hasHeader) throws IOException {
        List<ColumnMapping> mappings = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            Sheet excelSheet = workbook.getSheetAt(sheet.getSheetIndex());
            
            // Leer encabezados o generar nombres
            Row firstRow = excelSheet.getRow(hasHeader ? 0 : excelSheet.getFirstRowNum());
            if (firstRow == null) {
                throw new IOException("La hoja está vacía");
            }
            
            int colCount = firstRow.getLastCellNum();
            String[] headers = new String[colCount];
            
            for (int i = 0; i < colCount; i++) {
                if (hasHeader) {
                    Cell cell = firstRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    headers[i] = getCellValueAsString(cell);
                } else {
                    headers[i] = "columna_" + (i + 1);
                }
            }
            
            // Analizar datos para inferir tipos
            List<List<String>> sampleData = readSampleData(excelSheet, hasHeader, MAX_SAMPLE_ROWS);
            
            for (int col = 0; col < colCount; col++) {
                String excelName = headers[col];
                String sqlName = sanitizeSqlName(excelName);
                SqlDataType type = inferType(sampleData, col);
                String sample = getSample(sampleData, col);
                
                mappings.add(new ColumnMapping(excelName, sqlName, type, sample));
            }
        }
        
        logger.info("Columnas inferidas: {}", mappings.size());
        return mappings;
    }
    
    /**
     * Lee datos de muestra para análisis
     */
    private List<List<String>> readSampleData(Sheet sheet, boolean hasHeader, int maxRows) {
        List<List<String>> data = new ArrayList<>();
        int startRow = hasHeader ? 1 : 0;
        int rowsRead = 0;
        
        for (int i = startRow; i <= sheet.getLastRowNum() && rowsRead < maxRows; i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            List<String> rowData = new ArrayList<>();
            for (int cn = 0; cn < row.getLastCellNum(); cn++) {
                Cell cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                rowData.add(getCellValueAsString(cell));
            }
            
            data.add(rowData);
            rowsRead++;
        }
        
        return data;
    }
    
    /**
     * Infiere el tipo SQL analizando los valores
     */
    private SqlDataType inferType(List<List<String>> data, int columnIndex) {
        boolean allInteger = true;
        boolean allDecimal = true;
        boolean allBoolean = true;
        boolean allDate = true;
        int maxLength = 0;
        int nonEmptyCount = 0;
        
        for (List<String> row : data) {
            if (columnIndex >= row.size()) continue;
            
            String value = row.get(columnIndex);
            if (value == null || value.trim().isEmpty()) continue;
            
            nonEmptyCount++;
            maxLength = Math.max(maxLength, value.length());
            
            // Prueba Integer
            if (allInteger && !isInteger(value)) {
                allInteger = false;
            }
            
            // Prueba Decimal
            if (allDecimal && !isDecimal(value)) {
                allDecimal = false;
            }
            
            // Prueba Boolean
            if (allBoolean && !isBoolean(value)) {
                allBoolean = false;
            }
            
            // Prueba Date
            if (allDate && !isDate(value)) {
                allDate = false;
            }
        }
        
        // Sin datos → VARCHAR por defecto
        if (nonEmptyCount == 0) {
            return SqlDataType.VARCHAR;
        }
        
        // Determinar tipo
        if (allBoolean) return SqlDataType.BOOLEAN;
        if (allInteger) return SqlDataType.BIGINT;
        if (allDecimal) return SqlDataType.DECIMAL;
        if (allDate) return SqlDataType.DATE;
        
        // Texto: VARCHAR si es corto, TEXT si es largo
        return maxLength > 255 ? SqlDataType.TEXT : SqlDataType.VARCHAR;
    }
    
    /**
     * Obtiene una muestra de datos de una columna
     */
    private String getSample(List<List<String>> data, int columnIndex) {
        for (List<String> row : data) {
            if (columnIndex < row.size()) {
                String value = row.get(columnIndex);
                if (value != null && !value.trim().isEmpty()) {
                    return value.length() > 50 ? value.substring(0, 47) + "..." : value;
                }
            }
        }
        return "(vacío)";
    }
    
    /**
     * Limpia nombre para uso como columna SQL
     */
    private String sanitizeSqlName(String name) {
        return name
            .toLowerCase()
            .replaceAll("[^a-z0-9_]", "_")
            .replaceAll("_+", "_")
            .replaceAll("^_|_$", "");
    }
    
    /**
     * Convierte valor de celda a String
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    Date date = cell.getDateCellValue();
                    yield new SimpleDateFormat("yyyy-MM-dd").format(date);
                } else {
                    double value = cell.getNumericCellValue();
                    // Si es entero, no mostrar decimales
                    if (value == Math.floor(value)) {
                        yield String.valueOf((long) value);
                    } else {
                        yield String.valueOf(value);
                    }
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            case BLANK -> "";
            default -> "";
        };
    }
    
    /**
     * Crea Workbook según extensión
     */
    private Workbook createWorkbook(FileInputStream fis, String filePath) throws IOException {
        if (filePath.endsWith(".xlsx")) {
            return new XSSFWorkbook(fis);
        } else if (filePath.endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        } else {
            throw new IOException("Formato no soportado: " + filePath);
        }
    }
    
    /**
     * Obtiene número de columnas de una hoja
     */
    private int getColumnCount(Sheet sheet) {
        int maxCols = 0;
        for (Row row : sheet) {
            maxCols = Math.max(maxCols, row.getLastCellNum());
        }
        return maxCols;
    }
    
    // Métodos auxiliares de validación
    private boolean isInteger(String value) {
        try {
            Long.parseLong(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isDecimal(String value) {
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isBoolean(String value) {
        String v = value.trim().toLowerCase();
        return v.equals("true") || v.equals("false") || 
               v.equals("1") || v.equals("0") ||
               v.equals("sí") || v.equals("no") ||
               v.equals("yes") || v.equals("no");
    }
    
    private boolean isDate(String value) {
        // Patrones comunes: 2024-10-13, 13/10/2024, etc.
        return value.matches("\\d{4}-\\d{2}-\\d{2}") ||
               value.matches("\\d{2}/\\d{2}/\\d{4}") ||
               value.matches("\\d{2}-\\d{2}-\\d{4}");
    }
}
```

**🎓 Conceptos clave:**
- **Apache POI**: Librería estándar para leer/escribir Excel
- **XSSF vs HSSF**: XSSF = .xlsx (moderno), HSSF = .xls (legacy)
- **Type inference**: Analiza datos reales para sugerir tipos
- **Sanitization**: Limpia nombres para uso seguro en SQL

---

## 📚 Continuación del Tutorial

Este tutorial está dividido en 3 partes para facilitar su lectura:

### 📄 [TUTORIAL_CONSTRUCCION.md](./TUTORIAL_CONSTRUCCION.md) (Este archivo)
- ✅ Introducción y objetivos
- ✅ Requisitos previos
- ✅ Parte 1: Configuración del Proyecto (Maven, POM, Logging)
- ✅ Parte 2: Modelos de Dominio (Enums, Value Objects, JavaFX Properties)
- ✅ Parte 3: Servicios de Negocio (primeras 3 clases)

### 📄 [TUTORIAL_CONSTRUCCION_PARTE_2.md](./TUTORIAL_CONSTRUCCION_PARTE_2.md)
- ✅ Parte 3 (continuación): ImportService y ReportService
- ✅ Parte 4: Interfaz Gráfica (FXML y CSS)

### 📄 [TUTORIAL_CONSTRUCCION_PARTE_3.md](./TUTORIAL_CONSTRUCCION_PARTE_3.md) 
- ✅ Parte 4 (continuación): Estilos CSS completos
- ✅ Parte 5: Controlador JavaFX (MainController completo)
- ✅ Parte 6: Pruebas Unitarias
- ✅ Parte 7: Compilación, Ejecución y Distribución

---

## 🎯 Resumen de lo Aprendido hasta Aquí

### 📦 Configuración Maven
Has aprendido a:
- Crear estructura de proyecto Maven estándar
- Configurar dependencias (JavaFX, POI, JDBC, etc.)
- Configurar plugins (Compiler, Shade, JavaFX)
- Gestionar properties para versiones centralizadas

### 🎭 Modelos de Dominio
Has creado:
- **DatabaseEngine**: Enum con lógica específica por BD
- **DatabaseConfig**: Value Object inmutable
- **SqlDataType**: Mapeo de tipos entre Excel y SQL
- **ExcelSheet**: Modelo con JavaFX Properties
- **ColumnMapping**: Binding bidireccional con UI
- **ImportOptions**: Configuración con validación
- **ImportResult**: Captura de resultados y métricas

### 🔧 Servicios (Primeros 3)
Has implementado:
- **EncryptionService**: Cifrado AES-256 con IV aleatorio
- **DatabaseConnectionService**: Connection pooling con HikariCP
- **ExcelReaderService**: Lectura POI + inferencia de tipos

### 💡 Conceptos Clave Aprendidos
- ✅ Patrón MVC en JavaFX
- ✅ Value Objects e inmutabilidad
- ✅ JavaFX Properties para reactive binding
- ✅ Connection pooling para performance
- ✅ Type inference heurístico
- ✅ Defensive programming (validaciones)
- ✅ Logging con SLF4J/Logback
- ✅ Clean code principles

---

## 🚀 Siguiente Paso

Continúa con **[TUTORIAL_CONSTRUCCION_PARTE_2.md](./TUTORIAL_CONSTRUCCION_PARTE_2.md)** para:
- Completar los servicios restantes
- Crear la interfaz gráfica con FXML
- Diseñar el tema dark con CSS

---

## 📝 Notas Importantes

### ⚠️ Antes de Continuar
Asegúrate de que todo compila correctamente:
```powershell
mvn clean compile
```

Si hay errores:
1. Verifica que todas las dependencias en `pom.xml` sean correctas
2. Confirma que Java 17+ esté instalado
3. Revisa los logs en `logs/importador.log`

### 💾 Guarda tu Progreso
Es buen momento para hacer commit en Git:
```powershell
git init
git add .
git commit -m "Parte 1 completada: Proyecto base + Modelos + Servicios básicos"
```

### 🎓 Ejercicios Opcionales
Antes de continuar, puedes practicar:

1. **Agregar nuevo motor de BD:**
   - Agrega `SQLSERVER` a `DatabaseEngine`
   - Define su URL JDBC y sintaxis de autoincremento
   - Descarga el driver y agrégalo a `pom.xml`

2. **Crear test para DatabaseEngine:**
   - Verifica que cada motor genere URLs correctas
   - Prueba el método `getIdColumnType()`

3. **Extender SqlDataType:**
   - Agrega tipo `JSON` (PostgreSQL lo soporta nativamente)
   - Implementa mapeo específico para cada motor

---

## 🆘 Solución de Problemas Comunes

### Error: "No se encuentra JavaFX"
**Solución:** Verifica que Maven haya descargado las dependencias:
```powershell
mvn dependency:tree | findstr javafx
```

### Error: "Driver JDBC no encontrado"
**Solución:** Asegúrate de que los drivers estén en `pom.xml` y ejecuta:
```powershell
mvn clean install
```

### Error de compilación en switch expressions
**Solución:** Confirma Java 17+ en `pom.xml`:
```xml
<maven.compiler.source>17</maven.compiler.source>
<maven.compiler.target>17</maven.compiler.target>
```

---

## 📖 Referencias y Documentación

### Librerías Utilizadas
- **JavaFX 21**: [Documentación oficial](https://openjfx.io/javadoc/21/)
- **Apache POI 5.2.5**: [Guía de usuario](https://poi.apache.org/components/spreadsheet/quick-guide.html)
- **HikariCP**: [GitHub Wiki](https://github.com/brettwooldridge/HikariCP/wiki)
- **SLF4J**: [Manual](http://www.slf4j.org/manual.html)
- **Logback**: [Documentation](https://logback.qos.ch/documentation.html)

### Patrones de Diseño Aplicados
- **MVC (Model-View-Controller)**: Separación de responsabilidades
- **Value Object**: Objetos inmutables comparables por valor
- **Service Layer**: Lógica de negocio centralizada
- **Observer Pattern**: JavaFX Properties notifican cambios
- **Strategy Pattern**: Diferentes comportamientos por motor BD
- **Factory Pattern**: Creación de Workbooks según extensión

### Buenas Prácticas
- ✅ Inmutabilidad donde sea posible
- ✅ Validación de nulls en constructores
- ✅ Logging comprehensivo
- ✅ Exception handling robusto
- ✅ Separación de concerns
- ✅ Properties files para configuración
- ✅ Nombres descriptivos de variables
- ✅ Comentarios JavaDoc en métodos públicos

---

**✨ ¡Excelente trabajo llegando hasta aquí!**

Has construido los fundamentos sólidos del proyecto. La Parte 2 te llevará a implementar la lógica de importación completa y crear la interfaz visual.

**👉 Continúa en: [TUTORIAL_CONSTRUCCION_PARTE_2.md](./TUTORIAL_CONSTRUCCION_PARTE_2.md)**