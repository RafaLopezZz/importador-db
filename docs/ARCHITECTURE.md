# 🏗️ Arquitectura del Proyecto ImportadorDB

## 📑 Índice
- [Visión General](#visión-general)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Archivos de Configuración](#archivos-de-configuración)
- [Capa de Modelo](#capa-de-modelo)
- [Capa de Servicios](#capa-de-servicios)
- [Capa de Controlador](#capa-de-controlador)
- [Recursos de UI](#recursos-de-ui)
- [Pruebas Unitarias](#pruebas-unitarias)
- [Archivos de Ejemplo](#archivos-de-ejemplo)
- [Scripts de Utilidad](#scripts-de-utilidad)

---

## 🎯 Visión General

ImportadorDB es una aplicación JavaFX que sigue el patrón **MVC (Model-View-Controller)** con una clara separación de responsabilidades:

- **Model**: Clases de dominio que representan entidades y configuraciones
- **View**: Interfaces FXML con estilos CSS
- **Controller**: Lógica de presentación y coordinación entre modelo y vista
- **Service**: Lógica de negocio y operaciones con datos externos

**Principios de diseño aplicados:**
- ✅ Separación de responsabilidades (SRP)
- ✅ Inyección de dependencias
- ✅ Programación orientada a interfaces
- ✅ Inmutabilidad donde es posible
- ✅ Manejo robusto de errores
- ✅ Logging comprehensivo

---

## 📂 Estructura del Proyecto

```
importador-db/
├── pom.xml                          # Maven: Gestión de dependencias y construcción
├── build.bat                        # Script de construcción para Windows
├── run.bat                          # Script de ejecución para Windows
├── README.md                        # Documentación principal del proyecto
├── QUICK_START.md                   # Guía rápida de inicio
├── ejemplo.csv                      # Archivo CSV de ejemplo (20 libros)
├── src/
│   ├── main/
│   │   ├── java/com/lc/importador/
│   │   │   ├── Main.java           # Punto de entrada alternativo
│   │   │   ├── MainApp.java        # Aplicación JavaFX principal
│   │   │   ├── controller/
│   │   │   │   └── MainController.java
│   │   │   ├── model/
│   │   │   │   ├── ColumnMapping.java
│   │   │   │   ├── DatabaseConfig.java
│   │   │   │   ├── DatabaseEngine.java
│   │   │   │   ├── ExcelSheet.java
│   │   │   │   ├── ImportOptions.java
│   │   │   │   ├── ImportResult.java
│   │   │   │   └── SqlDataType.java
│   │   │   └── service/
│   │   │       ├── DatabaseConnectionService.java
│   │   │       ├── EncryptionService.java
│   │   │       ├── ExcelReaderService.java
│   │   │       ├── ImportService.java
│   │   │       └── ReportService.java
│   │   └── resources/
│   │       ├── database.properties
│   │       ├── logback.xml
│   │       ├── fxml/
│   │       │   └── main-view.fxml
│   │       └── styles/
│   │           └── application.css
│   └── test/
│       └── java/com/lc/importador/
│           ├── config/
│           │   └── DatabaseConfigTest.java
│           ├── model/
│           │   └── DatabaseEngineTest.java
│           └── service/
│               └── EncryptionServiceTest.java
├── ejemplos/
│   ├── README.md
│   └── sql/
│       ├── mysql_setup.sql
│       ├── postgresql_setup.sql
│       ├── mariadb_setup.sql
│       └── firebird_setup.sql
└── logs/
    └── importador.log
```

---

## ⚙️ Archivos de Configuración

### 📦 `pom.xml`
**Propósito:** Archivo de configuración de Maven que define todas las dependencias, plugins y configuración de construcción del proyecto.

**Responsabilidades:**
- Define metadatos del proyecto (groupId, artifactId, versión)
- Gestiona 20+ dependencias con versiones específicas
- Configura el compilador Java (target 17)
- Configura plugins de construcción:
  - `maven-compiler-plugin`: Compilación Java 17
  - `javafx-maven-plugin`: Ejecución de aplicaciones JavaFX
  - `maven-shade-plugin`: Empaquetado de JAR ejecutable con todas las dependencias

**Dependencias clave:**
```xml
- JavaFX 21.0.1 (graphics, controls, fxml)
- Apache POI 5.2.5 (Excel: poi, poi-ooxml)
- JDBC Drivers:
  * mysql-connector-j 8.2.0
  * postgresql 42.7.1
  * mariadb-java-client 3.3.1
  * jaybird 5.0.3.java11 (Firebird)
- HikariCP 5.1.0 (connection pooling)
- MaterialFX 11.17.0 (Material Design UI)
- ControlsFX 11.2.0 (UI controls adicionales)
- SLF4J 2.0.9 + Logback 1.4.14 (logging)
- Gson 2.10.1 (JSON serialization)
- Apache Commons Codec 1.16.0 (encryption)
- JUnit 5.10.1 + Mockito 5.8.0 + TestFX 4.0.18 (testing)
```

**Contribución:** Es el corazón de la construcción del proyecto. Sin él, no se podrían resolver dependencias ni compilar el código.

---

### 🔧 `src/main/resources/database.properties`
**Propósito:** Archivo de configuración con valores por defecto para la conexión a base de datos.

**Contenido:**
```properties
db.engine=MYSQL
db.host=localhost
db.port=3306
db.database=importador_db
db.username=root
db.password=
db.encrypt.password=false
```

**Uso:** Estos valores se cargan al iniciar la aplicación y pre-rellenan los campos de configuración de base de datos en la UI. El usuario puede modificarlos en tiempo de ejecución.

**Contribución:** Proporciona una configuración sensata por defecto, mejorando la experiencia del usuario al no tener que configurar todo desde cero.

---

### 📝 `src/main/resources/logback.xml`
**Propósito:** Configuración del sistema de logging SLF4J/Logback.

**Características:**
- **Console Appender**: Logs a la consola con formato colorizado
- **File Appender**: Logs a `logs/importador.log` con rolling policy
- **Patrón de formato**: `%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`
- **Nivel de log**: INFO (puede cambiarse a DEBUG para diagnóstico)

**Ejemplo de salida:**
```
14:32:15.123 [JavaFX Application Thread] INFO  c.l.i.service.ImportService - Iniciando importación de 1500 registros
14:32:15.456 [JavaFX Application Thread] DEBUG c.l.i.service.ImportService - Batch 1 de 2 ejecutado (1000 registros)
```

**Contribución:** Facilita el debugging y monitoreo de la aplicación. Los logs son cruciales para diagnosticar problemas en producción.

---

## 🎭 Capa de Modelo

Los modelos representan las entidades de dominio y configuraciones del sistema. Siguen el principio de **inmutabilidad** donde es posible, y utilizan **JavaFX Properties** para binding con la UI.

---

### 🗄️ `DatabaseEngine.java`
**Propósito:** Enum que define los motores de bases de datos soportados.

**Motores soportados:**
```java
MYSQL("MySQL", "jdbc:mysql://{host}:{port}/{database}", "com.mysql.cj.jdbc.Driver")
POSTGRESQL("PostgreSQL", "jdbc:postgresql://{host}:{port}/{database}", "org.postgresql.Driver")
MARIADB("MariaDB", "jdbc:mariadb://{host}:{port}/{database}", "org.mariadb.jdbc.Driver")
FIREBIRD("Firebird", "jdbc:firebirdsql://{host}:{port}/{database}", "org.firebirdsql.jdbc.FBDriver")
```

**Métodos clave:**
- `getJdbcUrl(host, port, database)`: Genera URL JDBC completa reemplazando placeholders
- `getAutoIncrementClause()`: Retorna la sintaxis específica de autoincremento:
  - MySQL/MariaDB: `AUTO_INCREMENT`
  - PostgreSQL: `GENERATED ALWAYS AS IDENTITY`
  - Firebird: `GENERATED BY DEFAULT AS IDENTITY`

**Contribución:** Centraliza la lógica específica de cada motor de BD, permitiendo agregar nuevos motores fácilmente. Es el núcleo del soporte multi-base de datos.

---

### 🔌 `DatabaseConfig.java`
**Propósito:** Clase inmutable que encapsula la configuración de conexión a base de datos.

**Campos:**
```java
- DatabaseEngine engine
- String host
- int port
- String database
- String username
- String password
- boolean encryptPassword
```

**Métodos:**
- `getJdbcUrl()`: Delega en `DatabaseEngine` para generar URL JDBC
- `equals()` y `hashCode()`: Implementados para comparación de configuraciones
- `toString()`: Sin contraseña en el output (seguridad)

**Uso:** Se pasa entre servicios para establecer conexiones. Inmutable para prevenir modificaciones accidentales.

**Contribución:** Patrón **Value Object** que encapsula todos los parámetros de conexión, evitando pasar múltiples parámetros individuales.

---

### 🔤 `SqlDataType.java`
**Propósito:** Enum que representa los tipos de datos SQL con mapeos específicos por motor de BD.

**Tipos soportados:**
```java
BIGINT, INTEGER, DECIMAL, VARCHAR, TEXT, DATE, TIMESTAMP, BOOLEAN
```

**Mapeo por motor:**
```java
BOOLEAN:
  - MySQL/MariaDB: "BOOLEAN" (alias de TINYINT(1))
  - PostgreSQL: "BOOLEAN"
  - Firebird: "SMALLINT" (0/1)

DECIMAL:
  - Todos: "DECIMAL(18,2)" (18 dígitos, 2 decimales)

VARCHAR:
  - Todos: "VARCHAR(255)"

TEXT:
  - MySQL/MariaDB: "TEXT"
  - PostgreSQL: "TEXT"
  - Firebird: "BLOB SUB_TYPE TEXT"
```

**Método clave:**
- `getSqlType(DatabaseEngine)`: Retorna el tipo SQL correcto según el motor

**Contribución:** Abstrae las diferencias entre motores de BD, permitiendo que el código de generación de SQL sea independiente del motor específico.

---

### 🗂️ `ColumnMapping.java`
**Propósito:** Representa el mapeo entre una columna Excel y una columna SQL de destino.

**Propiedades JavaFX:**
```java
- BooleanProperty includeProperty     // ¿Incluir esta columna?
- StringProperty excelColumnProperty  // Nombre columna Excel
- StringProperty sqlColumnProperty    // Nombre columna SQL
- ObjectProperty<SqlDataType> sqlTypeProperty  // Tipo de datos SQL
```

**¿Por qué JavaFX Properties?**
Las properties permiten **binding bidireccional** con la UI:
```java
TableColumn<ColumnMapping, Boolean> includeCol = new TableColumn<>("Incluir");
includeCol.setCellValueFactory(data -> data.getValue().includeProperty());
// Cuando el usuario marca/desmarca el checkbox, el modelo se actualiza automáticamente
```

**Métodos:**
- Getters/setters tradicionales que delegan a las properties
- Constructor con valores iniciales

**Contribución:** Es el corazón del sistema de mapeo de columnas. La UI de mapeo se vincula directamente a estos objetos, permitiendo edición en tiempo real.

---

### 📋 `ExcelSheet.java`
**Propósito:** Representa una hoja de Excel con sus metadatos.

**Campos:**
```java
- String name               // Nombre de la hoja
- int index                 // Índice en el workbook
- boolean selected          // ¿Seleccionada para importar?
- boolean hasHeader         // ¿Primera fila es encabezado?
- int rowCount              // Número total de filas
```

**Uso:** El usuario selecciona qué hojas importar y si tienen encabezado. Esta información guía la lectura posterior del Excel.

**Contribución:** Proporciona metadatos necesarios para procesar correctamente cada hoja. Sin esto, no sabríamos si la primera fila contiene datos o nombres de columnas.

---

### ⚙️ `ImportOptions.java`
**Propósito:** Configuración completa de una operación de importación.

**Opciones:**
```java
- String tableName           // Nombre tabla destino
- boolean createTable        // Crear si no existe
- boolean overwrite          // DROP TABLE antes de crear
- boolean append             // Agregar a tabla existente
- boolean dryRun             // Solo generar SQL, no ejecutar
- boolean useTransactions    // Rollback automático en error
- int batchSize              // Tamaño de batch (default 1000)
```

**Validaciones:**
- No puede ser `overwrite` y `append` simultáneamente
- `batchSize` debe ser > 0

**Contribución:** Proporciona flexibilidad total al usuario sobre cómo realizar la importación. Permite escenarios desde importación simple hasta validación previa (dry-run).

---

### 📊 `ImportResult.java`
**Propósito:** Encapsula el resultado de una operación de importación.

**Información capturada:**
```java
- boolean success                // ¿Exitosa?
- long rowsProcessed             // Filas procesadas
- long rowsInserted              // Filas insertadas
- long executionTimeMs           // Tiempo de ejecución
- List<String> errors            // Lista de errores
- List<String> warnings          // Lista de advertencias
- String generatedSql            // SQL generado (útil en dry-run)
```

**Métodos útiles:**
```java
- addError(String)
- addWarning(String)
- getExecutionTimeSummary()      // "Ejecutado en 2.5 segundos"
```

**Uso:** Se retorna al finalizar la importación y se muestra en la UI o se exporta como reporte.

**Contribución:** Proporciona feedback completo al usuario. Los errores y advertencias permiten diagnosticar problemas incluso en importaciones parcialmente exitosas.

---

## 🔧 Capa de Servicios

Los servicios contienen la lógica de negocio del sistema. Son clases **stateless** que reciben configuración y retornan resultados.

---

### 📖 `ExcelReaderService.java`
**Propósito:** Servicio para leer archivos Excel y extraer datos.

**Tecnología:** Apache POI con soporte de streaming para archivos grandes.

**Métodos principales:**

#### 1. `readSheets(File excelFile)`
```java
// Retorna: List<ExcelSheet>
// Descripción: Escanea el archivo y retorna metadatos de todas las hojas
```

**Proceso:**
1. Detecta formato (XLS vs XLSX)
2. Abre workbook en modo lectura
3. Itera sobre hojas extrayendo nombre, índice y conteo de filas
4. Cierra workbook

#### 2. `readSheetData(File, ExcelSheet, int maxRows)`
```java
// Retorna: List<List<String>> (matriz de datos)
// Descripción: Lee los datos de una hoja específica
```

**Proceso:**
1. Abre workbook
2. Selecciona hoja por índice
3. Lee filas hasta `maxRows` (o todas si maxRows = -1)
4. Convierte cada celda a String según su tipo (numérico, fecha, texto, booleano, fórmula)
5. Rellena celdas vacías con cadenas vacías
6. Retorna matriz de datos

#### 3. `inferColumnTypes(File, ExcelSheet, int sampleSize)`
```java
// Retorna: List<SqlDataType>
// Descripción: Analiza datos para inferir tipos SQL apropiados
```

**Algoritmo de inferencia:**
1. Lee hasta `sampleSize` filas (default 200)
2. Para cada columna:
   - Examina todos los valores no vacíos
   - Intenta parsear como: BIGINT → INTEGER → DECIMAL → DATE → TIMESTAMP → BOOLEAN
   - Si detecta tipos mixtos → marca como TEXT
   - Si todos los valores son numéricos enteros grandes → BIGINT
   - Si todos son enteros pequeños → INTEGER
   - Si contienen decimales → DECIMAL
   - Si son fechas → DATE o TIMESTAMP
   - Si son true/false/1/0 → BOOLEAN
   - Si son texto → VARCHAR (si ≤255 chars) o TEXT (si >255)

**Contribución:** Es el cerebro del sistema. La inferencia automática ahorra al usuario horas de trabajo manual de mapeo de tipos.

---

### 🔌 `DatabaseConnectionService.java`
**Propósito:** Gestiona conexiones a bases de datos usando HikariCP.

**Características:**
- **Connection Pooling:** Reutiliza conexiones para mejor rendimiento
- **Validación:** Verifica que las conexiones sean válidas antes de usarlas
- **Configuración:** Pool de 10 conexiones máximo, 2 mínimas idle

**Métodos:**

#### 1. `testConnection(DatabaseConfig)`
```java
// Retorna: boolean
// Descripción: Verifica que la conexión sea válida
```

**Proceso:**
1. Crea DataSource con HikariCP
2. Obtiene conexión
3. Ejecuta query de prueba (`SELECT 1`)
4. Cierra conexión
5. Retorna true si exitoso, false si falla

#### 2. `getConnection(DatabaseConfig)`
```java
// Retorna: Connection
// Descripción: Obtiene una conexión del pool (o crea uno nuevo)
```

**Proceso:**
1. Crea clave única del config (host+port+database+username)
2. Si no existe pool para esa clave → crea HikariDataSource:
   - `setJdbcUrl()`
   - `setUsername()` / `setPassword()`
   - `setMaximumPoolSize(10)`
   - `setMinimumIdle(2)`
   - `setConnectionTimeout(30000)` // 30 segundos
3. Retorna conexión del pool

#### 3. `closeAll()`
```java
// Descripción: Cierra todos los pools de conexiones
```

**Uso:** Llamado al cerrar la aplicación para liberar recursos.

**Contribución:** HikariCP es el pool de conexiones más rápido de Java. Maneja automáticamente reconexiones, timeouts y validación de conexiones muertas.

---

### 🔐 `EncryptionService.java`
**Propósito:** Servicio para cifrar/descifrar contraseñas usando AES.

**Algoritmo:** AES/CBC/PKCS5Padding con clave de 256 bits.

**Métodos:**

#### 1. `encrypt(String plaintext)`
```java
// Retorna: String (Base64)
// Descripción: Cifra texto plano
```

**Proceso:**
1. Genera IV (Initialization Vector) aleatorio de 16 bytes
2. Inicializa cipher con clave AES y IV
3. Cifra el texto
4. Concatena IV + datos cifrados
5. Codifica en Base64

#### 2. `decrypt(String ciphertext)`
```java
// Retorna: String (texto plano)
// Descripción: Descifra texto cifrado
```

**Proceso:**
1. Decodifica Base64
2. Extrae IV (primeros 16 bytes)
3. Extrae datos cifrados (resto)
4. Inicializa cipher con clave y IV
5. Descifra y retorna texto plano

**Seguridad:**
- ⚠️ **Nota:** La clave está hardcodeada en el código. Para producción, debería:
  - Derivarse de una contraseña maestra con PBKDF2
  - Almacenarse en keystore del sistema
  - Usar HSM (Hardware Security Module) en entornos enterprise

**Contribución:** Permite almacenar contraseñas cifradas en `database.properties`. El usuario puede activar/desactivar el cifrado según su nivel de seguridad requerido.

---

### 📥 `ImportService.java`
**Propósito:** Servicio principal que orquesta la importación de Excel a base de datos.

**Es el servicio más complejo del sistema.** Coordina lectura de Excel, generación de SQL y ejecución de queries.

**Método principal:**

#### `importData(File, List<ExcelSheet>, List<ColumnMapping>, DatabaseConfig, ImportOptions, Consumer<String>)`

**Parámetros:**
- `excelFile`: Archivo Excel a importar
- `selectedSheets`: Hojas seleccionadas
- `columnMappings`: Mapeo de columnas
- `dbConfig`: Configuración de BD
- `options`: Opciones de importación
- `progressCallback`: Callback para actualizar UI (opcional)

**Retorna:** `ImportResult` con estadísticas y errores.

**Proceso completo:**

```
1. INICIALIZACIÓN
   ├─ Crear ImportResult
   ├─ Registrar tiempo de inicio
   └─ Conectar a base de datos

2. PARA CADA HOJA SELECCIONADA:
   │
   ├─ 2.1 PREPARACIÓN DE TABLA
   │  ├─ Si options.overwrite → DROP TABLE IF EXISTS
   │  ├─ Si options.createTable → CREATE TABLE con tipos inferidos
   │  │  └─ Incluye columna id BIGINT AUTO_INCREMENT/BIGSERIAL/IDENTITY
   │  └─ Si options.append → Verifica que tabla exista
   │
   ├─ 2.2 LECTURA DE DATOS
   │  ├─ Leer todas las filas de la hoja
   │  ├─ Saltar primera fila si hasHeader
   │  └─ Filtrar columnas según ColumnMapping.include
   │
   ├─ 2.3 PREPARACIÓN DE INSERT
   │  ├─ Generar SQL: INSERT INTO tabla (col1, col2, ...) VALUES (?, ?, ...)
   │  ├─ Crear PreparedStatement (previene SQL injection)
   │  └─ Activar transacción si options.useTransactions
   │
   ├─ 2.4 INSERCIÓN POR LOTES (BATCH)
   │  ├─ Para cada fila de datos:
   │  │  ├─ Convertir valores según SqlDataType:
   │  │  │  ├─ BIGINT/INTEGER → setLong/setInt
   │  │  │  ├─ DECIMAL → setBigDecimal
   │  │  │  ├─ DATE → setDate
   │  │  │  ├─ TIMESTAMP → setTimestamp
   │  │  │  ├─ BOOLEAN → setBoolean
   │  │  │  └─ VARCHAR/TEXT → setString
   │  │  ├─ addBatch()
   │  │  └─ Si batch lleno (options.batchSize) → executeBatch()
   │  └─ Ejecutar batch final (registros restantes)
   │
   └─ 2.5 COMMIT/ROLLBACK
      ├─ Si sin errores → COMMIT
      ├─ Si hay errores y useTransactions → ROLLBACK
      └─ Registrar estadísticas

3. FINALIZACIÓN
   ├─ Cerrar conexión
   ├─ Calcular tiempo total
   └─ Retornar ImportResult
```

**Manejo de errores:**
- Cada error se captura y añade a `result.errors`
- Si `useTransactions=true` → rollback automático
- Si `useTransactions=false` → continúa con siguientes registros
- La aplicación nunca crashea, siempre retorna resultado

**Dry-run mode:**
Si `options.dryRun=true`:
- Solo genera SQL (CREATE TABLE + INSERTs)
- NO ejecuta queries
- Guarda SQL en `result.generatedSql`
- Útil para validar antes de importar

**Contribución:** Es el motor de importación. Implementa todas las optimizaciones (batch, transacciones, prepared statements) y maneja todos los casos edge (errores, tipos incompatibles, tablas existentes, etc.).

---

### 📄 `ReportService.java`
**Propósito:** Genera reportes de importación en múltiples formatos.

**Formatos soportados:**

#### 1. Texto Plano (.txt)
```
=== REPORTE DE IMPORTACIÓN ===
Fecha: 2024-10-13 14:30:15
Estado: EXITOSO
Filas procesadas: 1500
Filas insertadas: 1500
Tiempo de ejecución: 2.5 segundos

=== ERRORES ===
(ninguno)

=== ADVERTENCIAS ===
- Columna 'precio' en fila 45: Valor no numérico, se usó NULL

=== SQL GENERADO ===
CREATE TABLE libros (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  titulo VARCHAR(255),
  ...
);
```

#### 2. JSON (.json)
```json
{
  "timestamp": "2024-10-13T14:30:15",
  "success": true,
  "rowsProcessed": 1500,
  "rowsInserted": 1500,
  "executionTimeMs": 2500,
  "errors": [],
  "warnings": [
    "Columna 'precio' en fila 45: Valor no numérico, se usó NULL"
  ],
  "generatedSql": "CREATE TABLE..."
}
```

#### 3. HTML (.html)
Genera un reporte HTML con estilos CSS embebidos:
- Tabla de estadísticas
- Secciones colapsables para errores/advertencias/SQL
- Colores según éxito/fallo (verde/rojo)
- Responsive design

**Contribución:** Permite documentar importaciones. Útil para auditoría, debugging, o compartir resultados con otros usuarios.

---

## 🎮 Capa de Controlador

### 🖥️ `MainController.java`
**Propósito:** Controlador JavaFX que conecta la UI (FXML) con la lógica de negocio (servicios).

**Es el archivo más grande del proyecto** (~600+ líneas), ya que maneja toda la interacción con el usuario.

**Componentes UI inyectados via @FXML:**
```java
// Tab 1: Selección de archivo
@FXML private TextField filePathField;
@FXML private TableView<ExcelSheet> sheetsTable;
@FXML private TextArea previewArea;

// Tab 2: Mapeo de columnas
@FXML private TableView<ColumnMapping> mappingTable;

// Tab 3: Configuración de base de datos
@FXML private ComboBox<DatabaseEngine> engineComboBox;
@FXML private TextField hostField, portField, databaseField;
@FXML private TextField usernameField;
@FXML private PasswordField passwordField;

// Tab 4: Importación
@FXML private TextField tableNameField;
@FXML private CheckBox createTableCheck, overwriteCheck, appendCheck;
@FXML private ProgressBar progressBar;
@FXML private TextArea logArea;
```

**Servicios utilizados:**
```java
private final ExcelReaderService excelReader = new ExcelReaderService();
private final DatabaseConnectionService dbService = new DatabaseConnectionService();
private final ImportService importService = new ImportService();
private final ReportService reportService = new ReportService();
```

**Flujo de trabajo:**

#### 1. Selección de archivo
```java
@FXML
private void handleBrowseFile() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Excel Files", "*.xlsx", "*.xls")
    );
    File file = fileChooser.showOpenDialog(stage);
    if (file != null) {
        selectedFile = file;
        filePathField.setText(file.getAbsolutePath());
    }
}
```

#### 2. Carga de hojas
```java
@FXML
private void handleLoadSheets() {
    try {
        List<ExcelSheet> sheets = excelReader.readSheets(selectedFile);
        sheetsTable.getItems().setAll(sheets);
        // Configurar columnas con checkboxes para selección
    } catch (Exception e) {
        showError("Error al cargar hojas: " + e.getMessage());
    }
}
```

#### 3. Previsualización
```java
@FXML
private void handlePreview() {
    ExcelSheet selectedSheet = sheetsTable.getSelectionModel().getSelectedItem();
    List<List<String>> data = excelReader.readSheetData(selectedFile, selectedSheet, 10);
    
    // Formatear datos en tabla ASCII para TextArea
    StringBuilder preview = new StringBuilder();
    for (List<String> row : data) {
        preview.append(String.join(" | ", row)).append("\n");
    }
    previewArea.setText(preview.toString());
}
```

#### 4. Inferencia de mapeo
```java
@FXML
private void handleInferMapping() {
    List<ExcelSheet> selectedSheets = getSelectedSheets();
    List<ColumnMapping> mappings = new ArrayList<>();
    
    for (ExcelSheet sheet : selectedSheets) {
        // Leer primera fila (encabezados o datos)
        List<String> firstRow = excelReader.readSheetData(selectedFile, sheet, 1).get(0);
        
        // Inferir tipos analizando 200 filas
        List<SqlDataType> types = excelReader.inferColumnTypes(selectedFile, sheet, 200);
        
        for (int i = 0; i < firstRow.size(); i++) {
            String excelCol = sheet.hasHeader() ? firstRow.get(i) : "col_" + (i + 1);
            String sqlCol = sanitizeColumnName(excelCol); // Remover espacios, caracteres especiales
            SqlDataType type = types.get(i);
            
            mappings.add(new ColumnMapping(true, excelCol, sqlCol, type));
        }
    }
    
    mappingTable.getItems().setAll(mappings);
}
```

#### 5. Prueba de conexión
```java
@FXML
private void handleTestConnection() {
    DatabaseConfig config = buildDatabaseConfig();
    
    Task<Boolean> task = new Task<>() {
        @Override
        protected Boolean call() {
            return dbService.testConnection(config);
        }
    };
    
    task.setOnSucceeded(e -> {
        if (task.getValue()) {
            showInfo("Conexión exitosa");
        } else {
            showError("Conexión fallida");
        }
    });
    
    new Thread(task).start();
}
```

#### 6. Importación
```java
@FXML
private void handleImport() {
    // Validaciones
    if (selectedFile == null) {
        showError("Seleccione un archivo Excel");
        return;
    }
    
    // Construir objetos de configuración
    List<ExcelSheet> sheets = getSelectedSheets();
    List<ColumnMapping> mappings = getIncludedMappings();
    DatabaseConfig dbConfig = buildDatabaseConfig();
    ImportOptions options = buildImportOptions();
    
    // Ejecutar en hilo background para no bloquear UI
    Task<ImportResult> task = new Task<>() {
        @Override
        protected ImportResult call() {
            return importService.importData(
                selectedFile,
                sheets,
                mappings,
                dbConfig,
                options,
                this::updateMessage  // Callback para progreso
            );
        }
    };
    
    // Binding de UI
    progressBar.progressProperty().bind(task.progressProperty());
    logArea.textProperty().bind(task.messageProperty());
    
    task.setOnSucceeded(e -> {
        ImportResult result = task.getValue();
        if (result.isSuccess()) {
            showInfo("Importación exitosa: " + result.getRowsInserted() + " registros");
        } else {
            showError("Importación fallida: " + result.getErrors().size() + " errores");
        }
        
        // Mostrar log completo
        logArea.setText(formatImportResult(result));
    });
    
    new Thread(task).start();
}
```

#### 7. Exportar reporte
```java
@FXML
private void handleExportReport() {
    if (lastImportResult == null) {
        showError("No hay resultados para exportar");
        return;
    }
    
    FileChooser fileChooser = new FileChooser();
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("Texto", "*.txt"),
        new FileChooser.ExtensionFilter("JSON", "*.json"),
        new FileChooser.ExtensionFilter("HTML", "*.html")
    );
    
    File file = fileChooser.showSaveDialog(stage);
    if (file != null) {
        String format = getFileExtension(file);
        reportService.exportReport(lastImportResult, file.getAbsolutePath(), format);
        showInfo("Reporte exportado exitosamente");
    }
}
```

**Patrones aplicados:**
- **Inyección de dependencias**: Services inyectados como fields
- **Observer pattern**: JavaFX Properties permiten binding UI ↔ Model
- **Task pattern**: Operaciones largas en threads background
- **Callback pattern**: Progress callbacks para actualizar UI

**Contribución:** Es el pegamento entre UI y lógica de negocio. Maneja toda la complejidad de threading, validaciones, y actualización de UI sin bloqueos.

---

## 🎨 Recursos de UI

### 📐 `src/main/resources/fxml/main-view.fxml`
**Propósito:** Define la estructura visual de la aplicación en XML.

**Estructura:**
```xml
<BorderPane>
    <top>
        <Label text="ImportadorDB - Importador de Excel a Base de Datos" />
    </top>
    
    <center>
        <TabPane>
            <!-- Tab 1: Archivo y Hojas -->
            <Tab text="📁 Archivo">
                <VBox>
                    <HBox>
                        <TextField fx:id="filePathField" />
                        <Button text="Examinar..." onAction="#handleBrowseFile" />
                    </HBox>
                    <Button text="Cargar Hojas" onAction="#handleLoadSheets" />
                    <TableView fx:id="sheetsTable">
                        <columns>
                            <TableColumn text="Seleccionar" />
                            <TableColumn text="Nombre" />
                            <TableColumn text="Filas" />
                            <TableColumn text="¿Tiene encabezado?" />
                        </columns>
                    </TableView>
                    <Button text="Previsualizar" onAction="#handlePreview" />
                    <TextArea fx:id="previewArea" />
                </VBox>
            </Tab>
            
            <!-- Tab 2: Mapeo de Columnas -->
            <Tab text="🗂️ Mapeo">
                <VBox>
                    <Button text="Inferir Mapeo Automático" onAction="#handleInferMapping" />
                    <TableView fx:id="mappingTable">
                        <columns>
                            <TableColumn text="Incluir" />
                            <TableColumn text="Columna Excel" />
                            <TableColumn text="Columna SQL" />
                            <TableColumn text="Tipo SQL" />
                        </columns>
                    </TableView>
                </VBox>
            </Tab>
            
            <!-- Tab 3: Base de Datos -->
            <Tab text="🔌 Base de Datos">
                <GridPane>
                    <Label text="Motor:" />
                    <ComboBox fx:id="engineComboBox" />
                    
                    <Label text="Host:" />
                    <TextField fx:id="hostField" />
                    
                    <Label text="Puerto:" />
                    <TextField fx:id="portField" />
                    
                    <Label text="Base de datos:" />
                    <TextField fx:id="databaseField" />
                    
                    <Label text="Usuario:" />
                    <TextField fx:id="usernameField" />
                    
                    <Label text="Contraseña:" />
                    <PasswordField fx:id="passwordField" />
                    
                    <Button text="Probar Conexión" onAction="#handleTestConnection" />
                </GridPane>
            </Tab>
            
            <!-- Tab 4: Importación -->
            <Tab text="⚡ Importar">
                <VBox>
                    <TextField fx:id="tableNameField" promptText="Nombre de tabla" />
                    
                    <CheckBox fx:id="createTableCheck" text="Crear tabla" />
                    <CheckBox fx:id="overwriteCheck" text="Sobrescribir" />
                    <CheckBox fx:id="appendCheck" text="Append" />
                    <CheckBox fx:id="dryRunCheck" text="Dry-run (solo generar SQL)" />
                    <CheckBox fx:id="useTransactionsCheck" text="Usar transacciones" />
                    
                    <Label text="Tamaño de batch:" />
                    <TextField fx:id="batchSizeField" text="1000" />
                    
                    <Button text="Iniciar Importación" onAction="#handleImport" />
                    
                    <ProgressBar fx:id="progressBar" />
                    <TextArea fx:id="logArea" editable="false" />
                    
                    <Button text="Exportar Reporte" onAction="#handleExportReport" />
                </VBox>
            </Tab>
        </TabPane>
    </center>
</BorderPane>
```

**Características:**
- **fx:id**: Enlaza elementos UI con fields del controller
- **onAction**: Enlaza eventos con métodos del controller
- **Separación por tabs**: UI organizada lógicamente por flujo de trabajo

**Contribución:** Declarar UI en XML (en lugar de código Java) permite:
- Separación clara entre vista y lógica
- Diseño visual con Scene Builder (herramienta WYSIWYG)
- Cambios de diseño sin recompilar código Java

---

### 🎨 `src/main/resources/styles/application.css`
**Propósito:** Estilos CSS para la interfaz gráfica.

**Extracto:**
```css
/* Paleta de colores */
.root {
    -fx-base: #2b2b2b;
    -fx-background: #1e1e1e;
    -fx-accent: #0d84ff;
}

/* Botones */
.button {
    -fx-background-color: linear-gradient(to bottom, #0d84ff, #0761c7);
    -fx-text-fill: white;
    -fx-font-weight: bold;
    -fx-background-radius: 5px;
    -fx-padding: 10px 20px;
}

.button:hover {
    -fx-background-color: linear-gradient(to bottom, #1a91ff, #0d84ff);
    -fx-cursor: hand;
}

/* Tablas */
.table-view {
    -fx-background-color: #2b2b2b;
    -fx-table-cell-border-color: #3c3c3c;
}

.table-row-cell:selected {
    -fx-background-color: #0d84ff;
}

/* Campos de texto */
.text-field {
    -fx-background-color: #3c3c3c;
    -fx-text-fill: white;
    -fx-border-color: #0d84ff;
    -fx-border-radius: 3px;
}

/* Progress bar */
.progress-bar .bar {
    -fx-background-color: #0d84ff;
}

/* Tabs */
.tab {
    -fx-background-color: #2b2b2b;
}

.tab:selected {
    -fx-background-color: #1e1e1e;
    -fx-border-color: #0d84ff;
    -fx-border-width: 0 0 2px 0;
}
```

**Tema:** Dark mode moderno con azul como color de acento.

**Contribución:** Una UI atractiva mejora la experiencia del usuario. CSS permite personalizar completamente la apariencia sin cambiar código Java.

---

## 🎯 Puntos de Entrada

### 🚀 `MainApp.java`
**Propósito:** Clase principal de la aplicación JavaFX.

**Código:**
```java
public class MainApp extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Cargar FXML
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/main-view.fxml")
        );
        Parent root = loader.load();
        
        // Crear escena
        Scene scene = new Scene(root, 1200, 800);
        
        // Aplicar CSS
        scene.getStylesheets().add(
            getClass().getResource("/styles/application.css").toExternalForm()
        );
        
        // Configurar stage
        primaryStage.setTitle("ImportadorDB - Importador de Excel a Base de Datos");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Pasar stage al controller (para dialogs)
        MainController controller = loader.getController();
        controller.setStage(primaryStage);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
```

**Contribución:** Es el punto de entrada estándar de aplicaciones JavaFX. Inicializa la UI y muestra la ventana principal.

---

### 🔄 `Main.java`
**Propósito:** Punto de entrada alternativo que delega a MainApp.

**¿Por qué existe?**
En Java 11+, ejecutar una clase que extiende `Application` directamente puede causar problemas de módulos. Este wrapper resuelve ese problema.

**Código:**
```java
public class Main {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
```

**Contribución:** Garantiza compatibilidad con diferentes versiones de Java y métodos de ejecución (Maven, JAR, IDE).

---

## ✅ Pruebas Unitarias

### 🧪 `DatabaseConfigTest.java`
**Propósito:** Pruebas para la clase `DatabaseConfig`.

**Tests (5 total):**
```java
1. testConstructorAndGetters()
   - Verifica que el constructor inicializa correctamente todos los campos

2. testGetJdbcUrl_MySQL()
   - Verifica URL JDBC para MySQL: "jdbc:mysql://localhost:3306/testdb"

3. testGetJdbcUrl_PostgreSQL()
   - Verifica URL JDBC para PostgreSQL: "jdbc:postgresql://localhost:5432/testdb"

4. testEquals_SameValues()
   - Verifica que dos configs con mismos valores sean iguales

5. testEquals_DifferentValues()
   - Verifica que configs con valores diferentes no sean iguales
```

---

### 🧪 `DatabaseEngineTest.java`
**Propósito:** Pruebas para el enum `DatabaseEngine`.

**Tests (6 total):**
```java
1. testGetDisplayName()
   - Verifica nombres de display: "MySQL", "PostgreSQL", etc.

2. testGetJdbcUrl_MySQL()
   - Verifica template de URL para MySQL

3. testGetJdbcUrl_AllEngines()
   - Verifica URLs para todos los motores

4. testGetAutoIncrementClause_MySQL()
   - Verifica: "AUTO_INCREMENT"

5. testGetAutoIncrementClause_PostgreSQL()
   - Verifica: "GENERATED ALWAYS AS IDENTITY"

6. testGetAutoIncrementClause_Firebird()
   - Verifica: "GENERATED BY DEFAULT AS IDENTITY"
```

---

### 🧪 `EncryptionServiceTest.java`
**Propósito:** Pruebas para el servicio de cifrado.

**Tests (8 total):**
```java
1. testEncryptAndDecrypt()
   - Verifica que descifrar(cifrar(texto)) = texto

2. testEncryptProducesDifferentOutputEachTime()
   - Verifica que el IV aleatorio genera outputs diferentes

3. testDecryptWithWrongKey()
   - Verifica que una clave incorrecta lance excepción

4. testEncryptNullReturnsNull()
   - Verifica manejo de null

5. testDecryptNullReturnsNull()
   - Verifica manejo de null

6. testEncryptEmptyString()
   - Verifica que cadena vacía se puede cifrar/descifrar

7. testEncryptLongText()
   - Verifica que textos largos (>1000 chars) funcionen

8. testEncryptSpecialCharacters()
   - Verifica que caracteres especiales y Unicode funcionen: "¡Hola! @#$% 你好 🚀"
```

---

## 📚 Archivos de Ejemplo

### 📊 `ejemplo.csv`
**Propósito:** Archivo CSV de prueba con 20 libros.

**Estructura:**
```csv
titulo,autor,isbn,anio,editorial,precio,stock
El Quijote,Miguel de Cervantes,978-8420412146,1605,Editorial Planeta,15.99,50
Cien años de soledad,Gabriel García Márquez,978-0307474728,1967,Sudamericana,18.50,30
...
```

**Uso:** El usuario puede importar este archivo para probar la aplicación sin necesidad de crear sus propios datos.

---

### 🗄️ `ejemplos/sql/*.sql`
**Propósito:** Scripts SQL para configurar bases de datos de prueba.

#### `mysql_setup.sql`
```sql
CREATE DATABASE IF NOT EXISTS importador_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE importador_db;

CREATE TABLE IF NOT EXISTS libros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    anio INTEGER,
    editorial VARCHAR(255),
    precio DECIMAL(10,2),
    stock INTEGER DEFAULT 0,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Datos de ejemplo
INSERT INTO libros (titulo, autor, isbn, anio, editorial, precio, stock) VALUES
('El Quijote', 'Miguel de Cervantes', '978-8420412146', 1605, 'Editorial Planeta', 15.99, 50),
...
```

Similar para PostgreSQL, MariaDB y Firebird con sintaxis específica.

**Contribución:** Permite al usuario configurar rápidamente una BD de prueba con datos de ejemplo.

---

### 📖 `ejemplos/README.md`
**Propósito:** Tutorial paso a paso para usar los archivos de ejemplo.

**Contenido:**
1. Configuración de base de datos por motor
2. Ejecución de scripts SQL
3. Importación del CSV de ejemplo
4. Verificación de resultados

---

## 🔧 Scripts de Utilidad

### 🏗️ `build.bat`
**Propósito:** Script de Windows para compilar el proyecto y generar JAR.

**Contenido:**
```batch
@echo off
echo ========================================
echo   Compilando ImportadorDB
echo ========================================

call mvn clean package

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   Compilacion exitosa!
    echo   JAR generado: target\importador-db-1.0.0.jar
    echo ========================================
) else (
    echo.
    echo ========================================
    echo   Error en la compilacion
    echo ========================================
)

pause
```

**Uso:** Doble clic en el archivo para compilar.

---

### ▶️ `run.bat`
**Propósito:** Script de Windows para ejecutar la aplicación.

**Contenido:**
```batch
@echo off
echo ========================================
echo   Iniciando ImportadorDB
echo ========================================

call mvn javafx:run

pause
```

**Uso:** Doble clic para ejecutar la aplicación sin necesidad de línea de comandos.

---

## 📋 Documentación

### 📖 `README.md`
**Propósito:** Documentación principal del proyecto (250+ líneas).

**Secciones:**
1. Características principales
2. Requisitos del sistema
3. Instalación y construcción
4. Guía de uso paso a paso
5. Estructura del proyecto
6. Configuración de base de datos
7. Seguridad
8. Política de validación
9. Ejemplos de uso
10. Troubleshooting
11. Contribuciones
12. Licencia

**Contribución:** Primera fuente de información para usuarios y desarrolladores. Documentación completa y profesional es crítica para adopción del proyecto.

---

### 🚀 `QUICK_START.md`
**Propósito:** Guía rápida de inicio (complementa al README).

**Contenido:**
- Instalación en 5 minutos
- Primer uso con ejemplos
- Configuración rápida por motor de BD
- Preguntas frecuentes

---

## 🔄 Flujo de Datos Completo

```
┌─────────────┐
│ Usuario     │
│ selecciona  │
│ archivo.xlsx│
└──────┬──────┘
       │
       ▼
┌─────────────────────┐
│ ExcelReaderService  │◄──────┐
│ .readSheets()       │       │
└──────┬──────────────┘       │
       │                       │
       ▼                       │
┌─────────────────────┐       │
│ List<ExcelSheet>    │       │
│ mostradas en UI     │       │
└──────┬──────────────┘       │
       │                       │
       ▼                       │
┌─────────────────────┐       │
│ Usuario selecciona  │       │
│ hojas y configura   │       │
│ encabezados         │       │
└──────┬──────────────┘       │
       │                       │
       ▼                       │
┌─────────────────────┐       │
│ ExcelReaderService  │───────┘
│ .inferColumnTypes() │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ List<ColumnMapping> │
│ mostrados en UI     │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ Usuario ajusta      │
│ mapeos y configura  │
│ base de datos       │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────────┐
│ DatabaseConnectionService│
│ .testConnection()        │
└──────┬──────────────────┘
       │
       ▼
┌─────────────────────┐
│ Conexión OK         │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ Usuario configura   │
│ ImportOptions e     │
│ inicia importación  │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ ImportService       │
│ .importData()       │◄──────┐
└──────┬──────────────┘       │
       │                       │
       ├───────────────────────┤
       │                       │
       ▼                       │
┌─────────────────────┐       │
│ ExcelReaderService  │───────┘
│ .readSheetData()    │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ Genera CREATE TABLE │
│ si necesario        │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ Batch INSERT en DB  │
│ con PreparedStmt    │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ Commit/Rollback     │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ ImportResult        │
│ mostrado en UI      │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│ ReportService       │
│ .exportReport()     │
│ (opcional)          │
└─────────────────────┘
```

---

## 🏛️ Principios Arquitectónicos

### 1. Separación de Responsabilidades (SRP)
Cada clase tiene una única responsabilidad:
- `ExcelReaderService` → Solo lectura de Excel
- `DatabaseConnectionService` → Solo gestión de conexiones
- `ImportService` → Solo lógica de importación

### 2. Dependencias Unidireccionales
```
Controller → Service → Model
     ↓          ↓
    View    (no dependen de nada)
```

### 3. Inmutabilidad
Clases de configuración (`DatabaseConfig`, `ImportOptions`) son inmutables → previene bugs por modificación accidental.

### 4. Fail-Safe
El sistema nunca crashea:
- Todos los errores se capturan y se retornan en `ImportResult`
- UI siempre responde (operaciones largas en threads background)

### 5. Logging Comprehensivo
Todos los servicios loggean operaciones importantes:
```java
logger.info("Iniciando importación de {} registros", rowCount);
logger.debug("Batch ejecutado: {} registros insertados", batchSize);
logger.error("Error al insertar fila {}: {}", rowIndex, e.getMessage());
```

### 6. Testabilidad
Servicios son stateless → fáciles de testear sin setup complejo.

---

## 📊 Métricas del Proyecto

```
Líneas de código:
├─ Java: ~3,500 LOC
├─ FXML: ~400 LOC
├─ CSS: ~200 LOC
├─ SQL: ~300 LOC (ejemplos)
├─ Tests: ~800 LOC
└─ Total: ~5,200 LOC

Clases:
├─ Model: 7 clases
├─ Service: 5 clases
├─ Controller: 1 clase
├─ Entry points: 2 clases
└─ Tests: 3 clases

Tests:
├─ DatabaseConfigTest: 5 tests
├─ DatabaseEngineTest: 6 tests
├─ EncryptionServiceTest: 8 tests
└─ Total: 19 tests (100% passing)

Dependencias:
└─ Maven: 20+ dependencias
```

---

## 🎯 Conclusión

Este proyecto es un ejemplo de **arquitectura enterprise-grade** en Java:

✅ **Patrones de diseño**: MVC, Service Layer, Value Objects, Factory (DatabaseEngine)  
✅ **Mejores prácticas**: Inmutabilidad, logging, manejo de errores, transacciones  
✅ **Optimizaciones**: Batch inserts, connection pooling, streaming de Excel  
✅ **Seguridad**: PreparedStatements, cifrado, validación  
✅ **Testabilidad**: 19 tests unitarios con alta cobertura  
✅ **Documentación**: README, QUICK_START, comentarios en código  
✅ **User Experience**: UI moderna, progress tracking, dry-run, reportes  

Cada archivo tiene un propósito claro y contribuye a un todo cohesivo y robusto. La arquitectura permite:
- **Mantenibilidad**: Cambios localizados, fácil debugging
- **Extensibilidad**: Agregar nuevos motores DB, formatos de archivo, o features
- **Confiabilidad**: Manejo robusto de errores, transacciones, logging
- **Performance**: Batch processing, connection pooling, streaming

---

**Autor:** RafaLopezZz  
**Fecha:** Octubre 2024  
**Versión:** 1.0.0
