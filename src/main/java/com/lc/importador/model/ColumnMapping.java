package com.lc.importador.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Modelo de mapeo de columna Excel a columna SQL
 */
public class ColumnMapping {

    private final StringProperty excelColumnName;
    private final IntegerProperty excelColumnIndex;
    private final StringProperty sqlColumnName;
    private final ObjectProperty<SqlDataType> sqlDataType;
    private final BooleanProperty included;
    private final StringProperty sampleData;
    private final BooleanProperty hasConflict;
    private final StringProperty conflictMessage;

    public ColumnMapping(String excelColumnName, int excelColumnIndex, String sqlColumnName, SqlDataType sqlDataType) {
        this.excelColumnName = new SimpleStringProperty(excelColumnName);
        this.excelColumnIndex = new SimpleIntegerProperty(excelColumnIndex);
        this.sqlColumnName = new SimpleStringProperty(sqlColumnName);
        this.sqlDataType = new SimpleObjectProperty<>(sqlDataType);
        this.included = new SimpleBooleanProperty(true);
        this.sampleData = new SimpleStringProperty("");
        this.hasConflict = new SimpleBooleanProperty(false);
        this.conflictMessage = new SimpleStringProperty("");
    }

    // Property getters
    public StringProperty excelColumnNameProperty() {
        return excelColumnName;
    }

    public IntegerProperty excelColumnIndexProperty() {
        return excelColumnIndex;
    }

    public StringProperty sqlColumnNameProperty() {
        return sqlColumnName;
    }

    public ObjectProperty<SqlDataType> sqlDataTypeProperty() {
        return sqlDataType;
    }

    public BooleanProperty includedProperty() {
        return included;
    }

    public StringProperty sampleDataProperty() {
        return sampleData;
    }

    public BooleanProperty hasConflictProperty() {
        return hasConflict;
    }

    public StringProperty conflictMessageProperty() {
        return conflictMessage;
    }

    // Value getters
    public String getExcelColumnName() {
        return excelColumnName.get();
    }

    public int getExcelColumnIndex() {
        return excelColumnIndex.get();
    }

    public String getSqlColumnName() {
        return sqlColumnName.get();
    }

    public SqlDataType getSqlDataType() {
        return sqlDataType.get();
    }

    public boolean isIncluded() {
        return included.get();
    }

    public String getSampleData() {
        return sampleData.get();
    }

    public boolean hasConflict() {
        return hasConflict.get();
    }

    public String getConflictMessage() {
        return conflictMessage.get();
    }

    // Value setters
    public void setExcelColumnName(String value) {
        excelColumnName.set(value);
    }

    public void setExcelColumnIndex(int value) {
        excelColumnIndex.set(value);
    }

    public void setSqlColumnName(String value) {
        sqlColumnName.set(value);
    }

    public void setSqlDataType(SqlDataType value) {
        sqlDataType.set(value);
    }

    public void setIncluded(boolean value) {
        included.set(value);
    }

    public void setSampleData(String value) {
        sampleData.set(value);
    }

    public void setHasConflict(boolean value) {
        hasConflict.set(value);
    }

    public void setConflictMessage(String value) {
        conflictMessage.set(value);
    }

    @Override
    public String toString() {
        return String.format("%s -> %s (%s)", excelColumnName.get(), sqlColumnName.get(), sqlDataType.get());
    }
}
