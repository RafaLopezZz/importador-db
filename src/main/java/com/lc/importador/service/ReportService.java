package com.lc.importador.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lc.importador.model.ImportResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Servicio para exportar reportes de importación
 */
public class ReportService {
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Exporta reporte a archivo JSON
     */
    public void exportToJson(ImportResult result, String filePath) throws IOException {
        logger.info("Exportando reporte a JSON: {}", filePath);
        
        Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
        
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(result, writer);
            logger.info("Reporte JSON exportado exitosamente");
        }
    }
    
    /**
     * Exporta reporte a archivo de texto
     */
    public void exportToText(ImportResult result, String filePath) throws IOException {
        logger.info("Exportando reporte a texto: {}", filePath);
        
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("=".repeat(80) + "\n");
            writer.write("REPORTE DE IMPORTACIÓN\n");
            writer.write("=".repeat(80) + "\n\n");
            
            writer.write("Tabla: " + result.getTableName() + "\n");
            writer.write("Estado: " + (result.isSuccess() ? "EXITOSO" : "FALLIDO") + "\n");
            writer.write("Inicio: " + result.getStartTime().format(DATE_FORMATTER) + "\n");
            writer.write("Fin: " + result.getEndTime().format(DATE_FORMATTER) + "\n");
            writer.write("Duración: " + result.getDurationMillis() + " ms\n\n");
            
            writer.write("Estadísticas:\n");
            writer.write("- Filas procesadas: " + result.getRowsProcessed() + "\n");
            writer.write("- Filas insertadas: " + result.getRowsInserted() + "\n");
            writer.write("- Filas con errores: " + result.getRowsWithErrors() + "\n\n");
            
            if (!result.getWarnings().isEmpty()) {
                writer.write("Advertencias (" + result.getWarnings().size() + "):\n");
                for (int i = 0; i < result.getWarnings().size(); i++) {
                    writer.write((i + 1) + ". " + result.getWarnings().get(i) + "\n");
                }
                writer.write("\n");
            }
            
            if (!result.getErrors().isEmpty()) {
                writer.write("Errores (" + result.getErrors().size() + "):\n");
                for (int i = 0; i < result.getErrors().size(); i++) {
                    writer.write((i + 1) + ". " + result.getErrors().get(i) + "\n");
                }
                writer.write("\n");
            }
            
            if (result.getExecutedSql() != null && !result.getExecutedSql().isEmpty()) {
                writer.write("SQL Ejecutado:\n");
                writer.write("-".repeat(80) + "\n");
                writer.write(result.getExecutedSql() + "\n");
                writer.write("-".repeat(80) + "\n");
            }
            
            writer.write("\n" + "=".repeat(80) + "\n");
            logger.info("Reporte de texto exportado exitosamente");
        }
    }
    
    /**
     * Genera reporte en formato HTML
     */
    public void exportToHtml(ImportResult result, String filePath) throws IOException {
        logger.info("Exportando reporte a HTML: {}", filePath);
        
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("<!DOCTYPE html>\n");
            writer.write("<html>\n<head>\n");
            writer.write("<meta charset='UTF-8'>\n");
            writer.write("<title>Reporte de Importación</title>\n");
            writer.write("<style>\n");
            writer.write("body { font-family: Arial, sans-serif; margin: 20px; }\n");
            writer.write("h1 { color: #333; }\n");
            writer.write(".success { color: green; }\n");
            writer.write(".error { color: red; }\n");
            writer.write("table { border-collapse: collapse; width: 100%; margin: 20px 0; }\n");
            writer.write("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }\n");
            writer.write("th { background-color: #4CAF50; color: white; }\n");
            writer.write(".sql-code { background-color: #f4f4f4; padding: 10px; border: 1px solid #ddd; overflow-x: auto; }\n");
            writer.write("</style>\n");
            writer.write("</head>\n<body>\n");
            
            writer.write("<h1>Reporte de Importación</h1>\n");
            writer.write("<p class='" + (result.isSuccess() ? "success" : "error") + "'>");
            writer.write("Estado: <strong>" + (result.isSuccess() ? "EXITOSO" : "FALLIDO") + "</strong></p>\n");
            
            writer.write("<table>\n");
            writer.write("<tr><th>Propiedad</th><th>Valor</th></tr>\n");
            writer.write("<tr><td>Tabla</td><td>" + result.getTableName() + "</td></tr>\n");
            writer.write("<tr><td>Inicio</td><td>" + result.getStartTime().format(DATE_FORMATTER) + "</td></tr>\n");
            writer.write("<tr><td>Fin</td><td>" + result.getEndTime().format(DATE_FORMATTER) + "</td></tr>\n");
            writer.write("<tr><td>Duración</td><td>" + result.getDurationMillis() + " ms</td></tr>\n");
            writer.write("<tr><td>Filas procesadas</td><td>" + result.getRowsProcessed() + "</td></tr>\n");
            writer.write("<tr><td>Filas insertadas</td><td>" + result.getRowsInserted() + "</td></tr>\n");
            writer.write("<tr><td>Filas con errores</td><td>" + result.getRowsWithErrors() + "</td></tr>\n");
            writer.write("</table>\n");
            
            if (!result.getWarnings().isEmpty()) {
                writer.write("<h2>Advertencias</h2>\n<ul>\n");
                for (String warning : result.getWarnings()) {
                    writer.write("<li>" + escapeHtml(warning) + "</li>\n");
                }
                writer.write("</ul>\n");
            }
            
            if (!result.getErrors().isEmpty()) {
                writer.write("<h2 class='error'>Errores</h2>\n<ul>\n");
                for (String error : result.getErrors()) {
                    writer.write("<li>" + escapeHtml(error) + "</li>\n");
                }
                writer.write("</ul>\n");
            }
            
            if (result.getExecutedSql() != null && !result.getExecutedSql().isEmpty()) {
                writer.write("<h2>SQL Ejecutado</h2>\n");
                writer.write("<div class='sql-code'><pre>" + escapeHtml(result.getExecutedSql()) + "</pre></div>\n");
            }
            
            writer.write("</body>\n</html>");
            logger.info("Reporte HTML exportado exitosamente");
        }
    }
    
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
