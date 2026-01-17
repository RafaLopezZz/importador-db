# 🎓 Tutorial: Construye ImportadorDB - Parte 2

**Continuación de TUTORIAL_CONSTRUCCION.md**

---

## 🔧 Parte 3: Servicios de Negocio (Continuación)

### Paso 3.4: ImportService

**Propósito:** Servicio principal que orquesta la importación completa.

**Crear `src/main/java/com/lc/importador/service/ImportService.java`:**
```java
package com.lc.importador.service;

import com.lc.importador.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Servicio principal de importación
 */
public class ImportService {
    private static final Logger logger = LoggerFactory.getLogger(ImportService.class);
    
    private final DatabaseConnectionService connectionService;
    private volatile boolean cancelled = false;
    
    public ImportService(DatabaseConnectionService connectionService) {
        this.connectionService = connectionService;
    }
    
    /**
     * Importa una hoja de Excel a base de datos
     */
    public ImportResult importSheet(
            String excelFilePath,
            ExcelSheet sheet,
            List<ColumnMapping> columnMappings,
            String tableName,
            ImportOptions options,
            Consumer<String> progressCallback) {
        
        ImportResult result = new ImportResult();
        result.setTableName(tableName);
        cancelled = false;
        
        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = createWorkbook(fis, excelFilePath);
             Connection conn = connectionService.getConnection()) {
            
            Sheet excelSheet = workbook.getSheetAt(sheet.getSheetIndex());
            
            // Filtrar solo columnas incluidas
            List<ColumnMapping> includedMappings = columnMappings.stream()
                    .filter(ColumnMapping::isIncluded)
                    .toList();
            
            if (includedMappings.isEmpty()) {
                throw new IllegalArgumentException("No hay columnas seleccionadas");
            }
            
            // Modo dry-run: solo generar SQL
            if (options.isDryRun()) {
                String sql = generateCreateTableSQL(tableName, includedMappings, 
                                                   connectionService.getCurrentConfig());
                result.setExecutedSql(sql);
                result.setSuccess(true);
                updateProgress(progressCallback, "Dry-run completado");
                return result;
            }
            
            // Crear tabla si es necesario
            if (options.isCreateTable()) {
                updateProgress(progressCallback, "Creando tabla...");
                createTable(conn, tableName, includedMappings, options.isOverwrite());
            }
            
            // Configurar transacciones
            if (options.isUseTransactions()) {
                conn.setAutoCommit(false);
            }
            
            try {
                // Importar datos
                updateProgress(progressCallback, "Importando datos...");
                importData(conn, excelSheet, tableName, includedMappings, 
                          options, result, sheet.isHasHeader(), progressCallback);
                
                if (options.isUseTransactions()) {
                    conn.commit();
                    updateProgress(progressCallback, "Transacción confirmada");
                }
                
                result.setSuccess(true);
                logger.info("Importación completada: {}", result);
                
            } catch (Exception e) {
                if (options.isUseTransactions()) {
                    conn.rollback();
                    logger.warn("Rollback ejecutado");
                    updateProgress(progressCallback, "Rollback ejecutado");
                }
                throw e;
            } finally {
                if (options.isUseTransactions()) {
                    conn.setAutoCommit(true);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error durante importación", e);
            result.addError("Error: " + e.getMessage());
            result.setSuccess(false);
        } finally {
            result.finish();
        }
        
        return result;
    }
    
    /**
     * Genera SQL de CREATE TABLE
     */
    private String generateCreateTableSQL(String tableName, 
                                         List<ColumnMapping> mappings,
                                         DatabaseConfig config) {
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE ").append(tableName).append(" (\n");
        sql.append("  id ").append(config.getEngine().getIdColumnType()).append(",\n");
        
        for (int i = 0; i < mappings.size(); i++) {
            ColumnMapping mapping = mappings.get(i);
            sql.append("  ")
               .append(mapping.getSqlColumnName())
               .append(" ")
               .append(mapping.getSqlDataType().getSqlType(config.getEngine()));
            
            if (i < mappings.size() - 1) {
                sql.append(",\n");
            } else {
                sql.append("\n");
            }
        }
        
        sql.append(")");
        return sql.toString();
    }
    
    /**
     * Crea la tabla en la base de datos
     */
    private void createTable(Connection conn, String tableName, 
                           List<ColumnMapping> mappings, boolean overwrite) 
            throws SQLException {
        
        // Si overwrite, eliminar tabla existente
        if (overwrite) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("DROP TABLE IF EXISTS " + tableName);
                logger.info("Tabla {} eliminada", tableName);
            }
        }
        
        // Generar y ejecutar CREATE TABLE
        String createSQL = generateCreateTableSQL(tableName, mappings, 
                                                 connectionService.getCurrentConfig());
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createSQL);
            logger.info("Tabla {} creada", tableName);
        }
    }
    
    /**
     * Importa los datos del Excel a la tabla
     */
    private void importData(Connection conn, Sheet sheet, String tableName,
                          List<ColumnMapping> mappings, ImportOptions options,
                          ImportResult result, boolean hasHeader,
                          Consumer<String> progressCallback) throws SQLException {
        
        // Construir INSERT SQL
        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (");
        
        for (int i = 0; i < mappings.size(); i++) {
            sql.append(mappings.get(i).getSqlColumnName());
            if (i < mappings.size() - 1) sql.append(", ");
        }
        
        sql.append(") VALUES (");
        for (int i = 0; i < mappings.size(); i++) {
            sql.append("?");
            if (i < mappings.size() - 1) sql.append(", ");
        }
        sql.append(")");
        
        logger.debug("SQL preparado: {}", sql);
        
        // Preparar statement
        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int batchCount = 0;
            int startRow = hasHeader ? 1 : 0;
            
            for (int rowNum = startRow; rowNum <= sheet.getLastRowNum(); rowNum++) {
                if (cancelled) {
                    result.addWarning("Importación cancelada por el usuario");
                    break;
                }
                
                Row row = sheet.getRow(rowNum);
                if (row == null) continue;
                
                // Mapear valores de Excel a columnas SQL
                try {
                    for (int i = 0; i < mappings.size(); i++) {
                        ColumnMapping mapping = mappings.get(i);
                        String excelColName = mapping.getExcelColumnName();
                        
                        // Encontrar índice de columna Excel
                        int excelColIndex = findColumnIndex(sheet, excelColName, hasHeader);
                        
                        Cell cell = row.getCell(excelColIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                        Object value = getCellValue(cell, mapping.getSqlDataType());
                        
                        // Setear valor en PreparedStatement
                        if (value == null) {
                            pstmt.setNull(i + 1, getSqlType(mapping.getSqlDataType()));
                        } else {
                            pstmt.setObject(i + 1, value);
                        }
                    }
                    
                    pstmt.addBatch();
                    batchCount++;
                    result.incrementRowsProcessed();
                    
                    // Ejecutar batch cuando alcanza el tamaño configurado
                    if (batchCount >= options.getBatchSize()) {
                        int[] results = pstmt.executeBatch();
                        result.incrementRowsInserted(countSuccessful(results));
                        batchCount = 0;
                        
                        updateProgress(progressCallback, 
                            String.format("Procesadas %d filas", result.getRowsProcessed()));
                    }
                    
                } catch (Exception e) {
                    logger.warn("Error en fila {}: {}", rowNum + 1, e.getMessage());
                    result.addWarning(String.format("Fila %d: %s", rowNum + 1, e.getMessage()));
                    result.incrementRowsSkipped();
                }
            }
            
            // Ejecutar batch final
            if (batchCount > 0) {
                int[] results = pstmt.executeBatch();
                result.incrementRowsInserted(countSuccessful(results));
            }
        }
    }
    
    /**
     * Encuentra el índice de una columna por su nombre
     */
    private int findColumnIndex(Sheet sheet, String columnName, boolean hasHeader) {
        if (hasHeader) {
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                    Cell cell = headerRow.getCell(i);
                    if (cell != null && cell.getStringCellValue().equals(columnName)) {
                        return i;
                    }
                }
            }
        }
        
        // Si no es header o no se encuentra, asumir que es "columna_N"
        if (columnName.startsWith("columna_")) {
            try {
                return Integer.parseInt(columnName.substring(8)) - 1;
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        
        return 0;
    }
    
    /**
     * Obtiene valor de celda según tipo SQL esperado
     */
    private Object getCellValue(Cell cell, SqlDataType targetType) {
        if (cell == null) return null;
        
        return switch (cell.getCellType()) {
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield new java.sql.Date(cell.getDateCellValue().getTime());
                } else {
                    double numValue = cell.getNumericCellValue();
                    yield switch (targetType) {
                        case BIGINT, INTEGER -> (long) numValue;
                        case DECIMAL -> numValue;
                        case BOOLEAN -> numValue != 0;
                        default -> String.valueOf(numValue);
                    };
                }
            }
            case STRING -> {
                String strValue = cell.getStringCellValue();
                yield switch (targetType) {
                    case BIGINT, INTEGER -> {
                        try {
                            yield Long.parseLong(strValue.trim());
                        } catch (NumberFormatException e) {
                            yield null;
                        }
                    }
                    case DECIMAL -> {
                        try {
                            yield Double.parseDouble(strValue.trim());
                        } catch (NumberFormatException e) {
                            yield null;
                        }
                    }
                    case BOOLEAN -> parseBoolean(strValue);
                    default -> strValue;
                };
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case BLANK -> null;
            default -> null;
        };
    }
    
    /**
     * Parsea string a boolean
     */
    private boolean parseBoolean(String value) {
        String v = value.trim().toLowerCase();
        return v.equals("true") || v.equals("1") || v.equals("yes") || v.equals("sí");
    }
    
    /**
     * Obtiene tipo SQL JDBC
     */
    private int getSqlType(SqlDataType type) {
        return switch (type) {
            case BIGINT -> Types.BIGINT;
            case INTEGER -> Types.INTEGER;
            case DECIMAL -> Types.DECIMAL;
            case VARCHAR -> Types.VARCHAR;
            case TEXT -> Types.CLOB;
            case DATE -> Types.DATE;
            case TIMESTAMP -> Types.TIMESTAMP;
            case BOOLEAN -> Types.BOOLEAN;
        };
    }
    
    /**
     * Cuenta resultados exitosos del batch
     */
    private int countSuccessful(int[] results) {
        int count = 0;
        for (int result : results) {
            if (result >= 0 || result == Statement.SUCCESS_NO_INFO) {
                count++;
            }
        }
        return count;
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
            throw new IOException("Formato no soportado");
        }
    }
    
    /**
     * Actualiza progreso via callback
     */
    private void updateProgress(Consumer<String> callback, String message) {
        if (callback != null) {
            callback.accept(message);
        }
    }
    
    /**
     * Cancela la importación en curso
     */
    public void cancel() {
        this.cancelled = true;
    }
}
```

