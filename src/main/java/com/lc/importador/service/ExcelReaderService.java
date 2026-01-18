package com.lc.importador.service;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lc.importador.model.ColumnMapping;
import com.lc.importador.model.ExcelSheet;
import com.lc.importador.model.SqlDataType;

/**
 * Servicio para leer archivos Excel
 */
public class ExcelReaderService {
    private static final Logger logger = LoggerFactory.getLogger(ExcelReaderService.class);
    private static final int MAX_PREVIEW_ROWS = 100;
    
    /**
     * Lee las hojas de un archivo Excel
     */
    public List<ExcelSheet> readSheets(String filePath) throws IOException {
        logger.info("Leyendo hojas de Excel: {}", filePath);
        List<ExcelSheet> sheets = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            int numberOfSheets = workbook.getNumberOfSheets();
            for (int i = 0; i < numberOfSheets; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                int rowCount = sheet.getPhysicalNumberOfRows();
                int columnCount = getColumnCount(sheet);
                
                ExcelSheet excelSheet = new ExcelSheet(
                    sheet.getSheetName(),
                    i,
                    rowCount,
                    columnCount
                );
                sheets.add(excelSheet);
                logger.debug("Hoja leída: {}", excelSheet);
            }
        }
        
        logger.info("Total de hojas leídas: {}", sheets.size());
        return sheets;
    }
    
    /**
     * Lee una previsualización de datos de una hoja
     */
    public List<List<String>> readPreview(String filePath, int sheetIndex, int maxRows) throws IOException {
        List<List<String>> preview = new ArrayList<>();
        int rowsToRead = Math.min(maxRows, MAX_PREVIEW_ROWS);
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            int rowCount = 0;
            
            for (Row row : sheet) {
                if (rowCount >= rowsToRead) break;
                
                List<String> rowData = new ArrayList<>();
                int lastColumn = row.getLastCellNum();
                
                for (int cn = 0; cn < lastColumn; cn++) {
                    Cell cell = row.getCell(cn, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.add(getCellValueAsString(cell));
                }
                
                preview.add(rowData);
                rowCount++;
            }
        }
        
        return preview;
    }
    
    /**
     * Infiere el mapeo de columnas y tipos de datos
     */
    public List<ColumnMapping> inferColumnMapping(String filePath, int sheetIndex, boolean hasHeader, int sampleRows) throws IOException {
        logger.info("Infiriendo mapeo de columnas para hoja {}", sheetIndex);
        List<ColumnMapping> mappings = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = createWorkbook(fis, filePath)) {
            
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            Iterator<Row> rowIterator = sheet.iterator();
            
            if (!rowIterator.hasNext()) {
                logger.warn("La hoja está vacía");
                return mappings;
            }
            
            // Leer encabezados o generar nombres de columnas
            Row firstRow = rowIterator.next();
            int columnCount = firstRow.getLastCellNum();
            List<String> headers = new ArrayList<>();
            
            if (hasHeader) {
                for (int i = 0; i < columnCount; i++) {
                    Cell cell = firstRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    String header = getCellValueAsString(cell);
                    if (header.isBlank()) {
                        header = "col_" + (i + 1);
                    }
                    headers.add(sanitizeColumnName(header));
                }
            } else {
                for (int i = 0; i < columnCount; i++) {
                    headers.add("col_" + (i + 1));
                }
            }
            
            // Leer muestras de datos para inferir tipos
            List<List<Object>> samples = new ArrayList<>();
            int rowCount = 0;
            
            // Volver al inicio si no hay encabezado
            if (!hasHeader) {
                rowIterator = sheet.iterator();
            }
            
            while (rowIterator.hasNext() && rowCount < sampleRows) {
                Row row = rowIterator.next();
                List<Object> rowData = new ArrayList<>();
                
                for (int i = 0; i < columnCount; i++) {
                    Cell cell = row.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.add(getCellValue(cell));
                }
                
                samples.add(rowData);
                rowCount++;
            }
            
            // Crear mappings con tipos inferidos
            for (int i = 0; i < columnCount; i++) {
                String columnName = headers.get(i);
                SqlDataType inferredType = inferDataType(samples, i);
                
                ColumnMapping mapping = new ColumnMapping(
                    hasHeader ? firstRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).toString() : "col_" + (i + 1),
                    i,
                    columnName,
                    inferredType
                );
                
                // Agregar datos de muestra
                if (!samples.isEmpty()) {
                    Object sample = samples.get(0).get(i);
                    mapping.setSampleData(sample != null ? sample.toString() : "");
                }
                
                mappings.add(mapping);
                logger.debug("Columna mapeada: {} -> {} ({})", mapping.getExcelColumnName(), columnName, inferredType);
            }
        }
        
        return mappings;
    }
    
    /**
     * Infiere el tipo de datos analizando muestras
     */
    private SqlDataType inferDataType(List<List<Object>> samples, int columnIndex) {
        Map<SqlDataType, Integer> typeVotes = new HashMap<>();
        
        for (List<Object> row : samples) {
            if (columnIndex >= row.size()) continue;
            
            Object value = row.get(columnIndex);
            if (value == null || value.toString().isBlank()) {
                continue;
            }
            
            SqlDataType detectedType = detectType(value);
            typeVotes.merge(detectedType, 1, Integer::sum);
        }
        
        // Si todos son nulos, usar VARCHAR por defecto
        if (typeVotes.isEmpty()) {
            return SqlDataType.VARCHAR;
        }
        
        // Si hay conflictos significativos, usar TEXT
        if (typeVotes.size() > 2) {
            logger.warn("Múltiples tipos detectados en columna {}, usando TEXT", columnIndex);
            return SqlDataType.TEXT;
        }
        
        // Retornar el tipo más votado
        return typeVotes.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(SqlDataType.VARCHAR);
    }
    
    /**
     * Detecta el tipo de un valor individual
     */
    private SqlDataType detectType(Object value) {
        if (value == null) return SqlDataType.VARCHAR;
        
        if (value instanceof Number) {
            if (value instanceof Double || value instanceof Float) {
                return SqlDataType.DECIMAL;
            }
            return SqlDataType.BIGINT;
        }
        
        if (value instanceof Date || value instanceof LocalDate || value instanceof LocalDateTime) {
            return SqlDataType.TIMESTAMP;
        }
        
        if (value instanceof Boolean) {
            return SqlDataType.BOOLEAN;
        }
        
        String strValue = value.toString().trim();
        
        // Intentar parsear como número
        try {
            if (strValue.contains(".") || strValue.contains(",")) {
                Double.parseDouble(strValue.replace(",", "."));
                return SqlDataType.DECIMAL;
            } else {
                Long.parseLong(strValue);
                return SqlDataType.BIGINT;
            }
        } catch (NumberFormatException e) {
            // No es número
        }
        
        // Intentar parsear como fecha
        if (strValue.matches("\\d{4}-\\d{2}-\\d{2}.*") || 
            strValue.matches("\\d{2}/\\d{2}/\\d{4}.*")) {
            return SqlDataType.TIMESTAMP;
        }
        
        // Por defecto, VARCHAR o TEXT según longitud
        return strValue.length() > 255 ? SqlDataType.TEXT : SqlDataType.VARCHAR;
    }
    
    /**
     * Obtiene el valor de una celda como String
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                }
                yield String.valueOf(cell.getNumericCellValue());
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        yield String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        yield "";
                    }
                }
            }
            case BLANK -> "";
            default -> "";
        };
    }
    
    /**
     * Obtiene el valor de una celda como Object
     */
    private Object getCellValue(Cell cell) {
        if (cell == null) return null;
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue();
                }
                yield cell.getNumericCellValue();
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        yield cell.getNumericCellValue();
                    } catch (Exception ex) {
                        yield null;
                    }
                }
            }
            default -> null;
        };
    }
    
    /**
     * Sanitiza nombre de columna para SQL
     */
    private String sanitizeColumnName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_]", "_")
                   .replaceAll("^[0-9]", "_$0")
                   .toLowerCase();
    }
    
    /**
     * Obtiene el número de columnas de una hoja
     */
    private int getColumnCount(Sheet sheet) {
        int maxColumns = 0;
        for (Row row : sheet) {
            int lastColumn = row.getLastCellNum();
            if (lastColumn > maxColumns) {
                maxColumns = lastColumn;
            }
        }
        return maxColumns;
    }
    
    /**
     * Crea un Workbook según la extensión del archivo
     */
    private Workbook createWorkbook(FileInputStream fis, String filePath) throws IOException {
        if (filePath.toLowerCase().endsWith(".xlsx")) {
            return new XSSFWorkbook(fis);
        } else if (filePath.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        } else {
            throw new IOException("Formato de archivo no soportado: " + filePath);
        }
    }
}
