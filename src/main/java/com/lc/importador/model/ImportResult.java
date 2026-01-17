package com.lc.importador.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de la importación
 */
public class ImportResult {

    private boolean success;
    private String tableName;
    private long rowsProcessed;
    private long rowsInserted;
    private long rowsWithErrors;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<String> errors;
    private List<String> warnings;
    private String executedSql;

    public ImportResult() {
        this.success = false;
        this.rowsProcessed = 0;
        this.rowsInserted = 0;
        this.rowsWithErrors = 0;
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.startTime = LocalDateTime.now();
    }

    public void finish() {
        this.endTime = LocalDateTime.now();
        this.success = (rowsWithErrors == 0 && !errors.isEmpty() == false) || rowsInserted > 0;
    }

    public void addError(String error) {
        this.errors.add(error);
    }

    public void addWarning(String warning) {
        this.warnings.add(warning);
    }

    public long getDurationMillis() {
        if (endTime == null) {
            return 0;
        }
        return java.time.Duration.between(startTime, endTime).toMillis();
    }

    // Getters y Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public long getRowsProcessed() {
        return rowsProcessed;
    }

    public void setRowsProcessed(long rowsProcessed) {
        this.rowsProcessed = rowsProcessed;
    }

    public long getRowsInserted() {
        return rowsInserted;
    }

    public void setRowsInserted(long rowsInserted) {
        this.rowsInserted = rowsInserted;
    }

    public long getRowsWithErrors() {
        return rowsWithErrors;
    }

    public void setRowsWithErrors(long rowsWithErrors) {
        this.rowsWithErrors = rowsWithErrors;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public String getExecutedSql() {
        return executedSql;
    }

    public void setExecutedSql(String executedSql) {
        this.executedSql = executedSql;
    }

    @Override
    public String toString() {
        return String.format("ImportResult{success=%s, rows=%d/%d, errors=%d, duration=%dms}",
                success, rowsInserted, rowsProcessed, rowsWithErrors, getDurationMillis());
    }
}
