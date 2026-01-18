package com.lc.importador.service;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lc.importador.model.ColumnMapping;
import com.lc.importador.model.DatabaseConfig;
import com.lc.importador.model.ExcelSheet;
import com.lc.importador.model.ImportOptions;
import com.lc.importador.model.ImportResult;
import com.lc.importador.model.SqlDataType;

/**
 * Servicio principal de importación de Excel a Base de Datos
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
            ImportOptions options) {
        
        ImportResult result = new ImportResult();
        result.setTableName(tableName);
        cancelled = false;
        
        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = createWorkbook(fis, excelFilePath);
             Connection conn = connectionService.getConnection()) {
            
            Sheet excelSheet = workbook.getSheetAt(sheet.getSheetIndex());
            
            // Si es dry-run, solo generar SQL
            if (options.isDryRun()) {
                String sql = generateCreateTableSQL(tableName, columnMappings, connectionService.getCurrentConfig());
                result.setExecutedSql(sql);
                result.setSuccess(true);
                return result;
            }
            
            // Crear tabla si es necesario
            if (options.isCreateTable()) {
                createTable(conn, tableName, columnMappings, options.isOverwrite());
            }
            
            // Importar datos
            if (options.isUseTransactions()) {
                conn.setAutoCommit(false);
            }
            
            try {
                importData(conn, excelSheet, tableName, columnMappings, options, result, sheet.isHasHeader());
                
                if (options.isUseTransactions()) {
                    conn.commit();
                }
                
                result.setSuccess(true);
                logger.info("Importación completada: {}", result);
                
            } catch (Exception e) {
                if (options.isUseTransactions()) {
                    conn.rollback();
                    logger.warn("Rollback ejecutado debido a error");
                }
                throw e;
            } finally {
                if (options.isUseTransactions()) {
                    conn.setAutoCommit(true);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error durante la importación", e);
            result.addError("Error: " + e.getMessage());
            result.setSuccess(false);
        } finally {
            result.finish();
        }
        
        return result;
    }
    
    /**
     * Crea la tabla en la base de datos
     */
    private void createTable(Connection conn, String tableName, List<ColumnMapping> mappings, boolean dropIfExists) 
            throws SQLException {
        
        DatabaseConfig config = connectionService.getCurrentConfig();
        
        // Drop table si existe y se solicita sobrescribir
        if (dropIfExists) {
            String dropSql = "DROP TABLE IF EXISTS " + tableName;
            logger.info("Ejecutando: {}", dropSql);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(dropSql);
            }
        }
        
        // Crear tabla
        String createSql = generateCreateTableSQL(tableName, mappings, config);
        logger.info("Ejecutando: {}", createSql);
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createSql);
            logger.info("Tabla '{}' creada exitosamente", tableName);
        }
    }
    
    /**
     * Genera SQL para crear tabla
     */
    private String generateCreateTableSQL(String tableName, List<ColumnMapping> mappings, DatabaseConfig config) {
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE TABLE ").append(tableName).append(" (\n");
        sql.append("  id ").append(config.getEngine().getIdColumnType()).append(",\n");
        
        for (int i = 0; i < mappings.size(); i++) {
            ColumnMapping mapping = mappings.get(i);
            if (!mapping.isIncluded()) continue;
            
            sql.append("  ").append(mapping.getSqlColumnName()).append(" ");
            sql.append(mapping.getSqlDataType().getSqlType(config.getEngine()));
            
            if (i < mappings.size() - 1) {
                sql.append(",\n");
            }
        }
        
        sql.append("\n)");
        
        return sql.toString();
    }
    
    /**
     * Importa los datos de la hoja
     */
    private void importData(
            Connection conn,
            Sheet sheet,
            String tableName,
            List<ColumnMapping> mappings,
            ImportOptions options,
            ImportResult result,
            boolean hasHeader) throws SQLException {
        
        // Filtrar columnas incluidas
        List<ColumnMapping> includedMappings = mappings.stream()
            .filter(ColumnMapping::isIncluded)
            .toList();
        
        if (includedMappings.isEmpty()) {
            throw new SQLException("No hay columnas seleccionadas para importar");
        }
        
        // Preparar INSERT statement
        String insertSql = buildInsertSQL(tableName, includedMappings);
        logger.debug("SQL de inserción: {}", insertSql);
        
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            int batchCount = 0;
            int rowNumber = 0;
            
            for (Row row : sheet) {
                // Saltar encabezado si existe
                if (hasHeader && rowNumber == 0) {
                    rowNumber++;
                    continue;
                }
                
                // Verificar cancelación
                if (cancelled) {
                    logger.info("Importación cancelada por el usuario");
                    break;
                }
                
                // Saltar filas vacías
                if (isRowEmpty(row)) {
                    rowNumber++;
                    continue;
                }
                
                try {
                    // Establecer parámetros
                    for (int i = 0; i < includedMappings.size(); i++) {
                        ColumnMapping mapping = includedMappings.get(i);
                        Cell cell = row.getCell(mapping.getExcelColumnIndex(), Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        setParameter(pstmt, i + 1, cell, mapping.getSqlDataType());
                    }
                    
                    pstmt.addBatch();
                    batchCount++;
                    result.setRowsProcessed(result.getRowsProcessed() + 1);
                    
                    // Ejecutar batch
                    if (batchCount >= options.getBatchSize()) {
                        int[] batchResults = pstmt.executeBatch();
                        result.setRowsInserted(result.getRowsInserted() + countSuccessful(batchResults));
                        batchCount = 0;
                    }
                    
                } catch (Exception e) {
                    logger.error("Error en fila {}: {}", rowNumber, e.getMessage());
                    result.addError("Fila " + rowNumber + ": " + e.getMessage());
                    result.setRowsWithErrors(result.getRowsWithErrors() + 1);
                }
                
                rowNumber++;
            }
            
            // Ejecutar batch restante
            if (batchCount > 0) {
                int[] batchResults = pstmt.executeBatch();
                result.setRowsInserted(result.getRowsInserted() + countSuccessful(batchResults));
            }
        }
    }
    
    /**
     * Construye SQL INSERT
     */
    private String buildInsertSQL(String tableName, List<ColumnMapping> mappings) {
        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(tableName).append(" (");
        
        for (int i = 0; i < mappings.size(); i++) {
            sql.append(mappings.get(i).getSqlColumnName());
            if (i < mappings.size() - 1) {
                sql.append(", ");
            }
        }
        
        sql.append(") VALUES (");
        
        for (int i = 0; i < mappings.size(); i++) {
            sql.append("?");
            if (i < mappings.size() - 1) {
                sql.append(", ");
            }
        }
        
        sql.append(")");
        
        return sql.toString();
    }
    
    /**
     * Establece parámetro en PreparedStatement
     */
    private void setParameter(PreparedStatement pstmt, int index, Cell cell, SqlDataType type) throws SQLException {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            pstmt.setNull(index, java.sql.Types.NULL);
            return;
        }
        
        try {
            switch (type) {
                case BIGINT, INTEGER -> {
                    if (cell.getCellType() == CellType.NUMERIC) {
                        pstmt.setLong(index, (long) cell.getNumericCellValue());
                    } else {
                        String strValue = cell.toString().trim();
                        if (strValue.isEmpty()) {
                            pstmt.setNull(index, Types.BIGINT);
                        } else {
                            pstmt.setLong(index, Long.parseLong(strValue));
                        }
                    }
                }
                case DECIMAL -> {
                    if (cell.getCellType() == CellType.NUMERIC) {
                        pstmt.setDouble(index, cell.getNumericCellValue());
                    } else {
                        String strValue = cell.toString().trim().replace(",", ".");
                        if (strValue.isEmpty()) {
                            pstmt.setNull(index, Types.DECIMAL);
                        } else {
                            pstmt.setDouble(index, Double.parseDouble(strValue));
                        }
                    }
                }
                case DATE, TIMESTAMP -> {
                    if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                        java.util.Date date = cell.getDateCellValue();
                        pstmt.setTimestamp(index, new Timestamp(date.getTime()));
                    } else {
                        pstmt.setString(index, cell.toString());
                    }
                }
                case BOOLEAN -> {
                    if (cell.getCellType() == CellType.BOOLEAN) {
                        pstmt.setBoolean(index, cell.getBooleanCellValue());
                    } else {
                        String strValue = cell.toString().trim().toLowerCase();
                        pstmt.setBoolean(index, strValue.equals("true") || strValue.equals("1") || strValue.equals("yes"));
                    }
                }
                default -> {
                    pstmt.setString(index, cell.toString());
                }
            }
        } catch (Exception e) {
            // En caso de error, intentar como String
            logger.debug("Error convirtiendo tipo {}, usando String", type, e);
            pstmt.setString(index, cell.toString());
        }
    }
    
    /**
     * Verifica si una fila está vacía
     */
    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        
        for (int cn = 0; cn < row.getLastCellNum(); cn++) {
            Cell cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = cell.toString().trim();
                if (!value.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * Cuenta resultados exitosos del batch
     */
    private int countSuccessful(int[] batchResults) {
        int count = 0;
        for (int result : batchResults) {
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
        if (filePath.toLowerCase().endsWith(".xlsx")) {
            return new XSSFWorkbook(fis);
        } else if (filePath.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        } else {
            throw new IOException("Formato no soportado: " + filePath);
        }
    }
    
    /**
     * Cancela la importación en curso
     */
    public void cancel() {
        this.cancelled = true;
        logger.info("Cancelación solicitada");
    }
}