**🎓 Conceptos clave:**
- **PreparedStatement**: Previene SQL injection y mejora performance
- **Batch processing**: Agrupa INSERTs para mayor eficiencia (10-100x más rápido)
- **Transaction management**: Atomicidad (todo o nada)
- **Progress callbacks**: Actualiza UI durante operación larga
- **Type conversion**: Convierte tipos Excel → SQL correctamente

### Paso 3.5: ReportService

**Propósito:** Generar reportes de importación.

**Crear `src/main/java/com/lc/importador/service/ReportService.java`:**
```java
package com.lc.importador.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lc.importador.model.ImportResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para generar reportes de importación
 */
public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Genera reporte en formato texto plano
     */
    public void generateTextReport(ImportResult result, String outputPath) throws IOException {
        logger.info("Generando reporte de texto: {}", outputPath);
        
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write("=".repeat(60) + "\n");
            writer.write("        REPORTE DE IMPORTACIÓN\n");
            writer.write("=".repeat(60) + "\n\n");
            
            writer.write("Fecha: " + LocalDateTime.now().format(formatter) + "\n");
            writer.write("Tabla: " + result.getTableName() + "\n");
            writer.write("Estado: " + (result.isSuccess() ? "EXITOSO" : "FALLIDO") + "\n\n");
            
            writer.write("Estadísticas:\n");
            writer.write("-".repeat(60) + "\n");
            writer.write(String.format("  Filas procesadas: %d\n", result.getRowsProcessed()));
            writer.write(String.format("  Filas insertadas: %d\n", result.getRowsInserted()));
            writer.write(String.format("  Filas omitidas:   %d\n", result.getRowsSkipped()));
            writer.write(String.format("  Tiempo:           %s\n", result.getDurationSummary()));
            writer.write("\n");
            
            if (!result.getErrors().isEmpty()) {
                writer.write("Errores:\n");
                writer.write("-".repeat(60) + "\n");
                for (String error : result.getErrors()) {
                    writer.write("  ❌ " + error + "\n");
                }
                writer.write("\n");
            }
            
            if (!result.getWarnings().isEmpty()) {
                writer.write("Advertencias:\n");
                writer.write("-".repeat(60) + "\n");
                for (String warning : result.getWarnings()) {
                    writer.write("  ⚠️  " + warning + "\n");
                }
                writer.write("\n");
            }
            
            if (result.getExecutedSql() != null) {
                writer.write("SQL Generado:\n");
                writer.write("-".repeat(60) + "\n");
                writer.write(result.getExecutedSql() + "\n");
            }
            
            writer.write("\n" + "=".repeat(60) + "\n");
            writer.write("Reporte generado por ImportadorDB\n");
        }
        
        logger.info("Reporte generado exitosamente");
    }
    
    /**
     * Genera reporte en formato JSON
     */
    public void generateJsonReport(ImportResult result, String outputPath) throws IOException {
        logger.info("Generando reporte JSON: {}", outputPath);
        
        Map<String, Object> report = new HashMap<>();
        report.put("timestamp", LocalDateTime.now().format(formatter));
        report.put("tableName", result.getTableName());
        report.put("success", result.isSuccess());
        report.put("rowsProcessed", result.getRowsProcessed());
        report.put("rowsInserted", result.getRowsInserted());
        report.put("rowsSkipped", result.getRowsSkipped());
        report.put("duration", result.getDurationSummary());
        report.put("errors", result.getErrors());
        report.put("warnings", result.getWarnings());
        report.put("executedSql", result.getExecutedSql());
        
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        
        try (FileWriter writer = new FileWriter(outputPath)) {
            gson.toJson(report, writer);
        }
        
        logger.info("Reporte JSON generado exitosamente");
    }
    
    /**
     * Genera reporte en formato HTML
     */
    public void generateHtmlReport(ImportResult result, String outputPath) throws IOException {
        logger.info("Generando reporte HTML: {}", outputPath);
        
        String statusColor = result.isSuccess() ? "#28a745" : "#dc3545";
        String statusText = result.isSuccess() ? "EXITOSO" : "FALLIDO";
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang='es'>\n<head>\n");
        html.append("  <meta charset='UTF-8'>\n");
        html.append("  <title>Reporte de Importación</title>\n");
        html.append("  <style>\n");
        html.append("    body { font-family: Arial, sans-serif; margin: 40px; background: #f5f5f5; }\n");
        html.append("    .container { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n");
        html.append("    h1 { color: #333; border-bottom: 3px solid ").append(statusColor).append("; padding-bottom: 10px; }\n");
        html.append("    .status { display: inline-block; padding: 8px 16px; border-radius: 4px; color: white; background: ").append(statusColor).append("; }\n");
        html.append("    .stats { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; margin: 20px 0; }\n");
        html.append("    .stat-box { background: #f8f9fa; padding: 15px; border-left: 4px solid #007bff; }\n");
        html.append("    .error { color: #dc3545; margin: 5px 0; }\n");
        html.append("    .warning { color: #ffc107; margin: 5px 0; }\n");
        html.append("    .sql-code { background: #282c34; color: #abb2bf; padding: 15px; border-radius: 4px; overflow-x: auto; }\n");
        html.append("  </style>\n");
        html.append("</head>\n<body>\n");
        html.append("  <div class='container'>\n");
        html.append("    <h1>📊 Reporte de Importación</h1>\n");
        html.append("    <p><strong>Fecha:</strong> ").append(LocalDateTime.now().format(formatter)).append("</p>\n");
        html.append("    <p><strong>Tabla:</strong> ").append(result.getTableName()).append("</p>\n");
        html.append("    <p><strong>Estado:</strong> <span class='status'>").append(statusText).append("</span></p>\n");
        
        html.append("    <h2>📈 Estadísticas</h2>\n");
        html.append("    <div class='stats'>\n");
        html.append("      <div class='stat-box'><strong>Filas procesadas:</strong> ").append(result.getRowsProcessed()).append("</div>\n");
        html.append("      <div class='stat-box'><strong>Filas insertadas:</strong> ").append(result.getRowsInserted()).append("</div>\n");
        html.append("      <div class='stat-box'><strong>Filas omitidas:</strong> ").append(result.getRowsSkipped()).append("</div>\n");
        html.append("      <div class='stat-box'><strong>Tiempo:</strong> ").append(result.getDurationSummary()).append("</div>\n");
        html.append("    </div>\n");
        
        if (!result.getErrors().isEmpty()) {
            html.append("    <h2>❌ Errores</h2>\n");
            for (String error : result.getErrors()) {
                html.append("    <p class='error'>• ").append(escapeHtml(error)).append("</p>\n");
            }
        }
        
        if (!result.getWarnings().isEmpty()) {
            html.append("    <h2>⚠️ Advertencias</h2>\n");
            for (String warning : result.getWarnings()) {
                html.append("    <p class='warning'>• ").append(escapeHtml(warning)).append("</p>\n");
            }
        }
        
        if (result.getExecutedSql() != null) {
            html.append("    <h2>💻 SQL Generado</h2>\n");
            html.append("    <pre class='sql-code'>").append(escapeHtml(result.getExecutedSql())).append("</pre>\n");
        }
        
        html.append("    <hr style='margin-top: 30px;'>\n");
        html.append("    <p style='text-align: center; color: #999;'>Generado por ImportadorDB</p>\n");
        html.append("  </div>\n");
        html.append("</body>\n</html>");
        
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(html.toString());
        }
        
        logger.info("Reporte HTML generado exitosamente");
    }
    
    /**
     * Escapa caracteres HTML
     */
    private String escapeHtml(String text) {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}
```

**🎓 Conceptos clave:**
- **Multiple output formats**: Texto, JSON, HTML
- **Gson**: Librería de Google para serialización JSON
- **HTML generation**: Reporte visual navegable en browser
- **String escaping**: Previene XSS en HTML

**✅ Verificación de Servicios:**
```powershell
mvn clean compile
# Debe compilar todos los servicios sin errores
```

---

## 🎨 Parte 4: Interfaz Gráfica JavaFX

**Objetivo:** Crear la UI con FXML y CSS.

### Paso 4.1: Archivo FXML Principal

**Propósito:** Definir la estructura de la interfaz.

**Crear `src/main/resources/fxml/main-view.fxml`:**
```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.text.Font?>

<BorderPane xmlns="http://javafx.com/javafx"
            xmlns:fx="http://javafx.com/fxml"
            fx:controller="com.lc.importador.controller.MainController"
            prefWidth="1200" prefHeight="800">
    
    <!-- Header -->
    <top>
        <VBox styleClass="header" spacing="5">
            <padding>
                <Insets top="20" right="20" bottom="20" left="20"/>
            </padding>
            <Label text="ImportadorDB" styleClass="title">
                <font>
                    <Font name="System Bold" size="28"/>
                </font>
            </Label>
            <Label text="Importador de Excel a Base de Datos" styleClass="subtitle">
                <font>
                    <Font size="14"/>
                </font>
            </Label>
        </VBox>
    </top>
    
    <!-- Main Content -->
    <center>
        <TabPane tabClosingPolicy="UNAVAILABLE">
            
            <!-- TAB 1: Selección de Archivo -->
            <Tab text="📁 1. Archivo">
                <VBox spacing="15">
                    <padding>
                        <Insets top="20" right="20" bottom="20" left="20"/>
                    </padding>
                    
                    <!-- File Selection -->
                    <VBox spacing="10">
                        <Label text="Ruta del archivo Excel:" styleClass="section-label"/>
                        <HBox spacing="10">
                            <TextField fx:id="filePathTextField" promptText="Seleccione un archivo .xlsx o .xls" HBox.hgrow="ALWAYS"/>
                            <Button fx:id="browseButton" text="Examinar..." onAction="#handleBrowse"/>
                            <Button fx:id="loadSheetsButton" text="Cargar Hojas" onAction="#handleLoadSheets" disable="true"/>
                        </HBox>
                    </VBox>
                    
                    <!-- Sheets Table -->
                    <VBox spacing="10" VBox.vgrow="ALWAYS">
                        <Label text="Hojas disponibles:" styleClass="section-label"/>
                        <TableView fx:id="sheetsTableView" VBox.vgrow="ALWAYS">
                            <columns>
                                <TableColumn fx:id="sheetSelectColumn" text="Sel." prefWidth="50" editable="true"/>
                                <TableColumn fx:id="sheetNameColumn" text="Nombre" prefWidth="200"/>
                                <TableColumn fx:id="sheetRowsColumn" text="Filas" prefWidth="100"/>
                                <TableColumn fx:id="sheetColumnsColumn" text="Columnas" prefWidth="100"/>
                                <TableColumn fx:id="sheetHasHeaderColumn" text="¿Encabezado?" prefWidth="120" editable="true"/>
                            </columns>
                        </TableView>
                        <Button fx:id="previewButton" text="Vista Previa" onAction="#handlePreview" disable="true"/>
                    </VBox>
                </VBox>
            </Tab>
            
            <!-- TAB 2: Mapeo de Columnas -->
            <Tab text="🔄 2. Mapeo">
                <VBox spacing="15">
                    <padding>
                        <Insets top="20" right="20" bottom="20" left="20"/>
                    </padding>
                    
                    <HBox spacing="10">
                        <Button fx:id="inferMappingButton" text="Inferir Mapeo Automático" onAction="#handleInferMapping"/>
                        <Label text="Personaliza el mapeo de columnas Excel a SQL"/>
                    </HBox>
                    
                    <TableView fx:id="mappingTableView" VBox.vgrow="ALWAYS">
                        <columns>
                            <TableColumn fx:id="mappingIncludedColumn" text="✓" prefWidth="50" editable="true"/>
                            <TableColumn fx:id="mappingExcelColumn" text="Columna Excel" prefWidth="150"/>
                            <TableColumn fx:id="mappingSqlColumn" text="Columna SQL" prefWidth="150" editable="true"/>
                            <TableColumn fx:id="mappingTypeColumn" text="Tipo SQL" prefWidth="150" editable="true"/>
                            <TableColumn fx:id="mappingSampleColumn" text="Muestra" prefWidth="200"/>
                        </columns>
                    </TableView>
                </VBox>
            </Tab>
            
            <!-- TAB 3: Configuración de BD -->
            <Tab text="🗄️ 3. Base de Datos">
                <VBox spacing="15">
                    <padding>
                        <Insets top="20" right="20" bottom="20" left="20"/>
                    </padding>
                    
                    <GridPane hgap="10" vgap="10">
                        <Label text="Motor:" GridPane.rowIndex="0" GridPane.columnIndex="0"/>
                        <ComboBox fx:id="dbEngineComboBox" GridPane.rowIndex="0" GridPane.columnIndex="1" prefWidth="200"/>
                        
                        <Label text="Host:" GridPane.rowIndex="1" GridPane.columnIndex="0"/>
                        <TextField fx:id="dbHostTextField" GridPane.rowIndex="1" GridPane.columnIndex="1" promptText="localhost"/>
                        
                        <Label text="Puerto:" GridPane.rowIndex="2" GridPane.columnIndex="0"/>
                        <TextField fx:id="dbPortTextField" GridPane.rowIndex="2" GridPane.columnIndex="1" promptText="3306"/>
                        
                        <Label text="Base de datos:" GridPane.rowIndex="3" GridPane.columnIndex="0"/>
                        <TextField fx:id="dbNameTextField" GridPane.rowIndex="3" GridPane.columnIndex="1" promptText="mi_base_datos"/>
                        
                        <Label text="Usuario:" GridPane.rowIndex="4" GridPane.columnIndex="0"/>
                        <TextField fx:id="dbUserTextField" GridPane.rowIndex="4" GridPane.columnIndex="1" promptText="root"/>
                        
                        <Label text="Contraseña:" GridPane.rowIndex="5" GridPane.columnIndex="0"/>
                        <PasswordField fx:id="dbPasswordField" GridPane.rowIndex="5" GridPane.columnIndex="1"/>
                    </GridPane>
                    
                    <HBox spacing="10">
                        <Button fx:id="testConnectionButton" text="Probar Conexión" onAction="#handleTestConnection"/>
                        <Label fx:id="connectionStatusLabel" text=""/>
                    </HBox>
                </VBox>
            </Tab>
            
            <!-- TAB 4: Importación -->
            <Tab text="▶️ 4. Importar">
                <VBox spacing="15">
                    <padding>
                        <Insets top="20" right="20" bottom="20" left="20"/>
                    </padding>
                    
                    <!-- Import Options -->
                    <GridPane hgap="10" vgap="10">
                        <Label text="Nombre de tabla:" GridPane.rowIndex="0" GridPane.columnIndex="0"/>
                        <TextField fx:id="tableNameTextField" GridPane.rowIndex="0" GridPane.columnIndex="1" promptText="mi_tabla"/>
                        
                        <CheckBox fx:id="createTableCheckBox" text="Crear tabla" GridPane.rowIndex="1" GridPane.columnIndex="0" selected="true"/>
                        <CheckBox fx:id="overwriteCheckBox" text="Sobrescribir (DROP)" GridPane.rowIndex="1" GridPane.columnIndex="1"/>
                        
                        <CheckBox fx:id="appendCheckBox" text="Agregar a tabla existente" GridPane.rowIndex="2" GridPane.columnIndex="0"/>
                        <CheckBox fx:id="dryRunCheckBox" text="Dry-run (solo SQL)" GridPane.rowIndex="2" GridPane.columnIndex="1"/>
                        
                        <CheckBox fx:id="useTransactionsCheckBox" text="Usar transacciones" GridPane.rowIndex="3" GridPane.columnIndex="0" selected="true"/>
                        
                        <Label text="Tamaño de batch:" GridPane.rowIndex="4" GridPane.columnIndex="0"/>
                        <Spinner fx:id="batchSizeSpinner" GridPane.rowIndex="4" GridPane.columnIndex="1" editable="true" prefWidth="100"/>
                    </GridPane>
                    
                    <!-- Progress -->
                    <VBox spacing="10" VBox.vgrow="ALWAYS">
                        <Label text="Progreso:" styleClass="section-label"/>
                        <ProgressBar fx:id="progressBar" prefWidth="Infinity" progress="0"/>
                        <Label fx:id="progressLabel" text=""/>
                        
                        <Label text="Log:" styleClass="section-label"/>
                        <TextArea fx:id="logTextArea" VBox.vgrow="ALWAYS" editable="false" wrapText="true"/>
                    </VBox>
                    
                    <!-- Actions -->
                    <HBox spacing="10">
                        <Button fx:id="importButton" text="▶️ Iniciar Importación" onAction="#handleImport" styleClass="primary-button"/>
                        <Button fx:id="cancelButton" text="⏸️ Cancelar" onAction="#handleCancel" disable="true"/>
                        <Region HBox.hgrow="ALWAYS"/>
                        <Button text="💾 Exportar Reporte" onAction="#handleExportReport"/>
                    </HBox>
                </VBox>
            </Tab>
        </TabPane>
    </center>
</BorderPane>
```

**🎓 Conceptos clave:**
- **fx:controller**: Enlaza FXML con clase Java
- **fx:id**: Identifica elementos para acceder desde código
- **onAction**: Enlaza eventos con métodos del controlador
- **Layout managers**: VBox, HBox, GridPane, BorderPane
- **Binding**: TabPane coordina flujo de trabajo por pasos

**Continuará en Parte 3...**

¿Deseas que continúe con la Parte 3 del tutorial (CSS, Controlador, Tests, etc.)?